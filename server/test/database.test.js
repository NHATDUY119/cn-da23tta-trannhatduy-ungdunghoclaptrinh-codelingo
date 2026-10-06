const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { PGlite } = require('@electric-sql/pglite');
const { randomUUID } = require('node:crypto');
const { applyEvent } = require('../services/progressService');
const { publishCurriculum, readCurriculum } = require('../services/curriculumService');

test('Migration, giao dịch, retry, CMS và lịch sử trên PostgreSQL trong bộ nhớ',async t=>{
  const db = new PGlite();
  try {
    // PGlite dùng gen_random_uuid tích hợp; hai extension này không cần cho luồng được kiểm thử.
    const schema=fs.readFileSync(path.join(__dirname,'../database/schema.sql'),'utf8')
      .replace(/CREATE EXTENSION IF NOT EXISTS "(?:uuid-ossp|pgcrypto)";/g,'');
    await db.exec(schema);
    const migration=fs.readFileSync(path.join(__dirname,'../database/migrations/001_integrity.sql'),'utf8');
    await db.exec(migration);
    await db.exec(migration); // Migration phải chạy lại được.
    const demoMigration=fs.readFileSync(path.join(__dirname,'../database/migrations/002_demo_accounts.sql'),'utf8');
    await db.exec(demoMigration);await db.exec(demoMigration);
    const user=(await db.query("INSERT INTO users(email,password_hash,full_name) VALUES('test@example.invalid','test-only','Kiểm thử') RETURNING id")).rows[0];
    const now=new Date(),event={eventId:randomUUID(),kind:'purchase',payload:{productId:'freeze'},occurredAt:now.toISOString()};
    async function transact(event){return db.transaction(client=>applyEvent(client,user.id,event,now));}
    async function complete(event){
      for(const [questionId,answer] of Object.entries(event.payload.answers)) await transact({eventId:randomUUID(),kind:"answer",payload:{attemptId:event.eventId,questionId,answer,language:event.payload.language,revision:event.payload.revision},occurredAt:event.occurredAt});
      return transact(event);
    }
    await t.test('Mua, retry cùng event và số dư không tăng trở lại',async()=>{
      const first=await transact(event),second=await transact(event);
      assert.equal(first.user.gems,50);assert.equal(first.user.streak_freeze_count,1);
      assert.deepEqual(JSON.parse(JSON.stringify(first)),second);
      assert.equal((await db.query('SELECT COUNT(*)::int AS count FROM progress_events')).rows[0].count,1);
    });
    await t.test('Request lỗi rollback, không tiêu Gems',async()=>{
      await assert.rejects(transact({...event,eventId:randomUUID(),payload:{productId:'refill'}}));
      assert.equal((await db.query('SELECT gems FROM users WHERE id=$1',[user.id])).rows[0].gems,50);
    });
    const chapters=JSON.parse(fs.readFileSync(path.join(__dirname,'../../app/src/main/assets/lessons/python_lessons.json'),'utf8'));
    const revision=Number((await db.query("SELECT revision FROM courses WHERE id='python'")).rows[0].revision);
    let published;
    await t.test('Xuất bản đầy đủ giáo trình và lưu snapshot',async()=>{
      published=await db.transaction(client=>publishCurriculum(client,'python',chapters,revision));
      assert.equal(published,revision+1);
      assert.equal((await readCurriculum(db,'python')).length,chapters.length);
    });
    const lesson=chapters[0].lessons[0], answers=Object.fromEntries(lesson.questions.map(q=>[q.id,q.options[q.correctAnswerIdx===-1?0:q.correctAnswerIdx]]));
    await t.test('Server chấm lượt học và cộng thưởng một lần',async()=>{
      const completion={eventId:randomUUID(),kind:'lesson',payload:{language:'python',revision:published,lessonId:lesson.id,answers},occurredAt:now.toISOString()};
      const first=await complete(completion);await transact(completion);
      assert.equal(first.data.score,100);assert.equal(first.data.xpGained,lesson.questions.length*5+10);
      const state=(await db.query('SELECT xp,gems FROM users WHERE id=$1',[user.id])).rows[0];
      assert.equal(state.xp,first.data.xpGained);assert.equal(state.gems,60);
      const replay=await complete({...completion,eventId:randomUUID()});
      assert.equal(replay.data.xpGained,lesson.questions.length*2+4);
    });
    await t.test('Thiếu sự kiện trả lời không được thưởng bài học',async()=>{
      const before=(await db.query('SELECT xp FROM users WHERE id=$1',[user.id])).rows[0].xp;
      await assert.rejects(transact({eventId:randomUUID(),kind:'lesson',payload:{language:'python',revision:published,lessonId:lesson.id,answers},occurredAt:now.toISOString()}),e=>e.statusCode===409);
      assert.equal((await db.query('SELECT xp FROM users WHERE id=$1',[user.id])).rows[0].xp,before);
    });
    await t.test('Điểm 0 được giữ nguyên',async()=>{
      const other=chapters[0].lessons[1];
      const result=await complete({eventId:randomUUID(),kind:'lesson',payload:{language:'python',revision:published,lessonId:other.id,answers:Object.fromEntries(other.questions.map(q=>[q.id,'sai']))},occurredAt:now.toISOString()});
      assert.equal(result.data.score,0);assert.equal(result.data.xpGained,0);
      assert.equal((await db.query('SELECT best_score FROM user_lesson_progress WHERE user_id=$1 AND lesson_id=$2',[user.id,other.id])).rows[0].best_score,0);
    });
    await t.test('Thêm lỗi sai và giải quyết bằng câu trả lời đúng',async()=>{
      const question=lesson.questions[0];
      await transact({eventId:randomUUID(),kind:'answer',payload:{attemptId:randomUUID(),language:'python',revision:published,questionId:question.id,answer:'sai'},occurredAt:now.toISOString()});
      assert.equal((await db.query('SELECT hearts FROM users WHERE id=$1',[user.id])).rows[0].hearts,Math.max(0,10-chapters[0].lessons[1].questions.length-1));
      await transact({eventId:randomUUID(),kind:'mistakeResolve',payload:{questionId:question.id,answer:answers[question.id]},occurredAt:now.toISOString()});
      assert.equal((await db.query('SELECT is_resolved FROM user_mistakes WHERE user_id=$1 AND question_id=$2',[user.id,question.id])).rows[0].is_resolved,true);
    });
    await t.test('Xóa câu hỏi khỏi giáo trình, giữ tiến độ và snapshot cũ',async()=>{
      const next=structuredClone(chapters),removed=next[0].lessons[0].questions.pop();
      await db.transaction(client=>publishCurriculum(client,'python',next,published));
      assert.equal((await db.query('SELECT is_archived FROM questions WHERE id=$1',[removed.id])).rows[0].is_archived,true);
      assert.equal((await readCurriculum(db,'python')).flatMap(c=>c.lessons).flatMap(l=>l.questions).some(q=>q.id===removed.id),false);
      assert.ok((await db.query('SELECT * FROM user_lesson_progress WHERE user_id=$1 AND lesson_id=$2',[user.id,lesson.id])).rows.length);
      assert.ok((await db.query('SELECT chapters FROM curriculum_snapshots WHERE course_id=$1 AND revision=$2',['python',published])).rows.length);
    });
    await t.test('CMS rollback khi ID thuộc khóa học khác',async()=>{
      const next=structuredClone(chapters);next[0].id='c_ch_collision';
      await db.query("INSERT INTO chapters(id,course_id,title) VALUES('c_ch_collision','c','C')");
      const before=(await db.query("SELECT revision FROM courses WHERE id='python'")).rows[0].revision;
      await assert.rejects(db.transaction(client=>publishCurriculum(client,'python',next,before)));
      assert.equal((await db.query("SELECT revision FROM courses WHERE id='python'")).rows[0].revision,before);
    });
  } finally { await db.close(); }
});
