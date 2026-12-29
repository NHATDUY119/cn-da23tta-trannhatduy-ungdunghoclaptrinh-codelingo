require('dotenv').config({ path: 'server/.env' });
const { Pool } = require('pg');

const pool = new Pool({
    connectionString: process.env.DATABASE_URL,
    ssl: { rejectUnauthorized: false }
});

async function check() {
    try {
        const res = await pool.query(`
            SELECT c.id as chapter_id, c.course_id, c.title as chapter_title, l.id as lesson_id, l.title as lesson_title, l.order_index,
                   (SELECT COUNT(*) FROM questions q WHERE q.lesson_id = l.id) as q_count
            FROM chapters c
            JOIN lessons l ON l.chapter_id = c.id
            ORDER BY c.course_id, c.order_index, l.order_index, l.id
        `);
        console.log('Tổng số bài học hiện có trong CSDL Cloud:', res.rows.length);
        res.rows.forEach(r => {
            console.log(`[${r.course_id}] ${r.chapter_title} -> ${r.lesson_title} (ID: ${r.lesson_id}, Order: ${r.order_index}, Questions: ${r.q_count})`);
        });
    } catch (e) {
        console.error(e);
    } finally {
        await pool.end();
    }
}
check();
