const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { PGlite } = require('@electric-sql/pglite');
const { randomUUID } = require('node:crypto');
const { applyEvent } = require('../services/progressService');
const { publishCurriculum, readCurriculum } = require('../services/curriculumService');
const { getGameCatalog, getGameSessions, getGameLeaderboard, publishGameCatalog } = require('../services/gameService');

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
    const gameMigration=fs.readFileSync(path.join(__dirname,'../database/migrations/003_game_catalogs_and_sessions.sql'),'utf8');
    await db.exec(gameMigration);await db.exec(gameMigration);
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
      const firstResolve=await transact({eventId:randomUUID(),kind:'mistakeResolve',payload:{questionId:question.id,answer:answers[question.id]},occurredAt:now.toISOString()});
      assert.equal(firstResolve.data.xpGained,2);
      assert.equal((await db.query('SELECT is_resolved FROM user_mistakes WHERE user_id=$1 AND question_id=$2',[user.id,question.id])).rows[0].is_resolved,true);
    });
    await t.test('Hết tim (0 tim) bị chặn trả lời và hoàn thành bài học cho tới khi hồi tim',async()=>{
      const qCheck=lesson.questions[0];
      assert.equal((await db.query('SELECT hearts FROM users WHERE id=$1',[user.id])).rows[0].hearts,0);
      await assert.rejects(
        transact({eventId:randomUUID(),kind:'answer',payload:{attemptId:randomUUID(),language:'python',revision:published,questionId:qCheck.id,answer:'sai'},occurredAt:now.toISOString()}),
        e=>e.statusCode===409 && /hết tim/i.test(e.message)
      );
      await assert.rejects(
        transact({eventId:randomUUID(),kind:'lesson',payload:{language:'python',revision:published,lessonId:lesson.id,answers},occurredAt:now.toISOString()}),
        e=>e.statusCode===409 && /hết tim/i.test(e.message)
      );
      await transact({eventId:randomUUID(),kind:'purchase',payload:{productId:'heart'},occurredAt:now.toISOString()});
      assert.equal((await db.query('SELECT hearts FROM users WHERE id=$1',[user.id])).rows[0].hearts,1);
      const afterRefill=await transact({eventId:randomUUID(),kind:'answer',payload:{attemptId:randomUUID(),language:'python',revision:published,questionId:qCheck.id,answer:answers[qCheck.id]},occurredAt:now.toISOString()});
      assert.equal(afterRefill.user.hearts,1);
    });
    await t.test('Sổ lỗi sai không trừ tim khi ôn tập sai và tối đa +2 XP mỗi câu một ngày',async()=>{
      await db.query('UPDATE users SET hearts=5 WHERE id=$1',[user.id]);
      const qRepeat=lesson.questions[0];
      await transact({eventId:randomUUID(),kind:'answer',payload:{attemptId:randomUUID(),language:'python',revision:published,questionId:qRepeat.id,answer:'sai'},occurredAt:now.toISOString()});
      const heartsBeforeReview=(await db.query('SELECT hearts FROM users WHERE id=$1',[user.id])).rows[0].hearts;
      assert.ok(heartsBeforeReview>=2);
      const wrongReview=await transact({eventId:randomUUID(),kind:'mistakeResolve',payload:{questionId:qRepeat.id,answer:'sai'},occurredAt:now.toISOString()});
      assert.equal(wrongReview.user.hearts,heartsBeforeReview);
      assert.equal((await db.query('SELECT is_resolved FROM user_mistakes WHERE user_id=$1 AND question_id=$2',[user.id,qRepeat.id])).rows[0].is_resolved,false);
      const secondResolveSameDay=await transact({eventId:randomUUID(),kind:'mistakeResolve',payload:{questionId:qRepeat.id,answer:answers[qRepeat.id]},occurredAt:now.toISOString()});
      assert.equal(secondResolveSameDay.data.xpGained,0);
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
    await t.test('Output Rush và Bug Hunt lưu ván chơi vào game_sessions và hiển thị trên leaderboard',async()=>{
      const rushEventId=randomUUID();
      const rushResult=await transact({
        eventId:rushEventId,
        kind:'rush',
        payload:{
          language:'python',
          commands:[{id:'py_01',answer:'14'},{id:'py_02',answer:'3'},{id:'py_03',answer:'HiHiHi'},{id:'py_04',answer:'o'}],
          score:40,
          bestStreak:4,
          endReason:'completed'
        },
        occurredAt:now.toISOString()
      });
      assert.equal(rushResult.data.correct,4);
      assert.equal(rushResult.data.tier,1);

      const sessions=await getGameSessions(db,user.id,{limit:10});
      assert.equal(sessions.length,1);
      assert.equal(sessions[0].id,rushEventId);
      assert.equal(sessions[0].gameType,'rush');
      assert.equal(sessions[0].score,40);
      assert.equal(sessions[0].correctCount,4);

      const leaderboard=await getGameLeaderboard(db,{gameType:'rush',language:'python'});
      assert.equal(leaderboard.length,1);
      assert.equal(leaderboard[0].userId,user.id);
      assert.equal(leaderboard[0].highScore,40);

      const catalog=await getGameCatalog(db,'rush','python');
      assert.equal(catalog.gameType,'rush');
      assert.equal(catalog.language,'python');
      assert.ok(catalog.questions.length>=10);

      // Kiểm tra cả luồng Bug Hunt (ván chơi đầy đủ và nhận thưởng thủ công không gây lỗi 500)
      const bugEventId=randomUUID();
      const bugCatalog=require('../data/bug_hunt_catalog.json').questions.filter(q=>q.language==='python').slice(0,4);
      const bugResult=await transact({
        eventId:bugEventId,
        kind:'bughunt',
        payload:{
          language:'python',
          commands:bugCatalog.map(q=>({id:q.id,selectedLine:q.buggyLine})),
          score:50,
          bestStreak:4,
          endReason:'completed'
        },
        occurredAt:now.toISOString()
      });
      assert.equal(bugResult.data.correct,4);
      assert.equal(bugResult.data.tier,1);

      // Chặn gian lận manual_claim khi chưa đạt mốc thưởng đó trong game_sessions
      await assert.rejects(
        transact({
          eventId:randomUUID(),
          kind:'bughunt',
          payload:{language:'python',endReason:'manual_claim',tierRank:2,score:90,bestStreak:8,commands:[]},
          occurredAt:now.toISOString()
        }),
        e=>e.statusCode===409
      );

      // Cho phép manual_claim đúng mốc 1 đã đạt được từ ván chơi hợp lệ phía trên
      const bugManual=await transact({
        eventId:randomUUID(),
        kind:'bughunt',
        payload:{language:'python',endReason:'manual_claim',tierRank:1,score:50,bestStreak:4,commands:[]},
        occurredAt:now.toISOString()
      });
      assert.equal(bugManual.data.tier,1);

      const bugSessions=await getGameSessions(db,user.id,{gameType:'bughunt',limit:10});
      assert.equal(bugSessions.length,1);
      assert.equal(bugSessions[0].id,bugEventId);
    });
    await t.test('Admin xuất bản ngân hàng câu hỏi Minigame OTA thành công và tăng revision',async()=>{
      const initialCatalog=await getGameCatalog(db,'bughunt','python');
      assert.equal(initialCatalog.revision,1);

      const updatedQuestions=[
        {id:'bh_new_01',code:'def test():\n  x=1',buggyLine:1,bugName:'Lỗi cú pháp',title:'Cú pháp',explanation:'Thiếu hai chấm'},
        {id:'bh_new_02',code:'def test():\n  x=2',buggyLine:2,bugName:'Lỗi gán',title:'Biến',explanation:'Biến sai'},
        {id:'bh_new_03',code:'def test():\n  x=3',buggyLine:1,bugName:'Lỗi kiểu',title:'Kiểu dữ liệu',explanation:'Sai kiểu'},
        {id:'bh_new_04',code:'def test():\n  x=4',buggyLine:2,bugName:'Lỗi logic',title:'Logic',explanation:'Logic sai'}
      ];

      const publishResult=await publishGameCatalog(db,'bughunt','python',{
        roundSeconds:80,
        maxLives:3,
        maxAnswers:30,
        tiers:initialCatalog.tiers,
        questions:updatedQuestions
      });

      assert.equal(publishResult.success,true);
      assert.equal(publishResult.revision,1);
      assert.equal(publishResult.totalQuestions,4);

      // Lần xuất bản thứ 2 sẽ tăng revision lên 2
      const secondPublish=await publishGameCatalog(db,'bughunt','python',{
        roundSeconds:80,
        maxLives:3,
        maxAnswers:30,
        tiers:initialCatalog.tiers,
        questions:updatedQuestions
      });
      assert.equal(secondPublish.revision,2);

      const latest=await getGameCatalog(db,'bughunt','python');
      assert.equal(latest.revision,2);
      assert.equal(latest.roundSeconds,80);
      assert.equal(latest.questions.length,4);
      assert.equal(latest.questions[0].id,'bh_new_01');

      // Validation từ chối câu hỏi thiếu code hoặc dòng lỗi sai
      await assert.rejects(
        publishGameCatalog(db,'bughunt','python',{
          tiers:initialCatalog.tiers,
          questions:[{id:'bad_q',code:'print(1)',buggyLine:99,bugName:'Lỗi'}]
        }),
        e=>e.statusCode===400
      );
    });
    await t.test('Tài khoản ADMIN không xuất hiện trong bảng xếp hạng XP và minigame',async()=>{
      const admin=(await db.query("INSERT INTO users(email,password_hash,full_name,role,xp) VALUES('admin-lb@example.com','x','Quan tri vien','ADMIN',99999) RETURNING id")).rows[0];
      await db.query("INSERT INTO game_sessions(id,user_id,game_type,language,score,correct_count,wrong_count,best_streak,end_reason,tier_rank,commands) VALUES($1,$2,'rush','python',9999,30,0,30,'completed',3,'[]')",[randomUUID(),admin.id]);

      const xpLeaderboard=(await db.query(`
        SELECT id as "userId", full_name as "displayName", xp, DENSE_RANK() OVER (ORDER BY xp DESC) as rank
        FROM users
        WHERE is_active = true AND UPPER(COALESCE(role, 'STUDENT')) <> 'ADMIN'
        ORDER BY xp DESC
        LIMIT 50
      `)).rows;
      assert.ok(xpLeaderboard.length >= 1);
      assert.equal(xpLeaderboard.some(row=>row.userId===admin.id),false);

      const gameLeaderboard=await getGameLeaderboard(db,{gameType:'rush',language:'python'});
      assert.equal(gameLeaderboard.some(row=>row.userId===admin.id),false);
    });
  } finally { await db.close(); }
});
