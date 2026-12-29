const { pool } = require('../db');
const { publishGameCatalog } = require('../services/gameService');
const rushCatalog = require('../data/output_rush_full.json');
const bugHuntCatalog = require('../data/bug_hunt_full.json');

async function seed() {
  const client = await pool.connect();
  try {
    console.log('🚀 Bắt đầu seed ngân hàng câu hỏi Minigame lên Supabase...');

    const tasks = [
      {
        gameType: 'rush',
        language: 'python',
        data: {
          roundSeconds: rushCatalog.roundSeconds || 75,
          maxLives: rushCatalog.maxLives || 3,
          maxAnswers: rushCatalog.maxAnswers || 30,
          tiers: rushCatalog.tiers,
          questions: rushCatalog.questions.filter(q => q.language.toLowerCase() === 'python')
        }
      },
      {
        gameType: 'rush',
        language: 'c',
        data: {
          roundSeconds: rushCatalog.roundSeconds || 75,
          maxLives: rushCatalog.maxLives || 3,
          maxAnswers: rushCatalog.maxAnswers || 30,
          tiers: rushCatalog.tiers,
          questions: rushCatalog.questions.filter(q => q.language.toLowerCase() === 'c')
        }
      },
      {
        gameType: 'bughunt',
        language: 'python',
        data: {
          roundSeconds: bugHuntCatalog.roundSeconds || 75,
          maxLives: bugHuntCatalog.maxLives || 3,
          maxAnswers: bugHuntCatalog.maxAnswers || 30,
          tiers: bugHuntCatalog.tiers,
          questions: bugHuntCatalog.questions.filter(q => q.language.toLowerCase() === 'python')
        }
      },
      {
        gameType: 'bughunt',
        language: 'c',
        data: {
          roundSeconds: bugHuntCatalog.roundSeconds || 75,
          maxLives: bugHuntCatalog.maxLives || 3,
          maxAnswers: bugHuntCatalog.maxAnswers || 30,
          tiers: bugHuntCatalog.tiers,
          questions: bugHuntCatalog.questions.filter(q => q.language.toLowerCase() === 'c')
        }
      }
    ];

    for (const t of tasks) {
      const res = await publishGameCatalog(client, t.gameType, t.language, t.data);
      console.log(`✅ [${t.gameType.toUpperCase()} - ${t.language.toUpperCase()}] Seed thành công: Revision ${res.revision}, ${res.totalQuestions} câu hỏi.`);
    }

    console.log('\n🎉 ĐÃ CẬP NHẬT HOÀN TẤT DỮ LIỆU GAME LÊN SUPABASE POSTGRESQL!');
  } catch (error) {
    console.error('❌ Lỗi khi seed dữ liệu lên Supabase:', error);
    process.exitCode = 1;
  } finally {
    client.release();
    await pool.end();
  }
}

seed();

