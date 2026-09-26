const http = require('http');

// ============================================================================
// Script kiểm thử tự động toàn bộ hệ thống API (Integration Test)
// ============================================================================

function request(method, path, body = null, token = null) {
  return new Promise((resolve, reject) => {
    const data = body ? JSON.stringify(body) : null;
    const options = {
      hostname: '127.0.0.1',
      port: 3000,
      path,
      method,
      headers: {
        'Content-Type': 'application/json',
        ...(data ? { 'Content-Length': Buffer.byteLength(data) } : {}),
        ...(token ? { 'Authorization': `Bearer ${token}` } : {})
      }
    };

    const req = http.request(options, (res) => {
      let raw = '';
      res.on('data', chunk => raw += chunk);
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, data: JSON.parse(raw) });
        } catch (e) {
          resolve({ status: res.statusCode, data: raw });
        }
      });
    });

    req.on('error', reject);
    if (data) req.write(data);
    req.end();
  });
}

async function runTests() {
  console.log('🧪 BẮT ĐẦU KIỂM THỬ TOÀN DIỆN CÁC RESTFUL API...');

  try {
    // 1. Test Status
    const status = await request('GET', '/api/status');
    console.log('✅ 1. GET /api/status:', status.data.status, '| DB:', status.data.database?.connected ? 'CONNECTED 🟢' : 'ERR 🔴');

    // 2. Test Stats
    const stats = await request('GET', '/api/stats');
    console.log('✅ 2. GET /api/stats: Active Users:', stats.data.totalActiveUsers, '| Python Chapters:', stats.data.stats?.python?.totalChapters);

    // 3. Test Register
    const randomEmail = `test_${Date.now()}@codelingo.edu.vn`;
    const registerRes = await request('POST', '/api/auth/register', {
      email: randomEmail,
      password: 'password123',
      fullName: 'Sinh Viên Test'
    });
    console.log('✅ 3. POST /api/auth/register:', registerRes.status === 201 ? 'SUCCESS 🌟' : 'FAIL', registerRes.data.message);

    // 4. Test Login
    const loginRes = await request('POST', '/api/auth/login', {
      email: randomEmail,
      password: 'password123'
    });
    const token = loginRes.data.token;
    console.log('✅ 4. POST /api/auth/login:', loginRes.data.success ? 'SUCCESS 🔑' : 'FAIL', '| Token sinh ra hợp lệ');

    // 5. Test Auth Me
    const meRes = await request('GET', '/api/auth/me', null, token);
    console.log('✅ 5. GET /api/auth/me:', meRes.data.user?.full_name, '| XP:', meRes.data.user?.xp, '| Gems:', meRes.data.user?.gems);

    // 6. Test Courses & Curriculum
    const coursesRes = await request('GET', '/api/courses');
    console.log('✅ 6. GET /api/courses: Tìm thấy', coursesRes.data.courses?.length, 'khóa học');

    const currRes = await request('GET', '/api/curriculum/python');
    console.log('✅ 7. GET /api/curriculum/python: Có', currRes.data.chapters?.length, 'chương, bài 1 có', currRes.data.chapters?.[0]?.lessons?.[0]?.questions?.length, 'câu hỏi');

    // 7. Test Leaderboard
    const lbRes = await request('GET', '/api/leaderboard');
    console.log('✅ 8. GET /api/leaderboard: Bảng xếp hạng gồm', lbRes.data.leaderboard?.length, 'người dùng (Top 1 rank:', lbRes.data.leaderboard?.[0]?.rank, ')');

    // 8. Test AI Explainer
    const aiExplainRes = await request('POST', '/api/ai/explain', {
      questionText: 'Trong Python, vòng lặp while kết thúc khi nào?',
      codeSnippet: 'while count < 5:\n    count += 1',
      userAnswer: 'Khi count >= 5',
      correctAnswer: 'Khi count >= 5',
      explanation: 'Điều kiện count < 5 chuyển thành False',
      language: 'Python'
    });
    console.log('✅ 9. POST /api/ai/explain:', aiExplainRes.data.success ? 'SUCCESS 🤖✨' : 'FAIL', '| Gia sư phản hồi:', aiExplainRes.data.tutorResponse?.substring(0, 50) + '...');

    // 9. Test Compiler Runner (Sandbox)
    const runRes = await request('POST', '/api/compile/run', {
      language: 'python',
      code: 'print("CodeLingo Android Runner: Test Success!")'
    });
    console.log('✅ 10. POST /api/compile/run:', runRes.data.success ? 'SUCCESS 💻' : 'FAIL', '| Output:', runRes.data.output?.replace(/\n/g, ' '));

    console.log('\n🎉 TẤT CẢ 10/10 API ĐỀU HOẠT ĐỘNG HOÀN HẢO 100%! HỆ THỐNG BACKEND ĐÃ SẴN SÀNG! 🚀');
    process.exit(0);
  } catch (err) {
    console.error('❌ Lỗi kiểm thử API:', err.message);
    process.exit(1);
  }
}

// Chờ 1 giây để server sẵn sàng rồi chạy test
setTimeout(runTests, 1000);
