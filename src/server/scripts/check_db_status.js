const { pool } = require('../db');

async function main() {
  try {
    const res = await pool.query(`
      SELECT table_name 
      FROM information_schema.tables 
      WHERE table_schema = 'public' 
      ORDER BY table_name;
    `);
    console.log('📌 Danh sách các bảng hiện có trên Supabase:');
    res.rows.forEach(r => console.log('   - ' + r.table_name));

    const gameTables = res.rows.filter(r => r.table_name.startsWith('game_'));
    console.log('\n🎮 Bảng Minigame:');
    if (gameTables.length === 0) {
      console.log('   ⚠️ Chưa có bảng game nào (game_catalogs, game_sessions)!');
    } else {
      gameTables.forEach(r => console.log('   ✅ Đã tồn tại: ' + r.table_name));
    }
  } catch (err) {
    console.error('Lỗi kiểm tra CSDL:', err.message);
  } finally {
    await pool.end();
  }
}

main();

