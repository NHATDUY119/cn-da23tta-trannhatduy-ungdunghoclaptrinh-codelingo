const test=require('node:test'),assert=require('node:assert/strict');
const fs=require('node:fs'),path=require('node:path'),vm=require('node:vm');
const {createRequire}=require('node:module');
const express=require('express'),jwt=require('jsonwebtoken');
const secret='isolated-test-only-secret-32-characters';
function load(file,mocks) {
  const filename=path.join(__dirname,'..',file),module={exports:{}};
  const realRequire=createRequire(filename);
  vm.runInNewContext(fs.readFileSync(filename,'utf8'),{module,__dirname:path.dirname(filename),require:id=>id in mocks?mocks[id]:realRequire(id)});
  return module.exports;
}
test('HTTP seed và API cũ chặn token thiếu, role cũ và tài khoản bị khóa',async()=>{
  let role='STUDENT',active=true,connections=0;
  const db={query:async()=>({rows:[{id:'u1',role,is_active:active}]}),pool:{connect:async()=>{connections++;throw new Error('Không được ghi database trong test quyền');}}};
  const middleware=load('middleware/authMiddleware.js',{'../config':{jwtSecret:secret},'../db':db});
  const app=express();app.use(express.json());
  app.use('/api',load('routes/curriculumRoutes.js',{'../db':db,'../middleware/authMiddleware':middleware,'../config':{seedEnabled:false}}));
  app.use('/api/progress',load('routes/progressRoutes.js',{'../db':db,'../middleware/authMiddleware':middleware}));
  app.use((e,req,res,next)=>res.status(500).json({success:false}));
  const server=app.listen(0,'127.0.0.1');
  await new Promise(resolve=>server.once('listening',resolve));
  const base='http://127.0.0.1:'+server.address().port;
  const token=jwt.sign({id:'u1',role:'ADMIN'},secret,{algorithm:'HS256'});
  async function send(endpoint,bearer) {
    return fetch(base+endpoint,{method:'POST',headers:{'Content-Type':'application/json',...(bearer?{Authorization:'Bearer '+bearer}:{})},body:'{}'});
  }
  try {
    assert.equal((await send('/api/curriculum/seed-assets')).status,401);
    assert.equal((await send('/api/curriculum/seed-assets','invalid')).status,401);
    assert.equal((await send('/api/curriculum/seed-assets',token)).status,403);
    role='ADMIN';active=false;
    assert.equal((await send('/api/curriculum/seed-assets',token)).status,403);
    active=true;
    const blocked=await send('/api/curriculum/seed-assets',token);
    assert.equal(blocked.status,403);
    assert.match((await blocked.json()).error,/đang bị tắt/);
    for(const endpoint of ['state','lesson','mistakes']) {
      const response=await send('/api/progress/'+endpoint,token);
      assert.equal(response.status,409);
      assert.equal((await response.json()).code,'CLIENT_UPDATE_REQUIRED');
    }
    assert.equal(connections,0);
  }finally { await new Promise(resolve=>server.close(resolve)); }
});

test('Admin minigame routes chặn token thiếu hoặc vai trò không phải ADMIN',async()=>{
  let role='STUDENT',active=true;
  const db={query:async()=>({rows:[{id:'u1',role,is_active:active}]})};
  const middleware=load('middleware/authMiddleware.js',{'../config':{jwtSecret:secret},'../db':db});
  const app=express();app.use(express.json());
  app.use('/api/admin',load('routes/adminRoutes.js',{'../db':db,'../middleware/authMiddleware':middleware}));
  const server=app.listen(0,'127.0.0.1');
  await new Promise(resolve=>server.once('listening',resolve));
  const base='http://127.0.0.1:'+server.address().port;
  const studentToken=jwt.sign({id:'u1',role:'STUDENT'},secret,{algorithm:'HS256'});
  const adminToken=jwt.sign({id:'u1',role:'ADMIN'},secret,{algorithm:'HS256'});

  try {
    // Không có token -> 401
    const unauth=await fetch(base+'/api/admin/games/catalog?gameType=rush&language=python');
    assert.equal(unauth.status,401);

    // Có token nhưng role STUDENT -> 403
    const forbidden=await fetch(base+'/api/admin/games/catalog?gameType=rush&language=python',{headers:{Authorization:'Bearer '+studentToken}});
    assert.equal(forbidden.status,403);

    // Có token role ADMIN nhưng tài khoản bị khóa -> 403
    role='ADMIN';active=false;
    const locked=await fetch(base+'/api/admin/games/catalog?gameType=rush&language=python',{headers:{Authorization:'Bearer '+adminToken}});
    assert.equal(locked.status,403);
  }finally { await new Promise(resolve=>server.close(resolve)); }
});
