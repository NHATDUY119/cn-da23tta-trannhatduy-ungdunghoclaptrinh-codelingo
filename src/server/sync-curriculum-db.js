const path = require('path');
const fs = require('fs');
const { pool, query } = require('./db');

// ============================================================================
// FILE: sync-curriculum-db.js
// MÔ TẢ: Đồng bộ hóa toàn bộ Giáo trình & Câu hỏi mới từ Assets JSON vào PostgreSQL Supabase Cloud
// ============================================================================

async function syncCurriculumToCloud() {
  console.log('🚀 Bắt đầu quá trình đồng bộ hóa Giáo trình & Câu hỏi lên Supabase PostgreSQL Cloud...\n');

  const assetsDir = path.join(__dirname, '..', 'app', 'src', 'main', 'assets', 'lessons');
  const languages = [
    { id: 'python', title: 'Lập trình Python 3', desc: 'Học ngôn ngữ lập trình đa năng, trí tuệ nhân tạo và xử lý dữ liệu hàng đầu.', file: 'python_lessons.json', color: '#306998', icon: 'snake' },
    { id: 'c', title: 'Lập trình C Căn Bản', desc: 'Nền tảng kiến trúc máy tính, giải thuật và quản lý bộ nhớ hệ thống.', file: 'c_lessons.json', color: '#00E5FF', icon: 'bolt' }
  ];

  try {
    for (const lang of languages) {
      console.log(`\n======================================================`);
      console.log(`📦 ĐANG ĐỒNG BỘ KHÓA HỌC: ${lang.title.toUpperCase()} (${lang.id})`);
      console.log(`======================================================`);

      const filePath = path.join(assetsDir, lang.file);
      if (!fs.existsSync(filePath)) {
        console.error(`❌ Không tìm thấy file: ${filePath}`);
        continue;
      }

      const rawData = fs.readFileSync(filePath, 'utf8');
      const chapters = JSON.parse(rawData);

      // 1. Cập nhật Khóa học trong bảng courses
      await query(
        `INSERT INTO courses (id, title, description, icon_name, color_hex, order_index, is_published, updated_at)
         VALUES ($1, $2, $3, $4, $5, $6, true, CURRENT_TIMESTAMP)
         ON CONFLICT (id) DO UPDATE 
         SET title = EXCLUDED.title, 
             description = EXCLUDED.description, 
             updated_at = CURRENT_TIMESTAMP`,
        [lang.id, lang.title, lang.desc, lang.icon, lang.color, lang.id === 'python' ? 1 : 2]
      );
      console.log(`  ✅ Đã cập nhật bảng 'courses' -> Khóa học: ${lang.id}`);

      let totalLessons = 0;
      let totalQuestions = 0;

      // 2. Duyệt từng chương
      for (let cIdx = 0; cIdx < chapters.length; cIdx++) {
        const ch = chapters[cIdx];
        await query(
          `INSERT INTO chapters (id, course_id, title, subtitle, order_index, updated_at)
           VALUES ($1, $2, $3, $4, $5, CURRENT_TIMESTAMP)
           ON CONFLICT (id) DO UPDATE 
           SET course_id = EXCLUDED.course_id,
               title = EXCLUDED.title, 
               subtitle = EXCLUDED.subtitle, 
               order_index = EXCLUDED.order_index,
               updated_at = CURRENT_TIMESTAMP`,
          [ch.id, lang.id, ch.title, ch.subtitle, cIdx + 1]
        );

        // 3. Duyệt từng bài học
        for (let lIdx = 0; lIdx < (ch.lessons || []).length; lIdx++) {
          const ls = ch.lessons[lIdx];
          totalLessons++;
          await query(
            `INSERT INTO lessons (id, chapter_id, title, description, estimated_minutes, xp_reward, order_index, updated_at)
             VALUES ($1, $2, $3, $4, $5, 15, $6, CURRENT_TIMESTAMP)
             ON CONFLICT (id) DO UPDATE 
             SET chapter_id = EXCLUDED.chapter_id,
                 title = EXCLUDED.title, 
                 description = EXCLUDED.description, 
                 estimated_minutes = EXCLUDED.estimated_minutes,
                 order_index = EXCLUDED.order_index,
                 updated_at = CURRENT_TIMESTAMP`,
            [ls.id, ch.id, ls.title, ls.description, ls.estimatedMinutes || 6, lIdx + 1]
          );

          // 4. Duyệt từng câu hỏi
          for (let qIdx = 0; qIdx < (ls.questions || []).length; qIdx++) {
            const q = ls.questions[qIdx];
            totalQuestions++;
            const isTextInput = (q.correctAnswerIdx === -1);
            const questionType = isTextInput ? 'FILL_BLANK' : 'MULTIPLE_CHOICE';

            await query(
              `INSERT INTO questions (
                id, lesson_id, question_type, order_index, 
                prompt, code_snippet, options, correct_answer, 
                starter_code, test_cases, explanation, updated_at
              )
              VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, CURRENT_TIMESTAMP)
              ON CONFLICT (id) DO UPDATE 
              SET lesson_id = EXCLUDED.lesson_id,
                  question_type = EXCLUDED.question_type,
                  order_index = EXCLUDED.order_index,
                  prompt = EXCLUDED.prompt,
                  code_snippet = EXCLUDED.code_snippet,
                  options = EXCLUDED.options,
                  correct_answer = EXCLUDED.correct_answer,
                  explanation = EXCLUDED.explanation,
                  updated_at = CURRENT_TIMESTAMP`,
              [
                q.id,
                ls.id,
                questionType,
                qIdx + 1,
                q.questionText,
                q.codeSnippet || '',
                JSON.stringify(q.options || []),
                JSON.stringify(q.correctAnswerIdx),
                '',
                '[]',
                q.explanation || ''
              ]
            );
          }
        }
      }

      console.log(`  🎉 Khóa ${lang.title.toUpperCase()}: Đã đồng bộ ${chapters.length} chương, ${totalLessons} bài học, ${totalQuestions} câu hỏi lên PostgreSQL Cloud!`);
    }

    console.log('\n======================================================');
    console.log('✅ HOÀN TẤT ĐỒNG BỘ HÓA TOÀN BỘ CSDL CLOUD THÀNH CÔNG RỰC RỠ!');
    console.log('======================================================');
    process.exit(0);
  } catch (error) {
    console.error('❌ Lỗi khi đồng bộ CSDL Cloud:', error);
    process.exit(1);
  }
}

syncCurriculumToCloud();
