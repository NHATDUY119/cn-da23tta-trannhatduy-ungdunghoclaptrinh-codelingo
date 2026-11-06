const router=require('express').Router();
const {query,pool}=require('../db');
const {verifyToken}=require('../middleware/authMiddleware');
const {applyEvent,recover}=require('../services/progressService');
router.use(verifyToken);
router.post('/events',async(req,res,next)=>{
 let client;
 try{client=await pool.connect();await client.query('BEGIN');const result=await applyEvent(client,req.user.id,req.body);await client.query('COMMIT');res.json(result);}
 catch(e){if(client)await client.query('ROLLBACK');next(e);}finally{client?.release();}
});
router.get('/summary',async(req,res,next)=>{
 let client;
 try{
  client=await pool.connect();await client.query('BEGIN ISOLATION LEVEL REPEATABLE READ READ ONLY');
  const user=(await client.query('SELECT id,email,full_name,role,xp,gems,hearts,streak,last_active_date,current_language,streak_freeze_count,double_xp_end_at,last_heart_lost_at,state_revision FROM users WHERE id=$1',[req.user.id])).rows[0];
  recover(user,new Date());
  const completedLessons=(await client.query('SELECT lesson_id,is_completed,best_score,completed_at FROM user_lesson_progress WHERE user_id=$1',[req.user.id])).rows;
  const quests=(await client.query("SELECT * FROM quest_activity WHERE user_id=$1 AND day=(NOW() AT TIME ZONE 'Asia/Bangkok')::date",[req.user.id])).rows[0] || null;
  const rushClaims=(await client.query("SELECT source FROM reward_sources WHERE user_id=$1 AND source LIKE 'rush:%:'||to_char(NOW() AT TIME ZONE 'Asia/Bangkok','YYYY-MM-DD')||':%'",[req.user.id])).rows.map(r=>r.source);
  const bugHuntClaims=(await client.query("SELECT source FROM reward_sources WHERE user_id=$1 AND source LIKE 'bughunt:%:'||to_char(NOW() AT TIME ZONE 'Asia/Bangkok','YYYY-MM-DD')||':%'",[req.user.id])).rows.map(r=>r.source);
  await client.query('COMMIT');res.json({success:true,user,completedLessons,quests,rushClaims,bugHuntClaims});
 }catch(e){if(client)await client.query('ROLLBACK');next(e);}finally{client?.release();}
});
router.get('/mistakes',async(req,res,next)=>{
 try{
  const rows=(await query('SELECT m.question_snapshot,m.question_id,m.user_wrong_answer,m.created_at,q.prompt,q.code_snippet,q.options,q.correct_answer,q.explanation,q.question_type,l.id AS lesson_id,l.title AS lesson_title,ch.id AS chapter_id FROM user_mistakes m JOIN questions q ON q.id=m.question_id JOIN lessons l ON l.id=q.lesson_id JOIN chapters ch ON ch.id=l.chapter_id WHERE m.user_id=$1 AND NOT m.is_resolved ORDER BY m.created_at DESC',[req.user.id])).rows;
  res.json({success:true,mistakes:rows.map(({question_snapshot,...row})=>({...row,...question_snapshot}))});
 }catch(e){next(e);}
});
// APK cũ phải cập nhật để không tiếp tục ghi số dư hoặc cộng XP thiếu định danh.
for(const endpoint of ['/state','/lesson','/mistakes'])router.post(endpoint,(req,res)=>res.status(409).json({success:false,code:'CLIENT_UPDATE_REQUIRED',error:'Vui lòng cập nhật ứng dụng để đồng bộ bằng giao dịch.'}));
router.delete('/mistakes/:questionId',(req,res)=>res.status(409).json({success:false,error:'Vui lòng cập nhật ứng dụng để giải quyết lỗi bằng giao dịch.'}));
module.exports=router;
