const express = require('express');
const fs = require('fs');
const path = require('path');
const { query, pool } = require('../db');
const { verifyToken, requireRole } = require('../middleware/authMiddleware');

const router = express.Router();

// ============================================================================
// FILE: curriculumRoutes.js
// MÔ TẢ: Quản lý Khóa học, Chương, Bài học & Ngân hàng câu hỏi từ PostgreSQL
// ============================================================================

/**
 * 1. LẤY DANH SÁCH TẤT CẢ CÁC KHÓA HỌC (GET /api/courses)
 */
router.get('/courses', async (req, res) => {
  try {
    const result = await query(
      `SELECT id, title, description, icon_name, color_hex, order_index, is_published
       FROM courses WHERE is_published = true ORDER BY order_index ASC`
    );
    res.json({ success: true, courses: result.rows });
  } catch (err) {
    console.error('[Curriculum Error - Courses]:', err);
    res.status(500).json({ success: false, error: 'Lỗi tải danh sách khóa học: ' + err.message });
  }
});

/**
 * 2. TỰ ĐỘNG ĐỒNG BỘ NẠP TOÀN BỘ BÀI HỌC GỐC TỪ ASSETS VÀO POSTGRESQL (POST /api/curriculum/seed-assets)
 */
router.post('/curriculum/seed-assets', async (req, res) => {
  const assetsDir = path.join(__dirname, '..', '..', 'app', 'src', 'main', 'assets', 'lessons');
  const languages = ['python', 'c'];
  let totalImported = 0;

  try {
    for (const lang of languages) {
      const assetFile = path.join(assetsDir, `${lang}_lessons.json`);
      if (fs.existsSync(assetFile)) {
        const raw = fs.readFileSync(assetFile, 'utf8');
        const chapters = JSON.parse(raw);

        for (let cIdx = 0; cIdx < chapters.length; cIdx++) {
          const ch = chapters[cIdx];
          await query(
            `INSERT INTO chapters (id, course_id, title, subtitle, order_index)
             VALUES ($1, $2, $3, $4, $5)
             ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, subtitle = EXCLUDED.subtitle`,
            [ch.id, lang, ch.title, ch.subtitle, cIdx + 1]
          );

          for (let lIdx = 0; lIdx < (ch.lessons || []).length; lIdx++) {
            const l = ch.lessons[lIdx];
            await query(
              `INSERT INTO lessons (id, chapter_id, title, description, estimated_minutes, order_index)
               VALUES ($1, $2, $3, $4, $5, $6)
               ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, description = EXCLUDED.description`,
              [l.id, ch.id, l.title, l.description, l.estimatedMinutes || 5, lIdx + 1]
            );

            for (let qIdx = 0; qIdx < (l.questions || []).length; qIdx++) {
              const q = l.questions[qIdx];
              const qType = q.correctAnswerIdx === -1 ? 'FILL_BLANK' : 'MULTIPLE_CHOICE';
              await query(
                `INSERT INTO questions (id, lesson_id, question_type, order_index, prompt, code_snippet, options, correct_answer, explanation)
                 VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9)
                 ON CONFLICT (id) DO UPDATE SET prompt = EXCLUDED.prompt, options = EXCLUDED.options, correct_answer = EXCLUDED.correct_answer, explanation = EXCLUDED.explanation`,
                [q.id, l.id, qType, qIdx + 1, q.questionText, q.codeSnippet || '', JSON.stringify(q.options || []), JSON.stringify(q.correctAnswerIdx), q.explanation || '']
              );
              totalImported++;
            }
          }
        }
      }
    }

    res.json({
      success: true,
      message: `Đã nạp toàn bộ câu hỏi gốc từ Assets vào PostgreSQL Cloud thành công! Tổng số câu hỏi: ${totalImported}`
    });
  } catch (err) {
    console.error('[Seed Error]:', err);
    res.status(500).json({ success: false, error: err.message });
  }
});

/**
 * 3. KIỂM TRA PHIÊN BẢN GIÁO TRÌNH ĐỂ APP ANDROID CẬP NHẬT OTA (GET /api/curriculum/:language/version)
 */
router.get('/curriculum/:language/version', async (req, res) => {
  const { language } = req.params;
  const courseId = language.toLowerCase().trim();

  try {
    const courseRes = await query('SELECT id, title, updated_at FROM courses WHERE id = $1', [courseId]);
    if (courseRes.rows.length === 0) {
      return res.status(404).json({ success: false, error: `Chưa tìm thấy khóa học ${language}` });
    }

    const course = courseRes.rows[0];
    const versionNumber = Math.floor(new Date(course.updated_at).getTime() / 1000);

    res.json({
      language: course.title,
      version: versionNumber,
      updatedAt: new Date(course.updated_at).getTime()
    });
  } catch (err) {
    console.error('[Curriculum Error - Version]:', err);
    res.status(500).json({ success: false, error: err.message });
  }
});

/**
 * 4. LẤY TOÀN BỘ GIÁO TRÌNH KÈM CÂU HỎI TỪ POSTGRESQL (GET /api/curriculum/:language)
 * Trả về đúng định dạng mà Android App và Web Admin đang cần!
 */
router.get('/curriculum/:language', async (req, res) => {
  const { language } = req.params;
  const courseId = language.toLowerCase().trim();

  try {
    // 1. Kiểm tra khóa học
    const courseRes = await query('SELECT id, title, updated_at FROM courses WHERE id = $1', [courseId]);
    if (courseRes.rows.length === 0) {
      return res.status(404).json({ success: false, error: `Không tìm thấy khóa học: ${language}` });
    }
    const course = courseRes.rows[0];

    // 2. Lấy danh sách chương
    const chaptersRes = await query(
      `SELECT id, title, subtitle, order_index 
       FROM chapters WHERE course_id = $1 ORDER BY order_index ASC`,
      [courseId]
    );

    const chapters = [];

    for (const ch of chaptersRes.rows) {
      // 3. Lấy bài học thuộc chương
      const lessonsRes = await query(
        `SELECT id, title, description, estimated_minutes, xp_reward, order_index
         FROM lessons WHERE chapter_id = $1 ORDER BY order_index ASC`,
        [ch.id]
      );

      const lessons = [];

      for (const l of lessonsRes.rows) {
        // 4. Lấy câu hỏi thuộc bài học
        const questionsRes = await query(
          `SELECT id, question_type, prompt, code_snippet, options, correct_answer, 
                  starter_code, test_cases, explanation, order_index
           FROM questions WHERE lesson_id = $1 ORDER BY order_index ASC`,
          [l.id]
        );

        const questions = questionsRes.rows.map(q => {
          let ansIdx = 0;
          let options = Array.isArray(q.options) ? [...q.options] : [];
          const isTextInputType = (q.question_type === 'FILL_BLANK' || q.question_type === 'CODE_RUN');

          if (isTextInputType) {
            ansIdx = -1; // Bắt buộc -1 để Android luôn mở Code Editor cho câu hỏi gõ mã / điền từ
            if (options.length === 0 && q.correct_answer !== undefined && q.correct_answer !== null) {
              options = [typeof q.correct_answer === 'object' ? JSON.stringify(q.correct_answer) : String(q.correct_answer)];
            }
          } else if (typeof q.correct_answer === 'number') {
            ansIdx = q.correct_answer;
          } else {
            ansIdx = parseInt(q.correct_answer, 10) || 0;
          }

          return {
            id: q.id,
            questionText: q.prompt,
            codeSnippet: q.code_snippet || q.starter_code || '',
            options: options,
            correctAnswerIdx: ansIdx,
            explanation: q.explanation || '',
            questionType: q.question_type,
            starterCode: q.starter_code || '',
            testCases: q.test_cases || []
          };
        });

        lessons.push({
          id: l.id,
          title: l.title,
          description: l.description || '',
          estimatedMinutes: l.estimated_minutes || 5,
          xpReward: l.xp_reward || 15,
          questions
        });
      }

      chapters.push({
        id: ch.id,
        title: ch.title,
        subtitle: ch.subtitle || '',
        lessons
      });
    }

    res.json({
      language: course.title,
      version: Math.floor(new Date(course.updated_at).getTime() / 1000),
      updatedAt: new Date(course.updated_at).getTime(),
      chapters
    });
  } catch (err) {
    console.error('[Curriculum Error - Get]:', err);
    res.status(500).json({ success: false, error: 'Lỗi nạp giáo trình: ' + err.message });
  }
});

/**
 * 5. XUẤT BẢN / CẬP NHẬT GIÁO TRÌNH TỪ WEB ADMIN VÀO POSTGRESQL (POST /api/curriculum/:language)
 * Yêu cầu quyền ADMIN để bảo vệ toàn vẹn dữ liệu
 */
router.post('/curriculum/:language', verifyToken, requireRole('ADMIN'), async (req, res) => {
  const { language } = req.params;
  const courseId = language.toLowerCase().trim();
  const { chapters } = req.body;

  if (!Array.isArray(chapters)) {
    return res.status(400).json({ success: false, error: 'Dữ liệu chapters phải là mảng Array!' });
  }

  const client = await pool.connect();

  try {
    await client.query('BEGIN'); // Bắt đầu Transaction

    // Đảm bảo khóa học tồn tại
    const courseTitle = courseId === 'c' ? 'Lập trình C Căn Bản' : 'Lập trình Python 3';
    await client.query(
      `INSERT INTO courses (id, title, updated_at)
       VALUES ($1, $2, CURRENT_TIMESTAMP)
       ON CONFLICT (id) DO UPDATE SET updated_at = CURRENT_TIMESTAMP`,
      [courseId, courseTitle]
    );

    // Lưu từng chương, bài học và câu hỏi
    for (let cIdx = 0; cIdx < chapters.length; cIdx++) {
      const ch = chapters[cIdx];
      const chId = ch.id || `${courseId}_ch${cIdx + 1}`;

      await client.query(
        `INSERT INTO chapters (id, course_id, title, subtitle, order_index, updated_at)
         VALUES ($1, $2, $3, $4, $5, CURRENT_TIMESTAMP)
         ON CONFLICT (id) DO UPDATE SET 
            title = EXCLUDED.title, 
            subtitle = EXCLUDED.subtitle, 
            order_index = EXCLUDED.order_index,
            updated_at = CURRENT_TIMESTAMP`,
        [chId, courseId, ch.title || `Chương ${cIdx + 1}`, ch.subtitle || '', cIdx + 1]
      );

      const lessons = ch.lessons || [];
      for (let lIdx = 0; lIdx < lessons.length; lIdx++) {
        const l = lessons[lIdx];
        const lId = l.id || `${chId}_l${lIdx + 1}`;

        await client.query(
          `INSERT INTO lessons (id, chapter_id, title, description, estimated_minutes, order_index, updated_at)
           VALUES ($1, $2, $3, $4, $5, $6, CURRENT_TIMESTAMP)
           ON CONFLICT (id) DO UPDATE SET
              title = EXCLUDED.title,
              description = EXCLUDED.description,
              estimated_minutes = EXCLUDED.estimated_minutes,
              order_index = EXCLUDED.order_index,
              updated_at = CURRENT_TIMESTAMP`,
          [lId, chId, l.title || `Bài học ${lIdx + 1}`, l.description || '', l.estimatedMinutes || 5, lIdx + 1]
        );

        const questions = l.questions || [];
        for (let qIdx = 0; qIdx < questions.length; qIdx++) {
          const q = questions[qIdx];
          const qId = q.id || `${lId}_q${qIdx + 1}`;
          const qType = q.correctAnswerIdx === -1 ? 'FILL_BLANK' : (q.questionType || 'MULTIPLE_CHOICE');
          const optionsJson = JSON.stringify(q.options || []);
          const correctAnsJson = JSON.stringify(q.correctAnswerIdx);
          const testCasesJson = JSON.stringify(q.testCases || []);

          await client.query(
            `INSERT INTO questions (id, lesson_id, question_type, order_index, prompt, code_snippet, options, correct_answer, starter_code, test_cases, explanation, updated_at)
             VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, CURRENT_TIMESTAMP)
             ON CONFLICT (id) DO UPDATE SET
                prompt = EXCLUDED.prompt,
                code_snippet = EXCLUDED.code_snippet,
                options = EXCLUDED.options,
                correct_answer = EXCLUDED.correct_answer,
                explanation = EXCLUDED.explanation,
                test_cases = EXCLUDED.test_cases,
                updated_at = CURRENT_TIMESTAMP`,
            [qId, lId, qType, qIdx + 1, q.questionText || '', q.codeSnippet || '', optionsJson, correctAnsJson, q.starterCode || '', testCasesJson, q.explanation || '']
          );
        }
      }
    }

    await client.query('COMMIT'); // Hoàn tất Transaction

    res.json({
      success: true,
      message: `Đã lưu và xuất bản thành công ${chapters.length} chương vào CSDL PostgreSQL! 🚀`,
      totalChapters: chapters.length
    });
  } catch (err) {
    await client.query('ROLLBACK'); // Hoàn tác nếu có lỗi
    console.error('[Curriculum Error - Publish]:', err);
    res.status(500).json({ success: false, error: 'Không thể xuất bản giáo trình: ' + err.message });
  } finally {
    client.release();
  }
});

module.exports = router;
