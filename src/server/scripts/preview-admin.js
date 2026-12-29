// Chỉ xem thử UI trên loopback. Không đọc .env hoặc kết nối database.
const path = require('node:path');
const fs = require('node:fs');
const express = require('express');
const { validateCurriculum } = require('../services/curriculumService');

const app = express();
const publicDir = path.join(__dirname, '../public');
const port = 3211;
app.use(express.json());

const curricula = Object.fromEntries(['python', 'c'].map(language => [language, {
  revision: 3,
  version: 3,
  chapters: JSON.parse(fs.readFileSync(path.join(__dirname, `../../app/src/main/assets/lessons/${language}_lessons.json`), 'utf8'))
}]));
const users = [
  { id: 'preview-admin', full_name: 'Quản trị thử nghiệm', email: 'admin@example.test', role: 'ADMIN', is_active: true, xp: 0, gems: 0, streak: 0, completed_lessons_count: 0 },
  { id: 'preview-student-1', full_name: 'Nguyễn Minh Anh', email: 'minhanh@example.test', role: 'STUDENT', is_active: true, xp: 1240, gems: 180, streak: 7, completed_lessons_count: 12, last_active_date: '2026-10-06' },
  { id: 'preview-student-2', full_name: 'Trần Hoàng Nam', email: 'hoangnam@example.test', role: 'STUDENT', is_active: false, xp: 860, gems: 95, streak: 3, completed_lessons_count: 8, last_active_date: '2026-10-04' }
];

app.get('/api/status', (req, res) => res.json({ status: 'online', database: { connected: true } }));
app.post('/api/auth/login', (req, res) => {
  if (req.body.email !== 'admin@example.test' || req.body.password !== 'preview') {
    return res.status(401).json({ success: false, error: 'Bản xem thử: dùng admin@example.test / preview.' });
  }
  res.json({ success: true, token: 'local-ui-preview', user: users[0] });
});
app.get('/api/curriculum/:language', (req, res) => {
  const data = curricula[req.params.language];
  if (!data) return res.status(404).json({ error: 'Không có giáo trình này.' });
  res.json(data);
});
app.post('/api/curriculum/:language', (req, res) => {
  try {
    validateCurriculum(req.body.chapters);
    const data = curricula[req.params.language];
    if (!data) return res.status(404).json({ error: 'Không có giáo trình này.' });
    if (req.body.expectedRevision !== data.revision) return res.status(409).json({ error: 'Giáo trình đã thay đổi.' });
    data.chapters = req.body.chapters;
    data.version = ++data.revision;
    res.json({ success: true, revision: data.revision });
  } catch (error) { res.status(400).json({ error: error.message }); }
});
app.get('/api/admin/users', (req, res) => res.json({ success: true, users }));
app.get('/api/admin/analytics', (req, res) => res.json({ success: true, summary: { totalUsers: 3, averageXp: 700, totalLessonsCompleted: 20, activeMistakes: 9 } }));
app.patch('/api/admin/users/:id/toggle-status', (req, res) => {
  const user = users.find(item => item.id === req.params.id);
  if (!user) return res.status(404).json({ error: 'Không có tài khoản này.' });
  user.is_active = !user.is_active;
  res.json({ success: true, isActive: user.is_active, message: 'Đã cập nhật tài khoản thử nghiệm.' });
});
app.post('/api/ai/generate-question', (req, res) => {
  const fill = req.body.questionType === 'FILL_BLANK';
  const isC = req.body.language === 'C';
  res.json({ success: true, question: {
    questionType: fill ? 'FILL_BLANK' : 'MULTIPLE_CHOICE',
    questionText: 'Kết quả của đoạn mã sau là gì?',
    codeSnippet: isC ? '#include <stdio.h>\nint main(void) { printf("%d", 1 + 2); return 0; }' : 'print(1 + 2)',
    options: fill ? ['3'] : ['1', '2', '3', '4'],
    correctAnswerIdx: fill ? -1 : 2,
    explanation: 'Phép cộng 1 + 2 cho kết quả 3.'
  } });
});
app.get(['/admin', '/admin/'], (req, res) => {
  const html = fs.readFileSync(path.join(publicDir, 'index.html'), 'utf8');
  res.type('html').send(html.replace('<body>', '<body><div class="preview-banner" role="status">Bản xem thử · Dữ liệu mô phỏng · Thay đổi được reset khi khởi động lại</div>'));
});
app.use('/admin', express.static(publicDir));
const server = app.listen(port, '127.0.0.1', () => {
  console.log(`Xem thử admin: http://127.0.0.1:${port}/admin/`);
  console.log('Đăng nhập: admin@example.test / preview. Không dùng database hoặc Gemini thật.');
});
server.on('error', error => {
  console.error(error.code === 'EADDRINUSE' ? `Cổng ${port} đang được sử dụng.` : error.message);
  process.exitCode = 1;
});
