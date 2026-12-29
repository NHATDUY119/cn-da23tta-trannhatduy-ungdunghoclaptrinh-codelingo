const express = require('express');
const { query } = require('../db');
const { verifyToken } = require('../middleware/authMiddleware');
const { getGameCatalog, getGameSessions, getGameLeaderboard } = require('../services/gameService');

const router = express.Router();

// ============================================================================
// FILE: gameRoutes.js
// MÔ TẢ: API phục vụ Minigame (Output Rush, Bug Hunt)
//        - Ngân hàng câu hỏi động OTA (Over-The-Air Catalog)
//        - Lịch sử ván đấu (Session Persistence)
//        - Bảng xếp hạng Minigame thời gian thực
// ============================================================================

/**
 * LẤY NGÂN HÀNG CÂU HỎI OTA (GET /api/games/catalog)
 * Query: gameType (rush|bughunt), language (python|c), revision (optional)
 */
router.get('/catalog', async (req, res) => {
  try {
    const gameType = req.query.gameType || req.query.game;
    const language = req.query.language || req.query.lang;
    const clientRevision = parseInt(req.query.revision, 10);

    const catalogData = await getGameCatalog({ query }, gameType, language);
    if (!catalogData) {
      return res.status(404).json({ success: false, error: 'Không tìm thấy câu hỏi cho trò chơi hoặc ngôn ngữ này.' });
    }

    if (Number.isInteger(clientRevision) && clientRevision >= catalogData.revision) {
      return res.status(304).end();
    }

    res.json({
      success: true,
      data: catalogData
    });
  } catch (err) {
    const status = err.statusCode || 500;
    res.status(status).json({ success: false, error: err.message });
  }
});

/**
 * LẤY LỊCH SỬ VÁN CHƠI CỦA USER (GET /api/games/sessions)
 * Yêu cầu: Xác thực đăng nhập (verifyToken)
 * Query: gameType (tùy chọn), limit (mặc định 20)
 */
router.get('/sessions', verifyToken, async (req, res) => {
  try {
    const userId = req.user.id;
    const limit = parseInt(req.query.limit, 10) || 20;
    const gameType = req.query.gameType || req.query.game;

    const sessions = await getGameSessions({ query }, userId, { limit, gameType });
    res.json({
      success: true,
      total: sessions.length,
      sessions
    });
  } catch (err) {
    const status = err.statusCode || 500;
    res.status(status).json({ success: false, error: err.message });
  }
});

/**
 * BẢNG XẾP HẠNG MINIGAME (GET /api/games/leaderboard)
 * Query: gameType (rush|bughunt), language (python|c), limit (mặc định 20)
 */
router.get('/leaderboard', async (req, res) => {
  try {
    const gameType = req.query.gameType || req.query.game || 'rush';
    const language = req.query.language || req.query.lang || 'python';
    const limit = parseInt(req.query.limit, 10) || 20;

    const leaderboard = await getGameLeaderboard({ query }, { gameType, language, limit });
    res.json({
      success: true,
      gameType,
      language,
      totalUsers: leaderboard.length,
      leaderboard
    });
  } catch (err) {
    const status = err.statusCode || 500;
    res.status(status).json({ success: false, error: err.message });
  }
});

module.exports = router;

