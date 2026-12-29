function invalid(message) { throw Object.assign(new Error(message), { statusCode: 400 }); }
function validateCurriculum(chapters) {
  if (!Array.isArray(chapters) || chapters.length > 100) invalid('Danh sách chương không hợp lệ.');
  const ids = new Set();
  function id(value) {
    if (typeof value !== 'string' || !/^[a-zA-Z0-9_-]{1,50}$/.test(value) || ids.has(value)) invalid('ID nội dung không hợp lệ hoặc trùng.');
    ids.add(value);
  }
  let total = 0;
  for (const ch of chapters) {
    id(ch.id);
    if (typeof ch.title !== 'string' || !ch.title.trim() || !Array.isArray(ch.lessons)) invalid('Chương thiếu tiêu đề hoặc bài học.');
    for (const lesson of ch.lessons) {
      id(lesson.id);
      if (typeof lesson.title !== 'string' || !lesson.title.trim() || !Array.isArray(lesson.questions) || !lesson.questions.length) invalid('Bài học thiếu câu hỏi.');
      for (const q of lesson.questions) {
        id(q.id);
        if (++total > 5000 || typeof q.questionText !== 'string' || !q.questionText.trim() || !Array.isArray(q.options) || q.options.some(v => typeof v !== 'string')) invalid('Câu hỏi không hợp lệ.');
        const type = q.questionType || (q.correctAnswerIdx === -1 ? 'FILL_BLANK' : 'MULTIPLE_CHOICE');
        // Android hiện chưa có pipeline chấm CODE_RUN; không xuất bản dưới dạng điền từ.
        if (!['FILL_BLANK', 'MULTIPLE_CHOICE'].includes(type)) invalid('Loại câu hỏi chưa được hỗ trợ để chấm bài.');
        if (type === 'FILL_BLANK' ? q.correctAnswerIdx !== -1 || !q.options[0]?.trim() : !Number.isInteger(q.correctAnswerIdx) || q.correctAnswerIdx < 0 || q.correctAnswerIdx >= q.options.length) invalid('Đáp án câu hỏi không hợp lệ.');
      }
    }
  }
  return chapters;
}

async function readCurriculum(db, courseId, includeHidden = false) {
  const result = await db.query(`SELECT ch.id AS chapter_id, ch.title AS chapter_title, ch.subtitle,
    l.id AS lesson_id, l.title AS lesson_title, l.description, l.estimated_minutes,
    q.id, q.question_type, q.prompt, q.code_snippet, q.options, q.correct_answer, q.explanation, q.starter_code, q.test_cases
    FROM chapters ch LEFT JOIN lessons l ON l.chapter_id=ch.id AND NOT l.is_archived AND l.is_published
    LEFT JOIN questions q ON q.lesson_id=l.id AND NOT q.is_archived
    WHERE ch.course_id=$1 AND NOT ch.is_archived ORDER BY ch.order_index,l.order_index,q.order_index`, [courseId]);
  const chapters = new Map(), lessons = new Map();
  for (const r of result.rows) {
    if (!chapters.has(r.chapter_id)) chapters.set(r.chapter_id, { id: r.chapter_id, title: r.chapter_title, subtitle: r.subtitle || '', lessons: [] });
    if (!r.lesson_id) continue;
    if (!lessons.has(r.lesson_id)) {
      const l = { id: r.lesson_id, title: r.lesson_title, description: r.description || '', estimatedMinutes: r.estimated_minutes, questions: [] };
      lessons.set(r.lesson_id, l); chapters.get(r.chapter_id).lessons.push(l);
    }
    if (!r.id) continue;
    if (!['FILL_BLANK','MULTIPLE_CHOICE'].includes(r.question_type)) {
      if (!includeHidden) throw Object.assign(new Error('Giáo trình chứa loại câu hỏi chưa được Android hỗ trợ. ADMIN cần xuất bản lại.'), {statusCode: 409});
    }
    const isText = r.question_type === 'FILL_BLANK';
    const options = Array.isArray(r.options) ? r.options : [];
    lessons.get(r.lesson_id).questions.push({ id: r.id, questionType: r.question_type, questionText: r.prompt,
      codeSnippet: r.code_snippet || '', options: isText && !options.length ? [String(r.correct_answer)] : options,
      correctAnswerIdx: isText ? -1 : Number(r.correct_answer), explanation: r.explanation || '',
      starterCode: r.starter_code || '', testCases: includeHidden ? r.test_cases : (r.test_cases || []).filter(t => !t.is_hidden) });
  }
  return [...chapters.values()];
}

async function publishCurriculum(client, courseId, chapters, expectedRevision) {
  validateCurriculum(chapters);
  await client.query('SELECT pg_advisory_xact_lock(hashtext($1))', ['curriculum:' + courseId]);
  const course = (await client.query('SELECT * FROM courses WHERE id=$1 FOR UPDATE', [courseId])).rows[0];
  if (!course) throw Object.assign(new Error('Không tìm thấy khóa học.'), { statusCode: 404 });
  if (String(expectedRevision) !== String(course.revision)) throw Object.assign(new Error('Giáo trình đã thay đổi. Hãy tải lại trước khi xuất bản.'), { statusCode: 409 });
  const old = await readCurriculum(client, courseId, true);
  await client.query('INSERT INTO curriculum_snapshots(course_id,revision,chapters) VALUES($1,$2,$3) ON CONFLICT DO NOTHING', [courseId, course.revision, JSON.stringify(old)]);
  const chIds = chapters.map(c => c.id), lIds = chapters.flatMap(c => c.lessons.map(l => l.id)), qIds = chapters.flatMap(c => c.lessons.flatMap(l => l.questions.map(q => q.id)));
  for (const [table, list, join] of [['chapters', chIds, 'course_id=$1'], ['lessons', lIds, 'chapter_id IN (SELECT id FROM chapters WHERE course_id=$1)'], ['questions', qIds, 'lesson_id IN (SELECT l.id FROM lessons l JOIN chapters ch ON ch.id=l.chapter_id WHERE ch.course_id=$1)']]) {
    await client.query(`UPDATE ${table} SET is_archived=TRUE WHERE ${join} AND NOT(id=ANY($2::varchar[]))`, [courseId, list]);
  }
  for (const [ci, ch] of chapters.entries()) {
    const owned = await client.query('SELECT course_id FROM chapters WHERE id=$1', [ch.id]);
    if (owned.rows[0] && owned.rows[0].course_id !== courseId) invalid('ID chương thuộc khóa học khác.');
    await client.query(`INSERT INTO chapters(id,course_id,title,subtitle,order_index) VALUES($1,$2,$3,$4,$5)
      ON CONFLICT(id) DO UPDATE SET title=EXCLUDED.title,subtitle=EXCLUDED.subtitle,order_index=EXCLUDED.order_index,is_archived=FALSE`, [ch.id,courseId,ch.title,ch.subtitle || '',ci]);
    for (const [li,l] of ch.lessons.entries()) {
      const owner = (await client.query('SELECT ch.course_id FROM lessons l JOIN chapters ch ON ch.id=l.chapter_id WHERE l.id=$1',[l.id])).rows[0];
      if (owner && owner.course_id !== courseId) invalid('ID bài học thuộc khóa học khác.');
      await client.query(`INSERT INTO lessons(id,chapter_id,title,description,estimated_minutes,order_index) VALUES($1,$2,$3,$4,$5,$6)
        ON CONFLICT(id) DO UPDATE SET chapter_id=EXCLUDED.chapter_id,title=EXCLUDED.title,description=EXCLUDED.description,estimated_minutes=EXCLUDED.estimated_minutes,order_index=EXCLUDED.order_index,is_archived=FALSE`,[l.id,ch.id,l.title,l.description || '',l.estimatedMinutes || 5,li]);
      for (const [qi,q] of l.questions.entries()) {
        const owner = (await client.query('SELECT ch.course_id FROM questions q JOIN lessons l ON l.id=q.lesson_id JOIN chapters ch ON ch.id=l.chapter_id WHERE q.id=$1',[q.id])).rows[0];
        if (owner && owner.course_id !== courseId) invalid('ID câu hỏi thuộc khóa học khác.');
        await client.query(`INSERT INTO questions(id,lesson_id,question_type,order_index,prompt,code_snippet,options,correct_answer,starter_code,test_cases,explanation)
          VALUES($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11) ON CONFLICT(id) DO UPDATE SET
          lesson_id=EXCLUDED.lesson_id,question_type=EXCLUDED.question_type,order_index=EXCLUDED.order_index,prompt=EXCLUDED.prompt,
          code_snippet=EXCLUDED.code_snippet,options=EXCLUDED.options,correct_answer=EXCLUDED.correct_answer,starter_code=EXCLUDED.starter_code,
          test_cases=EXCLUDED.test_cases,explanation=EXCLUDED.explanation,is_archived=FALSE`,
          [q.id,l.id,q.questionType || (q.correctAnswerIdx === -1 ? 'FILL_BLANK' : 'MULTIPLE_CHOICE'),qi,q.questionText,q.codeSnippet || '',JSON.stringify(q.options),JSON.stringify(q.correctAnswerIdx),q.starterCode || '',JSON.stringify(q.testCases || []),q.explanation || '']);
      }
    }
  }
  const revision = Number(course.revision) + 1;
  await client.query('UPDATE courses SET revision=$2,updated_at=NOW() WHERE id=$1', [courseId, revision]);
  await client.query('INSERT INTO curriculum_snapshots(course_id,revision,chapters) VALUES($1,$2,$3)', [courseId,revision,JSON.stringify(chapters)]);
  return revision;
}
module.exports = { validateCurriculum, readCurriculum, publishCurriculum };
