const router = require('express').Router();
const fs = require('node:fs');
const path = require('node:path');
const { query, pool } = require('../db');
const { verifyToken, requireRole } = require('../middleware/authMiddleware');
const { seedEnabled } = require('../config');
const { readCurriculum, validateCurriculum, publishCurriculum } = require('../services/curriculumService');
const language = req => {
  const lang = req.params.language.toLowerCase();
  if (!['python','c'].includes(lang)) throw Object.assign(new Error('Ngôn ngữ không hợp lệ.'), {statusCode:400});
  return lang;
};
router.get('/courses', async(req,res,next)=>{
  try {res.json({success:true,courses:(await query('SELECT id,title,description,icon_name,color_hex FROM courses WHERE is_published ORDER BY order_index')).rows});} catch(e){next(e);}
});
router.post('/curriculum/seed-assets', verifyToken, requireRole('ADMIN'), async(req,res,next)=>{
  if (!seedEnabled) return res.status(403).json({success:false,error:'Nạp giáo trình gốc đang bị tắt.'});
  let client;
  try {
    const data=['python','c'].map(lang=>({lang,chapters:validateCurriculum(JSON.parse(fs.readFileSync(path.join(__dirname,'../../app/src/main/assets/lessons',lang+'_lessons.json'),'utf8')))}));
    client=await pool.connect(); await client.query('BEGIN');
    await client.query("SELECT pg_advisory_xact_lock(hashtext('curriculum-seed'))");
    for(const {lang,chapters} of data){
      const course=(await client.query('SELECT revision FROM courses WHERE id=$1',[lang])).rows[0];
      if(!course) throw Object.assign(new Error('Khóa học chưa được khởi tạo.'),{statusCode:409});
      if(Number(course.revision)!==1) await client.query('INSERT INTO curriculum_snapshots(course_id,revision,chapters) VALUES($1,1,$2) ON CONFLICT DO NOTHING',[lang,JSON.stringify(chapters)]);
      await publishCurriculum(client,lang,chapters,course.revision);
    }
    await client.query('COMMIT');res.json({success:true,message:'Đã nạp giáo trình gốc.'});
  }catch(e){if(client) await client.query('ROLLBACK');next(e);}finally{client?.release();}
});
router.get('/curriculum/:language/version',async(req,res,next)=>{
  try{
    const course=(await query('SELECT title,revision,updated_at FROM courses WHERE id=$1 AND is_published',[language(req)])).rows[0];
    if(!course)return res.status(404).json({success:false,error:'Không tìm thấy khóa học.'});
    res.json({language:course.title,version:Number(course.revision),revision:Number(course.revision),updatedAt:new Date(course.updated_at).getTime()});
  }catch(e){next(e);}
});
router.get('/curriculum/:language',async(req,res,next)=>{
  let client;
  try{
    client=await pool.connect();await client.query('BEGIN ISOLATION LEVEL REPEATABLE READ READ ONLY');
    const lang=language(req),course=(await client.query('SELECT title,revision,updated_at FROM courses WHERE id=$1 AND is_published',[lang])).rows[0];
    if(!course){await client.query('ROLLBACK');return res.status(404).json({success:false,error:'Không tìm thấy khóa học.'});}
    const chapters=await readCurriculum(client,lang);
    await client.query('COMMIT');res.json({language:course.title,version:Number(course.revision),revision:Number(course.revision),updatedAt:new Date(course.updated_at).getTime(),chapters});
  }catch(e){if(client)await client.query('ROLLBACK');next(e);}finally{client?.release();}
});
router.post('/curriculum/:language',verifyToken,requireRole('ADMIN'),async(req,res,next)=>{
  let client;
  try{
    const lang=language(req);validateCurriculum(req.body.chapters);
    client=await pool.connect();await client.query('BEGIN');
    const revision=await publishCurriculum(client,lang,req.body.chapters,req.body.expectedRevision);
    await client.query('COMMIT');res.json({success:true,revision,message:'Đã xuất bản giáo trình.'});
  }catch(e){if(client)await client.query('ROLLBACK');next(e);}finally{client?.release();}
});
module.exports=router;
