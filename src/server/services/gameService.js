const rushCatalog = require('../data/output_rush_full.json');
const bugHuntCatalog = require('../data/bug_hunt_full.json');

function normalizeGameType(type) {
  if (!type) return null;
  const t = String(type).toLowerCase().replace(/[-_]/g, '');
  if (t === 'rush' || t === 'outputrush') return 'rush';
  if (t === 'bughunt') return 'bughunt';
  return null;
}

function normalizeLanguage(lang) {
  if (!lang) return null;
  const l = String(lang).toLowerCase();
  return (l === 'python' || l === 'c') ? l : null;
}

function getStaticCatalog(gameType, language) {
  const normGame = normalizeGameType(gameType);
  const normLang = normalizeLanguage(language);
  if (!normGame || !normLang) return null;

  const base = normGame === 'rush' ? rushCatalog : bugHuntCatalog;
  return {
    gameType: normGame,
    language: normLang,
    revision: 1,
    maxLives: base.maxLives || 3,
    maxAnswers: base.maxAnswers || 30,
    roundSeconds: base.roundSeconds || 75,
    tiers: base.tiers || [],
    questions: (base.questions || []).filter(q => q.language.toLowerCase() === normLang)
  };
}

async function getGameCatalog(client, gameType, language) {
  const normGame = normalizeGameType(gameType);
  const normLang = normalizeLanguage(language);
  if (!normGame || !normLang) {
    throw Object.assign(new Error('Loại trò chơi hoặc ngôn ngữ không hợp lệ.'), { statusCode: 400 });
  }

  try {
    const res = await client.query(
      'SELECT revision, catalog, updated_at FROM game_catalogs WHERE game_type = $1 AND language = $2',
      [normGame, normLang]
    );
    if (res.rows.length > 0) {
      const row = res.rows[0];
      return {
        gameType: normGame,
        language: normLang,
        revision: row.revision,
        updatedAt: row.updated_at,
        ...row.catalog
      };
    }
  } catch (err) {
    if (!err.message?.includes('does not exist')) throw err;
  }

  // Fallback sang catalog tĩnh
  return getStaticCatalog(normGame, normLang);
}

function validateCatalogData(gameType, language, data) {
  if (!data || typeof data !== 'object') {
    throw Object.assign(new Error('Dữ liệu ngân hàng câu hỏi không hợp lệ.'), { statusCode: 400 });
  }
  const questions = data.questions;
  if (!Array.isArray(questions) || questions.length < 4) {
    throw Object.assign(new Error('Ngân hàng câu hỏi cần tối thiểu 4 câu để đủ mốc thưởng.'), { statusCode: 400 });
  }

  const seenIds = new Set();
  for (let i = 0; i < questions.length; i++) {
    const q = questions[i];
    if (!q.id || typeof q.id !== 'string') {
      throw Object.assign(new Error(`Câu hỏi thứ ${i + 1} thiếu định danh (id).`), { statusCode: 400 });
    }
    if (seenIds.has(q.id)) {
      throw Object.assign(new Error(`Mã câu hỏi "${q.id}" bị trùng lặp.`), { statusCode: 400 });
    }
    seenIds.add(q.id);

    if (!q.code || typeof q.code !== 'string' || !q.code.trim()) {
      throw Object.assign(new Error(`Câu "${q.id}" thiếu đoạn mã code.`), { statusCode: 400 });
    }

    if (gameType === 'rush') {
      if (!q.answer || typeof q.answer !== 'string') {
        throw Object.assign(new Error(`Câu "${q.id}" thiếu đáp án đúng.`), { statusCode: 400 });
      }
      if (!Array.isArray(q.wrongAnswers) || q.wrongAnswers.length < 2) {
        throw Object.assign(new Error(`Câu "${q.id}" cần ít nhất 2 đáp án sai để tạo lựa chọn.`), { statusCode: 400 });
      }
    } else if (gameType === 'bughunt') {
      const lines = q.code.split('\n');
      const buggyLine = parseInt(q.buggyLine, 10);
      if (!Number.isInteger(buggyLine) || buggyLine < 1 || buggyLine > lines.length) {
        throw Object.assign(new Error(`Câu "${q.id}" có dòng lỗi (${q.buggyLine}) nằm ngoài phạm vi đoạn code (${lines.length} dòng).`), { statusCode: 400 });
      }
      if (!q.bugName || typeof q.bugName !== 'string') {
        throw Object.assign(new Error(`Câu "${q.id}" thiếu tên lỗi.`), { statusCode: 400 });
      }
    }
  }

  const tiers = data.tiers;
  if (!Array.isArray(tiers) || tiers.length === 0) {
    throw Object.assign(new Error('Thiếu cấu hình các mốc thưởng.'), { statusCode: 400 });
  }
  for (const t of tiers) {
    const mc = Number(t?.minCorrect);
    const xp = Number(t?.xp ?? 0);
    const gems = Number(t?.gems ?? 0);
    if (!Number.isInteger(mc) || mc < 1 || !Number.isInteger(xp) || xp < 0 || !Number.isInteger(gems) || gems < 0) {
      throw Object.assign(new Error('Cấu hình mốc thưởng phải là số nguyên hợp lệ.'), { statusCode: 400 });
    }
  }
  if (gameType === 'rush') {
    for (const q of data.questions) {
      const ans = String(q.answer || '').trim();
      const wrongs = (q.wrongAnswers || []).map(a => String(a || '').trim());
      if (wrongs.some(w => !w) || new Set([ans, ...wrongs]).size !== 1 + wrongs.length) {
        throw Object.assign(new Error(`Câu "${q.id}" có đáp án sai bị rỗng hoặc trùng lặp.`), { statusCode: 400 });
      }
    }
  }
}

async function publishGameCatalog(client, gameType, language, data) {
  const normGame = normalizeGameType(gameType);
  const normLang = normalizeLanguage(language);
  if (!normGame || !normLang) {
    throw Object.assign(new Error('Loại trò chơi hoặc ngôn ngữ không hợp lệ.'), { statusCode: 400 });
  }

  validateCatalogData(normGame, normLang, data);

  if (data.expectedRevision !== undefined && data.expectedRevision !== null) {
    const expected = Number(data.expectedRevision);
    const curRow = (await client.query('SELECT revision FROM game_catalogs WHERE game_type=$1 AND language=$2', [normGame, normLang])).rows[0];
    const currentRev = curRow ? Number(curRow.revision) : 1;
    if (!Number.isInteger(expected) || expected !== currentRev) {
      throw Object.assign(new Error(`Dữ liệu trò chơi đã được cập nhật lên phiên bản v${currentRev}. Vui lòng tải lại trước khi xuất bản.`), { statusCode: 409 });
    }
  }

  const cleanCatalog = {
    roundSeconds: Math.max(30, Math.min(300, parseInt(data.roundSeconds, 10) || 75)),
    maxLives: Math.max(1, Math.min(10, parseInt(data.maxLives, 10) || 3)),
    maxAnswers: Math.max(10, Math.min(100, parseInt(data.maxAnswers, 10) || 30)),
    tiers: data.tiers.map(t => ({
      rank: parseInt(t.rank, 10),
      label: String(t.label || ''),
      minCorrect: parseInt(t.minCorrect, 10),
      xp: parseInt(t.xp, 10) || 0,
      gems: parseInt(t.gems, 10) || 0
    })).sort((a, b) => a.rank - b.rank),
    questions: data.questions.map(q => {
      const base = {
        id: String(q.id).trim(),
        language: normLang,
        level: Math.max(1, Math.min(3, parseInt(q.level, 10) || 1)),
        code: String(q.code || ''),
        explanation: String(q.explanation || '')
      };
      if (normGame === 'rush') {
        return {
          ...base,
          answer: String(q.answer || '').trim(),
          wrongAnswers: (q.wrongAnswers || []).map(a => String(a || '').trim())
        };
      } else {
        return {
          ...base,
          title: String(q.title || 'Tìm lỗi code'),
          buggyLine: parseInt(q.buggyLine, 10),
          bugName: String(q.bugName || 'Lỗi cú pháp')
        };
      }
    })
  };

  const sql = `
    INSERT INTO game_catalogs(game_type, language, revision, catalog, updated_at)
    VALUES($1, $2, 1, $3, NOW())
    ON CONFLICT(game_type, language)
    DO UPDATE SET revision = game_catalogs.revision + 1, catalog = EXCLUDED.catalog, updated_at = NOW()
    RETURNING revision, updated_at AS "updatedAt"
  `;

  const res = await client.query(sql, [normGame, normLang, JSON.stringify(cleanCatalog)]);
  const saved = res.rows[0];

  return {
    success: true,
    gameType: normGame,
    language: normLang,
    revision: saved.revision,
    updatedAt: saved.updatedAt,
    totalQuestions: cleanCatalog.questions.length
  };
}

async function saveGameSession(client, userId, session) {
  try {
    await client.query(
      `INSERT INTO game_sessions(id, user_id, game_type, language, score, correct_count, wrong_count, best_streak, end_reason, tier_rank, commands, created_at)
       VALUES($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12)
       ON CONFLICT(id) DO NOTHING`,
      [
        session.id,
        userId,
        session.gameType,
        session.language,
        session.score || 0,
        session.correctCount || 0,
        session.wrongCount || 0,
        session.bestStreak || 0,
        session.endReason || 'completed',
        session.tierRank || 0,
        JSON.stringify(session.commands || []),
        session.occurredAt || new Date()
      ]
    );
  } catch (err) {
    if (!err.message?.includes('does not exist')) throw err;
  }
}

async function getGameSessions(client, userId, { limit = 20, gameType = null } = {}) {
  const normGame = gameType ? normalizeGameType(gameType) : null;
  const safeLimit = Math.min(100, Math.max(1, parseInt(limit, 10) || 20));

  let sql = `
    SELECT id, game_type AS "gameType", language, score, correct_count AS "correctCount",
           wrong_count AS "wrongCount", best_streak AS "bestStreak", end_reason AS "endReason",
           tier_rank AS "tierRank", commands, created_at AS "createdAt"
    FROM game_sessions
    WHERE user_id = $1
  `;
  const params = [userId];

  if (normGame) {
    sql += ' AND game_type = $2 ORDER BY created_at DESC LIMIT $3';
    params.push(normGame, safeLimit);
  } else {
    sql += ' ORDER BY created_at DESC LIMIT $2';
    params.push(safeLimit);
  }

  const res = await client.query(sql, params);
  return res.rows;
}

async function getGameLeaderboard(client, { gameType = 'rush', language = 'python', limit = 20 } = {}) {
  const normGame = normalizeGameType(gameType) || 'rush';
  const normLang = normalizeLanguage(language) || 'python';
  const safeLimit = Math.min(100, Math.max(1, parseInt(limit, 10) || 20));

  const sql = `
    SELECT 
      s.user_id AS "userId",
      u.full_name AS "displayName",
      u.avatar_url AS "avatarUrl",
      MAX(s.score) AS "highScore",
      MAX(s.correct_count) AS "maxCorrect",
      MAX(s.best_streak) AS "maxStreak",
      DENSE_RANK() OVER (ORDER BY MAX(s.score) DESC) AS rank
    FROM game_sessions s
    JOIN users u ON s.user_id = u.id
    WHERE s.game_type = $1 AND s.language = $2 AND u.is_active = true AND UPPER(COALESCE(u.role, 'STUDENT')) <> 'ADMIN'
    GROUP BY s.user_id, u.full_name, u.avatar_url
    ORDER BY "highScore" DESC
    LIMIT $3
  `;

  const res = await client.query(sql, [normGame, normLang, safeLimit]);
  return res.rows;
}

module.exports = {
  normalizeGameType,
  normalizeLanguage,
  getStaticCatalog,
  getGameCatalog,
  publishGameCatalog,
  saveGameSession,
  getGameSessions,
  getGameLeaderboard
};
