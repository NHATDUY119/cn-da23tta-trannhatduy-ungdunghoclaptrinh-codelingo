const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');
const os = require('os');

// ============================================================================
// FILE: server.js
// MÔ TẢ: Máy Chủ Web & REST API Server cho CodeLingo
//        Tích hợp sẵn Cổng Quản Trị Web Admin CMS (Cyberpunk Edition)
// ============================================================================

const app = express();
const PORT = process.env.PORT || 3000;

// Thư mục lưu trữ dữ liệu bền vững (Persistent Storage)
const DATA_DIR = path.join(__dirname, 'data');
if (!fs.existsSync(DATA_DIR)) {
  fs.mkdirSync(DATA_DIR, { recursive: true });
}

// Cấu hình Middleware
app.use(cors());
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));

// Phục vụ thư mục Web Admin tĩnh (Static Web Hosting)
app.use('/admin', express.static(path.join(__dirname, 'public')));
app.use(express.static(path.join(__dirname, 'public')));

// ── HÀM TIỆN ÍCH LƯU & NẠP DỮ LIỆU ──

function getCurriculumFilePath(language) {
  const langKey = (language || 'python').toLowerCase().trim();
  return path.join(DATA_DIR, `curriculum_${langKey}.json`);
}

/**
 * Tự động nạp sẵn dữ liệu gốc từ app assets nếu server chưa có file data
 */
function initializeDefaultData() {
  const languages = ['python', 'c'];
  const assetsDir = path.join(__dirname, '..', 'app', 'src', 'main', 'assets', 'lessons');

  languages.forEach((lang) => {
    const targetFile = getCurriculumFilePath(lang);
    if (!fs.existsSync(targetFile)) {
      const assetFile = path.join(assetsDir, `${lang}_lessons.json`);
      let initialChapters = [];

      if (fs.existsSync(assetFile)) {
        try {
          const raw = fs.readFileSync(assetFile, 'utf8');
          initialChapters = JSON.parse(raw);
          console.log(`[Init] Đã nạp thành công ${initialChapters.length} chương ${lang.toUpperCase()} từ assets gốc.`);
        } catch (err) {
          console.error(`[Init] Lỗi đọc assets ${lang}:`, err.message);
        }
      }

      const defaultPayload = {
        version: 1,
        language: lang === 'c' ? 'C' : 'Python',
        updatedAt: Date.now(),
        chapters: initialChapters
      };

      fs.writeFileSync(targetFile, JSON.stringify(defaultPayload, null, 2), 'utf8');
      console.log(`[Init] Đã khởi tạo cơ sở dữ liệu đĩa cứng: ${targetFile}`);
    }
  });
}

initializeDefaultData();

// Lấy IP mạng LAN thực tế của máy tính (Ưu tiên card Wi-Fi, bỏ qua card ảo VMware/VirtualBox)
function getLocalIpAddress() {
  const interfaces = os.networkInterfaces();
  let wifiIp = null;
  let ethernetIp = null;

  for (const devName in interfaces) {
    const isVirtual = /vmware|virtualbox|vethernet|wsl|loopback/i.test(devName);
    const isWifi = /wi-fi|wlan|wireless/i.test(devName);
    const iface = interfaces[devName];

    for (let i = 0; i < iface.length; i++) {
      const alias = iface[i];
      if (alias.family === 'IPv4' && !alias.internal) {
        if (!isVirtual) {
          if (isWifi) return alias.address;
          if (!ethernetIp) ethernetIp = alias.address;
        }
      }
    }
  }
  return wifiIp || ethernetIp || '192.168.0.105';
}

// ╔══════════════════════════════════════════════════════════════════════════╗
// ║                         HỆ THỐNG REST API ENDPOINTS                      ║
// ╚══════════════════════════════════════════════════════════════════════════╝

// 1. Kiểm tra trạng thái máy chủ (Ping / Health Check)
app.get('/api/status', (req, res) => {
  res.json({
    status: 'online',
    appName: 'CodeLingo Backend Server',
    serverTime: new Date().toISOString(),
    uptimeSeconds: Math.floor(process.uptime()),
    localIp: getLocalIpAddress(),
    port: PORT
  });
});

// 2. Thống kê tổng quan cho Dashboard Web Admin
app.get('/api/stats', (req, res) => {
  const stats = {};
  ['python', 'c'].forEach((lang) => {
    const filePath = getCurriculumFilePath(lang);
    if (fs.existsSync(filePath)) {
      try {
        const data = JSON.parse(fs.readFileSync(filePath, 'utf8'));
        let totalLessons = 0;
        let totalQuestions = 0;
        (data.chapters || []).forEach((ch) => {
          (ch.lessons || []).forEach((l) => {
            totalLessons++;
            totalQuestions += (l.questions || []).length;
          });
        });

        stats[lang] = {
          language: data.language || lang,
          version: data.version || 1,
          updatedAt: data.updatedAt || Date.now(),
          totalChapters: (data.chapters || []).length,
          totalLessons,
          totalQuestions
        };
      } catch (e) {
        stats[lang] = { error: e.message };
      }
    }
  });

  res.json({
    success: true,
    serverUptime: Math.floor(process.uptime()),
    stats
  });
});

// 3. Kiểm tra nhanh số phiên bản (Dành cho App Android kiểm tra OTA tiết kiệm dung lượng)
app.get('/api/curriculum/:language/version', (req, res) => {
  const { language } = req.params;
  const filePath = getCurriculumFilePath(language);

  if (!fs.existsSync(filePath)) {
    return res.status(404).json({ error: `Chưa tìm thấy giáo trình môn ${language}` });
  }

  try {
    const data = JSON.parse(fs.readFileSync(filePath, 'utf8'));
    res.json({
      language: data.language,
      version: data.version || 1,
      updatedAt: data.updatedAt || Date.now()
    });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// 4. Lấy toàn bộ danh sách bài học của một ngôn ngữ (Dành cho App & Web Admin)
app.get('/api/curriculum/:language', (req, res) => {
  const { language } = req.params;
  const filePath = getCurriculumFilePath(language);

  if (!fs.existsSync(filePath)) {
    return res.status(404).json({ error: `Chưa tìm thấy giáo trình môn ${language}` });
  }

  try {
    const raw = fs.readFileSync(filePath, 'utf8');
    const data = JSON.parse(raw);
    res.json(data);
  } catch (err) {
    res.status(500).json({ error: 'Lỗi phân tích cú pháp dữ liệu: ' + err.message });
  }
});

// 5. Xuất bản / Cập nhật giáo trình (Dành cho Web Admin CMS)
app.post('/api/curriculum/:language', (req, res) => {
  const { language } = req.params;
  const filePath = getCurriculumFilePath(language);
  const { chapters, version: requestedVersion } = req.body;

  if (!Array.isArray(chapters)) {
    return res.status(400).json({ error: 'Dữ liệu chapters phải là một mảng (Array)!' });
  }

  try {
    let currentVersion = 1;
    if (fs.existsSync(filePath)) {
      const oldData = JSON.parse(fs.readFileSync(filePath, 'utf8'));
      currentVersion = oldData.version || 1;
    }

    const nextVersion = requestedVersion ? parseInt(requestedVersion, 10) : currentVersion + 1;

    const payload = {
      version: nextVersion,
      language: language.toLowerCase() === 'c' ? 'C' : 'Python',
      updatedAt: Date.now(),
      chapters
    };

    fs.writeFileSync(filePath, JSON.stringify(payload, null, 2), 'utf8');
    console.log(`[CMS] Đã xuất bản thành công giáo trình ${payload.language} phiên bản v${nextVersion}`);

    res.json({
      success: true,
      message: `Đã xuất bản thành công giáo trình ${payload.language} phiên bản v${nextVersion}! 🚀`,
      version: nextVersion,
      updatedAt: payload.updatedAt,
      totalChapters: chapters.length
    });
  } catch (err) {
    console.error('[CMS] Lỗi lưu giáo trình:', err);
    res.status(500).json({ error: 'Không thể lưu giáo trình: ' + err.message });
  }
});

// Điều hướng mặc định về Web Admin
app.get('/', (req, res) => {
  res.redirect('/admin');
});

// Khởi động lắng nghe cổng
app.listen(PORT, '0.0.0.0', () => {
  const localIp = getLocalIpAddress();
  console.log('╔══════════════════════════════════════════════════════════════════╗');
  console.log('║       CODELINGO BACKEND REST API & WEB ADMIN CMS ONLINE!        ║');
  console.log('╠══════════════════════════════════════════════════════════════════╣');
  console.log(`║ • Local Web Admin:   http://localhost:${PORT}/admin              ║`);
  console.log(`║ • Network Web Admin: http://${localIp}:${PORT}/admin             ║`);
  console.log(`║ • Mobile App API:    http://${localIp}:${PORT}/api/curriculum/..  ║`);
  console.log('╚══════════════════════════════════════════════════════════════════╝');
});
