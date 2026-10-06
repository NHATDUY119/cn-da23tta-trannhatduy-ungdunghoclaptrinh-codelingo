const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');
const { executeCode } = require('../services/compilerService');
const { validateCurriculum, publishCurriculum } = require('../services/curriculumService');
const { applyEvent, grade, lessonReward, dayOf, recover, validateBoss } = require('../services/progressService');

const curriculum = [{id:'py_ch1',title:'Chương 1',lessons:[{id:'py_l1',title:'Bài 1',questions:[{id:'q1',questionText:'Chọn đáp án',options:['A','B'],correctAnswerIdx:0}]}]}];
test('Chấm đầy đủ, giữ hoa/thường và khoảng trắng literal',()=>{
  const q={options:['print("a b")'],correctAnswerIdx:-1};
  assert.equal(grade(q,' print("a b") '),true);
  for(const answer of ['xxxprint("a b")','PRINT("a b")','print("ab")',''])assert.equal(grade(q,answer),false);
});
test('Giữ thưởng lần đầu, luyện lại và booster',()=>{
  assert.deepEqual(lessonReward(2,2,false,false),{xp:20,gems:10,perfect:true});
  assert.deepEqual(lessonReward(1,2,false,true),{xp:10,gems:5,perfect:false});
  assert.deepEqual(lessonReward(2,2,true,false),{xp:8,gems:2,perfect:true});
  assert.equal(lessonReward(0,2,false,false).xp,0);
});
test('Ngày học dùng UTC+7',()=>assert.equal(dayOf(new Date('2026-10-05T17:01:00Z')),'2026-10-06'));
test('Tim hồi đúng 30 phút và không vượt 10',()=>{
  const now=new Date('2026-10-06T00:00:00Z'),user={hearts:8,last_heart_lost_at:new Date(now-1799999)};
  recover(user,now);assert.equal(user.hearts,8);
  user.last_heart_lost_at=new Date(now-1800000);recover(user,now);assert.equal(user.hearts,9);
  user.last_heart_lost_at=new Date(now-3600000);recover(user,now);assert.equal(user.hearts,10);assert.equal(user.last_heart_lost_at,null);
});
const reply=data=>({ok:true,text:async()=>JSON.stringify(data)});
test('Terminal giữ stdout và không sửa mã C',async()=>{
  let sent;
  const result=await executeCode({language:'c',code:'int main(){return 0; /* ... */}',stdin:''},async(_,options)=>{sent=JSON.parse(options.body);return reply({status:'0',program_output:' a \n'});});
  assert.equal(sent.code,'int main(){return 0; /* ... */}');assert.equal(result.stdout,' a \n');assert.equal(result.status,'COMPLETED');
});
for(const [name,fetchMock] of [['mất mạng',async()=>{throw Error('offline');}],['HTTP 500',async()=>({ok:false})],['thiếu status',async()=>reply({})],['JSON sai',async()=>({ok:true,text:async()=>'{broken'})]]) {
  test('Terminal không thành công khi '+name,async()=>{
    const result=await executeCode({language:'python',code:'def broken('},fetchMock);
    assert.equal(result.success,false);assert.equal(result.exitCode,null);assert.equal(result.status,'UNAVAILABLE');
  });
}
test('Terminal phân biệt compile/runtime/timeout',async()=>{
  assert.equal((await executeCode({language:'c',code:'bad'},async()=>reply({status:'1',compiler_error:'syntax'}))).status,'COMPILE_ERROR');
  assert.equal((await executeCode({language:'python',code:'1/0'},async()=>reply({status:'1',program_error:'division'}))).status,'RUNTIME_ERROR');
  assert.equal((await executeCode({language:'python',code:'1/0'},async()=>{throw Object.assign(Error(),{name:'TimeoutError'});})).status,'TIMEOUT');
});
test('Terminal từ chối ngôn ngữ và kiểu input sai',async()=>{
  for(const value of [{language:'ruby',code:'1'},{language:'python',code:12},{language:'python',code:'1',stdin:{}},{language:'python',code:'x'.repeat(50001)}])await assert.rejects(executeCode(value),e=>e.statusCode===400);
});
test('CMS kiểm tra ID, đáp án và chặn CODE_RUN chưa hỗ trợ',()=>{
  assert.equal(validateCurriculum(curriculum),curriculum);
  for(const mutate of [c=>c[0].lessons[0].questions[0].id=c[0].id,c=>c[0].lessons[0].questions[0].correctAnswerIdx=8,c=>c[0].lessons[0].questions[0].questionType='CODE_RUN']) {
    const copy=structuredClone(curriculum);mutate(copy);assert.throws(()=>validateCurriculum(copy),e=>e.statusCode===400);
  }
});
test('CMS kiểm tra xung đột revision trước khi ghi nội dung',async()=>{
  const queries=[];
  await assert.rejects(publishCurriculum({query:async(sql)=>{queries.push(sql);return {rows:sql.startsWith('SELECT *')?[{revision:9}]:[]};}},'python',curriculum,8),e=>e.statusCode===409);
  assert.equal(queries.some(q=>q.startsWith('UPDATE')),false);
});
test('CMS lưu trữ nội dung bị xóa và cập nhật đủ trường',async()=>{
  const queries=[];
  const client={query:async(sql)=>{queries.push(sql);return {rows:sql.startsWith('SELECT * FROM courses')?[{revision:9}]:[]};}};
  assert.equal(await publishCurriculum(client,'python',curriculum,9),10);
  assert.equal(queries.filter(q=>q.includes('SET is_archived=TRUE')).length,3);
  const upsert=queries.find(q=>q.startsWith('INSERT INTO questions'));
  for(const column of ['question_type=','order_index=','starter_code=','lesson_id='])assert.ok(upsert.includes(column));
  assert.equal(queries.some(q=>q.startsWith('DELETE')),false);
});

const now=new Date('2026-10-06T00:00:00Z');
const event={eventId:'12345678-1234-1234-1234-123456789012',kind:'purchase',payload:{productId:'heart'},occurredAt:now.toISOString()};
function eventClient(previous){
  const calls=[],user={id:'u1',is_active:true,xp:0,gems:100,hearts:8,streak:0,streak_freeze_count:0};
  return {calls,query:async(sql,params)=>{
    calls.push({sql,params});
    if(sql.startsWith('SELECT * FROM users'))return {rows:[user]};
    if(sql.startsWith('SELECT payload'))return {rows:previous?[previous]:[]};
    if(sql.startsWith('UPDATE users'))return {rows:[{...user,gems:params[2],hearts:params[3]}]};
    return {rows:[]};
  }};
}
test('Giao dịch server tính giá, retry trả cùng kết quả và không cộng lại',async()=>{
  const first=eventClient();const result=await applyEvent(first,'u1',event,now);
  assert.equal(result.user.gems,85);assert.equal(result.user.hearts,9);
  const retry=eventClient({kind:event.kind,payload:event.payload,result});
  assert.deepEqual(await applyEvent(retry,'u1',event,now),result);
  assert.equal(retry.calls.some(q=>q.sql.startsWith('UPDATE users')),false);
});
test('Cùng event nhưng khác payload bị từ chối, kể cả nội dung lồng nhau',async()=>{
  const changed={...event,payload:{productId:'heart',answers:{q:'X'}}};
  await assert.rejects(applyEvent(eventClient({kind:event.kind,payload:{productId:'heart',answers:{q:'Y'}},result:{}}),'u1',changed,now),e=>e.statusCode===409);
});
test('Thao tác không có định danh, số dư tùy ý và thời gian sai bị từ chối',async()=>{
  for(const invalid of [{...event,eventId:'bad'},{...event,kind:'state',payload:{xp:999999}},{...event,occurredAt:'not a date'}])await assert.rejects(applyEvent(eventClient(),'u1',invalid,now),e=>e.statusCode===400);
});
test('Mua sản phẩm sai không cập nhật số dư',async()=>{
  const client=eventClient();await assert.rejects(applyEvent(client,'u1',{...event,payload:{productId:'unknown'}},now));
  assert.equal(client.calls.some(q=>q.sql.startsWith('UPDATE users')),false);
});
test('Boss chỉ nhận lượt có lệnh đủ để thắng',()=>{
  assert.throws(()=>validateBoss({bossId:'boss_syntax_goblin',language:'python',commands:[]}));
  const commands=[1,2,3].map((_,i)=>({type:'answer',id:'sg_py_'+(i+1),index:i===0?0:1}));
  assert.equal(validateBoss({bossId:'boss_syntax_goblin',language:'python',commands}).rewardXp,35);
});

function middlewareModule(query){
  const module={exports:{}};
  vm.runInNewContext(fs.readFileSync(path.join(__dirname,'../middleware/authMiddleware.js'),'utf8'),{module,require:id=>{
    if(id==='../config')return {jwtSecret:'isolated-test-secret'};
    if(id==='../db')return {query};
    return {verify:()=>({id:'u1',role:'ADMIN'})};
  }});return module.exports;
}
function resMock(){return {code:200,status(n){this.code=n;return this;},json(value){this.body=value;return this;}};}
test('Middleware kiểm tra tài khoản bị khóa và role hiện tại',async()=>{
  const locked=middlewareModule(async()=>({rows:[{id:'u1',is_active:false,role:'ADMIN'}]})),res=resMock();
  await locked.verifyToken({headers:{authorization:'Bearer token'}},res,()=>assert.fail('Không được qua middleware'));assert.equal(res.code,403);
  const middleware=middlewareModule(async()=>({rows:[{id:'u1',is_active:true,role:'STUDENT'}]})),req={headers:{authorization:'Bearer token'}};
  await middleware.verifyToken(req,resMock(),()=>{});assert.equal(req.user.role,'STUDENT');
  const forbidden=resMock();middleware.requireRole('ADMIN')(req,forbidden,()=>assert.fail());assert.equal(forbidden.code,403);
});
