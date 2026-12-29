require('dotenv').config({ path: 'server/.env' });
const { Pool } = require('pg');

const pool = new Pool({
    connectionString: process.env.DATABASE_URL,
    ssl: { rejectUnauthorized: false }
});

async function cleanOrphanLessons() {
    const client = await pool.connect();
    try {
        const tablesRes = await client.query("SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'");
        console.log('Các bảng trong CSDL:', tablesRes.rows.map(r => r.table_name));

        await client.query('BEGIN');

        console.log('Đang xóa các câu hỏi thuộc bài học rác py_ch1_l1 và py_ch1_l2...');
        await client.query("DELETE FROM questions WHERE lesson_id IN ('py_ch1_l1', 'py_ch1_l2')");

        // Kiểm tra xem bảng user_lesson_progress có tồn tại không
        const hasUserLessonProgress = tablesRes.rows.some(r => r.table_name === 'user_lesson_progress');
        if (hasUserLessonProgress) {
            await client.query("DELETE FROM user_lesson_progress WHERE lesson_id IN ('py_ch1_l1', 'py_ch1_l2')");
        }

        console.log('Đang xóa các bài học rác py_ch1_l1 và py_ch1_l2 khỏi bảng lessons...');
        const delRes = await client.query("DELETE FROM lessons WHERE id IN ('py_ch1_l1', 'py_ch1_l2') RETURNING id, title");
        console.log('Đã xóa thành công các bài:', delRes.rows);

        // Cập nhật lại order_index chuẩn cho các bài thuộc py_ch1
        await client.query("UPDATE lessons SET order_index = 1 WHERE id = 'py_l1_1'");
        await client.query("UPDATE lessons SET order_index = 2 WHERE id = 'py_l1_2'");
        await client.query("UPDATE lessons SET order_index = 3 WHERE id = 'py_l1_3'");

        await client.query('COMMIT');
        console.log('✅ Hoàn tất dọn dẹp và chuẩn hóa thứ tự Chương 1!');
    } catch (e) {
        await client.query('ROLLBACK');
        console.error('Lỗi dọn dẹp:', e);
    } finally {
        client.release();
        await pool.end();
    }
}

cleanOrphanLessons();
