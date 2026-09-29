const express = require('express');
const { query, pool } = require('../db');
const { verifyToken } = require('../middleware/authMiddleware');

const router = express.Router();

// ============================================================================
// FILE: progressRoutes.js
// MÔ TẢ: Quản lý Tiến độ học tập, Cập nhật Streak, Trừ/Hồi Mạng sống & Sổ lỗi
// ============================================================================

/**
 * 1. ĐỒNG BỘ HOÀN THÀNH BÀI HỌC (POST /api/progress/lesson)
 */
router.post('/lesson', verifyToken, async (req, res) => {
  const userId = req.user.id;
  const { lessonId, score, xpGained = 15 } = req.body;

  if (!lessonId) {
    return res.status(400).json({ success: false, error: 'Thiếu thông tin lessonId!' });
  }

  const client = await pool.connect();

  try {
    await client.query('BEGIN'); // Transaction đảm bảo ACID

    // 1. Cập nhật bảng tiến độ user_lesson_progress
    await client.query(
      `INSERT INTO user_lesson_progress (user_id, lesson_id, is_completed, best_score, completed_at)
       VALUES ($1, $2, true, $3, CURRENT_TIMESTAMP)
       ON CONFLICT (user_id, lesson_id) DO UPDATE SET
          is_completed = true,
          best_score = GREATEST(user_lesson_progress.best_score, EXCLUDED.best_score),
          completed_at = CURRENT_TIMESTAMP`,
      [userId, lessonId, score || 100]
    );

    // 2. Tính toán chuỗi ngày học Streak & Cộng XP
    const userRes = await client.query('SELECT xp, streak, last_active_date FROM users WHERE id = $1', [userId]);
    const user = userRes.rows[0];

    const today = new Date().toISOString().split('T')[0];
    let newStreak = user.streak || 0;

    if (!user.last_active_date) {
      newStreak = 1;
    } else {
      const lastActive = new Date(user.last_active_date).toISOString().split('T')[0];
      if (lastActive !== today) {
        const diffDays = Math.floor((new Date(today) - new Date(lastActive)) / (1000 * 60 * 60 * 24));
        if (diffDays === 1) {
          newStreak += 1; // Học liên tiếp ngày hôm sau
        } else if (diffDays > 1) {
          newStreak = 1; // Đứt chuỗi, reset lại 1
        }
      }
    }

    const updatedUserRes = await client.query(
      `UPDATE users 
       SET xp = xp + $1, 
           streak = $2, 
           last_active_date = $3
       WHERE id = $4
       RETURNING id, xp, streak, last_active_date, gems, hearts`,
      [xpGained, newStreak, today, userId]
    );

    await client.query('COMMIT');

    res.json({
      success: true,
      message: `Đã hoàn thành bài học! Nhận được +${xpGained} XP! 🌟`,
      progress: {
        lessonId,
        score,
        user: updatedUserRes.rows[0]
      }
    });
  } catch (err) {
    await client.query('ROLLBACK');
    console.error('[Progress Error - Lesson]:', err);
    res.status(500).json({ success: false, error: 'Lỗi ghi nhận tiến độ: ' + err.message });
  } finally {
    client.release();
  }
});

/**
 * 2. LẤY TỔNG QUAN TIẾN ĐỘ HỌC TẬP (GET /api/progress/summary)
 */
router.get('/summary', verifyToken, async (req, res) => {
  const userId = req.user.id;

  try {
    const progressRes = await query(
      `SELECT lesson_id, is_completed, best_score, completed_at
       FROM user_lesson_progress WHERE user_id = $1`,
      [userId]
    );

    const userRes = await query(
      `SELECT id, email, full_name, role, xp, gems, hearts, streak, last_active_date, current_language
       FROM users WHERE id = $1`,
      [userId]
    );

    res.json({
      success: true,
      user: userRes.rows[0],
      completedLessons: progressRes.rows
    });
  } catch (err) {
    console.error('[Progress Error - Summary]:', err);
    res.status(500).json({ success: false, error: err.message });
  }
});

/**
 * 3. GHI NHẬN CÂU HỎI VÀO SỔ LỖI (POST /api/progress/mistakes)
 */
router.post('/mistakes', verifyToken, async (req, res) => {
  const userId = req.user.id;
  const { questionId, wrongAnswer } = req.body;

  if (!questionId) {
    return res.status(400).json({ success: false, error: 'Thiếu questionId!' });
  }

  try {
    await query(
      `INSERT INTO user_mistakes (user_id, question_id, user_wrong_answer, is_resolved, created_at)
       VALUES ($1, $2, $3, false, CURRENT_TIMESTAMP)
       ON CONFLICT (user_id, question_id) DO UPDATE SET
          user_wrong_answer = EXCLUDED.user_wrong_answer,
          is_resolved = false,
          created_at = CURRENT_TIMESTAMP`,
      [userId, questionId, wrongAnswer || '']
    );

    res.json({ success: true, message: 'Đã lưu câu hỏi vào Sổ lỗi để ôn tập!' });
  } catch (err) {
    console.error('[Mistake Error - Add]:', err);
    res.status(500).json({ success: false, error: err.message });
  }
});

/**
 * 4. XÓA LỖI ĐÃ SỬA KHỎI SỔ LỖI (DELETE /api/progress/mistakes/:questionId)
 */
router.delete('/mistakes/:questionId', verifyToken, async (req, res) => {
  const userId = req.user.id;
  const { questionId } = req.params;

  try {
    await query(
      `DELETE FROM user_mistakes WHERE user_id = $1 AND question_id = $2`,
      [userId, questionId]
    );

    res.json({ success: true, message: 'Đã khắc phục lỗi sai thành công! 🎉' });
  } catch (err) {
    console.error('[Mistake Error - Delete]:', err);
    res.status(500).json({ success: false, error: err.message });
  }
});

/**
 * 5. CẬP NHẬT TRẠNG THÁI TIẾN ĐỘ USER (Gems, Hearts, XP, Streak)
 * POST /api/progress/state
 */
router.post('/state', verifyToken, async (req, res) => {
  const userId = req.user.id;
  const { gems, hearts, xp, streak } = req.body;

  try {
    const updateRes = await query(
      `UPDATE users 
       SET gems = COALESCE($1, gems),
           hearts = COALESCE($2, hearts),
           xp = COALESCE($3, xp),
           streak = COALESCE($4, streak)
       WHERE id = $5
       RETURNING id, xp, gems, hearts, streak, last_active_date`,
      [
        gems !== undefined ? gems : null,
        hearts !== undefined ? hearts : null,
        xp !== undefined ? xp : null,
        streak !== undefined ? streak : null,
        userId
      ]
    );

    res.json({ success: true, user: updateRes.rows[0] });
  } catch (err) {
    console.error('[Progress Error - State]:', err);
    res.status(500).json({ success: false, error: err.message });
  }
});

module.exports = router;
