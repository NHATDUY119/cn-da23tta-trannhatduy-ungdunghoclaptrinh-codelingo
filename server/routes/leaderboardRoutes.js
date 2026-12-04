const express = require('express');
const { query } = require('../db');

const router = express.Router();

// ============================================================================
// FILE: leaderboardRoutes.js
// MÔ TẢ: Bảng xếp hạng Real-time toàn cầu (Cloud Leaderboard)
// ============================================================================

/**
 * LẤY BẢNG XẾP HẠNG TOP HỌC VIÊN THEO XP (GET /api/leaderboard)
 */
router.get('/', async (req, res) => {
  try {
    const limit = Math.min(100, Math.max(1, parseInt(req.query.limit, 10) || 50));

    // Sử dụng Window Function DENSE_RANK() của PostgreSQL để xếp hạng học viên (không tính Quản trị viên)
    const sql = `
      SELECT 
        id as "userId",
        full_name as "displayName",
        avatar_url as "avatarUrl",
        xp,
        streak,
        current_language as "currentLanguage",
        DENSE_RANK() OVER (ORDER BY xp DESC) as rank
      FROM users
      WHERE is_active = true
        AND UPPER(COALESCE(role, 'STUDENT')) <> 'ADMIN'
      ORDER BY xp DESC
      LIMIT $1;
    `;

    const result = await query(sql, [limit]);

    res.json({
      success: true,
      totalUsers: result.rows.length,
      leaderboard: result.rows
    });
  } catch (err) {
    console.error('[Leaderboard Error]:', err);
    res.status(500).json({ success: false, error: 'Lỗi tải bảng xếp hạng: ' + err.message });
  }
});

module.exports = router;
