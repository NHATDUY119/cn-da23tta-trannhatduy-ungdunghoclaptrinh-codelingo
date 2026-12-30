const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');
const { executeCode, resetCompilerState } = require('../services/compilerService');
const { validateCurriculum, publishCurriculum } = require('../services/curriculumService');
const { applyEvent, grade, lessonReward, dayOf, recover, validateRush, validateBugHunt } = require('../services/progressService');

const curriculum = [{id:'py_ch1',title:'Chương 1',lessons:[{id:'py_l1',title:'Bài 1',questions:[{id:'q1',questionText:'Chọn đáp án',options:['A','B'],correctAnswerIdx:0}]}]}];
test('Chấm đầy đủ, giữ hoa/thường và khoảng trắng literal',()=>{
  const q={options:['print("a b")'],correctAnswerIdx:-1};
  assert.equal(grade(q,' print("a b") '),true);
  for(const answer of ['xxxprint("a b")','PRINT("a b")','print("ab")',''])assert.equal(grade(q,answer),false);
});
test('Chấm câu hỏi text hỗ trợ sửa trực tiếp trên codeSnippet hoặc điền khuyết',()=>{
  const qSnippet = {
    codeSnippet: 'int main() {\n    ...\n    return 0;\n}',
    options: ['printf("CodeLingo");'],
    correctAnswerIdx: -1
  };
  // Sửa trực tiếp toàn bộ code
  assert.equal(grade(qSnippet, 'int main() {\n    printf("CodeLingo");\n    return 0;\n}'), true);
  // Khác indent
  assert.equal(grade(qSnippet, 'int main() {\n  printf("CodeLingo");\n  return 0;\n}'), true);
  // Chỉ gõ phần điền
  assert.equal(grade(qSnippet, 'printf("CodeLingo");'), true);
  // Sửa sai nội dung
  assert.equal(grade(qSnippet, 'int main() {\n    printf("Sai");\n    return 0;\n}'), false);

  // Câu hỏi nháy đơn / nháy kép
  const qQuote = {
    codeSnippet: "open('test.txt', ...)",
    options: ["'a'"],
    correctAnswerIdx: -1
  };
  assert.equal(grade(qQuote, "open('test.txt', 'a')"), true);
  assert.equal(grade(qQuote, 'open(\'test.txt\', "a")'), true);
  assert.equal(grade(qQuote, "'a'"), true);
  assert.equal(grade(qQuote, '"a"'), true);
  assert.equal(grade(qQuote, "'w'"), false);
});
test('Giữ thưởng lần đầu, luyện lại và booster',()=>{
  assert.deepEqual(lessonReward(2,2,false,false),{xp:20,gems:10,perfect:true});
  assert.deepEqual(lessonReward(1,2,false,true),{xp:10,gems:5,perfect:false});
  assert.deepEqual(lessonReward(2,2,true,false),{xp:8,gems:2,perfect:true});
  assert.equal(lessonReward(0,2,false,false).xp,0);
});
test('Ngày học dùng UTC+7',()=>assert.equal(dayOf(new Date('2026-10-05T17:01:00Z')),'2026-10-06'));
test('Tim hồi đúng 10 phút và không vượt 10',()=>{
  const now=new Date('2026-10-06T00:00:00Z'),user={hearts:8,last_heart_lost_at:new Date(now-599999)};
  recover(user,now);assert.equal(user.hearts,8);
  user.last_heart_lost_at=new Date(now-600000);recover(user,now);assert.equal(user.hearts,9);
  user.last_heart_lost_at=new Date(now-1200000);recover(user,now);assert.equal(user.hearts,10);assert.equal(user.last_heart_lost_at,null);
  const broken={hearts:6,last_heart_lost_at:null};
  recover(broken,now);assert.equal(broken.hearts,6);assert.equal(broken.last_heart_lost_at.getTime(),now.getTime());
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
test('Terminal ưu tiên Godbolt (lọc mã ANSI), dự phòng Judge0 CE rồi Wandbox khi lỗi',async()=>{
  const gbPy = await executeCode({language:'python',code:'print(input())',stdin:'Duy'},async(url,options)=>{
    assert.ok(url.includes('godbolt.org/api/compiler/python312/compile'));
    const body = JSON.parse(options.body);
    assert.equal(body.source,'print(input())');
    assert.equal(body.options.executeParameters.stdin,'Duy');
    return reply({code:0,didExecute:true,timedOut:false,stdout:[{text:'line1'},{text:'line2'}],stderr:[]});
  });
  assert.equal(gbPy.success,true);assert.equal(gbPy.stdout,'line1\nline2');assert.equal(gbPy.engine,'Godbolt Cloud Sandbox');

  const gbCompile = await executeCode({language:'c',code:'bad'},async()=>reply({
    code:-1,didExecute:false,timedOut:false,
    buildResult:{code:1,timedOut:false,stderr:[{text:'\u001b[01;31merror:\u001b[m missing semicolon'}]}
  }));
  assert.equal(gbCompile.status,'COMPILE_ERROR');assert.equal(gbCompile.stderr,'error: missing semicolon');

  const gbTimeout = await executeCode({language:'python',code:'while True: pass'},async()=>reply({timedOut:true,didExecute:false}));
  assert.equal(gbTimeout.status,'TIMEOUT');

  const utf8Code = 'print("Xin chào 🚀")';
  const expectedOut = 'Xin chào 🚀\n';
  const j0 = await executeCode({language:'python',code:utf8Code,stdin:'đầu vào'},async(url,options)=>{
    if(url.includes('godbolt.org')) return {ok:false,status:502};
    assert.ok(url.includes('ce.judge0.com'));
    assert.ok(url.includes('base64_encoded=true'));
    const body = JSON.parse(options.body);
    assert.equal(body.language_id, 71);
    assert.equal(Buffer.from(body.source_code,'base64').toString('utf8'), utf8Code);
    assert.equal(Buffer.from(body.stdin,'base64').toString('utf8'), 'đầu vào');
    return reply({status:{id:3,description:'Accepted'},stdout:Buffer.from(expectedOut,'utf8').toString('base64'),stderr:null,compile_output:null});
  });
  assert.equal(j0.success,true);assert.equal(j0.status,'COMPLETED');assert.equal(j0.stdout,expectedOut);assert.equal(j0.engine,'Judge0 Cloud Sandbox');

  const j0Compile = await executeCode({language:'c',code:'bad'},async(url)=>url.includes('godbolt.org')?{ok:false,status:502}:reply({status:{id:6,description:'Compilation Error'},compile_output:Buffer.from('lỗi cú pháp','utf8').toString('base64')}));
  assert.equal(j0Compile.status,'COMPILE_ERROR');assert.equal(j0Compile.stderr,'lỗi cú pháp');
  const j0Timeout = await executeCode({language:'python',code:'while True: pass'},async(url)=>url.includes('godbolt.org')?{ok:false,status:502}:reply({status:{id:5,description:'Time Limit Exceeded'}}));
  assert.equal(j0Timeout.status,'TIMEOUT');

  const calls=[];
  const fallback = await executeCode({language:'python',code:'print(1)'},async(url,options)=>{
    calls.push(url);
    if(url.includes('godbolt.org')) return {ok:false,status:502};
    if(url.includes('ce.judge0.com')) return {ok:false,status:503};
    const body = JSON.parse(options.body);
    if(body.compiler==='cpython-3.14.10') return reply({status:'126',compiler_error:'Error: OCI runtime error: crun: clone: Resource temporarily unavailable'});
    return reply({status:'0',program_output:'1\n'});
  });
  assert.equal(fallback.success,true);assert.equal(fallback.stdout,'1\n');assert.equal(fallback.engine,'Wandbox Cloud Sandbox');
  assert.equal(calls.length,4);
});
test('Terminal từ chối ngôn ngữ và kiểu input sai',async()=>{
  for(const value of [{language:'ruby',code:'1'},{language:'python',code:12},{language:'python',code:'1',stdin:{}},{language:'python',code:'x'.repeat(50001)}])await assert.rejects(executeCode(value),e=>e.statusCode===400);
});
test('Terminal cache ngắn hạn (bỏ qua code random/time), circuit breaker lỗi hạ tầng và cắt sớm timeout',async()=>{
  resetCompilerState();
  let t = 1_000_000;
  let calls = [];
  const opts = () => ({ useCache: true, useBreaker: true, now: () => t });

  // Cache hit cho code tất định; hết TTL sau 5 phút
  const first = await executeCode({ language: 'python', code: 'print(42)' }, async url => {
    calls.push(url);
    return reply({ code: 0, didExecute: true, timedOut: false, stdout: [{ text: '42' }], stderr: [] });
  }, opts());
  const second = await executeCode({ language: 'python', code: 'print(42)' }, async url => {
    calls.push(url);
    throw new Error('should use cache');
  }, opts());
  assert.equal(first.cached, undefined);
  assert.equal(second.cached, true);
  assert.equal(second.stdout, '42');
  assert.equal(calls.length, 1);

  t += 5 * 60 * 1000 + 1;
  await executeCode({ language: 'python', code: 'print(42)' }, async url => {
    calls.push(url);
    return reply({ code: 0, didExecute: true, timedOut: false, stdout: [{ text: '42' }], stderr: [] });
  }, opts());
  assert.equal(calls.length, 2);

  // Code có random/time không được cache
  calls = [];
  for (let i = 0; i < 2; i++) {
    await executeCode({ language: 'python', code: 'import random\nprint(random.randint(1,9))' }, async url => {
      calls.push(url);
      return reply({ code: 0, didExecute: true, timedOut: false, stdout: [{ text: String(i) }], stderr: [] });
    }, opts());
  }
  assert.equal(calls.length, 2);

  // Timeout ở Godbolt cắt sớm, KHÔNG mở circuit breaker cho Godbolt
  calls = [];
  const timeoutRes = await executeCode({ language: 'python', code: 'while True: pass' }, async url => {
    calls.push(url);
    throw Object.assign(new Error('timeout'), { name: 'TimeoutError' });
  }, opts());
  assert.equal(timeoutRes.status, 'TIMEOUT');
  assert.equal(calls.length, 1);

  // Godbolt vẫn được gọi ở lần kế tiếp; lỗi 502 mở breaker 60s
  calls = [];
  const fb1 = await executeCode({ language: 'python', code: 'print(7)' }, async url => {
    calls.push(url);
    if (url.includes('godbolt.org')) return { ok: false, status: 502 };
    return reply({ status: { id: 3, description: 'Accepted' }, stdout: Buffer.from('7\n').toString('base64') });
  }, opts());
  assert.equal(fb1.engine, 'Judge0 Cloud Sandbox');
  assert.equal(calls.length, 2);

  // Trong 60s, bỏ qua Godbolt đi thẳng sang Judge0
  calls = [];
  const fb2 = await executeCode({ language: 'python', code: 'print(8)' }, async url => {
    calls.push(url);
    return reply({ status: { id: 3, description: 'Accepted' }, stdout: Buffer.from('8\n').toString('base64') });
  }, opts());
  assert.equal(fb2.engine, 'Judge0 Cloud Sandbox');
  assert.equal(calls.length, 1);
  assert.ok(calls[0].includes('ce.judge0.com'));

  // Khi cả 3 tầng đều bị mở breaker -> vẫn bỏ qua breaker để thử lại, không tự khóa cứng
  resetCompilerState();
  await executeCode({ language: 'python', code: 'print(9)' }, async () => ({ ok: false, status: 503 }), opts());
  calls = [];
  const recover = await executeCode({ language: 'python', code: 'print(9)' }, async url => {
    calls.push(url);
    return reply({ code: 0, didExecute: true, timedOut: false, stdout: [{ text: '9' }], stderr: [] });
  }, opts());
  assert.equal(recover.success, true);
  assert.equal(recover.engine, 'Godbolt Cloud Sandbox');
  assert.equal(calls.length, 1);
  resetCompilerState();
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
test('Mua rương may mắn luôn quay thưởng phía server và bỏ qua phần thưởng giả từ client',async()=>{
  const clientXp=eventClient();
  const resXp=await applyEvent(clientXp,'u1',{...event,eventId:'12345678-1234-1234-1234-123456789099',payload:{productId:'chest',rewardType:'gems',rewardAmount:99999}},now);
  assert.ok(['xp','gems','hearts'].includes(resXp.data.rewardType));
  if(resXp.data.rewardType==='xp'){
    assert.ok(resXp.data.xpGained>=15 && resXp.data.xpGained<=60);
    assert.equal(resXp.user.xp,resXp.data.xpGained);
    assert.equal(resXp.user.gems,70);
  }else if(resXp.data.rewardType==='gems'){
    assert.ok(resXp.data.gemsGained>=20 && resXp.data.gemsGained<=50);
    assert.equal(resXp.user.gems,70+resXp.data.gemsGained);
  }else{
    assert.ok(resXp.data.heartsGained>=1 && resXp.data.heartsGained<=3);
    assert.equal(resXp.user.hearts,Math.min(10,8+resXp.data.heartsGained));
    assert.equal(resXp.user.gems,70);
  }
});
test('Output Rush chấm lại đáp án và chọn đúng mốc thưởng',()=>{
  const answers=(language,count,wrongAt=[])=>require('../data/output_rush_catalog.json').questions.filter(q=>q.language===language).slice(0,count)
    .map((q,i)=>({id:q.id,answer:wrongAt.includes(i)?q.answer+' (sai)':q.answer}));
  assert.throws(()=>validateRush({language:'python',commands:[]}));
  assert.equal(validateRush({language:'python',commands:answers('python',3)}).tier,null);
  assert.equal(validateRush({language:'python',commands:answers('python',4)}).tier.rank,1);
  assert.equal(validateRush({language:'c',commands:answers('c',12)}).tier.rank,3);
  const mixed=validateRush({language:'python',commands:answers('python',10,[2,5])});
  assert.deepEqual([mixed.correct,mixed.wrong,mixed.tier.rank],[8,2,2]);
});
test('Output Rush từ chối câu lặp, câu lạ và đáp án sau khi hết mạng',()=>{
  const [a,b,c,d]=require('../data/output_rush_catalog.json').questions.filter(q=>q.language==='python');
  const wrong=q=>({id:q.id,answer:'sai'});
  assert.throws(()=>validateRush({language:'python',commands:[{id:a.id,answer:a.answer},{id:a.id,answer:a.answer}]}));
  assert.throws(()=>validateRush({language:'python',commands:[{id:'khong_ton_tai',answer:'1'}]}));
  assert.throws(()=>validateRush({language:'c',commands:[{id:a.id,answer:a.answer}]}));
  assert.throws(()=>validateRush({language:'python',commands:[wrong(a),wrong(b),wrong(c),{id:d.id,answer:d.answer}]}));
  assert.doesNotThrow(()=>validateRush({language:'python',commands:[wrong(a),wrong(b),wrong(c)]}));
});
test('Catalog Output Rush có id duy nhất, đủ câu cho cả hai ngôn ngữ và mốc thưởng tăng dần',()=>{
  const catalog=require('../data/output_rush_catalog.json');
  assert.equal(new Set(catalog.questions.map(q=>q.id)).size,catalog.questions.length);
  for(const language of ['python','c'])assert.ok(catalog.questions.filter(q=>q.language===language).length>=48);
  assert.deepEqual(catalog.tiers.map(t=>t.rank),[1,2,3]);
  assert.ok(catalog.tiers.every((t,i,all)=>i===0||(t.minCorrect>all[i-1].minCorrect&&t.xp>all[i-1].xp)));
});

test('Bug Hunt chấm lại dòng code chọn và chọn đúng mốc thưởng',()=>{
  const commands=(language,count,wrongAt=[])=>require('../data/bug_hunt_catalog.json').questions.filter(q=>q.language===language).slice(0,count)
    .map((q,i)=>({id:q.id,selectedLine:wrongAt.includes(i)?(q.buggyLine===1?2:1):q.buggyLine}));
  assert.throws(()=>validateBugHunt({language:'python',commands:[]}));
  assert.equal(validateBugHunt({language:'python',commands:commands('python',3)}).tier,null);
  assert.equal(validateBugHunt({language:'python',commands:commands('python',4)}).tier.rank,1);
  assert.equal(validateBugHunt({language:'c',commands:commands('c',12)}).tier.rank,3);
  const mixed=validateBugHunt({language:'python',commands:commands('python',10,[2,5])});
  assert.deepEqual([mixed.correct,mixed.wrong,mixed.tier.rank],[8,2,2]);
});
test('Bug Hunt từ chối câu lặp, câu lạ, số dòng không hợp lệ và thao tác sau khi hết mạng',()=>{
  const [a,b,c,d]=require('../data/bug_hunt_catalog.json').questions.filter(q=>q.language==='python');
  const wrong=q=>({id:q.id,selectedLine:q.buggyLine===1?2:1});
  assert.throws(()=>validateBugHunt({language:'python',commands:[{id:a.id,selectedLine:a.buggyLine},{id:a.id,selectedLine:a.buggyLine}]}));
  assert.throws(()=>validateBugHunt({language:'python',commands:[{id:'khong_ton_tai',selectedLine:1}]}));
  assert.throws(()=>validateBugHunt({language:'c',commands:[{id:a.id,selectedLine:a.buggyLine}]}));
  assert.throws(()=>validateBugHunt({language:'python',commands:[{id:a.id,selectedLine:'1'}]}));
  assert.throws(()=>validateBugHunt({language:'python',commands:[wrong(a),wrong(b),wrong(c),{id:d.id,selectedLine:d.buggyLine}]}));
  assert.doesNotThrow(()=>validateBugHunt({language:'python',commands:[wrong(a),wrong(b),wrong(c)]}));
});
test('Catalog Bug Hunt có id duy nhất, đủ câu cho cả hai ngôn ngữ và mốc thưởng tăng dần',()=>{
  const catalog=require('../data/bug_hunt_catalog.json');
  assert.equal(new Set(catalog.questions.map(q=>q.id)).size,catalog.questions.length);
  for(const language of ['python','c'])assert.ok(catalog.questions.filter(q=>q.language===language).length>=48);
  assert.deepEqual(catalog.tiers.map(t=>t.rank),[1,2,3]);
  assert.ok(catalog.tiers.every((t,i,all)=>i===0||(t.minCorrect>all[i-1].minCorrect&&t.xp>all[i-1].xp)));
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
