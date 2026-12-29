const express = require('express');
const cors = require('cors');
const path = require('path');
const os = require('os');
require('dotenv').config({ path: path.join(__dirname, '.env') });

const { testConnection, query } = require('./db');

// Nhập các Router chức năng
const authRoutes = require('./routes/authRoutes');
const curriculumRoutes = require('./routes/curriculumRoutes');
const leaderboardRoutes = require('./routes/leaderboardRoutes');
const progressRoutes = require('./routes/progressRoutes');
const adminRoutes = require('./routes/adminRoutes');
const aiRoutes = require('./routes/aiRoutes');
const compilerRoutes = require('./routes/compilerRoutes');
const gameRoutes = require('./routes/gameRoutes');

// ============================================================================
// FILE: server.js
// MÔ TẢ: Máy Chủ REST API Trung Tâm & Cổng Web Admin CMS CodeLingo
//        Kiến trúc: 3-Tier Enterprise Architecture (Node.js + PostgreSQL Cloud)
// ============================================================================

const app = express();
const PORT = process.env.PORT || 3000;

// Tin cậy proxy (Vercel / reverse proxy) để lấy đúng IP khi rate-limit
app.set('trust proxy', 1);

// Cấu hình Middleware
app.use(cors());
// Chỉ mở giới hạn payload lớn cho API xuất bản giáo trình và tạo câu hỏi AI từ file
app.use('/api/curriculum', express.json({ limit: '15mb' }));
app.use('/api/ai/generate-question', express.json({ limit: '5mb' }));
app.use('/api/admin/games/publish', express.json({ limit: '5mb' }));
app.use(express.json({ limit: '1mb' }));

// Phục vụ thư mục Web Admin tĩnh (Modern Slate Admin CMS)
app.use('/admin', express.static(path.join(__dirname, 'public')));
app.use(express.static(path.join(__dirname, 'public')));

app.get('/admin', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});
app.get('/', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// ── TIỆN ÍCH LẤY IP LAN MÁY TÍNH (CHO APP ANDROID KẾT NỐI LOCAL) ──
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
  return wifiIp || ethernetIp || '127.0.0.1';
}

// ╔══════════════════════════════════════════════════════════════════════════╗
// ║                         HỆ THỐNG REST API ENDPOINTS                      ║
// ╚══════════════════════════════════════════════════════════════════════════╝

// 1. Gắn các Router API Chuyên biệt
const { rateLimit } = require('./middleware/rateLimit');
const {verifyToken,requireRole}=require('./middleware/authMiddleware');
app.use('/api/auth', rateLimit('auth', 20), authRoutes);
app.use('/api/courses', rateLimit('courses', 60));
app.use('/api/curriculum', rateLimit('curriculum', 60));
app.use('/api', curriculumRoutes); // Phục vụ /api/courses và /api/curriculum/...
app.use('/api/leaderboard', rateLimit('leaderboard', 60), leaderboardRoutes);
app.use('/api/progress', rateLimit('progress', 120), progressRoutes);
app.use('/api/games', rateLimit('games', 60), gameRoutes);
app.use('/api/admin', rateLimit('admin', 120), adminRoutes);
app.use('/api/ai', rateLimit('ai', 15), aiRoutes);
app.use('/api/compile', rateLimit('compile', 20), compilerRoutes);

// 2. Kiểm tra sức khỏe máy chủ & CSDL (Health Check)
app.get('/api/status', async (req, res) => {
  const dbHealth = await testConnection();

  res.json({
    status: 'online',
    appName: 'CodeLingo Backend Server',
    serverTime: new Date().toISOString(),
    uptimeSeconds: Math.floor(process.uptime()),
    localIp: getLocalIpAddress(),
    port: PORT,
    database: {
      provider: 'PostgreSQL (Cloud Supabase)',
      connected: dbHealth.success,
      details: dbHealth.success ? { time: dbHealth.currentTime } : { error: "Kết nối database chưa khả dụng." }
    }
  });
});

// 3. Thống kê tổng quan cho Dashboard Web Admin (Đọc thời gian thực từ PostgreSQL)
app.get('/api/stats', verifyToken, requireRole('ADMIN'), async (req, res) => {
  try {
    const usersCount = await query('SELECT count(*) FROM users WHERE is_active = true');
    const coursesCount = await query('SELECT count(*) FROM courses WHERE is_published = true');
    const chaptersCount = await query('SELECT count(*) FROM chapters');
    const lessonsCount = await query('SELECT count(*) FROM lessons');
    const questionsCount = await query('SELECT count(*) FROM questions WHERE NOT is_archived');
    const completedCount = await query('SELECT count(*) FROM user_lesson_progress WHERE is_completed = true');

    // Thống kê chi tiết theo từng ngôn ngữ (Python, C)
    const stats = {};
    const languages = ['python', 'c'];

    for (const lang of languages) {
      const chRes = await query('SELECT count(*) FROM chapters WHERE course_id = $1 AND NOT is_archived', [lang]);
      const version=(await query('SELECT revision FROM courses WHERE id=$1',[lang])).rows[0]?.revision || 1;
      const lRes = await query(
        `SELECT count(l.*) FROM lessons l 
         JOIN chapters ch ON l.chapter_id = ch.id 
         WHERE ch.course_id = $1 AND NOT ch.is_archived AND NOT l.is_archived`,
        [lang]
      );
      const qRes = await query(
        `SELECT count(q.*) FROM questions q 
         JOIN lessons l ON q.lesson_id = l.id 
         JOIN chapters ch ON l.chapter_id = ch.id 
         WHERE ch.course_id = $1 AND NOT ch.is_archived AND NOT l.is_archived AND NOT q.is_archived`,
        [lang]
      );

      stats[lang] = {
        language: lang === 'c' ? 'C' : 'Python',
        version: Number(version),
        totalChapters: parseInt(chRes.rows[0].count, 10),
        totalLessons: parseInt(lRes.rows[0].count, 10),
        totalQuestions: parseInt(qRes.rows[0].count, 10)
      };
    }

    res.json({
      success: true,
      serverUptime: Math.floor(process.uptime()),
      totalActiveUsers: parseInt(usersCount.rows[0].count, 10),
      totalCompletedLessons: parseInt(completedCount.rows[0].count, 10),
      stats
    });
  } catch (err) {
    console.error('[Stats Error]:', err);
    res.status(500).json({ success: false, error: 'Không thể tải thống kê.' });
  }
});

app.use((error, req, res, next) => {
  if (res.headersSent) return next(error);
  const status = error.statusCode || (error.type === 'entity.parse.failed' ? 400 : 500);
  console.error('[API]', status, error.code || error.name);
  res.status(status).json({success:false,error:status < 500 ? error.message : 'Máy chủ chưa thể xử lý yêu cầu. Vui lòng thử lại sau.'});
});

// ── KHỞI ĐỘNG SERVER (Chỉ khi chạy cục bộ / Không nằm trong môi trường Vercel Serverless) ──
if (!process.env.VERCEL) {
  app.listen(PORT, '0.0.0.0', async () => {
    const localIp = getLocalIpAddress();
    const dbCheck = await testConnection();

    console.log('╔══════════════════════════════════════════════════════════════════╗');
    console.log('║       CODELINGO BACKEND REST API & WEB ADMIN CMS ONLINE!        ║');
    console.log('╠══════════════════════════════════════════════════════════════════╣');
    console.log(`║ • Local Web Admin:   http://localhost:${PORT}/admin              ║`);
    console.log(`║ • Network Web Admin: http://${localIp}:${PORT}/admin             ║`);
    console.log(`║ • RESTful API Root:  http://${localIp}:${PORT}/api               ║`);
    console.log(`║ • Cloud PostgreSQL:  ${dbCheck.success ? 'KẾT NỐI THÀNH CÔNG (ONLINE) 🟢' : 'CHƯA KẾT NỐI (OFFLINE) 🔴'}  ║`);
    console.log('╚══════════════════════════════════════════════════════════════════╝');
  });
}

// Xuất khẩu Express app cho Vercel Serverless Functions
module.exports = app;
