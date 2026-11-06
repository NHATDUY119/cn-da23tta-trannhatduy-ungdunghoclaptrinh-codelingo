const { pool } = require('../db');

async function audit() {
  try {
    console.log('=== 1. KIỂM TRA ROW LEVEL SECURITY (RLS) ===');
    const rls = await pool.query(`
      SELECT tablename, rowsecurity 
      FROM pg_tables 
      WHERE schemaname = 'public' 
      ORDER BY tablename;
    `);
    console.table(rls.rows);

    console.log('\n=== 2. KIỂM TRA CHECK CONSTRAINTS BẢNG GAME ===');
    const checks = await pool.query(`
      SELECT conname, pg_get_constraintdef(c.oid) as def
      FROM pg_constraint c
      JOIN pg_class t ON c.conrelid = t.oid
      WHERE t.relname IN ('game_catalogs', 'game_sessions');
    `);
    console.table(checks.rows);

    console.log('\n=== 3. KIỂM TRA INDEXES BẢNG GAME ===');
    const idxs = await pool.query(`
      SELECT indexname, indexdef
      FROM pg_indexes
      WHERE tablename IN ('game_catalogs', 'game_sessions');
    `);
    console.table(idxs.rows);

  } catch (err) {
    console.error('Lỗi audit:', err);
  } finally {
    await pool.end();
  }
}

audit();

