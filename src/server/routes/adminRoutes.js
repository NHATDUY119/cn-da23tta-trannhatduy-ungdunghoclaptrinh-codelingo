const express = require('express');
const { query } = require('../db');
const { verifyToken, requireRole } = require('../middleware/authMiddleware');
const { getGameCatalog, publishGameCatalog } = require('../services/gameService');

const router = express.Router();

// ============================================================================
// FILE: adminRoutes.js
// MÔ TẢ: API Quản trị viên (Chỉ tài khoản có quyền ADMIN mới được truy cập)
// ============================================================================

// Bắt buộc xác thực JWT Token và chỉ cho phép vai trò 'ADMIN'
router.use(verifyToken, requireRole('ADMIN'));

/**
 * 1. LẤY DANH SÁCH TOÀN BỘ SINH VIÊN KÈM TIẾN ĐỘ (GET /api/admin/users)
 */
router.get('/users', async (req, res) => {
  try {
    const usersSql = `
      SELECT 
        u.id, 
        u.email, 
        u.full_name, 
        u.role, 
        u.xp, 
        u.gems, 
        u.hearts, 
        u.streak, 
        u.last_active_date, 
        u.is_active, 
        u.created_at,
        COUNT(p.lesson_id) FILTER (WHERE p.is_completed = true) AS completed_lessons_count
      FROM users u
      LEFT JOIN user_lesson_progress p ON u.id = p.user_id
      GROUP BY u.id
      ORDER BY u.xp DESC;
    `;

    const result = await query(usersSql);

    res.json({
      success: true,
      totalUsers: result.rows.length,
      users: result.rows
    });
  } catch (err) {
    console.error('[Admin Error - Users]:', err);
    res.status(500).json({ success: false, error: 'Không thể tải danh sách người dùng.' });
  }
});

/**
 * 2. KHÓA HOẶC MỞ KHÓA TÀI KHOẢN (PATCH /api/admin/users/:id/toggle-status)
 */
router.patch('/users/:id/toggle-status', async (req, res) => {
  const { id } = req.params;

  if (req.user?.id && id === req.user.id) {
    return res.status(409).json({ success: false, error: 'Bạn không thể tự khóa tài khoản quản trị đang đăng nhập.' });
  }

  try {
    const userRes = await query('SELECT id, full_name, is_active FROM users WHERE id = $1', [id]);
    if (userRes.rows.length === 0) {
      return res.status(404).json({ success: false, error: 'Không tìm thấy người dùng!' });
    }

    const currentStatus = userRes.rows[0].is_active;
    const newStatus = !currentStatus;

    await query('UPDATE users SET is_active = $1 WHERE id = $2', [newStatus, id]);

    res.json({
      success: true,
      message: `Đã ${newStatus ? 'kích hoạt' : 'khóa'} tài khoản của ${userRes.rows[0].full_name} thành công!`,
      isActive: newStatus
    });
  } catch (err) {
    console.error('[Admin Error - Toggle Status]:', err);
    res.status(500).json({ success: false, error: 'Không thể cập nhật trạng thái tài khoản.' });
  }
});

/**
 * 3. BÁO CÁO THỐNG KÊ CHI TIẾT (GET /api/admin/analytics)
 */
router.get('/analytics', async (req, res) => {
  try {
    // Thống kê học viên (loại trừ tài khoản quản trị ADMIN)
    const totalUsersRes = await query("SELECT count(*) FROM users WHERE UPPER(COALESCE(role, 'STUDENT')) <> 'ADMIN'");
    const avgXpRes = await query("SELECT COALESCE(AVG(xp), 0)::INT as avg_xp FROM users WHERE UPPER(COALESCE(role, 'STUDENT')) <> 'ADMIN'");
    const totalLessonsCompleted = await query(`
      SELECT count(*) FROM user_lesson_progress p
      JOIN users u ON u.id = p.user_id
      WHERE p.is_completed = true AND UPPER(COALESCE(u.role, 'STUDENT')) <> 'ADMIN'
    `);
    const totalMistakesRes = await query(`
      SELECT count(*) FROM user_mistakes m
      JOIN users u ON u.id = m.user_id
      WHERE m.is_resolved = false AND UPPER(COALESCE(u.role, 'STUDENT')) <> 'ADMIN'
    `);

    // Thống kê tỷ lệ học viên theo vai trò
    const roleStatsRes = await query('SELECT role, count(*) FROM users GROUP BY role');

    // Top 5 câu hỏi có nhiều sinh viên làm sai nhất (để giảng viên nắm bắt)
    const hardQuestionsRes = await query(`
      SELECT 
        q.id,
        q.prompt,
        l.title as lesson_title,
        ch.title as chapter_title,
        COUNT(m.id) as mistake_count
      FROM user_mistakes m
      JOIN questions q ON m.question_id = q.id
      JOIN lessons l ON q.lesson_id = l.id
      JOIN chapters ch ON l.chapter_id = ch.id
      GROUP BY q.id, q.prompt, l.title, ch.title
      ORDER BY mistake_count DESC
      LIMIT 5;
    `);

    res.json({
      success: true,
      summary: {
        totalUsers: parseInt(totalUsersRes.rows[0].count, 10),
        averageXp: avgXpRes.rows[0].avg_xp,
        totalLessonsCompleted: parseInt(totalLessonsCompleted.rows[0].count, 10),
        activeMistakes: parseInt(totalMistakesRes.rows[0].count, 10)
      },
      roles: roleStatsRes.rows,
      hardestQuestions: hardQuestionsRes.rows
    });
  } catch (err) {
    console.error('[Admin Error - Analytics]:', err);
    res.status(500).json({ success: false, error: 'Không thể tải dữ liệu thống kê.' });
  }
});

/**
 * 4. LẤY TOÀN BỘ NGÂN HÀNG CÂU HỎI MINIGAME ĐỂ BIÊN SOẠN (GET /api/admin/games/catalog)
 */
router.get('/games/catalog', async (req, res) => {
  try {
    const gameType = req.query.gameType || req.query.game || 'rush';
    const language = req.query.language || req.query.lang || 'python';
    const catalog = await getGameCatalog({ query }, gameType, language);
    res.json({
      success: true,
      data: catalog
    });
  } catch (err) {
    const status = err.statusCode || 500;
    if (status >= 500) console.error('[Admin Error - Games Catalog]:', err);
    res.status(status).json({ success: false, error: status < 500 ? err.message : 'Không thể tải ngân hàng câu hỏi trò chơi.' });
  }
});

/**
 * 5. XUẤT BẢN NGÂN HÀNG CÂU HỎI MINIGAME OTA (POST /api/admin/games/publish)
 */
router.post('/games/publish', async (req, res) => {
  try {
    const { gameType, language } = req.body;
    const result = await publishGameCatalog({ query }, gameType, language, req.body);
    res.json(result);
  } catch (err) {
    const status = err.statusCode || 500;
    if (status >= 500) console.error('[Admin Error - Games Publish]:', err);
    res.status(status).json({ success: false, error: status < 500 ? err.message : 'Không thể xuất bản ngân hàng câu hỏi trò chơi.' });
  }
});

module.exports = router;
