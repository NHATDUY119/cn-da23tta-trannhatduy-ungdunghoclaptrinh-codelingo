const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM } = require('jsdom');

const publicDir = path.join(__dirname, '../public');
const html = fs.readFileSync(path.join(publicDir, 'index.html'), 'utf8');
const script = fs.readFileSync(path.join(publicDir, 'app.js'), 'utf8');
const admin = { id: 'admin-test', role: 'ADMIN', is_active: true, full_name: 'Quản trị thử nghiệm', email: 'admin@example.test' };
const fixture = () => ({ revision: 3, version: 3, chapters: [{
  id: 'py_ch1', title: 'Chương 1: Cơ bản', lessons: [{
    id: 'py_l1', title: 'Biến và phép tính', description: 'Bài học thử nghiệm', estimatedMinutes: 5,
    questions: [
      { id: 'py_q1', questionType: 'MULTIPLE_CHOICE', questionText: 'Kết quả 1 + 2?', options: ['1', '2', '3', '4'], correctAnswerIdx: 2, explanation: 'Kết quả là 3.' },
      { id: 'py_q2', questionType: 'FILL_BLANK', questionText: 'Tên hàm in kết quả?', options: ['print'], correctAnswerIdx: -1, explanation: 'Dùng print.' }
    ]
  }]
}] });
const reply = (body, status = 200) => new Response(JSON.stringify(body), { status });
const settle = () => new Promise(resolve => setImmediate(resolve));

async function createUI(t, override = () => undefined) {
  // Không tải script từ mạng, không dùng thông tin đăng nhập hoặc database thật.
  const dom = new JSDOM(html, { url: 'http://localhost/admin/', runScripts: 'dangerously', pretendToBeVisual: true });
  const w = dom.window;
  t.after(() => w.close());
  await new Promise(resolve => {
    if (w.document.readyState === 'loading') w.document.addEventListener('DOMContentLoaded', resolve, { once: true });
    else resolve();
  });
  w.HTMLDialogElement.prototype.showModal = function () { this.open = true; };
  w.HTMLDialogElement.prototype.close = function () { this.open = false; this.dispatchEvent(new w.Event('close')); };
  w.structuredClone = structuredClone;
  // Giả lập token cũ còn sót trong localStorage để kiểm tra app tự dọn khi khởi động
  w.localStorage.setItem('codelingo_admin_token', 'legacy-local-token');
  w.localStorage.setItem('codelingo_admin_user', JSON.stringify(admin));
  w.sessionStorage.setItem('codelingo_admin_token', 'isolated-ui-test-token');
  w.sessionStorage.setItem('codelingo_admin_user', JSON.stringify(admin));
  const requests = [];
  w.fetch = async (url, options = {}) => {
    requests.push({ url, ...options });
    const custom = override(url, options);
    if (custom !== undefined) return custom;
    if (url === '/api/status') return reply({ status: 'online', database: { connected: true } });
    if (url.startsWith('/api/curriculum/')) return reply(options.method === 'POST' ? { success: true, revision: 4 } : fixture());
    if (url === '/api/admin/analytics') return reply({ summary: { totalUsers: 2, averageXp: 20, totalLessonsCompleted: 3, activeMistakes: 1 } });
    if (url === '/api/admin/users') return reply({ users: [admin, { id: 'student', full_name: 'Học viên thử', email: 'student@example.test', is_active: false }] });
    if (url === '/api/auth/login') return reply({ success: true, token: 'renewed-ui-test-token', user: admin });
    if (url === '/api/ai/generate-question') return reply({ question: fixture().chapters[0].lessons[0].questions[1] });
    throw new Error('Request chưa được mô phỏng: ' + url);
  };
  const scriptElement = w.document.createElement('script');
  scriptElement.textContent = script;
  w.document.body.appendChild(scriptElement);
  w.document.dispatchEvent(new w.Event('DOMContentLoaded'));
  for (let i = 0; i < 10 && w.eval('isLoading'); i++) await settle();
  assert.equal(w.eval('isLoading'), false);
  assert.equal(w.localStorage.getItem('codelingo_admin_token'), null);
  assert.equal(w.localStorage.getItem('codelingo_admin_user'), null);
  return { w, requests, get: id => w.document.getElementById(id) };
}

test('Admin mở một câu hỏi mỗi lần; điền đáp án giữ correctAnswerIdx=-1', async t => {
  const { w, get } = await createUI(t);
  assert.equal(get('adminAppContainer').hidden, false);
  assert.equal(get('currentLessonTitle').textContent, 'Biến và phép tính');
  assert.equal(get('questionsContainer').querySelectorAll('#questionText').length, 1);
  w.selectQuestion(1);
  assert.equal(get('questionsContainer').querySelectorAll('[type=radio]').length, 0);
  get('fillAnswer').value = 'Print';
  get('fillAnswer').dispatchEvent(new w.Event('input'));
  assert.equal(w.activeQuestion().options[0], 'Print');
  assert.equal(w.activeQuestion().correctAnswerIdx, -1);
  w.validateBeforePublish();
  w.setEditorMode('preview');
  assert.match(get('questionsContainer').textContent, /Print/);
});

test('Admin tìm bài học và đánh dấu đáp án không làm mất nội dung vừa nhập', async t => {
  const { w, get } = await createUI(t);
  get('questionText').value = 'Câu hỏi vừa sửa';
  get('questionText').dispatchEvent(new w.Event('input'));
  get('answer0').checked = true;
  get('answer0').dispatchEvent(new w.Event('change'));
  assert.equal(get('questionText').value, 'Câu hỏi vừa sửa');
  assert.equal(w.activeQuestion().correctAnswerIdx, 0);
  assert.equal(get('unsavedIndicator').textContent, 'Chưa lưu');
  get('lessonSearchInput').value = 'không tồn tại';
  get('lessonSearchInput').dispatchEvent(new w.Event('input'));
  assert.equal(get('curriculumTree').querySelectorAll('.lesson-item').length, 0);
  get('lessonSearchInput').value = 'biến';
  get('lessonSearchInput').dispatchEvent(new w.Event('input'));
  assert.equal(get('curriculumTree').querySelectorAll('.lesson-item').length, 1);
});

test('Publish gửi revision; chỉnh sửa trong lúc chờ vẫn được đánh dấu chưa lưu', async t => {
  let finish;
  const { w, get, requests } = await createUI(t, (url, options) => {
    if (url.startsWith('/api/curriculum/') && options.method === 'POST') return new Promise(resolve => { finish = resolve; });
  });
  w.updateQuestionField('questionText', 'Nội dung gửi đi');
  const pending = w.saveAndPublish();
  assert.equal(get('btnPublishTop').disabled, true);
  const payload = JSON.parse(requests.find(req => req.method === 'POST').body);
  assert.equal(payload.expectedRevision, 3);
  assert.equal(payload.chapters[0].lessons[0].questions[0].questionText, 'Nội dung gửi đi');
  w.updateQuestionField('questionText', 'Nội dung mới hơn');
  finish(reply({ success: true, revision: 4 }));
  await pending;
  assert.equal(w.activeQuestion().questionText, 'Nội dung mới hơn');
  assert.equal(get('unsavedIndicator').textContent, 'Chưa lưu');
  assert.equal(get('btnPublishTop').disabled, false);
  assert.equal(w.eval('currentCurriculum.revision'), 4);
});

test('Publish bị 409 giữ nguyên bản nháp và cho lưu lại', async t => {
  const { w, get } = await createUI(t, (url, options) => {
    if (url.startsWith('/api/curriculum/') && options.method === 'POST') return reply({ error: 'Revision đã thay đổi.' }, 409);
  });
  w.updateQuestionField('questionText', 'Bản nháp cần giữ');
  await w.saveAndPublish();
  assert.equal(w.activeQuestion().questionText, 'Bản nháp cần giữ');
  assert.equal(get('unsavedIndicator').textContent, 'Chưa lưu');
  assert.equal(get('btnPublishTop').disabled, false);
  assert.match(get('toastContainer').textContent, /được giữ lại/);
});

test('Hủy chuyển ngôn ngữ giữ bài đang sửa; câu hỏi mới chưa đủ dữ liệu không được gửi', async t => {
  const { w, get, requests } = await createUI(t);
  w.updateQuestionField('questionText', 'Bản nháp Python');
  const switching = w.switchLanguage('c');
  assert.equal(get('contentModal').open, true);
  w.closeModal();
  assert.equal(await switching, false);
  assert.equal(w.eval('currentLanguage'), 'python');
  assert.equal(w.activeQuestion().questionText, 'Bản nháp Python');
  w.addNewQuestion();
  const id = w.activeQuestion().id;
  assert.ok(id.length <= 50);
  assert.equal(w.questionType(w.activeQuestion()), 'MULTIPLE_CHOICE');
  await w.saveAndPublish();
  assert.equal(requests.filter(req => req.method === 'POST').length, 0);
  assert.match(get('toastContainer').textContent, /Nhập nội dung câu hỏi/);
});

test('Nội dung HTML được hiển thị như văn bản trong form và xem trước', async t => {
  const { w, get } = await createUI(t);
  const text = '</textarea><img src=x onerror="alert(1)">';
  w.updateQuestionField('questionText', text);
  w.renderQuestions();
  assert.equal(get('questionText').value, text);
  assert.equal(get('questionsContainer').querySelector('img'), null);
  w.setEditorMode('preview');
  assert.equal(get('questionsContainer').querySelector('img'), null);
  assert.ok(get('questionsContainer').textContent.includes(text));
});

test('Học viên lọc theo trạng thái; AI điền đáp án chỉ được chèn một lần', async t => {
  const { w, get } = await createUI(t);
  w.switchMainView('analytics');
  await w.refreshStudents();
  get('studentStatusFilter').value = 'locked';
  get('studentStatusFilter').dispatchEvent(new w.Event('change'));
  assert.equal(get('studentsTableBody').children.length, 1);
  assert.match(get('studentsTableBody').textContent, /student@example.test/);
  w.switchMainView('ai');
  get('aiTopicInput').value = 'Hàm print';
  get('aiQuestionTypeSelect').value = 'FILL_BLANK';
  await w.generateAiQuestion();
  assert.equal(get('aiPreviewFooter').hidden, false);
  w.insertAiQuestionToLesson();
  const count = w.getActiveLesson().questions.length;
  assert.equal(count, 3);
  assert.equal(w.activeQuestion().correctAnswerIdx, -1);
  w.insertAiQuestionToLesson();
  assert.equal(w.getActiveLesson().questions.length, count);
});

test('Đăng nhập lại cùng ADMIN sau hết phiên giữ bản nháp chưa xuất bản', async t => {
  const { w, get } = await createUI(t);
  w.updateQuestionField('questionText', 'Bản nháp trước khi hết phiên');
  w.handleAuthExpired();
  assert.equal(get('adminLoginScreen').hidden, false);
  get('loginEmail').value = admin.email;
  get('loginPassword').value = 'isolated-test-password';
  await w.handleAdminLogin({ preventDefault() {} });
  assert.equal(get('adminAppContainer').hidden, false);
  assert.equal(w.activeQuestion().questionText, 'Bản nháp trước khi hết phiên');
  assert.equal(get('unsavedIndicator').textContent, 'Chưa lưu');
});

test('Đổi nhanh Python → C → Python bỏ phản hồi C đến muộn', async t => {
  let finishC;
  const { w, get } = await createUI(t, (url, options) => {
    if (url === '/api/curriculum/c' && !options.method) return new Promise(resolve => { finishC = resolve; });
  });
  const pendingC = w.switchLanguage('c');
  assert.equal(get('questionsContainer').inert, true);
  await w.switchLanguage('python');
  const dataC = fixture();
  dataC.chapters[0].lessons[0].title = 'Bài học C đến muộn';
  finishC(reply(dataC));
  await pendingC;
  assert.equal(w.eval('currentLanguage'), 'python');
  assert.equal(get('currentLessonTitle').textContent, 'Biến và phép tính');
  assert.equal(get('questionsContainer').inert, false);
});

test('Đăng nhập ADMIN khác sau hết phiên không nhận bản nháp của tài khoản trước', async t => {
  let nextAdmin = false;
  const { w, get } = await createUI(t, url => {
    if (nextAdmin && url === '/api/auth/login') return reply({ success: true, token: 'other-admin-token', user: { ...admin, id: 'other-admin' } });
  });
  w.updateQuestionField('questionText', 'Nội dung riêng của ADMIN trước');
  w.handleAuthExpired();
  nextAdmin = true;
  get('loginEmail').value = 'other@example.test';
  get('loginPassword').value = 'isolated-test-password';
  await w.handleAdminLogin({ preventDefault() {} });
  for (let i = 0; i < 10 && w.eval('isLoading'); i++) await settle();
  assert.equal(w.activeQuestion().questionText, 'Kết quả 1 + 2?');
  assert.equal(get('unsavedIndicator').textContent, 'Đã lưu');
});

test('Form mới chấp nhận giáo trình Python/C đang có trong APK', async t => {
  const { w } = await createUI(t, (url, options) => {
    if (url.startsWith('/api/curriculum/') && !options.method) {
      const language = url.split('/').at(-1);
      const chapters = JSON.parse(fs.readFileSync(path.join(__dirname, `../../app/src/main/assets/lessons/${language}_lessons.json`), 'utf8'));
      return reply({ revision: 3, version: 3, chapters });
    }
  });
  w.validateBeforePublish();
  await w.switchLanguage('c');
  w.validateBeforePublish();
});

test('Admin tạo câu hỏi AI từ dán văn bản và gửi sourceText lên API', async t => {
  const { w, get, requests } = await createUI(t);
  w.switchMainView('ai');
  w.switchAiSourceMode('text');
  assert.equal(get('aiModeTopicBox').hidden, true);
  assert.equal(get('aiModeTextBox').hidden, false);

  get('aiSourceTextInput').value = 'Python là ngôn ngữ thông dịch cấp cao, tạo bởi Guido van Rossum năm 1991.';
  w.updateAiTextCharCount();
  assert.match(get('aiTextCharCount').textContent, /\d+ ký tự/);

  get('aiExtraTopicInput').value = 'Lịch sử Python';
  await w.generateAiQuestion();

  const aiReq = requests.find(r => r.url === '/api/ai/generate-question');
  assert.ok(aiReq, 'Phải có request tới /api/ai/generate-question');
  const body = JSON.parse(aiReq.body);
  assert.equal(body.topic, 'Lịch sử Python');
  assert.equal(body.sourceText, 'Python là ngôn ngữ thông dịch cấp cao, tạo bởi Guido van Rossum năm 1991.');
  assert.equal(body.sourceName, 'Văn bản tài liệu Admin dán');
  assert.equal(get('aiPreviewFooter').hidden, false);
});

test('Admin xem trước và chèn câu hỏi AI hiển thị mục Nguồn tham khảo không trùng lặp', async t => {
  const { w, get } = await createUI(t, (url) => {
    if (url === '/api/ai/generate-question') {
      return reply({
        success: true,
        question: {
          questionText: 'Hàm print() dùng để làm gì?',
          codeSnippet: 'print("Hi")',
          questionType: 'MULTIPLE_CHOICE',
          options: ['Xuất dữ liệu', 'Nhập dữ liệu', 'Tạo vòng lặp', 'Khai báo hàm'],
          correctAnswerIdx: 0,
          explanation: 'Hàm print() xuất giá trị ra màn hình.\n\n📚 Nguồn tham khảo:\n• Python Docs — Built-in Functions (https://docs.python.org/3/library/functions.html)',
          sources: [
            {
              title: 'Python Docs — Built-in Functions',
              detail: 'Đặc tả hàm print() trong thư viện chuẩn',
              url: 'https://docs.python.org/3/library/functions.html',
              type: 'OFFICIAL_DOC'
            },
            {
              title: 'Python Tutorial — Input and Output',
              detail: 'Hướng dẫn định dạng và xuất dữ liệu chuẩn',
              url: 'https://docs.python.org/3/tutorial/inputoutput.html',
              type: 'OFFICIAL_DOC'
            }
          ]
        }
      });
    }
  });

  w.switchMainView('ai');
  get('aiTopicInput').value = 'Hàm print';
  await w.generateAiQuestion();

  const previewHtml = get('aiPreviewContent').innerHTML;
  assert.match(previewHtml, /class="preview-sources"/);
  assert.match(previewHtml, /Python Docs — Built-in Functions/);
  assert.match(previewHtml, /href="https:\/\/docs\.python\.org\/3\/library\/functions\.html"/);
  assert.match(previewHtml, /Python Tutorial — Input and Output/);
  // Không lặp lại dòng "📚 Nguồn tham khảo:" trong khối giải thích khi đã hiển thị thẻ nguồn riêng
  const expText = get('aiPreviewContent').querySelector('.preview-explanation p')?.textContent || '';
  assert.doesNotMatch(expText, /📚 Nguồn tham khảo/);

  w.insertAiQuestionToLesson(false);
  w.setEditorMode('edit');
  const editorHtml = get('questionsContainer').innerHTML;
  assert.match(editorHtml, /class="editor-sources-box"/);
});

test('Admin chọn số lượng câu hỏi và thêm tất cả bộ câu hỏi AI vào bài học', async t => {
  const { w, get, requests } = await createUI(t, (url, options) => {
    if (url === '/api/ai/generate-question') {
      const qTemplate = fixture().chapters[0].lessons[0].questions[1];
      const q1 = { ...qTemplate, questionText: 'Câu hỏi AI số 1' };
      const q2 = { ...qTemplate, questionText: 'Câu hỏi AI số 2' };
      const q3 = { ...qTemplate, questionText: 'Câu hỏi AI số 3' };
      return reply({
        success: true,
        question: q1,
        questions: [q1, q2, q3]
      });
    }
  });

  w.switchMainView('ai');
  get('aiCountSelect').value = '3';
  get('aiTopicInput').value = 'Xử lý chuỗi trong Python';
  await w.generateAiQuestion();

  const aiReq = requests.find(r => r.url === '/api/ai/generate-question');
  assert.ok(aiReq);
  assert.equal(JSON.parse(aiReq.body).count, 3);

  assert.equal(get('aiBatchNav').hidden, false);
  assert.match(get('previewStatusBadge').textContent, /Câu 1\/3/);

  // Chuyển sang xem câu 2
  w.selectAiPreviewIndex(1);
  assert.match(get('previewStatusBadge').textContent, /Câu 2\/3/);
  assert.match(get('aiPreviewContent').textContent, /Câu hỏi AI số 2/);

  // Thêm tất cả 3 câu vào bài học
  const initialCount = w.getActiveLesson().questions.length;
  w.insertAiQuestionToLesson(true);
  const newCount = w.getActiveLesson().questions.length;
  assert.equal(newCount, initialCount + 3);
});

test('Admin nhân bản/di chuyển câu hỏi và lọc tài khoản theo vai trò', async t => {
  const { w, get } = await createUI(t);
  assert.equal(w.getActiveLesson().questions.length, 2);
  assert.equal(w.activeQuestion().id, 'py_q1');

  w.duplicateQuestion();
  assert.equal(w.getActiveLesson().questions.length, 3);
  assert.equal(w.eval('selectedQuestionIndex'), 1);

  w.moveQuestion(-1);
  assert.equal(w.eval('selectedQuestionIndex'), 0);

  w.switchMainView('analytics');
  await w.refreshStudents();
  get('studentRoleFilter').value = 'STUDENT';
  get('studentRoleFilter').dispatchEvent(new w.Event('change'));
  assert.equal(get('studentsTableBody').children.length, 1);
  assert.match(get('studentsTableBody').textContent, /student@example\.test/);
});

test('Điều hướng câu hỏi hỗ trợ chế độ Ô số gọn, Danh sách đầy đủ và lọc tìm câu hỏi', async t => {
  const { w, get } = await createUI(t);
  const nav = get('questionNavBody');
  assert.ok(nav.classList.contains('question-nav-grid'));
  assert.equal(nav.querySelectorAll('.question-grid-item').length, 2);

  // Sửa tiêu đề ở chế độ Ô số không lỗi DOM
  get('questionText').value = 'Tiêu đề mới khi ở lưới';
  get('questionText').dispatchEvent(new w.Event('input'));
  assert.match(nav.querySelector('button.active').title, /Tiêu đề mới khi ở lưới/);

  // Chuyển sang chế độ Danh sách để xem tiêu đề dài đầy đủ
  w.setQuestionListMode('list');
  assert.ok(nav.classList.contains('question-nav-list'));
  assert.equal(nav.querySelectorAll('.question-list-item .question-label').length, 2);
  assert.equal(nav.querySelector('.question-list-item.active .question-label').textContent, 'Tiêu đề mới khi ở lưới');

  // Lọc theo từ khóa hoặc số thứ tự mà không thay thế thanh tìm kiếm
  const search = get('questionSearchInput');
  search.value = 'print';
  search.dispatchEvent(new w.Event('input'));
  assert.equal(nav.querySelectorAll('.question-list-item').length, 1);
  assert.equal(nav.querySelector('.question-list-item .question-number').textContent, '2');
  assert.equal(get('questionSearchInput'), search);
});

test('Soạn AI tự chia lô 5 câu khi tạo > 5 câu, gửi excludeQuestions và giữ lại câu nếu lô sau lỗi', async t => {
  let seq = 0;
  const { w, get, requests } = await createUI(t, (url, options) => {
    if (url === '/api/ai/generate-question') {
      const body = JSON.parse(options.body);
      const batch = Array.from({ length: body.count }, () => {
        seq++;
        return {
          ...fixture().chapters[0].lessons[0].questions[0],
          questionText: `Câu AI ${seq}`
        };
      });
      return reply({ success: true, question: batch[0], questions: batch });
    }
  });
  w.switchMainView('ai');
  w.setAiCount(12);
  get('aiTopicInput').value = 'Vòng lặp Python';
  await w.generateAiQuestion();

  const aiReqs = requests.filter(r => r.url === '/api/ai/generate-question').map(r => JSON.parse(r.body));
  assert.deepEqual(aiReqs.map(r => r.count), [5, 5, 2]);
  assert.deepEqual(aiReqs[0].excludeQuestions, []);
  assert.equal(aiReqs[1].excludeQuestions.length, 5);
  assert.equal(aiReqs[2].excludeQuestions.length, 10);
  assert.equal(w.eval('currentAiGeneratedQuestions.length'), 12);
  assert.equal(get('btnAppendAi').hidden, false);
  assert.match(get('btnInsertAllAi').textContent, /12 câu/);

  // Mô phỏng lô lỗi khi bấm Tạo thêm: vẫn giữ nguyên 12 câu cũ
  let failedOnce = false;
  const origFetch = w.fetch;
  w.fetch = async (url, options) => {
    if (url === '/api/ai/generate-question' && !failedOnce) {
      failedOnce = true;
      return reply({ error: 'Quá tải tạm thời' }, 503);
    }
    return origFetch(url, options);
  };
  w.setAiCount(2);
  await w.generateAiQuestion(null, true);
  assert.equal(w.eval('currentAiGeneratedQuestions.length'), 12);
  assert.match(get('toastContainer').textContent, /Giữ lại|giữ lại/i);
});

test('Soạn AI chặn nhập vượt 20 câu và hỗ trợ ma trận phối hợp (Dạng & Độ khó)', async t => {
  const { w, get, requests } = await createUI(t, (url, options) => {
    if (url === '/api/ai/generate-question') {
      const body = JSON.parse(options.body);
      const base = body.questionType === 'FILL_BLANK'
        ? fixture().chapters[0].lessons[0].questions[1]
        : fixture().chapters[0].lessons[0].questions[0];
      const questions = Array.from({ length: body.count }, (_, idx) => ({
        ...base,
        questionText: `${body.difficulty} ${body.questionType} #${idx + 1}`
      }));
      return reply({ success: true, question: questions[0], questions });
    }
  });
  w.switchMainView('ai');
  get('aiTopicInput').value = 'Biến trong Python';

  // Nhập 60 bị chặn ngay về 20 và hiện nhắc nhở
  get('aiCountSelect').value = '60';
  w.handleAiCountInput(get('aiCountSelect'));
  assert.equal(get('aiCountSelect').value, '20');
  assert.equal(get('aiCountHint').hidden, false);
  assert.match(get('aiCountHint').textContent, /20 câu/);

  // Chuyển sang ma trận Phối hợp (Dạng & Độ khó)
  w.switchAiPlanMode('matrix');
  assert.equal(get('aiQuickPlanBox').hidden, true);
  assert.equal(get('aiMatrixPlanBox').hidden, false);

  get('aiMixEasyMc').value = '1';
  get('aiMixEasyFill').value = '0';
  get('aiMixMedMc').value = '2';
  get('aiMixMedFill').value = '1';
  get('aiMixHardMc').value = '0';
  get('aiMixHardFill').value = '2';
  w.updateAiMatrixSummary();
  assert.match(get('aiMatrixSummary').textContent, /Tổng: 6 câu \(3 trắc nghiệm · 3 điền đáp án\) · 4 lô/);

  await w.generateAiQuestion();
  const aiReqs = requests.filter(r => r.url === '/api/ai/generate-question').map(r => JSON.parse(r.body));
  assert.deepEqual(
    aiReqs.map(r => [r.difficulty, r.questionType, r.count]),
    [
      ['Dễ', 'MULTIPLE_CHOICE', 1],
      ['Trung bình', 'MULTIPLE_CHOICE', 2],
      ['Trung bình', 'FILL_BLANK', 1],
      ['Khó', 'FILL_BLANK', 2]
    ]
  );
  assert.equal(w.eval('currentAiGeneratedQuestions.length'), 6);

  // Cộng dồn thêm 1 câu Nâng cao Trắc nghiệm
  get('aiMixEasyMc').value = '0';
  get('aiMixMedMc').value = '0';
  get('aiMixMedFill').value = '0';
  get('aiMixHardMc').value = '1';
  get('aiMixHardFill').value = '0';
  await w.generateAiQuestion(null, true);
  assert.equal(w.eval('currentAiGeneratedQuestions.length'), 7);
  assert.match(get('btnInsertAllAi').textContent, /7 câu/);

  // Chỉnh sửa trực tiếp câu hỏi AI ngay trong bước duyệt
  w.setAiPreviewMode('edit');
  assert.ok(get('aiEditQuestionText'));
  get('aiEditQuestionText').value = 'Nội dung câu hỏi đã sửa tay';
  get('aiEditQuestionText').dispatchEvent(new w.Event('input'));
  w.setAiPreviewMode('preview');
  assert.match(get('aiPreviewContent').textContent, /Nội dung câu hỏi đã sửa tay/);
});

test('Nhập JSON hàng loạt cho Giáo trình kiểm tra lỗi từng câu và thêm câu hợp lệ', async t => {
  const { w, get } = await createUI(t);
  const initialCount = w.getActiveLesson().questions.length;
  w.openJsonImportModal('curriculum');
  get('jsonImportTextarea').value = JSON.stringify([
    {
      questionType: 'MULTIPLE_CHOICE',
      questionText: 'Câu JSON trắc nghiệm',
      options: ['A', 'B', 'C', 'D'],
      correctAnswerIdx: 1,
      explanation: 'Đáp án B'
    },
    {
      questionType: 'FILL_BLANK',
      questionText: 'Câu JSON điền từ',
      options: ['len'],
      correctAnswerIdx: -1
    },
    {
      questionType: 'MULTIPLE_CHOICE',
      questionText: 'Câu lỗi đáp án',
      options: ['A', ''],
      correctAnswerIdx: 0
    }
  ]);
  w.previewJsonImport();
  assert.match(get('jsonImportSummary').textContent, /Hợp lệ: 2 \/ 3/);
  assert.equal(get('jsonImportErrors').hidden, false);
  assert.equal(get('btnCommitJsonImport').disabled, false);

  w.commitJsonImport();
  assert.equal(w.getActiveLesson().questions.length, initialCount + 2);
  assert.equal(get('unsavedIndicator').textContent, 'Chưa lưu');
});

test('Trò chơi trực tuyến hỗ trợ Nhập JSON và Tạo bằng AI chia lô <=5 câu', async t => {
  const { w, get, requests } = await createUI(t, (url, options) => {
    if (url.startsWith('/api/admin/games/catalog')) {
      return reply({
        success: true,
        data: {
          gameType: 'rush',
          language: 'python',
          revision: 1,
          roundSeconds: 75,
          maxLives: 3,
          maxAnswers: 30,
          tiers: [{ rank: 1, label: 'Đồng', minCorrect: 4, xp: 10, gems: 2 }],
          questions: [
            { id: 'py_1', language: 'python', level: 1, code: 'print(1)', answer: '1', wrongAnswers: ['0', '2', '3'], explanation: '' }
          ]
        }
      });
    }
    if (url === '/api/ai/generate-game-questions') {
      const body = JSON.parse(options.body);
      const questions = Array.from({ length: body.count }, (_, idx) => ({
        id: `py_ai_${Date.now()}_${idx}`,
        language: 'python',
        level: body.level,
        code: `print(${idx + 10})`,
        answer: String(idx + 10),
        wrongAnswers: ['1', '2', '3'],
        explanation: ''
      }));
      return reply({ success: true, questions, skippedCount: 0 });
    }
  });

  w.switchMainView('games');
  for (let i = 0; i < 10 && !w.eval('currentGameCatalog'); i++) await settle();

  // Nhập JSON: 1 câu hợp lệ, 1 câu trùng đáp án sai bị lọc
  w.openJsonImportModal('game');
  get('jsonImportTextarea').value = JSON.stringify([
    { level: 1, code: 'print(9)', answer: '9', wrongAnswers: ['8', '7', '6'], explanation: '' },
    { level: 1, code: 'print(2)', answer: '2', wrongAnswers: ['2', '3', '4'], explanation: '' }
  ]);
  w.previewJsonImport();
  assert.match(get('jsonImportSummary').textContent, /Hợp lệ: 1 \/ 2/);
  w.commitJsonImport();
  assert.equal(w.eval('currentGameCatalog.questions.length'), 2);

  // Tạo bằng AI 7 câu -> chia lô [5, 2]
  w.openGameAiModal();
  get('gameAiTopic').value = 'Phép tính số nguyên';
  get('gameAiCount').value = '7';
  await w.generateGameAiQuestions();
  const gameAiReqs = requests.filter(r => r.url === '/api/ai/generate-game-questions').map(r => JSON.parse(r.body));
  assert.deepEqual(gameAiReqs.map(r => r.count), [5, 2]);
  assert.equal(get('btnCommitGameAi').hidden, false);

  w.commitGameAiQuestions();
  assert.equal(w.eval('currentGameCatalog.questions.length'), 9);
  assert.match(get('btnPublishGameOta').textContent, /Chưa lưu/);
});

test('Form đăng nhập admin hỗ trợ nút hiện/ẩn mật khẩu và reset sau khi đăng nhập', async t => {
  const { w, get } = await createUI(t);
  const input = get('loginPassword');
  const btn = get('btnTogglePassword');
  assert.equal(input.type, 'password');
  assert.equal(btn.getAttribute('aria-pressed'), 'false');

  btn.click();
  assert.equal(input.type, 'text');
  assert.equal(btn.getAttribute('aria-pressed'), 'true');
  assert.equal(btn.getAttribute('aria-label'), 'Ẩn mật khẩu');
  assert.equal(btn.querySelector('.eye-open').hidden, true);
  assert.equal(btn.querySelector('.eye-closed').hidden, false);

  btn.click();
  assert.equal(input.type, 'password');
  assert.equal(btn.getAttribute('aria-pressed'), 'false');
  assert.equal(btn.querySelector('.eye-open').hidden, false);
  assert.equal(btn.querySelector('.eye-closed').hidden, true);

  btn.click();
  assert.equal(input.type, 'text');
  w.resetPasswordVisibility();
  assert.equal(input.type, 'password');
  assert.equal(btn.getAttribute('aria-pressed'), 'false');
});




