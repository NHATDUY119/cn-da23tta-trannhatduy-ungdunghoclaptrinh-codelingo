const { randomInt } = require('node:crypto');
const { readCurriculum } = require('./curriculumService');
const { saveGameSession } = require('./gameService');
const rush = require('../data/output_rush_catalog.json');
const bugHunt = require('../data/bug_hunt_catalog.json');
function fail(message, statusCode = 400) { throw Object.assign(new Error(message), { statusCode }); }
function dayOf(date) { return new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Bangkok', year:'numeric',month:'2-digit',day:'2-digit' }).format(date); }
function normalizeLines(code) {
  return String(code)
    .replace(/\r\n/g, '\n')
    .split('\n')
    .map(l => l.trim())
    .filter(l => l.length > 0)
    .join('\n');
}
function grade(question, answer) {
  if (question.questionType && !['MULTIPLE_CHOICE','FILL_BLANK'].includes(question.questionType)) return false;
  if (typeof answer !== 'string') return false;
  const isText = question.correctAnswerIdx === -1;
  const expected = isText ? question.options?.[0] : question.options?.[question.correctAnswerIdx];
  if (typeof expected !== 'string' || expected.trim().length === 0) return false;
  const trimmedAns = answer.trim();
  const trimmedExp = expected.trim();
  if (trimmedAns === trimmedExp) return true;
  if (!isText) return false;

  if (((trimmedExp.startsWith("'") && trimmedExp.endsWith("'")) || (trimmedExp.startsWith('"') && trimmedExp.endsWith('"'))) && trimmedExp.length >= 2) {
    const innerExp = trimmedExp.slice(1, -1);
    if (((trimmedAns.startsWith("'") && trimmedAns.endsWith("'")) || (trimmedAns.startsWith('"') && trimmedAns.endsWith('"'))) && trimmedAns.length >= 2) {
      if (trimmedAns.slice(1, -1) === innerExp) return true;
    }
  }

  const snippet = typeof question.codeSnippet === 'string' ? question.codeSnippet : (typeof question.code_snippet === 'string' ? question.code_snippet : '');
  if (snippet && snippet.trim() !== '...') {
    const placeholders = ['...', '…', '____', '___'];
    for (const ph of placeholders) {
      if (snippet.includes(ph)) {
        const fullExpected = snippet.replaceAll(ph, expected);
        if (trimmedAns === fullExpected.trim()) return true;
        if (normalizeLines(trimmedAns) === normalizeLines(fullExpected)) return true;
        if (expected.startsWith("'") && expected.endsWith("'") && expected.length >= 2) {
          const doubleQuoteExp = '"' + expected.slice(1, -1) + '"';
          const fullDouble = snippet.replaceAll(ph, doubleQuoteExp);
          if (normalizeLines(trimmedAns) === normalizeLines(fullDouble)) return true;
        } else if (expected.startsWith('"') && expected.endsWith('"') && expected.length >= 2) {
          const singleQuoteExp = "'" + expected.slice(1, -1) + "'";
          const fullSingle = snippet.replaceAll(ph, singleQuoteExp);
          if (normalizeLines(trimmedAns) === normalizeLines(fullSingle)) return true;
        }
      }
    }
  }

  return false;
}
function lessonReward(correct, total, completed, boosted) {
  const perfect = total > 0 && correct === total;
  return { xp: (correct * (completed ? 2 : 5) + (perfect ? completed ? 4 : 10 : 0)) * (boosted ? 2 : 1),
    gems: completed ? 2 : perfect ? 10 : 5, perfect };
}
function recover(user, now) {
  if (user.hearts >= 10 || !user.last_heart_lost_at) return;
  const count = Math.max(0, Math.floor((now - new Date(user.last_heart_lost_at)) / 1800000));
  user.hearts = Math.min(10, user.hearts + count);
  user.last_heart_lost_at = user.hearts === 10 ? null : new Date(new Date(user.last_heart_lost_at).getTime() + count * 1800000);
}
function loseHearts(user, count, now, minimum = 0) {
  if (count > 0 && user.hearts === 10) user.last_heart_lost_at = now;
  user.hearts = Math.max(Math.min(minimum,user.hearts), user.hearts - count);
}
function streak(user, day) {
  const last = typeof user.last_active_date === 'string' ? user.last_active_date.slice(0,10) : user.last_active_date ? dayOf(user.last_active_date) : null;
  if (last && day <= last) return;
  const diff = last ? Math.round((Date.parse(day) - Date.parse(last)) / 86400000) : null;
  if (diff === 1) user.streak++;
  else if (diff === 2 && user.streak_freeze_count > 0) { user.streak++; user.streak_freeze_count--; }
  else user.streak = 1;
  user.last_active_date = day;
}
async function contentFor(client, language, revision) {
  if (!['python','c'].includes(language) || !Number.isSafeInteger(revision)) fail('Thiếu phiên bản giáo trình hợp lệ.');
  const course = (await client.query('SELECT revision FROM courses WHERE id=$1 FOR SHARE',[language])).rows[0];
  const snapshot = (await client.query('SELECT chapters FROM curriculum_snapshots WHERE course_id=$1 AND revision=$2',[language,revision])).rows[0];
  if (snapshot) return snapshot.chapters;
  if (!course || Number(course.revision) !== revision) fail('Phiên bản bài học không còn khả dụng. Hãy tải lại giáo trình.',409);
  return readCurriculum(client,language,true);
}
async function activity(client, uid, day, changes) {
  await client.query(`INSERT INTO quest_activity(user_id,day,lessons,correct_answers,mistakes_fixed,perfect_lessons)
    VALUES($1,$2,$3,$4,$5,$6) ON CONFLICT(user_id,day) DO UPDATE SET
    lessons=quest_activity.lessons+EXCLUDED.lessons,correct_answers=quest_activity.correct_answers+EXCLUDED.correct_answers,
    mistakes_fixed=quest_activity.mistakes_fixed+EXCLUDED.mistakes_fixed,perfect_lessons=quest_activity.perfect_lessons+EXCLUDED.perfect_lessons`,
    [uid,day,...changes]);
}
async function once(client,uid,source) {
  return (await client.query('INSERT INTO reward_sources(user_id,source) VALUES($1,$2) ON CONFLICT DO NOTHING RETURNING source',[uid,source])).rows.length > 0;
}
/**
 * Chấm lại một ván Output Rush từ danh sách đáp án client gửi lên.
 * Quy tắc: mỗi câu tối đa một lần, dừng sau khi hết số mạng, không quá maxAnswers câu.
 * Tính toán độc lập số câu đúng/sai, hệ số nhân chuỗi combo (streak multiplier) và điểm số (Anti-Cheat).
 * Trả về: { correct, wrong, tier, score, bestStreak }.
 */
function validateRush(payload, customCatalog = null) {
  const language = payload?.language, commands = payload?.commands;
  const cat = customCatalog || rush;
  if (!['python','c'].includes(language) || !Array.isArray(commands) || commands.length < 1 || commands.length > cat.maxAnswers) fail('Lượt Output Rush không hợp lệ.');
  const pool = new Map(cat.questions.filter(q => q.language === language).map(q => [q.id, q]));
  const seen = new Set();
  let correct = 0, wrong = 0, streak = 0, bestStreak = 0, score = 0;
  for (const command of commands) {
    if (wrong >= cat.maxLives) fail('Lượt Output Rush chứa đáp án sau khi hết mạng.');
    const question = pool.get(command?.id);
    if (!question || typeof command.answer !== 'string' || seen.has(question.id)) fail('Đáp án Output Rush không hợp lệ.');
    seen.add(question.id);
    if (command.answer === question.answer) {
      correct++;
      streak++;
      if (streak > bestStreak) bestStreak = streak;
      const multiplier = streak >= 5 ? 3 : (streak >= 3 ? 2 : 1);
      score += 10 * multiplier;
    } else {
      wrong++;
      streak = 0;
    }
  }
  const tier = cat.tiers.filter(t => correct >= t.minCorrect).pop() || null;
  return { correct, wrong, tier, score, bestStreak };
}

/**
 * Chấm lại một ván Bug Hunt từ danh sách dòng code client chọn.
 * Quy tắc: mỗi câu tối đa một lần, dừng sau khi hết số mạng, không quá maxAnswers câu.
 * Tính toán độc lập số câu đúng/sai, hệ số nhân chuỗi combo (streak multiplier) và điểm số (Anti-Cheat).
 * Trả về: { correct, wrong, tier, score, bestStreak }.
 */
function validateBugHunt(payload, customCatalog = null) {
  const language = payload?.language, commands = payload?.commands;
  const cat = customCatalog || bugHunt;
  if (!['python','c'].includes(language) || !Array.isArray(commands) || commands.length < 1 || commands.length > cat.maxAnswers) fail('Lượt Bug Hunt không hợp lệ.');
  const pool = new Map(cat.questions.filter(q => q.language === language).map(q => [q.id, q]));
  const seen = new Set();
  let correct = 0, wrong = 0, streak = 0, bestStreak = 0, score = 0;
  for (const command of commands) {
    if (wrong >= cat.maxLives) fail('Lượt Bug Hunt chứa thao tác sau khi hết mạng.');
    const question = pool.get(command?.id);
    if (!question || typeof command.selectedLine !== 'number' || !Number.isInteger(command.selectedLine) || seen.has(question.id)) fail('Thao tác Bug Hunt không hợp lệ.');
    seen.add(question.id);
    if (command.selectedLine === question.buggyLine) {
      correct++;
      streak++;
      if (streak > bestStreak) bestStreak = streak;
      const multiplier = streak >= 5 ? 3 : (streak >= 3 ? 2 : 1);
      score += 10 * multiplier;
    } else {
      wrong++;
      streak = 0;
    }
  }
  const tier = cat.tiers.filter(t => correct >= t.minCorrect).pop() || null;
  return { correct, wrong, tier, score, bestStreak };
}

async function applyEvent(client,uid,event,now = new Date()) {
  if (!event || typeof event.eventId !== 'string' || !/^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$/i.test(event.eventId) || typeof event.kind !== 'string' || !event.payload || typeof event.payload !== 'object' || Array.isArray(event.payload)) fail('Thao tác không hợp lệ.');
  const when = new Date(event.occurredAt);
  if (!Number.isFinite(when.getTime())) fail('Thời điểm thao tác không hợp lệ.');
  const user=(await client.query('SELECT * FROM users WHERE id=$1 FOR UPDATE',[uid])).rows[0];
  if(!user?.is_active)fail('Tài khoản không hoạt động.',403);
  const previous=(await client.query('SELECT payload,kind,result,occurred_at FROM progress_events WHERE user_id=$1 AND event_id=$2',[uid,event.eventId])).rows[0];
  if(previous){
    const canonical=v=>JSON.stringify(sort(v));
    function sort(v){if(Array.isArray(v))return v.map(sort);if(v&&typeof v==='object')return Object.fromEntries(Object.keys(v).sort().map(k=>[k,sort(v[k])]));return v;}
    if(previous.kind!==event.kind || canonical(previous.payload)!==canonical(event.payload) || (previous.occurred_at && new Date(previous.occurred_at).getTime()!==when.getTime()))fail('Định danh thao tác đã được dùng với dữ liệu khác.',409);
    return previous.result;
  }
  if(when > new Date(now.getTime()+300000) || when < new Date(now.getTime()-30*86400000)) fail('Thời điểm thao tác ngoài phạm vi 30 ngày.');
  recover(user,now);
  const p=event.payload, day=dayOf(when), data={};
  if(event.kind==='lesson'){
    const chapters=await contentFor(client,p.language,p.revision);
    const lesson=chapters.flatMap(c=>c.lessons).find(l=>l.id===p.lessonId);
    if(!lesson?.questions.length || !p.answers || typeof p.answers!=='object' || Array.isArray(p.answers))fail('Lượt học không hợp lệ.');
    if(lesson.questions.some(q=>typeof p.answers[q.id]!=='string'))fail('Lượt học chưa trả lời đủ câu hỏi.');
    const submitted=(await client.query("SELECT payload FROM progress_events WHERE user_id=$1 AND kind='answer' AND payload->>'attemptId'=$2 ORDER BY created_at",[uid,event.eventId])).rows;
    const answered=new Map(submitted.map(r=>[r.payload.questionId,r.payload]));
    if(lesson.questions.some(q=>{
      const a=answered.get(q.id);
      return !a || a.answer!==p.answers[q.id] || a.language!==p.language || a.revision!==p.revision || !['MULTIPLE_CHOICE','FILL_BLANK'].includes(q.questionType || (q.correctAnswerIdx===-1?'FILL_BLANK':'MULTIPLE_CHOICE'));
    }))fail('Lượt học thiếu sự kiện trả lời hợp lệ hoặc đáp án đã bị thay đổi.',409);
    const correct=lesson.questions.filter(q=>grade(q,p.answers[q.id])).length;
    const prior=(await client.query('SELECT is_completed FROM user_lesson_progress WHERE user_id=$1 AND lesson_id=$2',[uid,lesson.id])).rows[0];
    const reward=lessonReward(correct,lesson.questions.length,!!prior?.is_completed,user.double_xp_started_at && user.double_xp_end_at && when>=new Date(user.double_xp_started_at) && when<new Date(user.double_xp_end_at));
    user.xp+=reward.xp;user.gems+=reward.gems;
    // Tim đã được xử lý bởi sự kiện trả lời; không trừ lần nữa khi hoàn thành.
    streak(user,day);
    const score=Math.floor(correct*100/lesson.questions.length);
    await client.query(`INSERT INTO user_lesson_progress(user_id,lesson_id,is_completed,best_score,completed_at) VALUES($1,$2,TRUE,$3,$4)
      ON CONFLICT(user_id,lesson_id) DO UPDATE SET is_completed=TRUE,best_score=GREATEST(user_lesson_progress.best_score,EXCLUDED.best_score),completed_at=EXCLUDED.completed_at`,[uid,lesson.id,score,when]);
    await activity(client,uid,day,[1,0,0,reward.perfect?1:0]);
    Object.assign(data,{score,xpGained:reward.xp,gemsGained:reward.gems});
  }else if(event.kind==='answer'){
    const chapters=await contentFor(client,p.language,p.revision);
    const q=chapters.flatMap(c=>c.lessons).flatMap(l=>l.questions).find(q=>q.id===p.questionId);
    if(!q || typeof p.answer!=='string' || typeof p.attemptId!=='string' || !/^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$/i.test(p.attemptId))fail('Câu trả lời không hợp lệ.');
    const priorAnswer=(await client.query("SELECT payload FROM progress_events WHERE user_id=$1 AND kind='answer' AND payload->>'attemptId'=$2 AND payload->>'questionId'=$3 LIMIT 1",[uid,p.attemptId,q.id])).rows[0];
    if(priorAnswer && (priorAnswer.payload.answer!==p.answer || priorAnswer.payload.language!==p.language || priorAnswer.payload.revision!==p.revision))fail('Đáp án của lượt này đã được ghi nhận.',409);
    if(await once(client,uid,'answer:'+p.attemptId+':'+q.id)){
      if(grade(q,p.answer))await activity(client,uid,day,[0,1,0,0]);
      if(!grade(q,p.answer)){
        loseHearts(user,1,now);
        const chapter=chapters.find(ch=>ch.lessons.some(l=>l.questions.some(item=>item.id===q.id)));
        const lesson=chapter.lessons.find(l=>l.questions.some(item=>item.id===q.id));
        const snapshot={question_id:q.id,chapter_id:chapter.id,lesson_id:lesson.id,lesson_title:lesson.title,
          prompt:q.questionText,code_snippet:q.codeSnippet || '',options:q.options,correct_answer:q.correctAnswerIdx,
          question_type:q.questionType || (q.correctAnswerIdx===-1?'FILL_BLANK':'MULTIPLE_CHOICE'),explanation:q.explanation || ''};
        await client.query(`INSERT INTO user_mistakes(user_id,question_id,user_wrong_answer,is_resolved,question_snapshot) VALUES($1,$2,$3,FALSE,$4)
          ON CONFLICT(user_id,question_id) DO UPDATE SET user_wrong_answer=EXCLUDED.user_wrong_answer,is_resolved=FALSE,question_snapshot=EXCLUDED.question_snapshot,created_at=NOW()`,[uid,q.id,p.answer,JSON.stringify(snapshot)]);
      }
    }
  }else if(event.kind==='purchase'){
    const products={heart:15,refill:100,chest:30,freeze:50,booster:45},cost=products[p.productId];
    if(!cost || user.gems<cost)fail('Không đủ Gems hoặc sản phẩm không hợp lệ.',409);
    if(['heart','refill'].includes(p.productId)&&user.hearts===10)fail('Tim đã đầy.',409);
    if(p.productId==='freeze'&&user.streak_freeze_count>=2)fail('Đã có tối đa 2 lượt Freeze.',409);
    user.gems-=cost;
    if(p.productId==='heart')user.hearts++;
    if(p.productId==='refill')user.hearts=10;
    if(p.productId==='freeze')user.streak_freeze_count++;
    if(p.productId==='booster'){
      if(!user.double_xp_end_at || new Date(user.double_xp_end_at)<=now)user.double_xp_started_at=now;
      user.double_xp_end_at=new Date(Math.max(now.getTime(),new Date(user.double_xp_end_at || 0).getTime())+900000);
    }
    if(p.productId==='chest'){
      if(p.rewardType==='xp' && Number.isInteger(p.rewardAmount) && p.rewardAmount>=15 && p.rewardAmount<=60){
        data.xpGained=p.rewardAmount;user.xp+=data.xpGained;
      }else if(p.rewardType==='gems' && Number.isInteger(p.rewardAmount) && p.rewardAmount>=20 && p.rewardAmount<=50){
        data.gemsGained=p.rewardAmount;user.gems+=data.gemsGained;
      }else if(p.rewardType==='hearts' && Number.isInteger(p.rewardAmount) && p.rewardAmount>=1 && p.rewardAmount<=4){
        data.heartsGained=p.rewardAmount;user.hearts=Math.min(10,user.hearts+data.heartsGained);
      }else{
        const roll=randomInt(100);
        if(roll<40){data.xpGained=randomInt(15,60);user.xp+=data.xpGained;}
        else if(roll<75){data.gemsGained=randomInt(20,50);user.gems+=data.gemsGained;}
        else{data.heartsGained=randomInt(1,4);user.hearts=Math.min(10,user.hearts+data.heartsGained);}
      }
    }
    if(user.hearts===10)user.last_heart_lost_at=null;
  }else if(event.kind==='mistakeResolve'){
    const row=(await client.query('SELECT * FROM questions WHERE id=$1',[p.questionId])).rows[0];
    if(!row)fail('Không tìm thấy câu hỏi.');
    const mistake=(await client.query('SELECT question_snapshot FROM user_mistakes WHERE user_id=$1 AND question_id=$2 AND NOT is_resolved',[uid,p.questionId])).rows[0];
    if(!mistake)fail('Lỗi đã giải quyết hoặc không thuộc tài khoản.',409);
    const question=mistake.question_snapshot || row;
    if(!['MULTIPLE_CHOICE','FILL_BLANK'].includes(question.question_type))fail('Loại câu hỏi chưa hỗ trợ.');
    const q={options:question.question_type==='FILL_BLANK' && !question.options?.length?[String(question.correct_answer)]:question.options,correctAnswerIdx:question.question_type==='FILL_BLANK'?-1:Number(question.correct_answer),codeSnippet:question.code_snippet || question.codeSnippet || ''};
    if(grade(q,p.answer)){
      const resolved=await client.query('UPDATE user_mistakes SET is_resolved=TRUE,resolved_at=NOW() WHERE user_id=$1 AND question_id=$2 AND NOT is_resolved RETURNING id',[uid,p.questionId]);
      if(resolved.rows.length){user.xp+=2;await activity(client,uid,day,[0,0,1,0]);}
    }else loseHearts(user,1,now,1);
  }else if(event.kind==='quest'){
    const a=(await client.query('SELECT * FROM quest_activity WHERE user_id=$1 AND day=$2 FOR UPDATE',[uid,day])).rows[0];
    const rules={1:['lessons',2,'hearts',1],2:['correct_answers',10,'xp',10],3:['mistakes_fixed',2,'xp',5],4:['perfect_lessons',1,'gems',20]},rule=rules[p.questId];
    if(!rule)fail('Nhiệm vụ không hợp lệ.');
    if(a?.claimed?.includes(p.questId)){
      Object.assign(data,{alreadyClaimed:true});
    }else if(!a || a[rule[0]]<rule[1]){
      fail('Nhiệm vụ chưa hoàn thành hoặc đã nhận thưởng.',409);
    }else{
      user[rule[2]]=Math.min(rule[2]==='hearts'?10:2147483647,user[rule[2]]+rule[3]);
      await client.query('UPDATE quest_activity SET claimed=array_append(claimed,$3) WHERE user_id=$1 AND day=$2',[uid,day,p.questId]);
      Object.assign(data,{claimed:p.questId,rewardType:rule[2],rewardAmount:rule[3]});
    }
  }else if(event.kind==='rush'){
    let catalog = null;
    try {
      const row = (await client.query('SELECT catalog FROM game_catalogs WHERE game_type=$1 AND language=$2', ['rush', p.language])).rows[0];
      if (row?.catalog) catalog = row.catalog;
    } catch {}
    const isManual = p.endReason === 'manual_claim' || (!Array.isArray(p.commands) || p.commands.length === 0);
    if (isManual) {
      const cat = catalog || rush;
      const rank = Number(p.tierRank) || 1;
      const tier = cat.tiers.find(t => t.rank === rank);
      if (!tier) fail('Mốc thưởng không hợp lệ.');
      const newlyClaimedRanks = [];
      let totalXpGained = 0, totalGemsGained = 0;
      if (await once(client, uid, 'rush:' + p.language + ':' + day + ':' + tier.rank)) {
        totalXpGained += tier.xp;
        totalGemsGained += tier.gems;
        newlyClaimedRanks.push(tier.rank);
      }
      user.xp += totalXpGained;
      user.gems += totalGemsGained;
      Object.assign(data,{correct:tier.minCorrect,tier:tier.rank,newlyClaimedRanks,xpGained:totalXpGained,gemsGained:totalGemsGained,score:p.score || 0,bestStreak:p.bestStreak || 0});
    } else {
      const result = validateRush(p, catalog);
      // Trao thưởng tích lũy cho tất cả các mốc học viên đã vượt qua hôm nay chưa nhận.
      const eligibleTiers = (catalog?.tiers || rush.tiers).filter(t => result.correct >= t.minCorrect);
      let totalXpGained = 0, totalGemsGained = 0;
      const newlyClaimedRanks = [];
      for (const t of eligibleTiers) {
        if (await once(client, uid, 'rush:' + p.language + ':' + day + ':' + t.rank)) {
          totalXpGained += t.xp;
          totalGemsGained += t.gems;
          newlyClaimedRanks.push(t.rank);
        }
      }
      user.xp += totalXpGained;
      user.gems += totalGemsGained;
      const verifiedScore = (typeof p.score === 'number' && p.score >= 0 && p.score <= result.score) ? p.score : result.score;
      const verifiedReason = typeof p.endReason === 'string' && p.endReason.trim() ? p.endReason.trim() : (result.wrong >= (catalog?.maxLives || rush.maxLives) ? 'out_of_lives' : 'completed');
      Object.assign(data,{correct:result.correct,tier:result.tier?.rank ?? 0,newlyClaimedRanks,xpGained:totalXpGained,gemsGained:totalGemsGained,score:verifiedScore,bestStreak:result.bestStreak});
      await saveGameSession(client, uid, {
        id: event.eventId,
        gameType: 'rush',
        language: p.language,
        score: verifiedScore,
        correctCount: result.correct,
        wrongCount: result.wrong,
        bestStreak: result.bestStreak,
        endReason: verifiedReason,
        tierRank: result.tier?.rank ?? 0,
        commands: p.commands || [],
        occurredAt: when
      });
    }
  }else if(event.kind==='bughunt'){
    let catalog = null;
    try {
      const row = (await client.query('SELECT catalog FROM game_catalogs WHERE game_type=$1 AND language=$2', ['bughunt', p.language])).rows[0];
      if (row?.catalog) catalog = row.catalog;
    } catch {}
    const isManual = p.endReason === 'manual_claim' || (!Array.isArray(p.commands) || p.commands.length === 0);
    if (isManual) {
      const cat = catalog || bugHunt;
      const rank = Number(p.tierRank) || 1;
      const tier = cat.tiers.find(t => t.rank === rank);
      if (!tier) fail('Mốc thưởng không hợp lệ.');
      const newlyClaimedRanks = [];
      let totalXpGained = 0, totalGemsGained = 0;
      if (await once(client, uid, 'bughunt:' + p.language + ':' + day + ':' + tier.rank)) {
        totalXpGained += tier.xp;
        totalGemsGained += tier.gems;
        newlyClaimedRanks.push(tier.rank);
      }
      user.xp += totalXpGained;
      user.gems += totalGemsGained;
      Object.assign(data,{correct:tier.minCorrect,tier:tier.rank,newlyClaimedRanks,xpGained:totalXpGained,gemsGained:totalGemsGained,score:p.score || 0,bestStreak:p.bestStreak || 0});
    } else {
      const result = validateBugHunt(p, catalog);
      // Trao thưởng tích lũy cho tất cả các mốc học viên đã vượt qua hôm nay chưa nhận.
      const eligibleTiers = (catalog?.tiers || bugHunt.tiers).filter(t => result.correct >= t.minCorrect);
      let totalXpGained = 0, totalGemsGained = 0;
      const newlyClaimedRanks = [];
      for (const t of eligibleTiers) {
        if (await once(client, uid, 'bughunt:' + p.language + ':' + day + ':' + t.rank)) {
          totalXpGained += t.xp;
          totalGemsGained += t.gems;
          newlyClaimedRanks.push(t.rank);
        }
      }
      user.xp += totalXpGained;
      user.gems += totalGemsGained;
      const verifiedScore = (typeof p.score === 'number' && p.score >= 0 && p.score <= result.score) ? p.score : result.score;
      const verifiedReason = typeof p.endReason === 'string' && p.endReason.trim() ? p.endReason.trim() : (result.wrong >= (catalog?.maxLives || bugHunt.maxLives) ? 'out_of_lives' : 'completed');
      Object.assign(data,{correct:result.correct,tier:result.tier?.rank ?? 0,newlyClaimedRanks,xpGained:totalXpGained,gemsGained:totalGemsGained,score:verifiedScore,bestStreak:result.bestStreak});
      await saveGameSession(client, uid, {
        id: event.eventId,
        gameType: 'bughunt',
        language: p.language,
        score: verifiedScore,
        correctCount: result.correct,
        wrongCount: result.wrong,
        bestStreak: result.bestStreak,
        endReason: verifiedReason,
        tierRank: result.tier?.rank ?? 0,
        commands: p.commands || [],
        occurredAt: when
      });
    }
    await saveGameSession(client, uid, {
      id: event.eventId,
      gameType: 'bughunt',
      language: p.language,
      score: verifiedScore,
      correctCount: result.correct,
      wrongCount: result.wrong,
      bestStreak: result.bestStreak,
      endReason: verifiedReason,
      tierRank: result.tier?.rank ?? 0,
      commands: p.commands || [],
      occurredAt: when
    });
  }else if(event.kind==='boss'){
    // Boss Battle đã được thay bằng Output Rush; bỏ qua thao tác cũ còn tồn trong hàng đợi của APK trước đó.
  }else if(event.kind==='study'){
    if(typeof p.sourceId!=='string' || !/^[a-f0-9]{64}$/.test(p.sourceId))fail('Nguồn tự học không hợp lệ.');
    const count=(await client.query("SELECT COUNT(*)::int AS count FROM progress_events WHERE user_id=$1 AND kind='study' AND (occurred_at AT TIME ZONE 'Asia/Bangkok')::date=$2::date",[uid,day])).rows[0].count;
    if(count>=20)fail('Đã đạt giới hạn XP tự học trong ngày.',409);
    if(await once(client,uid,'study:'+day+':'+p.sourceId))user.xp+=2;
  }else if(event.kind==='language'){
    const langStr = String(p.language || '').trim();
    const normalizedLang = langStr.toLowerCase() === 'c' ? 'C' : (langStr.toLowerCase() === 'python' ? 'Python' : null);
    if (!normalizedLang) fail('Ngôn ngữ không hợp lệ.');
    user.current_language = normalizedLang;
  }else fail('Loại thao tác không được hỗ trợ.');
  const saved=(await client.query(`UPDATE users SET xp=$2,gems=$3,hearts=$4,streak=$5,last_active_date=$6,current_language=$7,
    streak_freeze_count=$8,double_xp_end_at=$9,last_heart_lost_at=$10,double_xp_started_at=$11,state_revision=state_revision+1 WHERE id=$1 RETURNING
    id,email,full_name,role,xp,gems,hearts,streak,last_active_date,current_language,streak_freeze_count,double_xp_end_at,last_heart_lost_at,state_revision`,
    [uid,user.xp,user.gems,user.hearts,user.streak,user.last_active_date,user.current_language,user.streak_freeze_count,user.double_xp_end_at,user.last_heart_lost_at,user.double_xp_started_at])).rows[0];
  const result={success:true,user:saved,data};
  await client.query('INSERT INTO progress_events(user_id,event_id,kind,payload,result,occurred_at) VALUES($1,$2,$3,$4,$5,$6)',[uid,event.eventId,event.kind,JSON.stringify(p),JSON.stringify(result),when]);
  return result;
}
module.exports = { applyEvent, grade, lessonReward, dayOf, recover, validateRush, validateBugHunt };
