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

function loadAiRouterWithMocks(mockFetch, geminiKey = 'fake-gemini-key') {
  const filename = path.join(__dirname, '..', 'routes/aiRoutes.js');
  const mod = { exports: {} };
  const realRequire = createRequire(filename);
  const db = { query: async () => ({ rows: [{ id: 'admin1', role: 'ADMIN', is_active: true }] }) };
  const middleware = load('middleware/authMiddleware.js', { '../config': { jwtSecret: secret }, '../db': db });
  const mocks = {
    '../config': { geminiKey },
    '../middleware/authMiddleware': middleware,
    dotenv: { config: () => ({}) }
  };
  vm.runInNewContext(fs.readFileSync(filename, 'utf8'), {
    module: mod,
    __dirname: path.dirname(filename),
    fetch: mockFetch,
    AbortSignal,
    console: { log: () => {}, warn: () => {}, error: () => {} },
    process,
    require: id => id in mocks ? mocks[id] : realRequire(id)
  });
  return mod.exports;
}

test('POST /api/ai/generate-question luôn trả về nguồn tham khảo hợp lệ cả khi tạo theo chủ đề hoặc file tài liệu', async () => {
  let geminiResponseJson = '';
  const mockFetch = async () => ({
    ok: true,
    status: 200,
    json: async () => ({
      candidates: [{ content: { parts: [{ text: geminiResponseJson }] } }]
    })
  });

  const app = express();
  app.use(express.json());
  app.use('/api/ai', loadAiRouterWithMocks(mockFetch));
  const server = app.listen(0, '127.0.0.1');
  await new Promise(resolve => server.once('listening', resolve));
  const base = 'http://127.0.0.1:' + server.address().port;
  const adminToken = jwt.sign({ id: 'admin1', role: 'ADMIN' }, secret, { algorithm: 'HS256' });

  try {
    // 1. Trường hợp tạo theo chủ đề mà Gemini không trả mảng sources -> server tự động bổ sung nguồn đúng chủ đề
    geminiResponseJson = JSON.stringify({
      questionText: 'Vòng lặp for với range(3) trong Python in ra giá trị nào?',
      codeSnippet: 'for i in range(3): print(i)',
      questionType: 'MULTIPLE_CHOICE',
      options: ['0 1 2', '1 2 3', '0 1 2 3', 'Lỗi cú pháp'],
      correctAnswerIdx: 0,
      explanation: 'Hàm range(3) sinh dãy số từ 0 đến 2.',
      starterCode: '',
      testCases: []
    });

    const topicRes = await fetch(base + '/api/ai/generate-question', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: 'Bearer ' + adminToken },
      body: JSON.stringify({ language: 'Python', topic: 'Vòng lặp For', count: 1 })
    });
    assert.equal(topicRes.status, 200);
    const topicData = await topicRes.json();
    assert.ok(Array.isArray(topicData.question.sources) && topicData.question.sources.length >= 1);
    assert.ok(topicData.question.sources.some(s => s.url.includes('docs.python.org/3/tutorial/controlflow.html')));
    assert.ok(topicData.question.sources.every(s => !/codelingo/i.test(s.title)));
    assert.match(topicData.question.explanation, /Nguồn tham khảo/);

    // 2. Trường hợp tạo nhiều câu từ file/văn bản nguồn có URL không hợp lệ cần loại bỏ XSS
    geminiResponseJson = JSON.stringify([
      {
        questionText: 'Con trỏ NULL trong C dùng để làm gì?',
        codeSnippet: 'int *p = NULL;',
        questionType: 'MULTIPLE_CHOICE',
        options: ['Đánh dấu chưa trỏ vùng nhớ hợp lệ', 'Tăng địa chỉ', 'Ép kiểu int', 'Giải phóng RAM'],
        correctAnswerIdx: 0,
        explanation: 'Con trỏ NULL giúp tránh trỏ vùng nhớ rác.',
        sources: [{ title: 'Link lỗi', detail: 'Không hợp lệ', url: 'javascript:alert(1)' }],
        starterCode: '',
        testCases: []
      },
      {
        questionText: 'Hàm free() trong C thuộc thư viện nào?',
        codeSnippet: 'free(ptr);',
        questionType: 'MULTIPLE_CHOICE',
        options: ['stdlib.h', 'stdio.h', 'string.h', 'math.h'],
        correctAnswerIdx: 0,
        explanation: 'Hàm free() khai báo trong stdlib.h.',
        sources: [{ title: 'Slide Con trỏ C', detail: 'Mục 2.1 Quản lý bộ nhớ', url: '' }],
        starterCode: '',
        testCases: []
      }
    ]);

    const fileRes = await fetch(base + '/api/ai/generate-question', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: 'Bearer ' + adminToken },
      body: JSON.stringify({
        language: 'C',
        topic: 'Con trỏ & bộ nhớ động',
        sourceText: '# Quản lý bộ nhớ C\nCon trỏ NULL và hàm free() trong stdlib.h',
        sourceName: 'bai_giang_c_contro.md',
        count: 2,
        questionType: 'MULTIPLE_CHOICE'
      })
    });
    assert.equal(fileRes.status, 200);
    const fileData = await fileRes.json();
    assert.equal(fileData.questions.length, 2);
    for (const q of fileData.questions) {
      assert.ok(Array.isArray(q.sources) && q.sources.length >= 1);
      assert.ok(q.sources.every(s => !String(s.url || '').startsWith('javascript:')));
      assert.match(q.explanation, /Nguồn tham khảo/);
    }
    assert.ok(fileData.questions[0].sources.some(s => s.title.includes('bai_giang_c_contro.md')));
  } finally {
    await new Promise(resolve => server.close(resolve));
  }
});

test('POST /api/ai/explain luôn đính kèm nguồn tham khảo có URL hợp lệ trong tutorResponse và sources', async () => {
  const mockFetch = async () => ({
    ok: true,
    status: 200,
    json: async () => ({
      candidates: [{
        content: {
          parts: [{
            text: '**Đáp án đúng:** `printf("%d", x);` dùng để in số nguyên trong C.\n\nPro Tip: Luôn khớp format specifier với kiểu biến.'
          }]
        }
      }]
    })
  });

  const app = express();
  app.use(express.json());
  app.use('/api/ai', loadAiRouterWithMocks(mockFetch));
  const server = app.listen(0, '127.0.0.1');
  await new Promise(resolve => server.once('listening', resolve));
  const base = 'http://127.0.0.1:' + server.address().port;

  try {
    const res = await fetch(base + '/api/ai/explain', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        questionText: 'Lệnh nào in số nguyên x trong C?',
        codeSnippet: 'int x = 10;\nprintf("%d", x);',
        correctAnswer: 'printf("%d", x);',
        language: 'C'
      })
    });
    assert.equal(res.status, 200);
    const data = await res.json();
    assert.equal(data.success, true);
    assert.match(data.tutorResponse, /Nguồn tham khảo & kiểm chứng/);
    assert.match(data.tutorResponse, /https:\/\/en\.cppreference\.com\/w\/c\/io/);
    assert.ok(Array.isArray(data.sources) && data.sources.length >= 1);
    assert.ok(data.sources.some(s => s.url === 'https://en.cppreference.com/w/c/io'));
    assert.ok(data.sources.every(s => !/codelingo/i.test(s.title)));
  } finally {
    await new Promise(resolve => server.close(resolve));
  }
});

test('GET /api/leaderboard loại tài khoản ADMIN khỏi truy vấn xếp hạng', async () => {
  let capturedSql = '';
  let capturedParams = [];
  const leaderboardRouter = load('routes/leaderboardRoutes.js', {
    '../db': {
      query: async (sql, params) => {
        capturedSql = sql;
        capturedParams = params;
        return { rows: [{ userId: 'sv1', displayName: 'Minh', xp: 300, streak: 2, rank: 1 }] };
      }
    }
  });
  const app = express();
  app.use('/api/leaderboard', leaderboardRouter);
  const server = app.listen(0, '127.0.0.1');
  await new Promise(resolve => server.once('listening', resolve));
  const base = 'http://127.0.0.1:' + server.address().port;

  try {
    const res = await fetch(base + '/api/leaderboard?limit=25');
    assert.equal(res.status, 200);
    const data = await res.json();
    assert.equal(data.success, true);
    assert.equal(data.leaderboard.length, 1);
    assert.match(capturedSql, /<> 'ADMIN'/);
    assert.equal(capturedParams.length, 1);
    assert.equal(capturedParams[0], 25);
  } finally {
    await new Promise(resolve => server.close(resolve));
  }
});

test('POST /api/ai/generate-game-questions chặn non-ADMIN, validate đầu vào và lọc câu hợp lệ', async () => {
  let role = 'STUDENT';
  const db = { query: async () => ({ rows: [{ id: 'u1', role, is_active: true }] }) };
  const middleware = load('middleware/authMiddleware.js', { '../config': { jwtSecret: secret }, '../db': db });
  const mockFetch = async () => ({
    ok: true,
    status: 200,
    json: async () => ({
      candidates: [{
        finishReason: 'STOP',
        content: {
          parts: [{
            text: JSON.stringify([
              { code: 'print(2+3)', answer: '5', wrongAnswers: ['4', '6', '23'], level: 1, explanation: '2 + 3 = 5' },
              { code: 'print(1)', answer: '1', wrongAnswers: ['1', '2', '3'], level: 1, explanation: 'trùng đáp án phải bị lọc' }
            ])
          }]
        }
      }]
    })
  });
  const aiRouter = loadAiRouterWithMocks(mockFetch);
  const authGuardApp = express();
  authGuardApp.use(express.json());
  authGuardApp.post('/api/ai/generate-game-questions', middleware.verifyToken, middleware.requireRole('ADMIN'), (req, res, next) => next());
  authGuardApp.use('/api/ai', aiRouter);
  const server = authGuardApp.listen(0, '127.0.0.1');
  await new Promise(resolve => server.once('listening', resolve));
  const base = 'http://127.0.0.1:' + server.address().port;
  const studentToken = jwt.sign({ id: 'u1', role: 'STUDENT' }, secret, { algorithm: 'HS256' });
  const adminToken = jwt.sign({ id: 'u1', role: 'ADMIN' }, secret, { algorithm: 'HS256' });

  try {
    assert.equal((await fetch(base + '/api/ai/generate-game-questions', { method: 'POST' })).status, 401);
    assert.equal((await fetch(base + '/api/ai/generate-game-questions', {
      method: 'POST',
      headers: { Authorization: 'Bearer ' + studentToken, 'Content-Type': 'application/json' },
      body: JSON.stringify({ gameType: 'rush', language: 'python', count: 2 })
    })).status, 403);

    role = 'ADMIN';
    assert.equal((await fetch(base + '/api/ai/generate-game-questions', {
      method: 'POST',
      headers: { Authorization: 'Bearer ' + adminToken, 'Content-Type': 'application/json' },
      body: JSON.stringify({ gameType: 'chess', language: 'python', count: 2 })
    })).status, 400);

    const res = await fetch(base + '/api/ai/generate-game-questions', {
      method: 'POST',
      headers: { Authorization: 'Bearer ' + adminToken, 'Content-Type': 'application/json' },
      body: JSON.stringify({ gameType: 'rush', language: 'python', topic: 'Phép cộng', count: 2 })
    });
    assert.equal(res.status, 200);
    const data = await res.json();
    assert.equal(data.success, true);
    assert.equal(data.questions.length, 1);
    assert.equal(data.skippedCount, 1);
    assert.equal(data.questions[0].answer, '5');
  } finally {
    await new Promise(resolve => server.close(resolve));
  }
});
