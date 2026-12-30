// REST API hiện có; bản nháp chỉ được xuất bản khi người dùng lưu.
const $ = id => document.getElementById(id);
const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, char => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char]));
const formatNumber = value => Number(value || 0).toLocaleString('vi-VN');
let currentLanguage = 'python', currentCurriculum = {chapters:[]};
let selectedChapterId = null, selectedLessonId = null, selectedQuestionIndex = 0;
let editorMode = 'edit', questionListMode = 'grid', questionSearchQuery = '', hasUnsavedChanges = false, mutationVersion = 0;
let isPublishing = false, isLoading = false, loadedLanguage = null, loadGeneration = 0;
let allStudentsList = [], currentAiGeneratedQuestion = null, generatedLanguage = null, aiGeneration = 0;
let currentAiSourceMode = 'topic', currentAiFileContent = '', currentAiFileName = '';
let currentAiPlanMode = 'quick', aiPreviewMode = 'preview';
let currentAiGeneratedQuestions = [], currentAiPreviewIndex = 0;
let isAiGenerating = false, aiAbortRequested = false;
const MAX_AI_BATCH_SIZE = 5, MAX_AI_TOTAL_PER_RUN = 20, MAX_AI_DRAFT_QUESTIONS = 50;
const collapsedChapters = new Set();
// Dọn token cũ từng lưu ở localStorage (chuyển sang sessionStorage để tự đăng xuất khi đóng tab/trình duyệt)
try {
  localStorage.removeItem('codelingo_admin_token');
  localStorage.removeItem('codelingo_admin_user');
} catch {}
let adminToken = sessionStorage.getItem('codelingo_admin_token'), adminUser;
try { adminUser = JSON.parse(sessionStorage.getItem('codelingo_admin_user') || 'null'); } catch { adminUser = null; }
let draftOwner = adminUser?.id;

document.addEventListener('DOMContentLoaded', () => {
  applyTheme(localStorage.getItem('codelingo_theme') || 'light');
  applySidebarState(localStorage.getItem('codelingo_sidebar_collapsed') === '1');
  resetEditorView(); checkAdminAuth(); fetchServerStatus();
  window.addEventListener('beforeunload', event => {
    if (hasUnsavedChanges || isPublishing || hasGameUnsavedChanges) { event.preventDefault(); event.returnValue = ''; }
  });
  document.addEventListener('keydown', event => {
    if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 's') {
      event.preventDefault();
      if (!adminToken) return;
      if (!$('viewGames').hidden && hasGameUnsavedChanges) publishGameOta();
      else if (!$('viewCurriculum').hidden && hasUnsavedChanges) saveAndPublish();
    }
  });
});
async function apiRequest(url, options = {}) {
  const token = adminToken;
  const response = await fetch(url, {...options,headers:{'Content-Type':'application/json',...(token ? {Authorization:`Bearer ${token}`} : {}),...options.headers}});
  if (token !== adminToken) throw new Error('Phiên làm việc đã thay đổi.');
  let data;
  try { data = await response.json(); } catch { data = null; }
  if (response.status === 401 || (response.status === 403 && /đăng nhập|quyền|ADMIN|khóa/i.test(data?.error || ''))) {
    handleAuthExpired(); throw new Error(data?.error || 'Phiên đăng nhập không còn quyền truy cập. Vui lòng đăng nhập lại.');
  }
  if (!data) throw new Error('Máy chủ trả về dữ liệu không hợp lệ.');
  if (token !== adminToken) throw new Error('Phiên làm việc đã thay đổi.');
  if (!response.ok || data.success === false) throw Object.assign(new Error(data.error || 'Không thể thực hiện thao tác.'), {status:response.status});
  return data;
}
function checkAdminAuth() {
  const authenticated = Boolean(adminToken && adminUser?.role === 'ADMIN');
  $('adminLoginScreen').hidden = authenticated; $('adminAppContainer').hidden = !authenticated;
  if (authenticated) {
    $('adminUserFullName').textContent = adminUser.full_name || adminUser.email;
    $('adminAvatar').textContent = initials(adminUser.full_name || adminUser.email);
    if (loadedLanguage !== currentLanguage) loadCurriculum(currentLanguage);
  }
}
async function handleAdminLogin(event) {
  event.preventDefault(); const button = $('btnLoginSubmit');
  button.disabled = true; button.textContent = 'Đang đăng nhập…'; $('loginErrorBox').hidden = true;
  try {
    const response = await fetch('/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email:$('loginEmail').value.trim(),password:$('loginPassword').value})});
    const data = await response.json();
    if (!response.ok || !data.success) throw new Error(data.error || 'Email hoặc mật khẩu không đúng.');
    if (data.user?.role !== 'ADMIN') throw new Error('Tài khoản này chưa được cấp quyền ADMIN.');
    if (draftOwner !== data.user.id) clearWorkspace();
    draftOwner = data.user.id; adminToken = data.token; adminUser = data.user;
    sessionStorage.setItem('codelingo_admin_token',adminToken); sessionStorage.setItem('codelingo_admin_user',JSON.stringify(adminUser));
    $('loginPassword').value = ''; resetPasswordVisibility(); checkAdminAuth();
  } catch (error) { $('loginErrorBox').textContent = error.message; $('loginErrorBox').hidden = false; }
  finally { button.disabled = false; button.textContent = 'Đăng nhập'; }
}
function clearWorkspace() {
  currentCurriculum = {chapters:[]}; selectedChapterId = selectedLessonId = loadedLanguage = null;
  isLoading = false;
  hasUnsavedChanges = false; allStudentsList = []; currentAiGeneratedQuestion = null; aiGeneration++; loadGeneration++;
  currentGameCatalog = null; hasGameUnsavedChanges = false; gameLoadGeneration++; editingGameQuestionIndex = -1;
  if ($('gameQuestionModal')?.open) $('gameQuestionModal').close();
  if ($('btnPublishGameOta')) resetGameUnsaved();
  currentAiGeneratedQuestions = []; currentAiPreviewIndex = 0;
  isAiGenerating = false; aiAbortRequested = false;
  if ($('aiBatchNav')) $('aiBatchNav').hidden = true;
  if ($('btnAppendAi')) $('btnAppendAi').hidden = true;
  if ($('btnStopAi')) $('btnStopAi').hidden = true;
  if ($('aiProgressBox')) $('aiProgressBox').hidden = true;
  currentAiSourceMode = 'topic'; currentAiFileContent = ''; currentAiFileName = ''; switchAiSourceMode('topic');
  collapsedChapters.clear(); $('aiPreviewFooter').hidden = true;
  $('aiPreviewContent').innerHTML = emptyState('Xem trước câu hỏi AI','Điền yêu cầu và chọn “Tạo câu hỏi” để bắt đầu.','✦');
  $('previewStatusBadge').textContent = 'Chưa có câu hỏi'; $('btnTriggerAi').disabled = false; $('btnTriggerAi').textContent = 'Tạo câu hỏi';
  $('studentSearchInput').value = ''; $('lessonSearchInput').value = '';
  resetEditorView(); renderTree(); switchMainView('curriculum'); updateUnsavedIndicator();
}
async function handleAdminLogout() {
  if (isPublishing) return showToast('Chờ xuất bản hoàn tất trước khi đăng xuất.','warning');
  if ((hasUnsavedChanges || hasGameUnsavedChanges) && !await askConfirmation('Đăng xuất và bỏ thay đổi?','Các thay đổi chưa xuất bản sẽ bị bỏ. Bạn có thể hủy để lưu trước.','Đăng xuất')) return;
  adminToken = adminUser = draftOwner = null;
  sessionStorage.removeItem('codelingo_admin_token'); sessionStorage.removeItem('codelingo_admin_user');
  localStorage.removeItem('codelingo_admin_token'); localStorage.removeItem('codelingo_admin_user');
  clearWorkspace(); checkAdminAuth();
}
function handleAuthExpired() {
  adminToken = adminUser = null;
  sessionStorage.removeItem('codelingo_admin_token'); sessionStorage.removeItem('codelingo_admin_user');
  localStorage.removeItem('codelingo_admin_token'); localStorage.removeItem('codelingo_admin_user');
  if ($('contentModal')?.open) $('contentModal').close();
  if ($('gameQuestionModal')?.open) $('gameQuestionModal').close();
  checkAdminAuth();
}
function togglePasswordVisibility() {
  const input = $('loginPassword');
  const btn = $('btnTogglePassword');
  if (!input || !btn) return;
  const show = input.type === 'password';
  input.type = show ? 'text' : 'password';
  btn.setAttribute('aria-pressed', String(show));
  const label = show ? 'Ẩn mật khẩu' : 'Hiện mật khẩu';
  btn.setAttribute('aria-label', label);
  btn.title = label;
  const openIcon = btn.querySelector('.eye-open');
  const closedIcon = btn.querySelector('.eye-closed');
  if (openIcon) openIcon.hidden = show;
  if (closedIcon) closedIcon.hidden = !show;
}
function resetPasswordVisibility() {
  const input = $('loginPassword');
  const btn = $('btnTogglePassword');
  if (input && input.type !== 'password') togglePasswordVisibility();
  else if (btn) {
    btn.setAttribute('aria-pressed', 'false');
    btn.setAttribute('aria-label', 'Hiện mật khẩu');
    btn.title = 'Hiện mật khẩu';
    const openIcon = btn.querySelector('.eye-open');
    const closedIcon = btn.querySelector('.eye-closed');
    if (openIcon) openIcon.hidden = false;
    if (closedIcon) closedIcon.hidden = true;
  }
}
function applyTheme(theme) {
  document.documentElement.dataset.theme = theme === 'dark' ? 'dark' : 'light';
  $('themeText').textContent = theme === 'dark' ? 'Giao diện sáng' : 'Giao diện tối';
  $('btnThemeToggle').setAttribute('aria-label',$('themeText').textContent);
}
function toggleTheme() {
  const theme = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
  applyTheme(theme); localStorage.setItem('codelingo_theme',theme);
}
function applySidebarState(collapsed) {
  const shell = $('adminAppContainer');
  const btn = $('btnToggleSidebar');
  if (shell) shell.classList.toggle('sidebar-collapsed', Boolean(collapsed));
  if (btn) {
    const label = collapsed ? 'Mở rộng thanh điều hướng' : 'Thu gọn thanh điều hướng';
    btn.textContent = collapsed ? '›' : '‹';
    btn.setAttribute('aria-expanded', String(!collapsed));
    btn.setAttribute('aria-label', label);
    btn.title = label;
  }
}
function toggleSidebar() {
  const collapsed = !$('adminAppContainer')?.classList.contains('sidebar-collapsed');
  applySidebarState(collapsed);
  localStorage.setItem('codelingo_sidebar_collapsed', collapsed ? '1' : '0');
}
async function fetchServerStatus() {
  const badge = $('serverStatusBadge');
  try {
    const response = await fetch('/api/status'), data = await response.json();
    if (!response.ok || data.status !== 'online') throw new Error();
    const connected = data.database?.connected === true;
    badge.className = 'server-status ' + (connected ? 'online' : 'offline');
    badge.innerHTML = `<span class="status-dot"></span><span>${connected ? 'Máy chủ đã kết nối' : 'Database chưa kết nối'}</span>`;
  } catch { badge.className = 'server-status offline'; badge.innerHTML = '<span class="status-dot"></span><span>Không kết nối được máy chủ</span>'; }
}
async function switchLanguage(language) {
  if (language === currentLanguage && loadedLanguage === language) return true;
  if (isPublishing) { showToast('Đang xuất bản. Vui lòng chờ.','warning'); return false; }
  if (hasUnsavedChanges && !await askConfirmation('Chuyển giáo trình?','Thay đổi chưa lưu sẽ bị bỏ. Hãy lưu trước nếu muốn giữ nội dung.','Chuyển giáo trình')) return false;
  currentLanguage = language; currentCurriculum = {chapters:[]}; selectedChapterId = selectedLessonId = null;
  hasUnsavedChanges = false; loadedLanguage = null; collapsedChapters.clear(); $('lessonSearchInput').value = '';
  for (const [id,lang] of [['tabPython','python'],['tabC','c']]) { $(id).classList.toggle('active',lang === language); $(id).setAttribute('aria-pressed',String(lang === language)); }
  $('aiLangSelect').value = language === 'c' ? 'C' : 'Python'; resetEditorView(); renderTree();
  return loadCurriculum(language);
}
async function reloadCurriculum() {
  if (isPublishing) return;
  if (hasUnsavedChanges && !await askConfirmation('Tải lại giáo trình?','Thay đổi chưa xuất bản sẽ bị thay bằng nội dung trên máy chủ.','Tải lại')) return;
  await loadCurriculum(currentLanguage);
}
async function loadCurriculum(language) {
  const generation = ++loadGeneration;
  isLoading = true; updateUnsavedIndicator(); $('curriculumSummary').textContent = 'Đang tải giáo trình…';
  try {
    const data = await apiRequest(`/api/curriculum/${language}`);
    if (generation !== loadGeneration || currentLanguage !== language) return false;
    currentCurriculum = data; loadedLanguage = language; hasUnsavedChanges = false;
    const firstChapter = (data.chapters || []).find(ch => ch.lessons?.length);
    collapsedChapters.clear();
    (data.chapters || []).forEach(ch => {
      if (!firstChapter || ch.id !== firstChapter.id) collapsedChapters.add(ch.id);
    });
    if (firstChapter) selectLesson(firstChapter.id,firstChapter.lessons[0].id);
    else { selectedChapterId = selectedLessonId = null; renderTree(); resetEditorView(); }
    populateAiTargetLessons(); return true;
  } catch (error) {
    if (generation === loadGeneration) { $('curriculumSummary').textContent = 'Không tải được giáo trình'; showToast(error.message + ' Chọn “Tải lại” để thử lại.','error'); }
    return false;
  } finally { if (generation === loadGeneration) { isLoading = false; updateUnsavedIndicator(); } }
}
function renderTree() {
  const container = $('curriculumTree'), scrollTop = container.scrollTop;
  container.replaceChildren();
  const chapters = currentCurriculum.chapters || [], query = $('lessonSearchInput').value.trim().toLocaleLowerCase('vi');
  const total = chapters.reduce((sum,ch)=>sum+(ch.lessons || []).length,0);
  $('treeLessonCount').textContent = `${total} bài học`; $('curriculumSummary').textContent = `${chapters.length} chương · ${total} bài`;
  $('curriculumRevision').textContent = currentCurriculum.revision ? `v${currentCurriculum.revision}` : '—';
  chapters.forEach(chapter => {
    const chapterMatches = chapter.title.toLocaleLowerCase('vi').includes(query);
    const lessons = (chapter.lessons || []).filter(lesson=>chapterMatches || lesson.title.toLocaleLowerCase('vi').includes(query));
    if (query && !chapterMatches && !lessons.length) return;
    const node = document.createElement('details'); node.className = 'chapter-node'; node.open = Boolean(query) || !collapsedChapters.has(chapter.id);
    node.addEventListener('toggle',()=>{ if (!query) node.open ? collapsedChapters.delete(chapter.id) : collapsedChapters.add(chapter.id); });
    node.innerHTML = `<summary><span>${escapeHtml(chapter.title)}</span><small class="chapter-count">${(chapter.lessons || []).length}</small></summary>`;
    const tools = document.createElement('div'); tools.className = 'chapter-tools';
    const leftTools = document.createElement('div'); leftTools.className = 'chapter-tools-left';
    const add = document.createElement('button'); add.className = 'text-button'; add.textContent = '+ Bài'; add.onclick = ()=>addNewLessonToChapter(chapter.id);
    const edit = document.createElement('button'); edit.className = 'text-button'; edit.textContent = 'Sửa'; edit.onclick = ()=>openEditChapterModal(chapter.id);
    leftTools.append(add, edit);
    const rightTools = document.createElement('div'); rightTools.className = 'chapter-tools-right';
    const chIndex = currentCurriculum.chapters.indexOf(chapter);
    const up = document.createElement('button'); up.className = 'text-button'; up.textContent = '↑'; up.title = 'Đưa chương lên'; up.disabled = chIndex <= 0; up.onclick = ()=>moveChapter(chapter.id,-1);
    const down = document.createElement('button'); down.className = 'text-button'; down.textContent = '↓'; down.title = 'Đưa chương xuống'; down.disabled = chIndex >= currentCurriculum.chapters.length - 1; down.onclick = ()=>moveChapter(chapter.id,1);
    const del = document.createElement('button'); del.className = 'text-button danger'; del.textContent = 'Xóa'; del.onclick = ()=>deleteChapter(chapter.id);
    rightTools.append(up, down, del);
    tools.append(leftTools, rightTools); node.appendChild(tools);
    lessons.forEach(lesson => {
      const button = document.createElement('button'); button.className = 'lesson-item' + (lesson.id === selectedLessonId ? ' active' : '');
      button.setAttribute('aria-pressed',String(lesson.id === selectedLessonId));
      button.innerHTML = `<span>${escapeHtml(lesson.title)}</span><span class="lesson-count">${(lesson.questions || []).length} câu</span>`;
      button.onclick = ()=>selectLesson(chapter.id,lesson.id); node.appendChild(button);
    });
    container.appendChild(node);
  });
  if (!container.children.length) container.innerHTML = `<p class="table-message">${query ? 'Không tìm thấy bài học.' : 'Chưa có chương. Chọn “Thêm chương” để bắt đầu.'}</p>`;
  container.scrollTop = scrollTop;
}
function getActiveLesson() { return currentCurriculum.chapters?.find(ch=>ch.id === selectedChapterId)?.lessons?.find(l=>l.id === selectedLessonId); }
function selectLesson(chapterId,lessonId) {
  selectedChapterId = chapterId; selectedLessonId = lessonId; selectedQuestionIndex = 0; editorMode = 'edit'; questionSearchQuery = '';
  collapsedChapters.delete(chapterId);
  updateLessonHeader(); renderTree(); renderQuestions();
}
function updateLessonHeader() {
  const chapter = currentCurriculum.chapters?.find(ch=>ch.id === selectedChapterId), lesson = getActiveLesson();
  if (!lesson) return resetEditorView();
  $('currentChapterSubtitle').textContent = chapter.title; $('currentLessonTitle').textContent = lesson.title;
  $('currentLessonDesc').textContent = `${lesson.description || 'Chưa có mô tả'} · ${lesson.estimatedMinutes || 5} phút`; $('lessonActions').hidden = false;
}
function emptyState(title,description,symbol = '▤') { return `<div class="empty-state"><span class="empty-symbol" aria-hidden="true">${symbol}</span><h3>${escapeHtml(title)}</h3><p>${escapeHtml(description)}</p></div>`; }
function resetEditorView() {
  $('currentChapterSubtitle').textContent = 'Giáo trình'; $('currentLessonTitle').textContent = 'Chọn bài học'; $('currentLessonDesc').textContent = 'Bắt đầu từ danh sách chương ở bên trái.'; $('lessonActions').hidden = true;
  $('questionsContainer').innerHTML = emptyState('Mọi bài học, một nơi quản lý','Chọn một bài học để xem câu hỏi và chỉnh sửa nội dung.') + '<div class="empty-steps"><span>1. Chọn bài</span><span>2. Sửa câu hỏi</span><span>3. Lưu và xuất bản</span></div>';
}
function questionType(q) { return q.questionType || (q.correctAnswerIdx === -1 ? 'FILL_BLANK' : 'MULTIPLE_CHOICE'); }
function typeLabel(type) { return ({MULTIPLE_CHOICE:'Trắc nghiệm',FILL_BLANK:'Điền đáp án'})[type] || 'Dạng chưa hỗ trợ'; }
function matchingQuestionEntries(questions) {
  const raw = questionSearchQuery.trim().toLowerCase();
  const entries = questions.map((item, i) => ({ item, i }));
  if (!raw) return entries;
  return entries.filter(({ item, i }) => {
    const numStr = String(i + 1);
    return numStr === raw || numStr.startsWith(raw)
      || (item.questionText || '').toLowerCase().includes(raw)
      || (item.id || '').toLowerCase().includes(raw)
      || (item.options || []).some(opt => String(opt || '').toLowerCase().includes(raw));
  });
}
function renderQuestionNavItemsMarkup(questions, index) {
  const entries = matchingQuestionEntries(questions);
  if (!entries.length) return '<p class="question-nav-empty">Không tìm thấy câu hỏi phù hợp.</p>';
  if (questionListMode === 'list') {
    return entries.map(({ item, i }) => {
      const qType = questionType(item);
      const text = item.questionText || 'Câu hỏi mới';
      return `<button class="question-list-item ${i === index ? 'active' : ''}" aria-pressed="${i === index}" onclick="selectQuestion(${i})" title="${escapeHtml(text)}"><span class="question-number">${i + 1}</span><span class="question-label">${escapeHtml(text)}</span><span class="question-item-type">${qType === 'FILL_BLANK' ? 'Điền' : 'Trắc nghiệm'}</span></button>`;
    }).join('');
  }
  return entries.map(({ item, i }) => {
    const qType = questionType(item);
    const text = item.questionText || 'Câu hỏi mới';
    return `<button class="question-grid-item ${i === index ? 'active' : ''}" aria-pressed="${i === index}" aria-label="Câu ${i + 1}: ${escapeHtml(text)}" onclick="selectQuestion(${i})" title="${i + 1}. ${escapeHtml(text)}"><span class="question-number">${i + 1}</span>${qType === 'FILL_BLANK' ? '<span class="question-kind-dot" aria-hidden="true" title="Điền đáp án">⌨</span>' : ''}</button>`;
  }).join('');
}
function setQuestionListMode(mode) { questionListMode = mode === 'list' ? 'list' : 'grid'; updateQuestionNavBody(); }
function filterQuestionsNav(value) { questionSearchQuery = String(value ?? ''); updateQuestionNavBody(); }
function updateQuestionNavBody() {
  const questions = getActiveLesson()?.questions || [];
  const nav = $('questionNavBody');
  if (!nav) return;
  nav.className = `question-nav ${questionListMode === 'list' ? 'question-nav-list' : 'question-nav-grid'}`;
  nav.innerHTML = renderQuestionNavItemsMarkup(questions, selectedQuestionIndex);
  $('questionsContainer').querySelectorAll('[data-qnav-mode]').forEach(btn => {
    const active = btn.dataset.qnavMode === questionListMode;
    btn.classList.toggle('active', active);
    btn.setAttribute('aria-pressed', String(active));
  });
}
function renderQuestions() {
  const questions = getActiveLesson()?.questions || [];
  if (!questions.length) { $('questionsContainer').innerHTML = emptyState('Bài học chưa có câu hỏi','Chọn “+ Câu hỏi” để tự soạn hoặc “Soạn bằng AI” để tạo bản nháp.'); return; }
  selectedQuestionIndex = Math.max(0,Math.min(selectedQuestionIndex,questions.length-1));
  const index = selectedQuestionIndex, q = questions[index], type = questionType(q), options = q.options || [];
  const supported = ['MULTIPLE_CHOICE','FILL_BLANK'].includes(type);
  const mcCount = questions.filter(item => questionType(item) === 'MULTIPLE_CHOICE').length;
  const fbCount = questions.length - mcCount;
  const optionsMarkup = type === 'FILL_BLANK'
    ? `<label for="fillAnswer">Đáp án chính xác</label><input id="fillAnswer" value="${escapeHtml(options[0])}" oninput="updateOptionText(0,this.value)"><p class="field-hint">Giữ đúng hoa/thường và khoảng trắng bên trong đáp án.</p>`
    : `<label>Các lựa chọn</label><p class="field-hint">Chọn nút tròn cạnh phương án đúng.</p><div class="options-list">${options.map((opt,i)=>`<div class="option-row ${q.correctAnswerIdx === i ? 'correct' : ''}"><label for="answer${i}"><input id="answer${i}" type="radio" name="correctAnswer" ${q.correctAnswerIdx === i ? 'checked' : ''} onchange="setCorrectAnswer(${i})" aria-label="Đánh dấu phương án ${String.fromCharCode(65+i)} đúng"><span>${String.fromCharCode(65+i)}</span></label><input type="text" aria-label="Nội dung phương án ${String.fromCharCode(65+i)}" value="${escapeHtml(opt)}" oninput="updateOptionText(${i},this.value)"><span class="correct-label">${q.correctAnswerIdx === i ? 'Đúng' : ''}</span></div>`).join('')}</div>`;
  $('questionsContainer').innerHTML = `
    <div class="question-list-heading">
      <div class="question-list-title">
        <strong>Câu hỏi trong bài</strong>
        <span class="question-count-badge">${questions.length} câu hỏi</span>
        <span class="question-type-summary">${mcCount} trắc nghiệm${fbCount ? ` · ${fbCount} điền` : ''}</span>
      </div>
      <div class="question-nav-controls">
        <div class="search-field question-search-field"><span aria-hidden="true">⌕</span><input id="questionSearchInput" type="search" value="${escapeHtml(questionSearchQuery)}" placeholder="Tìm câu hoặc số…" aria-label="Tìm câu hỏi trong bài" oninput="filterQuestionsNav(this.value)"></div>
        <div class="editor-tabs" role="group" aria-label="Kiểu hiển thị danh sách câu hỏi">
          <button type="button" data-qnav-mode="grid" class="${questionListMode === 'grid' ? 'active' : ''}" aria-pressed="${questionListMode === 'grid'}" onclick="setQuestionListMode('grid')">Ô số</button>
          <button type="button" data-qnav-mode="list" class="${questionListMode === 'list' ? 'active' : ''}" aria-pressed="${questionListMode === 'list'}" onclick="setQuestionListMode('list')">Danh sách</button>
        </div>
      </div>
    </div>
    <nav id="questionNavBody" class="question-nav ${questionListMode === 'list' ? 'question-nav-list' : 'question-nav-grid'}" aria-label="Chọn câu hỏi">${renderQuestionNavItemsMarkup(questions, index)}</nav>
    <div class="question-editor">
      <div class="editor-toolbar">
        <div class="editor-toolbar-left">
          <div class="editor-tabs" role="group" aria-label="Chế độ câu hỏi"><button class="${editorMode === 'edit' ? 'active' : ''}" aria-pressed="${editorMode === 'edit'}" onclick="setEditorMode('edit')">Chỉnh sửa</button><button class="${editorMode === 'preview' ? 'active' : ''}" aria-pressed="${editorMode === 'preview'}" onclick="setEditorMode('preview')">Xem trước</button></div>
          <span class="type-badge">${typeLabel(type)}</span>
        </div>
        <div class="editor-toolbar-right">
          <button class="btn subtle" onclick="duplicateQuestion()">Nhân bản</button>
          <button class="btn subtle danger" onclick="deleteQuestion()">Xóa câu</button>
        </div>
      </div>
      <div class="question-heading"><h3>Câu ${index+1}</h3><p>${escapeHtml(q.id)}</p></div>
      ${editorMode === 'preview' ? questionPreview(q) : `
        ${!supported ? '<div class="notice error">Dạng bài này chưa hỗ trợ xuất bản. Chuyển sang trắc nghiệm hoặc điền đáp án để biên tập.</div>' : ''}
        <div class="editor-section">
          <label for="questionType">Dạng câu hỏi</label>
          <select id="questionType" class="question-type-select" onchange="changeQuestionType(this.value)">${!supported ? `<option value="${escapeHtml(type)}">${escapeHtml(type)} (chưa hỗ trợ)</option>` : ''}<option value="MULTIPLE_CHOICE" ${type === 'MULTIPLE_CHOICE' ? 'selected' : ''}>Trắc nghiệm</option><option value="FILL_BLANK" ${type === 'FILL_BLANK' ? 'selected' : ''}>Điền đáp án</option></select>
          <label for="questionText">Nội dung câu hỏi</label>
          <textarea id="questionText" rows="2" placeholder="Nhập câu hỏi rõ ràng, dễ hiểu…" oninput="updateQuestionField('questionText',this.value)">${escapeHtml(q.questionText)}</textarea>
          <label for="codeSnippet">Đoạn mã minh họa <span class="muted">(không bắt buộc)</span></label>
          <textarea id="codeSnippet" class="code-editor" rows="${autoCodeRows(q.codeSnippet)}" spellcheck="false" placeholder="Nhập đoạn mã liên quan…" oninput="updateQuestionField('codeSnippet',this.value);updateCodeTextareaHeight(this)">${escapeHtml(q.codeSnippet)}</textarea>
        </div>
        <div class="editor-section">
          ${optionsMarkup}
          <label for="explanation">Giải thích đáp án</label>
          <textarea id="explanation" rows="2" placeholder="Vì sao đáp án này đúng?" oninput="updateQuestionField('explanation',this.value)">${escapeHtml(q.explanation)}</textarea>
          <p class="field-hint">Học viên xem phần giải thích sau khi trả lời.</p>
          ${(()=>{ const { sources } = extractQuestionSourcesAndCleanExplanation(q); return sources.length ? renderSourcesSectionHtml(sources, true) : ''; })()}
        </div>`}
      <div class="editor-pagination"><button class="btn" onclick="selectQuestion(${index-1})" ${index === 0 ? 'disabled' : ''}>← Câu trước</button><span class="muted">${index+1} / ${questions.length}</span><button class="btn" onclick="selectQuestion(${index+1})" ${index === questions.length-1 ? 'disabled' : ''}>Câu tiếp →</button></div>
    </div>`;
  const nav = $('questionNavBody'), active = nav?.querySelector('.active');
  active?.scrollIntoView?.({ block: 'nearest', inline: 'nearest' });
}
function selectQuestion(index) { selectedQuestionIndex = index; renderQuestions(); }
function setEditorMode(mode) { editorMode = mode; renderQuestions(); }
function activeQuestion() { return getActiveLesson()?.questions?.[selectedQuestionIndex]; }
function markModified() { hasUnsavedChanges = true; mutationVersion++; updateUnsavedIndicator(); }
function updateUnsavedIndicator() {
  $('unsavedIndicator').textContent = isLoading ? 'Đang tải…' : isPublishing ? 'Đang xuất bản…' : hasUnsavedChanges ? 'Chưa lưu' : loadedLanguage ? 'Đã lưu' : 'Chưa tải dữ liệu';
  $('unsavedIndicator').classList.toggle('modified',hasUnsavedChanges);
  $('btnPublishTop').disabled = !hasUnsavedChanges || isLoading || isPublishing || loadedLanguage !== currentLanguage;
  $('btnPublishTop').textContent = isPublishing ? 'Đang xuất bản…' : 'Lưu và xuất bản';
  $('questionsContainer').inert = isLoading;
  $('lessonActions').inert = isLoading;
  $('curriculumTree').inert = isLoading;
}
function updateQuestionField(field,value) {
  const q = activeQuestion(); if (!q) return; q[field] = value; markModified();
  if (field === 'questionText') {
    const button = $('questionsContainer').querySelector('#questionNavBody button.active');
    if (button) {
      const labelEl = button.querySelector('.question-label');
      if (labelEl) labelEl.textContent = value || 'Câu hỏi mới';
      button.title = value ? `${selectedQuestionIndex + 1}. ${value}` : `${selectedQuestionIndex + 1}. Câu hỏi mới`;
    }
  }
}
function updateOptionText(index,value) { const q = activeQuestion(); if (q) { q.options[index] = value; markModified(); } }
function setCorrectAnswer(index) {
  const q = activeQuestion(); if (!q) return; q.correctAnswerIdx = index; markModified();
  $('questionsContainer').querySelectorAll('.option-row').forEach((row,i)=>{ row.classList.toggle('correct',i === index); row.querySelector('.correct-label').textContent = i === index ? 'Đúng' : ''; });
}
async function changeQuestionType(type) {
  const q = activeQuestion(); if (!q || questionType(q) === type) return;
  if (!await askConfirmation('Đổi dạng câu hỏi?','Các lựa chọn hiện tại sẽ được thay bằng cấu trúc của dạng mới.','Đổi dạng')) { renderQuestions(); return; }
  q.questionType = type; q.options = type === 'FILL_BLANK' ? [''] : ['','','','']; q.correctAnswerIdx = type === 'FILL_BLANK' ? -1 : 0;
  markModified(); renderQuestions();
}
function newId(prefix) {
  const existing = new Set((currentCurriculum.chapters || []).flatMap(ch=>[ch.id,...(ch.lessons || []).flatMap(l=>[l.id,...(l.questions || []).map(q=>q.id)])]));
  let id;
  do {
    const suffix = [...crypto.getRandomValues(new Uint8Array(8))].map(byte => byte.toString(16).padStart(2,'0')).join('');
    id = `${prefix.slice(0,25)}_${suffix}`;
  } while (existing.has(id));
  return id;
}
function addNewQuestion() {
  const lesson = getActiveLesson(); if (!lesson) return;
  lesson.questions ||= []; lesson.questions.push({id:newId(lesson.id+'_q'),questionType:'MULTIPLE_CHOICE',questionText:'',codeSnippet:'',options:['','','',''],correctAnswerIdx:0,explanation:''});
  selectedQuestionIndex = lesson.questions.length-1; editorMode = 'edit'; markModified(); renderTree(); renderQuestions(); $('questionText').focus();
}
async function deleteQuestion() {
  const lesson = getActiveLesson(); if (!lesson) return;
  if (!await askConfirmation(`Xóa câu ${selectedQuestionIndex+1}?`,'Thay đổi có hiệu lực sau khi lưu và xuất bản giáo trình.','Xóa câu hỏi',true)) return;
  lesson.questions.splice(selectedQuestionIndex,1); markModified(); renderTree(); renderQuestions();
}
function duplicateQuestion() {
  const lesson = getActiveLesson(), q = activeQuestion(); if (!lesson || !q) return;
  const copy = structuredClone(q); copy.id = newId(lesson.id + '_q');
  lesson.questions.splice(selectedQuestionIndex + 1, 0, copy);
  selectedQuestionIndex = selectedQuestionIndex + 1; editorMode = 'edit';
  markModified(); renderTree(); renderQuestions(); showToast('Đã nhân bản câu hỏi.');
}
function moveQuestion(dir) {
  const lesson = getActiveLesson(); if (!lesson) return;
  const target = selectedQuestionIndex + dir;
  if (target < 0 || target >= lesson.questions.length) return;
  const [moved] = lesson.questions.splice(selectedQuestionIndex, 1);
  lesson.questions.splice(target, 0, moved);
  selectedQuestionIndex = target; markModified(); renderQuestions();
}
function safeHttpUrl(rawUrl) {
  if (typeof rawUrl !== 'string') return '';
  const trimmed = rawUrl.trim();
  if (!/^https?:\/\//i.test(trimmed)) return '';
  try {
    const parsed = new URL(trimmed);
    return (parsed.protocol === 'http:' || parsed.protocol === 'https:') ? parsed.toString() : '';
  } catch (_) {
    return '';
  }
}
function sourceTypeInfo(type, url) {
  if (type === 'OFFICIAL_DOC' || url) return { label: 'Tài liệu chuẩn', cls: 'doc' };
  return { label: 'Tài liệu nguồn', cls: 'user' };
}
function extractQuestionSourcesAndCleanExplanation(q) {
  const rawExp = String(q?.explanation || '');
  const markerRegex = /\n*\s*(?:📚\s*)?Nguồn tham khảo(?:\s*&\s*kiểm chứng)?\s*:\s*\n([\s\S]*)$/i;
  const match = rawExp.match(markerRegex);
  const cleanExplanation = match ? rawExp.slice(0, match.index).trim() : rawExp.trim();

  let sources = Array.isArray(q?.sources) ? q.sources.filter(Boolean).map(s => ({
    title: String(s.title || s.name || '').trim(),
    detail: String(s.detail || s.note || '').trim(),
    url: safeHttpUrl(s.url || s.link || ''),
    type: s.type || ''
  })).filter(s => s.title || s.url) : [];

  if (!sources.length && match) {
    sources = match[1].split(/\r?\n/).map(line => line.replace(/^[-•*]\s*/, '').trim()).filter(Boolean).map(line => {
      const urlMatch = line.match(/\(?(https?:\/\/[^\s)]+)\)?/);
      const url = urlMatch ? safeHttpUrl(urlMatch[1]) : '';
      const withoutUrl = urlMatch ? line.replace(urlMatch[0], '').trim() : line;
      const parts = withoutUrl.split(/\s+—\s+/);
      const title = (parts[0] || url || line).trim();
      const detail = parts.slice(1).join(' — ').trim();
      const type = url ? 'OFFICIAL_DOC' : 'USER_DOCUMENT';
      return { title, detail, url, type };
    }).filter(s => s.title || s.url);
  }
  return { cleanExplanation, sources };
}
function renderSourcesSectionHtml(sources, isEditor = false) {
  if (!sources?.length) return '';
  const items = sources.map(s => {
    const info = sourceTypeInfo(s.type, s.url);
    const safeUrl = safeHttpUrl(s.url);
    return `<li class="source-ref-item"><div class="source-ref-head"><span class="source-type-pill ${info.cls}">${info.label}</span><span class="source-ref-title">${escapeHtml(s.title || safeUrl)}</span></div>${s.detail ? `<span class="source-ref-detail">${escapeHtml(s.detail)}</span>` : ''}${safeUrl ? `<a class="source-ref-link" href="${escapeHtml(safeUrl)}" target="_blank" rel="noopener noreferrer">Xem tài liệu ↗</a>` : ''}</li>`;
  }).join('');
  return `<div class="${isEditor ? 'editor-sources-box' : 'preview-sources'}"><strong>📚 Nguồn tham khảo</strong><ul class="source-ref-list">${items}</ul></div>`;
}
function questionPreview(q) {
  const type = questionType(q);
  const { cleanExplanation, sources } = extractQuestionSourcesAndCleanExplanation(q);
  const explanationText = sources.length ? cleanExplanation : (q.explanation || '');
  const answers = type === 'FILL_BLANK' ? `<div class="preview-answer"><strong>Đáp án đúng</strong><br><code>${escapeHtml(q.options?.[0])}</code></div>` : (q.options || []).map((opt,i)=>`<div class="preview-option ${q.correctAnswerIdx === i ? 'correct' : ''}"><strong>${String.fromCharCode(65+i)}.</strong><span>${escapeHtml(opt)}</span>${q.correctAnswerIdx === i ? '<span class="correct-label">✓</span>' : ''}</div>`).join('');
  return `<div class="question-preview"><span class="type-badge">${typeLabel(type)}</span><h3>${escapeHtml(q.questionText || 'Chưa có nội dung câu hỏi')}</h3>${q.codeSnippet ? `<pre><code>${escapeHtml(q.codeSnippet)}</code></pre>` : ''}${answers}<div class="preview-explanation"><strong>Giải thích đáp án</strong><p>${escapeHtml(explanationText || 'Chưa có giải thích.')}</p></div>${renderSourcesSectionHtml(sources)}</div>`;
}
// Dialog dùng chung cho thêm/sửa nội dung và xác nhận thao tác.
function openModal(title,description,fields,onSubmit,submitText = 'Lưu',danger = false) {
  const dialog = $('contentModal'); if (dialog.open) dialog.close();
  $('modalTitle').textContent = title; $('modalDescription').textContent = description; $('modalFields').innerHTML = fields; $('modalError').hidden = true;
  $('modalSubmit').textContent = submitText; $('modalSubmit').className = 'btn ' + (danger ? 'danger' : 'primary');
  $('contentModalForm').onsubmit = event => { event.preventDefault(); try { onSubmit(); } catch (error) { $('modalError').textContent = error.message; $('modalError').hidden = false; } };
  dialog.showModal();
}
function closeModal() { $('contentModal').close(); }
function askConfirmation(title,description,submitText,danger = false) {
  return new Promise(resolve=>{
    const dialog = $('contentModal'); let confirmed = false;
    openModal(title,description,'',()=>{ confirmed = true; dialog.close(); },submitText,danger);
    dialog.addEventListener('close',()=>resolve(confirmed),{once:true});
  });
}
function textField(id,label,value = '',required = true) { return `<label for="${id}">${label}</label><input id="${id}" value="${escapeHtml(value)}" ${required ? 'required' : ''}>`; }
function openAddChapterModal() {
  if (isLoading || loadedLanguage !== currentLanguage) return showToast('Tải giáo trình trước khi thêm chương.','warning');
  const id = newId(currentLanguage === 'c' ? 'c_ch' : 'py_ch');
  openModal('Thêm chương','Tạo chương để nhóm các bài học cùng chủ đề.',textField('chapterTitle','Tên chương')+textField('chapterSubtitle','Mô tả ngắn','',false),()=>{
    const title = $('chapterTitle').value.trim(); if (!title) throw new Error('Nhập tên chương.');
    currentCurriculum.chapters.push({id,title,subtitle:$('chapterSubtitle').value.trim(),lessons:[]});
    markModified(); renderTree(); closeModal(); showToast('Đã thêm chương. Tiếp theo, chọn “Thêm bài”.');
  },'Thêm chương');
}
function openEditChapterModal(id) {
  const chapter = currentCurriculum.chapters.find(ch=>ch.id === id);
  openModal('Thông tin chương','Cập nhật tên và mô tả chương.',textField('chapterTitle','Tên chương',chapter.title)+textField('chapterSubtitle','Mô tả ngắn',chapter.subtitle,false),()=>{
    const title = $('chapterTitle').value.trim(); if (!title) throw new Error('Nhập tên chương.');
    chapter.title = title; chapter.subtitle = $('chapterSubtitle').value.trim(); markModified(); renderTree(); updateLessonHeader(); closeModal();
  });
}
function addNewLessonToChapter(id) {
  const chapter = currentCurriculum.chapters.find(ch=>ch.id === id);
  openModal('Thêm bài học',chapter.title,textField('lessonTitle','Tên bài học')+textField('lessonDescription','Mô tả ngắn','',false),()=>{
    const title = $('lessonTitle').value.trim(); if (!title) throw new Error('Nhập tên bài học.');
    const lesson = {id:newId(chapter.id+'_l'),title,description:$('lessonDescription').value.trim(),estimatedMinutes:5,questions:[]};
    chapter.lessons.push(lesson); $('lessonSearchInput').value = ''; collapsedChapters.delete(chapter.id);
    markModified(); selectLesson(chapter.id,lesson.id); closeModal(); showToast('Đã thêm bài học. Thêm ít nhất một câu hỏi trước khi xuất bản.');
  },'Thêm bài học');
}
function openEditLessonModal() {
  const lesson = getActiveLesson(); if (!lesson) return;
  openModal('Thông tin bài học','Tên, mô tả và thời gian học dự kiến.',textField('lessonTitle','Tên bài học',lesson.title)+textField('lessonDescription','Mô tả ngắn',lesson.description,false)+`<label for="lessonMinutes">Thời gian dự kiến (phút)</label><input id="lessonMinutes" type="number" min="1" max="240" value="${Number(lesson.estimatedMinutes)||5}" required>`,()=>{
    const title = $('lessonTitle').value.trim(); if (!title) throw new Error('Nhập tên bài học.');
    lesson.title = title; lesson.description = $('lessonDescription').value.trim(); lesson.estimatedMinutes = Number($('lessonMinutes').value);
    markModified(); renderTree(); updateLessonHeader(); closeModal();
  });
}
function moveChapter(id, dir) {
  const chapters = currentCurriculum.chapters || [];
  const index = chapters.findIndex(ch => ch.id === id), target = index + dir;
  if (index < 0 || target < 0 || target >= chapters.length) return;
  const [moved] = chapters.splice(index, 1);
  chapters.splice(target, 0, moved);
  markModified(); renderTree();
}
async function deleteChapter(id) {
  const chapters = currentCurriculum.chapters || [], index = chapters.findIndex(ch => ch.id === id);
  if (index < 0) return;
  const ch = chapters[index], count = (ch.lessons || []).length;
  const desc = count ? `Chương “${ch.title}” đang có ${count} bài học và sẽ bị xóa cùng các bài bên trong.` : `Xóa chương “${ch.title}”?`;
  if (!await askConfirmation('Xóa chương?', desc, 'Xóa chương', true)) return;
  chapters.splice(index, 1);
  if (selectedChapterId === id) { selectedChapterId = selectedLessonId = null; resetEditorView(); }
  markModified(); renderTree(); showToast('Đã xóa chương khỏi bản nháp.');
}
function moveActiveLesson(dir) {
  const chapter = currentCurriculum.chapters?.find(ch => ch.id === selectedChapterId);
  if (!chapter?.lessons?.length) return;
  const index = chapter.lessons.findIndex(l => l.id === selectedLessonId), target = index + dir;
  if (index < 0 || target < 0 || target >= chapter.lessons.length) return;
  const [moved] = chapter.lessons.splice(index, 1);
  chapter.lessons.splice(target, 0, moved);
  markModified(); renderTree();
}
async function deleteActiveLesson() {
  const chapter = currentCurriculum.chapters?.find(ch => ch.id === selectedChapterId), lesson = getActiveLesson();
  if (!chapter || !lesson) return;
  if (!await askConfirmation(`Xóa bài “${lesson.title}”?`, `Bài học này có ${(lesson.questions || []).length} câu hỏi và sẽ bị xóa khỏi bản nháp.`, 'Xóa bài học', true)) return;
  chapter.lessons = chapter.lessons.filter(l => l.id !== lesson.id);
  const next = chapter.lessons[0];
  markModified();
  if (next) selectLesson(chapter.id, next.id);
  else { selectedLessonId = null; renderTree(); resetEditorView(); }
  showToast('Đã xóa bài học khỏi bản nháp.');
}
function validateBeforePublish() {
  const ids = new Set();
  for (const chapter of currentCurriculum.chapters || []) {
    if (!chapter.title?.trim()) throw new Error('Có chương chưa có tên.');
    for (const lesson of chapter.lessons || []) {
      if (!lesson.title?.trim()) throw new Error('Có bài học chưa có tên.');
      if (!lesson.questions?.length) { switchMainView('curriculum'); selectLesson(chapter.id,lesson.id); throw new Error(`“${lesson.title}” cần ít nhất một câu hỏi.`); }
      for (const [index,q] of lesson.questions.entries()) {
        let message; const type = questionType(q);
        if (!q.questionText?.trim()) message = 'Nhập nội dung câu hỏi.';
        else if (!['MULTIPLE_CHOICE','FILL_BLANK'].includes(type)) message = 'Dạng câu hỏi chưa hỗ trợ xuất bản.';
        else if (type === 'FILL_BLANK' ? !q.options?.[0]?.trim() || q.correctAnswerIdx !== -1 : !q.options?.length || q.options.some(opt=>!opt.trim()) || !Number.isInteger(q.correctAnswerIdx) || q.correctAnswerIdx < 0 || q.correctAnswerIdx >= q.options.length) message = 'Điền đầy đủ đáp án và chọn phương án đúng.';
        if (message) { switchMainView('curriculum'); selectLesson(chapter.id,lesson.id); selectedQuestionIndex = index; renderQuestions(); throw new Error(`Câu ${index+1} trong “${lesson.title}”: ${message}`); }
      }
    }
    for (const id of [chapter.id,...chapter.lessons.flatMap(l=>[l.id,...l.questions.map(q=>q.id)])]) {
      if (ids.has(id)) throw new Error('Có mã nội dung trùng. Tải lại giáo trình để kiểm tra.'); ids.add(id);
    }
  }
}
async function saveAndPublish() {
  if (isPublishing || isLoading || !hasUnsavedChanges || loadedLanguage !== currentLanguage) return;
  try { validateBeforePublish(); } catch (error) { showToast(error.message,'error'); return; }
  const version = mutationVersion, language = currentLanguage;
  const payload = JSON.stringify({chapters:currentCurriculum.chapters,expectedRevision:currentCurriculum.revision ?? currentCurriculum.version});
  isPublishing = true; updateUnsavedIndicator();
  try {
    const data = await apiRequest(`/api/curriculum/${language}`,{method:'POST',body:payload});
    currentCurriculum.revision = currentCurriculum.version = data.revision; hasUnsavedChanges = mutationVersion !== version;
    renderTree(); showToast(hasUnsavedChanges ? 'Đã xuất bản. Các chỉnh sửa mới hơn vẫn chưa lưu.' : 'Đã lưu và xuất bản giáo trình.');
  } catch (error) {
    showToast(error.status === 409 ? 'Giáo trình trên máy chủ đã thay đổi. Nội dung bạn đang sửa được giữ lại; đối chiếu trước khi chọn “Tải lại”.' : `Xuất bản thất bại: ${error.message}`,'error');
  } finally { isPublishing = false; updateUnsavedIndicator(); }
}
function switchMainView(view) {
  const definitions = {
    curriculum:['viewCurriculum','btnNavCurriculum','Giáo trình','NỘI DUNG HỌC TẬP','Chọn bài học để biên soạn câu hỏi.'],
    analytics:['viewAnalytics','btnNavAnalytics','Học viên','THEO DÕI HỌC TẬP','Xem tiến trình và quản lý trạng thái tài khoản.'],
    ai:['viewAiStudio','btnNavAi','Soạn câu hỏi AI','BIÊN SOẠN NỘI DUNG','Tạo bản nháp, kiểm tra và thêm vào giáo trình.'],
    games:['viewGames','btnNavGames','Trò chơi trực tuyến','NGÂN HÀNG CÂU HỎI TRÒ CHƠI','Quản lý đề Đoán nhanh Output & Săn lỗi Code, xuất bản trực tuyến cho học viên.']
  };
  for (const [name,d] of Object.entries(definitions)) {
    $(d[0]).hidden = name !== view; $(d[1]).classList.toggle('active',name === view);
    if (name === view) $(d[1]).setAttribute('aria-current','page'); else $(d[1]).removeAttribute('aria-current');
  }
  const d = definitions[view]; $('pageTitle').textContent = d[2]; $('pageEyebrow').textContent = d[3]; $('pageDescription').textContent = d[4];
  $('publishActions').hidden = view === 'analytics' || view === 'games';
  if (view === 'analytics' && adminToken) refreshStudents();
  if (view === 'ai') { $('aiLangSelect').value = currentLanguage === 'c' ? 'C' : 'Python'; populateAiTargetLessons(selectedLessonId); }
  if (view === 'games' && adminToken && !hasGameUnsavedChanges) loadGameCatalog();
}
function initials(name) { return String(name || 'HV').trim().split(/\s+/).slice(-2).map(part=>part[0]).join('').toLocaleUpperCase('vi'); }
async function refreshStudents() { await Promise.allSettled([fetchAnalytics(),fetchStudentsList()]); }
async function fetchAnalytics() {
  for (const id of ['analyticTotalUsers','analyticAvgXp','analyticCompletedLessons','analyticActiveMistakes']) $(id).textContent = '—';
  try {
    const {summary} = await apiRequest('/api/admin/analytics');
    $('analyticTotalUsers').textContent = formatNumber(summary.totalUsers); $('analyticAvgXp').textContent = formatNumber(summary.averageXp);
    $('analyticCompletedLessons').textContent = formatNumber(summary.totalLessonsCompleted); $('analyticActiveMistakes').textContent = formatNumber(summary.activeMistakes);
  } catch (error) { showToast(`Không tải được thống kê: ${error.message}`,'error'); }
}
async function fetchStudentsList() {
  $('studentsTableBody').innerHTML = '<tr><td colspan="7" class="table-message">Đang tải danh sách học viên…</td></tr>';
  try { const data = await apiRequest('/api/admin/users'); allStudentsList = data.users; filterStudents(); }
  catch (error) { allStudentsList = []; $('studentCount').textContent = 'Chưa tải được dữ liệu'; $('studentsTableBody').innerHTML = `<tr><td colspan="7" class="table-message">${escapeHtml(error.message)} Chọn “Làm mới” để thử lại.</td></tr>`; }
}
function filterStudents() {
  const query = $('studentSearchInput').value.trim().toLocaleLowerCase('vi'), status = $('studentStatusFilter').value;
  const roleFilter = $('studentRoleFilter')?.value || 'all', sortBy = $('studentSortSelect')?.value || 'xp';
  const users = allStudentsList.filter(u =>
    `${u.full_name} ${u.email}`.toLocaleLowerCase('vi').includes(query)
    && (status === 'all' || (status === 'active' ? u.is_active : !u.is_active))
    && (roleFilter === 'all' || String(u.role || 'STUDENT').toUpperCase() === roleFilter)
  );
  users.sort((a, b) => {
    if (sortBy === 'lessons') return (b.completed_lessons_count || 0) - (a.completed_lessons_count || 0);
    if (sortBy === 'name') return String(a.full_name || '').localeCompare(String(b.full_name || ''), 'vi');
    if (sortBy === 'recent') return (new Date(b.last_active_date || 0).getTime() || 0) - (new Date(a.last_active_date || 0).getTime() || 0);
    return (b.xp || 0) - (a.xp || 0);
  });
  $('studentCount').textContent = `${users.length} / ${allStudentsList.length} tài khoản`;
  const body = $('studentsTableBody'); body.replaceChildren();
  if (!users.length) { body.innerHTML = '<tr><td colspan="7" class="table-message">Không có tài khoản phù hợp.</td></tr>'; return; }
  users.forEach(u=>{
    const row = document.createElement('tr'); let date = 'Chưa học';
    if (u.last_active_date) { const parsed = new Date(u.last_active_date); date = Number.isNaN(parsed.getTime()) ? '—' : parsed.toLocaleDateString('vi-VN'); }
    const isAdmin = String(u.role || '').toUpperCase() === 'ADMIN';
    row.innerHTML = `<td><div class="student-cell"><span class="avatar">${escapeHtml(initials(u.full_name))}</span><div><strong>${escapeHtml(u.full_name)}</strong><small>${escapeHtml(u.email)}</small></div></div></td><td><span class="role-pill ${isAdmin ? 'admin' : ''}">${isAdmin ? 'Quản trị' : 'Học viên'}</span></td><td><strong>${formatNumber(u.xp)} XP</strong><span class="cell-secondary">${formatNumber(u.gems)} Kim cương</span></td><td>${formatNumber(u.completed_lessons_count)} bài<span class="cell-secondary">Chuỗi ${formatNumber(u.streak)} ngày</span></td><td>${escapeHtml(date)}</td><td><span class="status-pill ${u.is_active ? '' : 'locked'}">${u.is_active ? 'Hoạt động' : 'Bị khóa'}</span></td><td></td>`;
    const button = document.createElement('button'); button.className = 'text-button' + (u.is_active ? ' danger' : ''); button.textContent = u.is_active ? 'Khóa' : 'Mở khóa';
    button.disabled = u.id === adminUser?.id; button.title = button.disabled ? 'Tài khoản đang đăng nhập' : `${button.textContent} tài khoản`;
    button.onclick = ()=>toggleStudentStatus(u,button); row.lastElementChild.appendChild(button); body.appendChild(row);
  });
}
async function toggleStudentStatus(user,button) {
  if (!await askConfirmation(`${user.is_active ? 'Khóa' : 'Mở khóa'} tài khoản?`,`${user.full_name} (${user.email}). ${user.is_active ? 'Học viên sẽ không thể đăng nhập khi tài khoản bị khóa.' : 'Học viên có thể đăng nhập trở lại.'}`,user.is_active ? 'Khóa tài khoản' : 'Mở khóa',user.is_active)) return;
  button.disabled = true;
  try { const data = await apiRequest(`/api/admin/users/${encodeURIComponent(user.id)}/toggle-status`,{method:'PATCH'}); showToast(data.message); await refreshStudents(); }
  catch (error) { showToast(error.message,'error'); button.disabled = false; }
}
function populateAiTargetLessons(preselect = null) {
  const select = $('aiTargetLessonSelect'); select.replaceChildren();
  (currentCurriculum.chapters || []).forEach(ch=>{
    const group = document.createElement('optgroup'); group.label = ch.title;
    (ch.lessons || []).forEach(l=>{ const option = new Option(l.title,l.id); option.selected = l.id === preselect; group.appendChild(option); });
    if (group.children.length) select.appendChild(group);
  });
  if (!select.children.length) select.appendChild(new Option('Chưa có bài học. Hãy thêm bài trước.',''));
  const canInsert = Boolean(select.value && currentAiGeneratedQuestion && generatedLanguage === currentLanguage);
  $('btnInsertAi').disabled = !canInsert;
  if ($('btnInsertAllAi')) $('btnInsertAllAi').disabled = !canInsert;
}
function switchAiSourceMode(mode) {
  currentAiSourceMode = mode;
  const isTopic = mode === 'topic', isText = mode === 'text', isFile = mode === 'file';
  if ($('tabAiModeTopic')) { $('tabAiModeTopic').className = isTopic ? 'active' : ''; $('tabAiModeTopic').setAttribute('aria-selected', String(isTopic)); }
  if ($('tabAiModeText')) { $('tabAiModeText').className = isText ? 'active' : ''; $('tabAiModeText').setAttribute('aria-selected', String(isText)); }
  if ($('tabAiModeFile')) { $('tabAiModeFile').className = isFile ? 'active' : ''; $('tabAiModeFile').setAttribute('aria-selected', String(isFile)); }

  if ($('aiModeTopicBox')) $('aiModeTopicBox').hidden = !isTopic;
  if ($('aiModeTextBox')) $('aiModeTextBox').hidden = !isText;
  if ($('aiModeFileBox')) $('aiModeFileBox').hidden = !isFile;
  if ($('aiExtraTopicBox')) $('aiExtraTopicBox').hidden = isTopic;
}
function updateAiTextCharCount() {
  const count = ($('aiSourceTextInput')?.value || '').length;
  if ($('aiTextCharCount')) $('aiTextCharCount').textContent = `${count.toLocaleString('vi-VN')} ký tự`;
}
function handleAiFileUpload(event) {
  const file = event?.target?.files?.[0];
  if (!file) {
    currentAiFileContent = ''; currentAiFileName = '';
    if ($('aiFilePreviewMeta')) $('aiFilePreviewMeta').hidden = true;
    return;
  }
  if (file.size > 5 * 1024 * 1024) {
    showToast('File tài liệu quá lớn. Vui lòng chọn file dưới 5MB.','warning');
    if (event.target) event.target.value = '';
    currentAiFileContent = ''; currentAiFileName = '';
    if ($('aiFilePreviewMeta')) $('aiFilePreviewMeta').hidden = true;
    return;
  }
  const reader = new FileReader();
  reader.onload = e => {
    currentAiFileContent = typeof e.target?.result === 'string' ? e.target.result : '';
    currentAiFileName = file.name;
    const previewEl = $('aiFilePreviewMeta');
    if (previewEl) {
      const sizeKb = (file.size / 1024).toFixed(1);
      previewEl.hidden = false;
      previewEl.innerHTML = `<span class="file-meta-pill"><span>📄 ${escapeHtml(file.name)} (${sizeKb} KB · ${currentAiFileContent.length.toLocaleString('vi-VN')} ký tự)</span><button type="button" class="file-remove-btn" onclick="clearAiUploadedFile()" title="Xóa file đã chọn" aria-label="Xóa file đã chọn">×</button></span>`;
    }
    showToast(`Đã nạp file: ${file.name}`);
  };
  reader.onerror = () => {
    showToast('Không thể đọc file tài liệu. Vui lòng kiểm tra lại.','error');
    clearAiUploadedFile(true);
  };
  reader.readAsText(file, 'UTF-8');
}
function clearAiUploadedFile(silent = false) {
  currentAiFileContent = '';
  currentAiFileName = '';
  if ($('aiFileInput')) $('aiFileInput').value = '';
  if ($('aiFilePreviewMeta')) { $('aiFilePreviewMeta').hidden = true; $('aiFilePreviewMeta').innerHTML = ''; }
  if (!silent) showToast('Đã xóa file tài liệu.');
}
function updateAiProgress(completed, total, label) {
  const box = $('aiProgressBox');
  if (!box) return;
  const fill = $('aiProgressBarFill');
  const pctEl = $('aiProgressPercent');
  const wrap = $('aiProgressBarWrap');
  const isWaitingFirst = completed <= 0;
  const pct = total > 0 ? Math.min(100, Math.round((completed / total) * 100)) : 0;
  box.hidden = false;
  if ($('aiProgressText')) $('aiProgressText').textContent = label;
  if (pctEl) pctEl.textContent = isWaitingFirst ? 'Đang chạy…' : `${pct}%`;
  if (fill) {
    fill.classList.toggle('indeterminate', isWaitingFirst);
    fill.classList.toggle('working', !isWaitingFirst && pct < 100);
    fill.style.width = isWaitingFirst ? '38%' : `${pct}%`;
  }
  if (wrap) {
    if (isWaitingFirst) wrap.removeAttribute('aria-valuenow');
    else wrap.setAttribute('aria-valuenow', String(pct));
  }
}
function hideAiProgress() {
  if ($('aiProgressBox')) $('aiProgressBox').hidden = true;
}
function openAiModalForCurrentLesson() {
  const lesson = getActiveLesson(); if (!lesson) return;
  switchMainView('ai'); switchAiSourceMode('topic');
  if ($('aiTopicInput')) $('aiTopicInput').value = lesson.title;
  populateAiTargetLessons(lesson.id);
}
async function switchAiLanguage(value) {
  const language = value === 'C' ? 'c' : 'python';
  if (!await switchLanguage(language)) $('aiLangSelect').value = currentLanguage === 'c' ? 'C' : 'Python';
  populateAiTargetLessons();
}
const autoCodeRows = value => {
  const lines = String(value || '').split('\n').length;
  return Math.min(Math.max(lines, 2), 14);
};
function updateCodeTextareaHeight(el) {
  if (!el) return;
  el.rows = autoCodeRows(el.value);
}
function renderAiBatchNav() {
  const container = $('aiBatchNav');
  if (!container) return;
  const total = currentAiGeneratedQuestions?.length || 0;
  if (!total) {
    container.hidden = true; container.innerHTML = ''; return;
  }
  container.hidden = false;
  container.innerHTML = `
    <div class="ai-batch-pills">
      ${total > 1 ? `<span class="control-label">Bộ đề (${total} câu):</span>
      ${currentAiGeneratedQuestions.map((_, i) => `
        <button type="button" class="btn ${i === currentAiPreviewIndex ? 'primary' : ''}" onclick="selectAiPreviewIndex(${i})">Câu ${i + 1}</button>
      `).join('')}` : `<span class="control-label">Câu hỏi nháp</span>`}
    </div>
    <div class="ai-batch-actions">
      <div class="editor-tabs" role="group" aria-label="Chế độ xem câu hỏi AI">
        <button type="button" class="${aiPreviewMode === 'preview' ? 'active' : ''}" onclick="setAiPreviewMode('preview')">Xem trước</button>
        <button type="button" class="${aiPreviewMode === 'edit' ? 'active' : ''}" onclick="setAiPreviewMode('edit')">Chỉnh sửa</button>
      </div>
      ${total > 1 ? `<button type="button" class="text-button danger" onclick="removeAiPreviewAt(${currentAiPreviewIndex})">Bỏ câu này</button>` : ''}
    </div>
  `;
}
function setAiPreviewMode(mode) {
  aiPreviewMode = mode === 'edit' ? 'edit' : 'preview';
  renderAiBatchNav();
  renderAiCurrentPreview();
}
function updateAiDraftField(field, value) {
  const q = currentAiGeneratedQuestions[currentAiPreviewIndex];
  if (!q) return;
  q[field] = value;
  currentAiGeneratedQuestion = q;
}
function updateAiDraftOption(idx, value) {
  const q = currentAiGeneratedQuestions[currentAiPreviewIndex];
  if (!q) return;
  if (!Array.isArray(q.options)) q.options = ['', '', '', ''];
  q.options[idx] = value;
  currentAiGeneratedQuestion = q;
}
function updateAiDraftCorrectIdx(idx) {
  const q = currentAiGeneratedQuestions[currentAiPreviewIndex];
  if (!q) return;
  q.correctAnswerIdx = Number(idx);
  currentAiGeneratedQuestion = q;
  renderAiCurrentPreview();
}
function renderAiDraftEditor(q) {
  const isFill = questionType(q) === 'FILL_BLANK';
  const options = Array.isArray(q.options) ? q.options : ['', '', '', ''];
  return `
    <div class="ai-draft-editor">
      <div class="editor-section">
        <label for="aiEditQuestionText">Nội dung câu hỏi</label>
        <textarea id="aiEditQuestionText" rows="2" oninput="updateAiDraftField('questionText', this.value)">${escapeHtml(q.questionText || '')}</textarea>
        <label for="aiEditCodeSnippet">Đoạn code minh họa (tùy chọn)</label>
        <textarea id="aiEditCodeSnippet" class="code-editor" rows="${autoCodeRows(q.codeSnippet)}" spellcheck="false" oninput="updateAiDraftField('codeSnippet', this.value);updateCodeTextareaHeight(this)">${escapeHtml(q.codeSnippet || '')}</textarea>
      </div>
      <div class="editor-section">
        ${isFill
          ? `<label for="aiEditFillAnswer">Đáp án đúng (điền khuyết)</label>
             <input id="aiEditFillAnswer" type="text" value="${escapeHtml(options[0] || '')}" oninput="updateAiDraftOption(0, this.value)">`
          : `<label>Các lựa chọn &amp; đánh dấu đáp án đúng</label>
             <div class="options-list">
               ${[0, 1, 2, 3].map(i => `
                 <div class="option-row ${q.correctAnswerIdx === i ? 'correct' : ''}">
                   <label><input type="radio" name="aiDraftCorrect" ${q.correctAnswerIdx === i ? 'checked' : ''} onchange="updateAiDraftCorrectIdx(${i})"><span>${String.fromCharCode(65 + i)}</span></label>
                   <input type="text" value="${escapeHtml(options[i] || '')}" oninput="updateAiDraftOption(${i}, this.value)">
                   <span class="correct-label">${q.correctAnswerIdx === i ? 'Đúng' : ''}</span>
                 </div>
               `).join('')}
             </div>`}
      </div>
      <div class="editor-section">
        <label for="aiEditExplanation">Giải thích đáp án</label>
        <textarea id="aiEditExplanation" rows="2" oninput="updateAiDraftField('explanation', this.value)">${escapeHtml(q.explanation || '')}</textarea>
      </div>
      ${renderSourcesSectionHtml(q.sources, false)}
    </div>
  `;
}
function removeAiPreviewAt(index) {
  if (!currentAiGeneratedQuestions || currentAiGeneratedQuestions.length <= 1) return;
  currentAiGeneratedQuestions.splice(index, 1);
  currentAiPreviewIndex = Math.min(index, currentAiGeneratedQuestions.length - 1);
  currentAiGeneratedQuestion = currentAiGeneratedQuestions[currentAiPreviewIndex] || null;
  renderAiBatchNav(); renderAiCurrentPreview();
}
function selectAiPreviewIndex(index) {
  if (index < 0 || index >= currentAiGeneratedQuestions.length) return;
  currentAiPreviewIndex = index;
  currentAiGeneratedQuestion = currentAiGeneratedQuestions[index];
  renderAiBatchNav();
  renderAiCurrentPreview();
}
function renderAiCurrentPreview() {
  if (!currentAiGeneratedQuestion) return;
  const total = currentAiGeneratedQuestions.length;
  $('previewStatusBadge').textContent = total > 1
    ? `Câu ${currentAiPreviewIndex + 1}/${total} · Cần kiểm tra trước khi xuất bản`
    : 'Bản nháp · Cần kiểm tra trước khi xuất bản';
  $('aiPreviewContent').innerHTML = aiPreviewMode === 'edit'
    ? renderAiDraftEditor(currentAiGeneratedQuestion)
    : questionPreview(currentAiGeneratedQuestion);
  $('aiPreviewFooter').hidden = false;
  if ($('btnInsertAllAi')) {
    $('btnInsertAllAi').hidden = total <= 1;
    $('btnInsertAllAi').textContent = `Thêm tất cả (${total} câu) vào giáo trình`;
  }
  if ($('btnAppendAi')) $('btnAppendAi').hidden = total === 0;
  populateAiTargetLessons(selectedLessonId);
}
const AI_MATRIX_FIELDS = [
  { id: 'aiMixEasyMc', difficulty: 'Dễ', diffLabel: 'Cơ bản', questionType: 'MULTIPLE_CHOICE' },
  { id: 'aiMixEasyFill', difficulty: 'Dễ', diffLabel: 'Cơ bản', questionType: 'FILL_BLANK' },
  { id: 'aiMixMedMc', difficulty: 'Trung bình', diffLabel: 'Trung bình', questionType: 'MULTIPLE_CHOICE' },
  { id: 'aiMixMedFill', difficulty: 'Trung bình', diffLabel: 'Trung bình', questionType: 'FILL_BLANK' },
  { id: 'aiMixHardMc', difficulty: 'Khó', diffLabel: 'Nâng cao', questionType: 'MULTIPLE_CHOICE' },
  { id: 'aiMixHardFill', difficulty: 'Khó', diffLabel: 'Nâng cao', questionType: 'FILL_BLANK' }
];
function switchAiPlanMode(mode) {
  currentAiPlanMode = mode === 'matrix' ? 'matrix' : 'quick';
  const isMatrix = currentAiPlanMode === 'matrix';
  if ($('tabAiPlanQuick')) { $('tabAiPlanQuick').className = !isMatrix ? 'active' : ''; $('tabAiPlanQuick').setAttribute('aria-selected', String(!isMatrix)); }
  if ($('tabAiPlanMatrix')) { $('tabAiPlanMatrix').className = isMatrix ? 'active' : ''; $('tabAiPlanMatrix').setAttribute('aria-selected', String(isMatrix)); }
  if ($('aiQuickPlanBox')) $('aiQuickPlanBox').hidden = isMatrix;
  if ($('aiMatrixPlanBox')) $('aiMatrixPlanBox').hidden = !isMatrix;
  if (isMatrix) updateAiMatrixSummary();
  else updateAiQuickHint('');
}
function updateAiQuickHint(text, isWarn = false) {
  const hint = $('aiCountHint');
  if (!hint) return;
  hint.hidden = !text;
  hint.textContent = text;
  hint.className = `field-hint${isWarn ? ' warn-text' : ''}`;
}
function setAiCount(value) {
  const safe = Math.min(Math.max(parseInt(value, 10) || 1, 1), MAX_AI_TOTAL_PER_RUN);
  if ($('aiCountSelect')) $('aiCountSelect').value = String(safe);
  updateAiQuickHint('');
  syncAiCountChips();
}
function handleAiCountInput(input) {
  if (!input) return;
  const raw = input.value.trim();
  if (!raw) { syncAiCountChips(); return; }
  const n = parseInt(raw, 10);
  if (!Number.isFinite(n)) { input.value = '1'; updateAiQuickHint('Chỉ nhập số nguyên từ 1 đến 20.', true); }
  else if (n > MAX_AI_TOTAL_PER_RUN) {
    input.value = String(MAX_AI_TOTAL_PER_RUN);
    updateAiQuickHint(`Đã tự giới hạn tối đa ${MAX_AI_TOTAL_PER_RUN} câu mỗi lần tạo. Cần thêm thì dùng “+ Tạo thêm vào bộ đề”.`, true);
  } else if (n < 1) {
    input.value = '1';
    updateAiQuickHint('Số lượng tối thiểu là 1 câu.', true);
  } else {
    updateAiQuickHint(n > MAX_AI_BATCH_SIZE ? `Sẽ tự chia thành ${Math.ceil(n / MAX_AI_BATCH_SIZE)} lô (≤${MAX_AI_BATCH_SIZE} câu/lô).` : '');
  }
  syncAiCountChips();
}
function finalizeAiCountInput(input) {
  if (!input) return;
  const n = parseInt(input.value, 10);
  if (!Number.isFinite(n) || n < 1) input.value = '1';
  else if (n > MAX_AI_TOTAL_PER_RUN) input.value = String(MAX_AI_TOTAL_PER_RUN);
  else input.value = String(n);
  syncAiCountChips();
}
function syncAiCountChips() {
  const val = parseInt($('aiCountSelect')?.value || '0', 10);
  document.querySelectorAll('.ai-count-chips .chip-btn').forEach(btn => {
    btn.classList.toggle('active', parseInt(btn.dataset.count, 10) === val);
  });
}
function handleAiMatrixInput(input) {
  if (input && input.value.trim() !== '') {
    const n = parseInt(input.value, 10);
    if (!Number.isFinite(n) || n < 0) input.value = '0';
    else if (n > MAX_AI_TOTAL_PER_RUN) input.value = String(MAX_AI_TOTAL_PER_RUN);
  }
  updateAiMatrixSummary();
}
function finalizeAiMatrixInput(input) {
  if (!input) return;
  const n = parseInt(input.value, 10);
  if (!Number.isFinite(n) || n < 0) input.value = '0';
  else if (n > MAX_AI_TOTAL_PER_RUN) input.value = String(MAX_AI_TOTAL_PER_RUN);
  else input.value = String(n);
  updateAiMatrixSummary();
}
function getAiMatrixBatches() {
  const batches = [];
  let mcTotal = 0, fillTotal = 0;
  for (const field of AI_MATRIX_FIELDS) {
    const count = Math.min(Math.max(parseInt($(field.id)?.value || '0', 10) || 0, 0), MAX_AI_TOTAL_PER_RUN);
    if (count <= 0) continue;
    if (field.questionType === 'MULTIPLE_CHOICE') mcTotal += count; else fillTotal += count;
    let remaining = count;
    while (remaining > 0) {
      const size = Math.min(MAX_AI_BATCH_SIZE, remaining);
      batches.push({ questionType: field.questionType, difficulty: field.difficulty, diffLabel: field.diffLabel, count: size });
      remaining -= size;
    }
  }
  return { batches, mcTotal, fillTotal, total: mcTotal + fillTotal };
}
function updateAiMatrixSummary() {
  const el = $('aiMatrixSummary');
  const { batches, mcTotal, fillTotal, total } = getAiMatrixBatches();
  if (!el) return;
  if (total === 0) {
    el.className = 'field-hint error-text';
    el.textContent = 'Nhập ít nhất 1 câu ở một ô bất kỳ để tạo.';
  } else if (total > MAX_AI_TOTAL_PER_RUN) {
    el.className = 'field-hint error-text';
    el.textContent = `Tổng ${total} câu vượt giới hạn ${MAX_AI_TOTAL_PER_RUN} câu/lần. Hãy giảm bớt hoặc dùng “+ Tạo thêm vào bộ đề”.`;
  } else {
    el.className = 'field-hint';
    el.textContent = `Tổng: ${total} câu (${mcTotal} trắc nghiệm · ${fillTotal} điền đáp án) · ${batches.length} lô.`;
  }
}
function splitIntoAiBatches(questionType, difficulty, totalCount) {
  const diffLabel = difficulty === 'Dễ' ? 'Cơ bản' : difficulty === 'Khó' ? 'Nâng cao' : 'Trung bình';
  const chunks = [];
  let remaining = totalCount;
  while (remaining > 0) {
    const size = Math.min(MAX_AI_BATCH_SIZE, remaining);
    chunks.push({ questionType, difficulty, diffLabel, count: size });
    remaining -= size;
  }
  return chunks;
}
function buildAiBatches() {
  if (currentAiPlanMode === 'matrix') {
    const { batches, total } = getAiMatrixBatches();
    if (total < 1) return { error: 'Vui lòng nhập ít nhất 1 câu hỏi trong bảng phối hợp.' };
    if (total > MAX_AI_TOTAL_PER_RUN) return { error: `Tổng cộng ${total} câu vượt giới hạn ${MAX_AI_TOTAL_PER_RUN} câu mỗi lần tạo.` };
    return { batches, total };
  }
  const rawCount = parseInt($('aiCountSelect')?.value || '1', 10);
  if (!Number.isInteger(rawCount) || rawCount < 1) return { error: 'Số lượng câu phải là số nguyên từ 1 đến 20.' };
  const clamped = Math.min(rawCount, MAX_AI_TOTAL_PER_RUN);
  if (clamped !== rawCount && $('aiCountSelect')) {
    $('aiCountSelect').value = String(clamped);
    syncAiCountChips();
  }
  const difficulty = $('aiDifficultySelect')?.value || 'Trung bình';
  const questionType = $('aiQuestionTypeSelect')?.value || 'MULTIPLE_CHOICE';
  return { batches: splitIntoAiBatches(questionType, difficulty, clamped), total: clamped };
}
function stopAiGeneration() {
  if (!isAiGenerating) return;
  aiAbortRequested = true;
  if ($('btnStopAi')) { $('btnStopAi').disabled = true; $('btnStopAi').textContent = 'Đang dừng…'; }
}
async function generateAiQuestion(event, append = false) {
  event?.preventDefault();
  if (isAiGenerating) return;
  const language = $('aiLangSelect').value === 'C' ? 'c' : 'python';
  let topic = '', sourceText = '';

  if (currentAiSourceMode === 'topic') {
    topic = $('aiTopicInput')?.value.trim() || '';
    if (!topic) return showToast('Nhập chủ đề cần soạn.','warning');
  } else if (currentAiSourceMode === 'text') {
    sourceText = $('aiSourceTextInput')?.value.trim() || '';
    if (!sourceText) return showToast('Vui lòng dán nội dung văn bản tài liệu nguồn.','warning');
    topic = $('aiExtraTopicInput')?.value.trim() || 'Trích xuất từ tài liệu giáo trình';
  } else if (currentAiSourceMode === 'file') {
    sourceText = currentAiFileContent.trim();
    if (!sourceText) return showToast('Vui lòng chọn file tài liệu nguồn hợp lệ.','warning');
    topic = $('aiExtraTopicInput')?.value.trim() || (currentAiFileName ? `Tài liệu: ${currentAiFileName}` : 'Trích xuất từ file tài liệu');
  }

  const plan = buildAiBatches();
  if (plan.error) return showToast(plan.error, 'warning');
  const { batches, total } = plan;

  if (append) {
    if (!currentAiGeneratedQuestions.length) append = false;
    else if (generatedLanguage && generatedLanguage !== language) {
      return showToast('Đang có bộ đề ngôn ngữ khác. Hãy chọn cùng ngôn ngữ hoặc bấm "Tạo bộ mới".', 'warning');
    } else if (currentAiGeneratedQuestions.length + total > MAX_AI_DRAFT_QUESTIONS) {
      return showToast(`Bộ đề tạm tối đa ${MAX_AI_DRAFT_QUESTIONS} câu. Hãy thêm vào bài học trước khi tạo tiếp.`, 'warning');
    }
  }

  const generation = ++aiGeneration;
  isAiGenerating = true;
  aiAbortRequested = false;

  if (!append) {
    aiPreviewMode = 'preview';
    currentAiGeneratedQuestion = null; currentAiGeneratedQuestions = []; currentAiPreviewIndex = 0;
    $('aiPreviewFooter').hidden = true; if ($('aiBatchNav')) $('aiBatchNav').hidden = true;
    if ($('btnAppendAi')) $('btnAppendAi').hidden = true;
  }

  $('btnTriggerAi').disabled = true; $('btnTriggerAi').textContent = 'Đang tạo…';
  if ($('btnAppendAi')) $('btnAppendAi').disabled = true;
  if ($('btnStopAi')) { $('btnStopAi').hidden = false; $('btnStopAi').disabled = false; $('btnStopAi').textContent = 'Dừng'; }

  const displayLabel = topic || (sourceText ? 'Tài liệu nguồn' : 'Câu hỏi AI');
  if (!currentAiGeneratedQuestions.length) {
    $('aiPreviewContent').innerHTML = emptyState('Đang soạn câu hỏi',`Chủ đề / Nguồn: ${displayLabel} (${total} câu)`,'✦');
  }

  const sourceName = currentAiSourceMode === 'file'
    ? (currentAiFileName || 'File tài liệu Admin tải lên')
    : (currentAiSourceMode === 'text' ? 'Văn bản tài liệu Admin dán' : '');
  if (sourceText.length > 50000) {
    showToast('Tài liệu vượt 50.000 ký tự, hệ thống sẽ chỉ dùng 50.000 ký tự đầu tiên.', 'warning');
  }

  let addedInRun = 0;
  let stoppedOrFailedMessage = null;
  try {
    for (let i = 0; i < batches.length; i++) {
      if (aiAbortRequested) {
        stoppedOrFailedMessage = `Đã dừng theo yêu cầu. Giữ lại ${addedInRun} câu vừa tạo.`;
        break;
      }
      const batch = batches[i];
      const typeLabel = batch.questionType === 'FILL_BLANK' ? 'Điền đáp án' : 'Trắc nghiệm';
      const statusText = batches.length > 1
        ? `Đang tạo lô ${i + 1}/${batches.length} (${addedInRun}/${total} câu) · ${batch.diffLabel} · ${typeLabel}…`
        : `Đang tạo ${batch.count} câu · ${batch.diffLabel} · ${typeLabel}…`;
      $('previewStatusBadge').textContent = statusText;
      updateAiProgress(addedInRun, total, statusText);

      const excludeQuestions = currentAiGeneratedQuestions
        .slice(-20)
        .map(q => String(q.questionText || '').trim().slice(0, 140))
        .filter(Boolean);

      const data = await apiRequest('/api/ai/generate-question',{
        method:'POST',
        body:JSON.stringify({
          language:language === 'c' ? 'C' : 'Python',
          topic,
          sourceText: sourceText.slice(0, 50000),
          sourceName,
          count: batch.count,
          difficulty: batch.difficulty,
          questionType: batch.questionType,
          excludeQuestions
        })
      });
      if (generation !== aiGeneration) return;

      const batchQuestions = Array.isArray(data.questions) && data.questions.length ? data.questions : (data.question ? [data.question] : []);
      if (!batchQuestions.length) throw new Error('AI không trả về câu hỏi nào cho lô này.');

      const prevCount = currentAiGeneratedQuestions.length;
      currentAiGeneratedQuestions = currentAiGeneratedQuestions.concat(batchQuestions);
      addedInRun += batchQuestions.length;
      generatedLanguage = language;
      currentAiPreviewIndex = append && i === 0 ? prevCount : (currentAiPreviewIndex < currentAiGeneratedQuestions.length ? currentAiPreviewIndex : 0);
      currentAiGeneratedQuestion = currentAiGeneratedQuestions[currentAiPreviewIndex] || currentAiGeneratedQuestions[0] || null;
      updateAiProgress(addedInRun, total, `Đã tạo ${addedInRun}/${total} câu (xong lô ${i + 1}/${batches.length})`);
      renderAiBatchNav();
      renderAiCurrentPreview();
    }

    if (generation !== aiGeneration) return;
    if (stoppedOrFailedMessage) {
      showToast(stoppedOrFailedMessage, 'warning');
    } else if (batches.length > 1 || append) {
      showToast(append
        ? `Đã thêm ${addedInRun} câu mới. Tổng bộ đề hiện có ${currentAiGeneratedQuestions.length} câu.`
        : `Đã tạo xong ${currentAiGeneratedQuestions.length} câu hỏi qua ${batches.length} lô.`);
    }
    if (language !== currentLanguage) showToast('Chọn đúng ngôn ngữ giáo trình để thêm câu hỏi này.','warning');
  } catch (error) {
    if (generation !== aiGeneration) return;
    if (currentAiGeneratedQuestions.length > 0) {
      renderAiBatchNav();
      renderAiCurrentPreview();
      showToast(`Lô tiếp theo bị lỗi (${error.message}). Đã giữ lại ${currentAiGeneratedQuestions.length} câu hiện có.`, 'warning');
    } else {
      $('previewStatusBadge').textContent = 'Chưa tạo được câu hỏi';
      $('aiPreviewContent').innerHTML = emptyState('Không tạo được câu hỏi',error.message,'!');
    }
  } finally {
    if (generation === aiGeneration) {
      isAiGenerating = false;
      aiAbortRequested = false;
      hideAiProgress();
      $('btnTriggerAi').disabled = false;
      $('btnTriggerAi').textContent = '✦ Tạo bộ mới';
      if ($('btnAppendAi')) {
        $('btnAppendAi').disabled = false;
        $('btnAppendAi').hidden = currentAiGeneratedQuestions.length === 0;
      }
      if ($('btnStopAi')) {
        $('btnStopAi').hidden = true;
        $('btnStopAi').disabled = false;
        $('btnStopAi').textContent = 'Dừng';
      }
    }
  }
}
function insertAiQuestionToLesson(insertAll = false) {
  if (!currentAiGeneratedQuestion || generatedLanguage !== currentLanguage || isLoading) return;
  const id = $('aiTargetLessonSelect').value, chapter = currentCurriculum.chapters.find(ch=>ch.lessons.some(l=>l.id === id));
  const lesson = chapter?.lessons.find(l=>l.id === id); if (!lesson) return;

  const toInsert = insertAll && currentAiGeneratedQuestions.length ? currentAiGeneratedQuestions : [currentAiGeneratedQuestion];
  for (let i = 0; i < toInsert.length; i++) {
    const item = toInsert[i];
    const type = questionType(item);
    const label = toInsert.length > 1 ? `Câu ${i + 1}: ` : '';
    if (!String(item?.questionText || '').trim()) {
      return showToast(`${label}Nội dung câu hỏi đang trống. Hãy kiểm tra lại trong mục Chỉnh sửa.`, 'warning');
    }
    if (type === 'FILL_BLANK') {
      if (!String(item.options?.[0] || '').trim()) {
        return showToast(`${label}Thiếu đáp án điền khuyết.`, 'warning');
      }
    } else if (!Array.isArray(item.options) || item.options.length < 2 || item.options.some(opt => !String(opt || '').trim()) || !Number.isInteger(item.correctAnswerIdx) || item.correctAnswerIdx < 0 || item.correctAnswerIdx >= item.options.length) {
      return showToast(`${label}Vui lòng điền đủ lựa chọn và đánh dấu đáp án đúng.`, 'warning');
    }
  }

  toInsert.forEach(qItem => {
    const q = structuredClone(qItem); q.id = newId(lesson.id+'_q');
    if (questionType(q) === 'FILL_BLANK') q.correctAnswerIdx = -1;
    lesson.questions.push(q);
  });

  aiPreviewMode = 'preview';
  markModified(); currentAiGeneratedQuestion = null; currentAiGeneratedQuestions = [];
  $('aiPreviewFooter').hidden = true; if ($('aiBatchNav')) $('aiBatchNav').hidden = true;
  if ($('btnAppendAi')) $('btnAppendAi').hidden = true;
  switchMainView('curriculum'); selectLesson(chapter.id,lesson.id); selectedQuestionIndex = lesson.questions.length-1; renderQuestions();
  showToast(toInsert.length > 1
    ? `Đã thêm ${toInsert.length} câu hỏi vào bài học. Kiểm tra và lưu để xuất bản.`
    : 'Đã thêm bản nháp. Kiểm tra nội dung và lưu để xuất bản.'
  );
}
function showToast(message,type = '') {
  const toast = document.createElement('div'); toast.className = 'toast ' + type; toast.textContent = message;
  $('toastContainer').appendChild(toast); setTimeout(()=>toast.remove(),type === 'error' ? 8500 : 4500);
}

// ── QUẢN LÝ MINIGAMES OTA TRÊN WEB ADMIN CMS ──
let currentGameType = 'rush';
let currentGameLang = 'python';
let currentGameCatalog = null;
let editingGameQuestionIndex = -1;
let hasGameUnsavedChanges = false;
let gameLoadGeneration = 0;

async function switchGameType(type) {
  if (currentGameType === type) return;
  if (hasGameUnsavedChanges && !await askConfirmation('Chuyển trò chơi?', 'Các thay đổi trò chơi chưa xuất bản sẽ bị mất.', 'Chuyển trò chơi', true)) return;
  currentGameType = type;
  $('tabGameRush').classList.toggle('active', type === 'rush');
  $('tabGameBugHunt').classList.toggle('active', type === 'bughunt');
  loadGameCatalog();
}

async function switchGameLang(lang) {
  if (currentGameLang === lang) return;
  if (hasGameUnsavedChanges && !await askConfirmation('Đổi ngôn ngữ trò chơi?', 'Các thay đổi trò chơi chưa xuất bản sẽ bị mất.', 'Đổi ngôn ngữ', true)) return;
  currentGameLang = lang;
  $('tabGameLangPython').classList.toggle('active', lang === 'python');
  $('tabGameLangC').classList.toggle('active', lang === 'c');
  loadGameCatalog();
}

function markGameUnsaved() {
  hasGameUnsavedChanges = true;
  $('btnPublishGameOta').textContent = 'Xuất bản (Chưa lưu)';
  $('btnPublishGameOta').classList.add('pulse');
}

function resetGameUnsaved() {
  hasGameUnsavedChanges = false;
  $('btnPublishGameOta').textContent = 'Xuất bản';
  $('btnPublishGameOta').classList.remove('pulse');
}

async function loadGameCatalog() {
  const gen = ++gameLoadGeneration;
  const reqType = currentGameType;
  const reqLang = currentGameLang;
  $('gameQuestionsSubheading').textContent = 'Đang tải câu hỏi từ máy chủ…';
  $('gameQuestionsContainer').innerHTML = '<div class="table-message">Đang nạp ngân hàng câu hỏi…</div>';
  try {
    const res = await apiRequest(`/api/admin/games/catalog?gameType=${reqType}&language=${reqLang}`);
    if (gen !== gameLoadGeneration || reqType !== currentGameType || reqLang !== currentGameLang) return;
    currentGameCatalog = res.data;
    resetGameUnsaved();

    $('gameRevisionBadge').textContent = `v${currentGameCatalog.revision || 1}`;
    $('gameLastUpdated').textContent = currentGameCatalog.updatedAt
      ? `Cập nhật: ${new Date(currentGameCatalog.updatedAt).toLocaleString('vi-VN')}`
      : 'Bản tĩnh mặc định';

    $('cfgRoundSeconds').value = currentGameCatalog.roundSeconds || 75;
    $('cfgMaxLives').value = currentGameCatalog.maxLives || 3;
    $('cfgMaxAnswers').value = currentGameCatalog.maxAnswers || 30;

    const tiers = currentGameCatalog.tiers || [];
    const tierEls = [
      ['tierBronzeCount', 'Đồng', tiers[0]],
      ['tierSilverCount', 'Bạc', tiers[1]],
      ['tierGoldCount', 'Vàng', tiers[2]],
    ];
    for (const [id, label, t] of tierEls) {
      if (!t || !$(id)) continue;
      const pill = $(id).parentElement;
      if (pill) {
        pill.innerHTML = `${escapeHtml(t.label || label)}: ≥<span id="${id}">${escapeHtml(String(t.minCorrect))}</span> đúng (+${escapeHtml(String(t.xp ?? 0))} XP · +${escapeHtml(String(t.gems ?? 0))} Kim cương)`;
      }
    }

    renderGameQuestions();
  } catch (err) {
    if (gen !== gameLoadGeneration) return;
    showToast(`Lỗi tải dữ liệu trò chơi: ${err.message}`, 'error');
    $('gameQuestionsSubheading').textContent = 'Không thể tải câu hỏi';
    $('gameQuestionsContainer').innerHTML = `<div class="table-message">${escapeHtml(err.message)}</div>`;
  }
}

function renderGameQuestions() {
  if (!currentGameCatalog || !Array.isArray(currentGameCatalog.questions)) return;
  const query = ($('gameQuestionSearch').value || '').trim().toLowerCase();
  const levelFilter = $('gameLevelFilter')?.value || 'all';
  const isRush = currentGameType === 'rush';

  const filtered = currentGameCatalog.questions.filter(q => {
    if (levelFilter !== 'all' && String(q.level || 1) !== levelFilter) return false;
    if (!query) return true;
    const matchId = String(q.id || '').toLowerCase().includes(query);
    const matchCode = String(q.code || '').toLowerCase().includes(query);
    const matchAnswer = isRush
      ? String(q.answer || '').toLowerCase().includes(query)
      : String(q.bugName || '').toLowerCase().includes(query);
    return matchId || matchCode || matchAnswer;
  });

  $('gameQuestionsHeading').textContent = `${isRush ? 'Đoán nhanh Output' : 'Săn lỗi Code'} · ${currentGameLang.toUpperCase()}`;
  $('gameQuestionsSubheading').textContent = `Tổng cộng: ${currentGameCatalog.questions.length} câu (${filtered.length} câu hiển thị)`;

  const container = $('gameQuestionsContainer');
  container.replaceChildren();

  if (!filtered.length) {
    container.innerHTML = '<div class="table-message" style="grid-column: 1/-1;">Không tìm thấy câu hỏi phù hợp.</div>';
    return;
  }

  filtered.forEach((q) => {
    const originalIndex = currentGameCatalog.questions.indexOf(q);
    const card = document.createElement('article');
    card.className = 'game-q-card';

    const lvlClass = q.level === 3 ? 'lvl-3' : q.level === 2 ? 'lvl-2' : 'lvl-1';
    const lvlText = q.level === 3 ? 'Khó' : q.level === 2 ? 'Vừa' : 'Dễ';

    let detailsHtml = '';
    if (isRush) {
      const wrongItems = (q.wrongAnswers || []).map(w => `<span class="game-q-wrong-item">${escapeHtml(w)}</span>`).join('');
      detailsHtml = `
        <div class="game-q-details">
          <div class="game-q-meta-row"><span class="game-q-meta-label">Output đúng:</span><span class="game-q-correct">${escapeHtml(q.answer)}</span></div>
          <div class="game-q-meta-row"><span class="game-q-meta-label">Lựa chọn sai:</span><div class="game-q-wrong-list">${wrongItems}</div></div>
          ${q.explanation ? `<div class="game-q-meta-row"><span class="game-q-meta-label">Giải thích:</span><span class="muted">${escapeHtml(q.explanation)}</span></div>` : ''}
        </div>
      `;
    } else {
      detailsHtml = `
        <div class="game-q-details">
          <div class="game-q-meta-row"><span class="game-q-meta-label">Chủ đề:</span><strong>${escapeHtml(q.title || 'Tìm lỗi')}</strong></div>
          <div class="game-q-meta-row"><span class="game-q-meta-label">Dòng gây lỗi:</span><span class="game-q-bugline">Dòng ${q.buggyLine}</span></div>
          <div class="game-q-meta-row"><span class="game-q-meta-label">Tên lỗi:</span><span class="game-q-correct">${escapeHtml(q.bugName || '')}</span></div>
          ${q.explanation ? `<div class="game-q-meta-row"><span class="game-q-meta-label">Giải thích:</span><span class="muted">${escapeHtml(q.explanation)}</span></div>` : ''}
        </div>
      `;
    }

    card.innerHTML = `
      <div class="game-q-header">
        <span class="game-q-id">${escapeHtml(q.id)}</span>
        <span class="game-q-level ${lvlClass}">${lvlText} (Cấp ${q.level || 1})</span>
      </div>
      <pre class="game-q-code"><code>${escapeHtml(q.code)}</code></pre>
      ${detailsHtml}
      <div class="game-q-footer">
        ${isRush ? `<span id="gameVerify_${originalIndex}" class="game-verify-pill" hidden></span><button class="btn subtle" type="button" onclick="verifyGameRushOutput(${originalIndex}, this)">Chạy thử</button>` : ''}
        <button class="btn" onclick="openEditGameQuestionModal(${originalIndex})">Sửa</button>
        <button class="btn" style="color: var(--rose);" onclick="deleteGameQuestion(${originalIndex})">Xóa</button>
      </div>
    `;

    container.appendChild(card);
  });
}

function openAddGameQuestionModal() {
  editingGameQuestionIndex = -1;
  const isRush = currentGameType === 'rush';
  $('gameModalTitle').textContent = `Thêm câu hỏi ${isRush ? 'Đoán nhanh Output' : 'Săn lỗi Code'}`;
  $('gameModalDescription').textContent = `Soạn câu hỏi mới cho ngôn ngữ ${currentGameLang.toUpperCase()}.`;
  $('gameModalError').hidden = true;

  const defaultId = (isRush ? (currentGameLang === 'c' ? 'c_' : 'py_') : (currentGameLang === 'c' ? 'bh_c_' : 'bh_py_')) + Date.now().toString().slice(-4);

  renderGameModalFields({
    id: defaultId,
    level: 1,
    code: '',
    answer: '',
    wrongAnswers: ['', '', ''],
    title: '',
    buggyLine: 1,
    bugName: '',
    explanation: ''
  });

  $('gameQuestionModal').showModal();
}

function openEditGameQuestionModal(index) {
  if (!currentGameCatalog?.questions[index]) return;
  editingGameQuestionIndex = index;
  const q = currentGameCatalog.questions[index];
  const isRush = currentGameType === 'rush';

  $('gameModalTitle').textContent = `Chỉnh sửa câu ${q.id}`;
  $('gameModalDescription').textContent = `Cập nhật nội dung mã nguồn và đáp án.`;
  $('gameModalError').hidden = true;

  renderGameModalFields(q);
  $('gameQuestionModal').showModal();
}

function renderGameModalFields(data) {
  const isRush = currentGameType === 'rush';
  const container = $('gameModalFields');

  let specificFields = '';
  if (isRush) {
    const wrong = data.wrongAnswers || ['', '', ''];
    specificFields = `
      <label for="gqAnswer">Đáp án đúng (Output in ra màn hình)</label>
      <input id="gqAnswer" value="${escapeHtml(data.answer || '')}" required placeholder="Ví dụ: 14">
      <label>3 Lựa chọn gây nhiễu (Đáp án sai)</label>
      <div class="form-row-3">
        <input id="gqWrong1" value="${escapeHtml(wrong[0] || '')}" required placeholder="Sai 1">
        <input id="gqWrong2" value="${escapeHtml(wrong[1] || '')}" required placeholder="Sai 2">
        <input id="gqWrong3" value="${escapeHtml(wrong[2] || '')}" required placeholder="Sai 3">
      </div>
    `;
  } else {
    specificFields = `
      <div class="form-row">
        <div>
          <label for="gqTitle">Chủ đề câu hỏi</label>
          <input id="gqTitle" value="${escapeHtml(data.title || '')}" required placeholder="Ví dụ: Khai báo biến, Dấu hai chấm">
        </div>
        <div>
          <label for="gqBuggyLine">Dòng bị lỗi (Bắt đầu từ 1)</label>
          <input id="gqBuggyLine" type="number" min="1" max="100" value="${data.buggyLine || 1}" required>
        </div>
      </div>
      <label for="gqBugName">Tên lỗi ngắn gọn</label>
      <input id="gqBugName" value="${escapeHtml(data.bugName || '')}" required placeholder="Ví dụ: Thiếu dấu chấm phẩy ';'">
    `;
  }

  container.innerHTML = `
    <div class="form-row">
      <div>
        <label for="gqId">Mã câu hỏi (ID duy nhất)</label>
        <input id="gqId" value="${escapeHtml(data.id || '')}" required ${editingGameQuestionIndex !== -1 ? 'readonly' : ''}>
      </div>
      <div>
        <label for="gqLevel">Độ khó</label>
        <select id="gqLevel">
          <option value="1" ${data.level === 1 ? 'selected' : ''}>Cấp 1 - Dễ</option>
          <option value="2" ${data.level === 2 ? 'selected' : ''}>Cấp 2 - Vừa</option>
          <option value="3" ${data.level === 3 ? 'selected' : ''}>Cấp 3 - Khó</option>
        </select>
      </div>
    </div>
    <label for="gqCode">Đoạn mã nguồn (Code snippet)</label>
    <textarea id="gqCode" class="code-editor" rows="${autoCodeRows(data.code)}" spellcheck="false" required placeholder="Nhập code..." oninput="updateCodeTextareaHeight(this)">${escapeHtml(data.code || '')}</textarea>
    ${specificFields}
    <label for="gqExplanation">Giải thích chi tiết (Hiển thị sau khi người học làm xong)</label>
    <textarea id="gqExplanation" rows="2" placeholder="Giải thích lý do đúng/sai...">${escapeHtml(data.explanation || '')}</textarea>
  `;
}

function saveGameQuestion(event) {
  event?.preventDefault();
  const isRush = currentGameType === 'rush';
  const id = $('gqId').value.trim();
  const level = parseInt($('gqLevel').value, 10);
  const code = $('gqCode').value;
  const explanation = $('gqExplanation').value.trim();

  if (!id || !code.trim()) {
    $('gameModalError').textContent = 'Vui lòng điền mã câu hỏi và mã nguồn.';
    $('gameModalError').hidden = false;
    return;
  }

  let newQ = { id, language: currentGameLang, level, code, explanation };

  if (isRush) {
    const answer = $('gqAnswer').value.trim();
    const wrong1 = $('gqWrong1').value.trim();
    const wrong2 = $('gqWrong2').value.trim();
    const wrong3 = $('gqWrong3').value.trim();
    if (!answer || !wrong1 || !wrong2 || !wrong3) {
      $('gameModalError').textContent = 'Vui lòng nhập đầy đủ đáp án đúng và 3 lựa chọn sai.';
      $('gameModalError').hidden = false;
      return;
    }
    if (new Set([answer, wrong1, wrong2, wrong3]).size !== 4) {
      $('gameModalError').textContent = 'Đáp án đúng và 3 lựa chọn sai không được trùng nhau.';
      $('gameModalError').hidden = false;
      return;
    }
    newQ.answer = answer;
    newQ.wrongAnswers = [wrong1, wrong2, wrong3];
  } else {
    const title = $('gqTitle').value.trim();
    const buggyLine = parseInt($('gqBuggyLine').value, 10);
    const bugName = $('gqBugName').value.trim();
    const lineCount = code.split('\n').length;
    if (buggyLine < 1 || buggyLine > lineCount) {
      $('gameModalError').textContent = `Dòng lỗi phải nằm trong khoảng từ 1 đến ${lineCount} (tổng số dòng của code).`;
      $('gameModalError').hidden = false;
      return;
    }
    if (!title || !bugName) {
      $('gameModalError').textContent = 'Vui lòng nhập đầy đủ chủ đề và tên lỗi.';
      $('gameModalError').hidden = false;
      return;
    }
    newQ.title = title;
    newQ.buggyLine = buggyLine;
    newQ.bugName = bugName;
  }

  if (editingGameQuestionIndex === -1) {
    if (currentGameCatalog.questions.some(q => q.id === id)) {
      $('gameModalError').textContent = `Mã câu hỏi "${id}" đã tồn tại. Vui lòng chọn mã khác.`;
      $('gameModalError').hidden = false;
      return;
    }
    currentGameCatalog.questions.push(newQ);
    showToast(`Đã thêm câu ${id}`);
  } else {
    currentGameCatalog.questions[editingGameQuestionIndex] = newQ;
    showToast(`Đã cập nhật câu ${id}`);
  }

  $('gameQuestionModal').close();
  markGameUnsaved();
  renderGameQuestions();
}

async function deleteGameQuestion(index) {
  const q = currentGameCatalog?.questions[index];
  if (!q) return;
  if (!await askConfirmation(`Xóa câu hỏi ${q.id}?`, 'Câu hỏi này sẽ bị gỡ khỏi danh sách ván chơi.', 'Xóa câu', true)) return;
  currentGameCatalog.questions.splice(index, 1);
  markGameUnsaved();
  renderGameQuestions();
  showToast(`Đã xóa câu ${q.id}`);
}

async function publishGameOta() {
  if (!currentGameCatalog || !Array.isArray(currentGameCatalog.questions)) return;
  const button = $('btnPublishGameOta');
  if (button.disabled) return;

  const roundSeconds = parseInt($('cfgRoundSeconds').value, 10);
  const maxLives = parseInt($('cfgMaxLives').value, 10);
  const maxAnswers = parseInt($('cfgMaxAnswers').value, 10);
  if (!Number.isInteger(roundSeconds) || roundSeconds < 30 || roundSeconds > 300) {
    return showToast('Thời gian mỗi ván phải từ 30 đến 300 giây.', 'warning');
  }
  if (!Number.isInteger(maxLives) || maxLives < 1 || maxLives > 10) {
    return showToast('Số mạng phải từ 1 đến 10.', 'warning');
  }
  if (!Number.isInteger(maxAnswers) || maxAnswers < 10 || maxAnswers > 100) {
    return showToast('Số câu mỗi ván phải từ 10 đến 100.', 'warning');
  }

  button.disabled = true;
  button.textContent = 'Đang xuất bản…';

  try {
    const payload = {
      gameType: currentGameType,
      language: currentGameLang,
      expectedRevision: currentGameCatalog.revision || 1,
      roundSeconds,
      maxLives,
      maxAnswers,
      tiers: currentGameCatalog.tiers || [],
      questions: currentGameCatalog.questions
    };

    const res = await apiRequest('/api/admin/games/publish', {
      method: 'POST',
      body: JSON.stringify(payload)
    });

    currentGameCatalog.revision = res.revision;
    currentGameCatalog.updatedAt = res.updatedAt;

    $('gameRevisionBadge').textContent = `v${res.revision}`;
    $('gameLastUpdated').textContent = `Cập nhật: ${new Date(res.updatedAt).toLocaleString('vi-VN')}`;
    resetGameUnsaved();

    showToast(`Xuất bản thành công! Phiên bản mới: v${res.revision} (${res.totalQuestions} câu hỏi)`);
  } catch (err) {
    showToast(`Lỗi xuất bản: ${err.message}`, 'error');
  } finally {
    button.disabled = false;
    if (hasGameUnsavedChanges) markGameUnsaved();
    else resetGameUnsaved();
  }
}

// ── KIỂM CHỨNG OUTPUT RUSH BẰNG CLOUD SANDBOX (Judge0 CE) ──
async function verifyGameRushOutput(index, button) {
  const q = currentGameCatalog?.questions?.[index];
  if (!q || currentGameType !== 'rush') return;
  const pill = $(`gameVerify_${index}`);
  if (button) { button.disabled = true; button.textContent = 'Đang chạy…'; }
  try {
    const res = await apiRequest('/api/compile/run', {
      method: 'POST',
      body: JSON.stringify({ language: currentGameLang, code: q.code, stdin: '' })
    });
    const actual = String(res.stdout || '').trim();
    const expected = String(q.answer || '').trim();
    const ok = res.success && actual === expected;
    if (pill) {
      pill.hidden = false;
      pill.className = `game-verify-pill ${ok ? 'ok' : 'bad'}`;
      pill.textContent = ok
        ? '✓ Khớp stdout'
        : res.success
          ? `✗ Thực tế: "${actual.slice(0, 30)}"`
          : `✗ ${res.status || 'Lỗi chạy'}`;
    }
    showToast(ok ? `Câu ${q.id}: khớp stdout thật.` : `Câu ${q.id}: lệch kết quả (${res.success ? `thực tế "${actual}"` : res.status}).`, ok ? '' : 'warning');
  } catch (err) {
    showToast(`Không chạy thử được: ${err.message}`, 'error');
  } finally {
    if (button) { button.disabled = false; button.textContent = 'Chạy thử'; }
  }
}

// ── TẠO CÂU HỎI TRÒ CHƠI BẰNG AI ──
let gameAiDraftQuestions = [];
let isGameAiGenerating = false;
let gameAiAbortRequested = false;

function openGameAiModal() {
  if (!currentGameCatalog) return showToast('Vui lòng chờ tải dữ liệu trò chơi xong.', 'warning');
  const gameName = currentGameType === 'rush' ? 'Đoán nhanh Output' : 'Săn lỗi Code';
  $('gameAiModalTitle').textContent = `Tạo câu hỏi ${gameName} bằng AI`;
  $('gameAiModalDesc').textContent = `Ngôn ngữ: ${currentGameLang.toUpperCase()} · Duyệt nhanh trước khi đưa vào danh sách.`;
  $('gameAiError').hidden = true;
  $('gameAiProgressBox').hidden = true;
  gameAiDraftQuestions = [];
  renderGameAiPreview();
  $('gameAiModal').showModal();
}
function closeGameAiModal() {
  if (isGameAiGenerating) gameAiAbortRequested = true;
  $('gameAiModal').close();
}
function handleGameAiCountInput(input) {
  if (!input || input.value.trim() === '') return;
  const n = parseInt(input.value, 10);
  if (!Number.isFinite(n) || n < 1) { input.value = '1'; $('gameAiCountHint').textContent = 'Tối thiểu 1 câu.'; }
  else if (n > 20) { input.value = '20'; $('gameAiCountHint').textContent = 'Đã tự giới hạn tối đa 20 câu mỗi lần.'; }
  else $('gameAiCountHint').textContent = n > 5 ? `Sẽ tự chia thành ${Math.ceil(n / 5)} lô (≤5 câu/lần).` : 'Chạy trong 1 lô.';
}
function finalizeGameAiCountInput(input) {
  if (!input) return;
  const n = parseInt(input.value, 10);
  input.value = String(!Number.isFinite(n) || n < 1 ? 1 : Math.min(20, n));
}
function stopGameAiGeneration() {
  gameAiAbortRequested = true;
  if ($('btnStopGameAi')) { $('btnStopGameAi').disabled = true; $('btnStopGameAi').textContent = 'Đang dừng…'; }
}
function setGameAiProgress(done, total, label) {
  const fill = $('gameAiProgressBarFill');
  const pctEl = $('gameAiProgressPercent');
  const isWaitingFirst = done <= 0;
  const pct = total > 0 ? Math.min(100, Math.round((done / total) * 100)) : 0;
  $('gameAiProgressBox').hidden = false;
  $('gameAiProgressText').textContent = label;
  if (pctEl) pctEl.textContent = isWaitingFirst ? 'Đang chạy…' : `${pct}%`;
  if (fill) {
    fill.classList.toggle('indeterminate', isWaitingFirst);
    fill.classList.toggle('working', !isWaitingFirst && pct < 100);
    fill.style.width = isWaitingFirst ? '38%' : `${pct}%`;
  }
}
function renderGameAiPreview() {
  const list = $('gameAiPreviewList');
  if (!list) return;
  list.replaceChildren();
  const commitBtn = $('btnCommitGameAi');
  if (commitBtn) {
    commitBtn.hidden = !gameAiDraftQuestions.length;
    commitBtn.textContent = `Thêm ${gameAiDraftQuestions.length} câu vào danh sách`;
  }
  gameAiDraftQuestions.forEach((q, idx) => {
    const item = document.createElement('div');
    item.className = 'game-ai-preview-item';
    const meta = currentGameType === 'rush'
      ? `<div><strong>Đáp án:</strong> <span class="game-q-correct">${escapeHtml(q.answer)}</span> · <strong>Sai:</strong> ${escapeHtml((q.wrongAnswers || []).join(' | '))}</div>`
      : `<div><strong>${escapeHtml(q.title || '')}</strong> · <span class="game-q-bugline">Dòng ${q.buggyLine}</span>: ${escapeHtml(q.bugName || '')}</div>`;
    item.innerHTML = `
      <div class="game-ai-preview-head">
        <strong>#${idx + 1} · Cấp ${q.level || 1}</strong>
        <button type="button" class="text-button danger" onclick="removeGameAiPreviewAt(${idx})">Bỏ</button>
      </div>
      <pre class="game-q-code" style="max-height:110px;"><code>${escapeHtml(q.code)}</code></pre>
      ${meta}
      ${q.explanation ? `<div class="muted">${escapeHtml(q.explanation)}</div>` : ''}
    `;
    list.appendChild(item);
  });
}
function removeGameAiPreviewAt(idx) {
  gameAiDraftQuestions.splice(idx, 1);
  renderGameAiPreview();
}
async function generateGameAiQuestions(event) {
  event?.preventDefault();
  if (isGameAiGenerating || !currentGameCatalog) return;
  const topic = $('gameAiTopic').value.trim();
  if (!topic) {
    $('gameAiError').textContent = 'Vui lòng nhập chủ đề cần tạo.';
    $('gameAiError').hidden = false;
    return;
  }
  const level = parseInt($('gameAiLevel').value, 10) || 1;
  const total = Math.min(Math.max(parseInt($('gameAiCount').value, 10) || 1, 1), 20);
  $('gameAiCount').value = String(total);

  const batches = [];
  let rem = total;
  while (rem > 0) { const s = Math.min(5, rem); batches.push(s); rem -= s; }

  isGameAiGenerating = true;
  gameAiAbortRequested = false;
  gameAiDraftQuestions = [];
  renderGameAiPreview();
  $('gameAiError').hidden = true;
  $('btnRunGameAi').disabled = true;
  $('btnRunGameAi').textContent = 'Đang sinh…';
  $('btnStopGameAi').hidden = false;
  $('btnStopGameAi').disabled = false;
  $('btnStopGameAi').textContent = 'Dừng';

  let added = 0;
  try {
    for (let i = 0; i < batches.length; i++) {
      if (gameAiAbortRequested) {
        showToast(`Đã dừng. Giữ lại ${added} câu vừa tạo.`, 'warning');
        break;
      }
      const batchSize = batches[i];
      setGameAiProgress(added, total, `Đang tạo lô ${i + 1}/${batches.length} (${added}/${total} câu)…`);
      const excludeCodes = [
        ...(currentGameCatalog.questions || []).slice(-10).map(q => q.code),
        ...gameAiDraftQuestions.slice(-10).map(q => q.code)
      ].map(c => String(c || '').slice(0, 140)).filter(Boolean);

      const res = await apiRequest('/api/ai/generate-game-questions', {
        method: 'POST',
        body: JSON.stringify({ gameType: currentGameType, language: currentGameLang, topic, level, count: batchSize, excludeCodes })
      });
      const qs = Array.isArray(res.questions) ? res.questions : [];
      gameAiDraftQuestions = gameAiDraftQuestions.concat(qs);
      added += qs.length;
      setGameAiProgress(added, total, `Đã tạo ${added}/${total} câu (xong lô ${i + 1}/${batches.length})`);
      renderGameAiPreview();
    }
    if (!gameAiAbortRequested) showToast(`Đã sinh ${added} câu hỏi. Kiểm tra rồi bấm “Thêm vào danh sách”.`);
  } catch (err) {
    $('gameAiError').textContent = gameAiDraftQuestions.length
      ? `Lô sau bị lỗi (${err.message}). Đã giữ lại ${gameAiDraftQuestions.length} câu đã tạo.`
      : err.message;
    $('gameAiError').hidden = false;
  } finally {
    isGameAiGenerating = false;
    gameAiAbortRequested = false;
    $('gameAiProgressBox').hidden = true;
    $('btnRunGameAi').disabled = false;
    $('btnRunGameAi').textContent = '✦ Sinh câu hỏi';
    $('btnStopGameAi').hidden = true;
  }
}
function commitGameAiQuestions() {
  if (!currentGameCatalog || !gameAiDraftQuestions.length) return;
  const existingIds = new Set((currentGameCatalog.questions || []).map(q => q.id));
  const added = gameAiDraftQuestions.map(q => {
    let id = String(q.id || newId(currentGameType + '_ai'));
    while (existingIds.has(id)) id = `${id}_${Math.floor(Math.random() * 1000)}`;
    existingIds.add(id);
    return { ...q, id, language: currentGameLang };
  });
  currentGameCatalog.questions.push(...added);
  gameAiDraftQuestions = [];
  markGameUnsaved();
  renderGameQuestions();
  $('gameAiModal').close();
  showToast(`Đã thêm ${added.length} câu hỏi AI vào bản nháp. Bấm “Xuất bản” để lưu.`);
}

// ── NHẬP CÂU HỎI HÀNG LOẠT TỪ JSON (DÙNG CHUNG GIÁO TRÌNH & TRÒ CHƠI) ──
let jsonImportMode = 'curriculum';
let jsonImportValidItems = [];

function openJsonImportModal(mode) {
  jsonImportMode = mode === 'game' ? 'game' : 'curriculum';
  if (jsonImportMode === 'curriculum' && !getActiveLesson()) {
    return showToast('Chọn một bài học trước khi nhập JSON.', 'warning');
  }
  if (jsonImportMode === 'game' && !currentGameCatalog) {
    return showToast('Vui lòng chờ tải dữ liệu trò chơi xong.', 'warning');
  }
  const title = jsonImportMode === 'curriculum'
    ? `Nhập câu hỏi giáo trình (${getActiveLesson().title})`
    : `Nhập câu hỏi ${currentGameType === 'rush' ? 'Đoán nhanh Output' : 'Săn lỗi Code'} (${currentGameLang.toUpperCase()})`;
  $('jsonImportTitle').textContent = title;
  $('jsonImportDesc').textContent = 'Dán mảng JSON [...] hoặc chọn file .json. Hệ thống tự kiểm tra lỗi từng câu trước khi thêm.';
  $('jsonImportFile').value = '';
  $('jsonImportTextarea').value = '';
  $('jsonImportErrors').hidden = true;
  $('jsonImportSummary').textContent = 'Chưa có dữ liệu để kiểm tra.';
  $('btnCommitJsonImport').disabled = true;
  $('btnCommitJsonImport').textContent = 'Thêm vào danh sách';
  jsonImportValidItems = [];
  $('jsonImportModal').showModal();
}
function closeJsonImportModal() {
  $('jsonImportModal').close();
}
function fillJsonImportSample() {
  let sample;
  if (jsonImportMode === 'curriculum') {
    sample = [
      {
        questionType: 'MULTIPLE_CHOICE',
        questionText: 'Hàm nào dùng để xuất dữ liệu ra màn hình trong Python?',
        codeSnippet: 'print("Xin chào")',
        options: ['print()', 'echo()', 'printf()', 'console.log()'],
        correctAnswerIdx: 0,
        explanation: 'print() là hàm dựng sẵn để in dữ liệu ra stdout trong Python.'
      },
      {
        questionType: 'FILL_BLANK',
        questionText: 'Từ khóa khai báo hàm trong Python là gì?',
        codeSnippet: '___ hello():\n    print("hi")',
        options: ['def'],
        correctAnswerIdx: -1,
        explanation: 'Python dùng từ khóa def để định nghĩa hàm.'
      }
    ];
  } else if (currentGameType === 'rush') {
    sample = [
      {
        level: 1,
        code: currentGameLang === 'c' ? '#include <stdio.h>\nint main() {\n    printf("%d", 2 + 3 * 2);\n    return 0;\n}' : 'print(2 + 3 * 2)',
        answer: '8',
        wrongAnswers: ['10', '7', '12'],
        explanation: 'Phép nhân ưu tiên hơn phép cộng: 3 * 2 = 6, 2 + 6 = 8.'
      }
    ];
  } else {
    sample = [
      {
        level: 1,
        title: 'Thiếu dấu câu',
        code: currentGameLang === 'c' ? '#include <stdio.h>\nint main() {\n    printf("Hi")\n    return 0;\n}' : 'for i in range(3)\n    print(i)',
        buggyLine: currentGameLang === 'c' ? 3 : 1,
        bugName: currentGameLang === 'c' ? 'Thiếu dấu chấm phẩy ;' : 'Thiếu dấu hai chấm :',
        explanation: currentGameLang === 'c' ? 'Câu lệnh printf cần kết thúc bằng dấu ;.' : 'Dòng tiêu đề vòng lặp for cần kết thúc bằng dấu :.'
      }
    ];
  }
  $('jsonImportTextarea').value = JSON.stringify(sample, null, 2);
  previewJsonImport();
}
function handleJsonImportFile(event) {
  const file = event?.target?.files?.[0];
  if (!file) return;
  const reader = new FileReader();
  reader.onload = e => {
    $('jsonImportTextarea').value = String(e.target?.result || '');
    previewJsonImport();
  };
  reader.onerror = () => showToast('Không đọc được file JSON.', 'error');
  reader.readAsText(file, 'UTF-8');
}
function validateImportPayload(rawList) {
  const valid = [];
  const errors = [];
  const usedIds = new Set(
    jsonImportMode === 'curriculum'
      ? (currentCurriculum.chapters || []).flatMap(ch => [ch.id, ...(ch.lessons || []).flatMap(l => [l.id, ...(l.questions || []).map(q => q.id)])])
      : (currentGameCatalog?.questions || []).map(q => q.id)
  );
  const ensureId = (rawId, prefix) => {
    let id = typeof rawId === 'string' && /^[a-zA-Z0-9_-]{1,50}$/.test(rawId.trim()) ? rawId.trim() : newId(prefix);
    while (usedIds.has(id)) id = newId(prefix);
    usedIds.add(id);
    return id;
  };

  rawList.forEach((raw, idx) => {
    const tag = `Mục #${idx + 1}`;
    if (!raw || typeof raw !== 'object') { errors.push(`${tag}: không phải đối tượng JSON hợp lệ.`); return; }

    if (jsonImportMode === 'curriculum') {
      const lesson = getActiveLesson();
      const qText = String(raw.questionText || '').trim();
      const rawType = raw.questionType || (Number(raw.correctAnswerIdx) === -1 ? 'FILL_BLANK' : 'MULTIPLE_CHOICE');
      if (!qText) { errors.push(`${tag}: thiếu questionText.`); return; }
      if (!['MULTIPLE_CHOICE', 'FILL_BLANK'].includes(rawType)) { errors.push(`${tag}: questionType "${rawType}" không hỗ trợ.`); return; }
      const options = Array.isArray(raw.options) ? raw.options.map(o => String(o ?? '')) : [];
      if (rawType === 'FILL_BLANK') {
        if (!options[0]?.trim()) { errors.push(`${tag}: câu điền đáp án thiếu options[0].`); return; }
        valid.push({
          id: ensureId(raw.id, lesson.id + '_q'),
          questionType: 'FILL_BLANK',
          questionText: qText,
          codeSnippet: String(raw.codeSnippet || ''),
          options: [options[0].trim()],
          correctAnswerIdx: -1,
          explanation: String(raw.explanation || ''),
          ...(Array.isArray(raw.sources) && raw.sources.length ? { sources: raw.sources } : {})
        });
      } else {
        const correctIdx = Number(raw.correctAnswerIdx);
        if (options.length < 2 || options.some(o => !o.trim())) { errors.push(`${tag}: trắc nghiệm thiếu lựa chọn trong options.`); return; }
        if (!Number.isInteger(correctIdx) || correctIdx < 0 || correctIdx >= options.length) { errors.push(`${tag}: correctAnswerIdx không hợp lệ.`); return; }
        valid.push({
          id: ensureId(raw.id, lesson.id + '_q'),
          questionType: 'MULTIPLE_CHOICE',
          questionText: qText,
          codeSnippet: String(raw.codeSnippet || ''),
          options,
          correctAnswerIdx: correctIdx,
          explanation: String(raw.explanation || ''),
          ...(Array.isArray(raw.sources) && raw.sources.length ? { sources: raw.sources } : {})
        });
      }
    } else {
      const code = String(raw.code || '').replace(/\r\n/g, '\n');
      if (!code.trim()) { errors.push(`${tag}: thiếu code.`); return; }
      const level = Math.min(Math.max(parseInt(raw.level, 10) || 1, 1), 3);
      const explanation = String(raw.explanation || '').trim();
      const prefix = currentGameType === 'rush' ? `${currentGameLang}_imp` : `bh_${currentGameLang}_imp`;
      if (currentGameType === 'rush') {
        const answer = String(raw.answer ?? '').trim();
        const wrongs = Array.isArray(raw.wrongAnswers) ? raw.wrongAnswers.map(w => String(w ?? '').trim()) : [];
        if (!answer) { errors.push(`${tag}: thiếu answer.`); return; }
        if (wrongs.length < 2 || wrongs.some(w => !w)) { errors.push(`${tag}: cần ít nhất 2 wrongAnswers khác rỗng.`); return; }
        if (new Set([answer, ...wrongs]).size !== 1 + wrongs.length) { errors.push(`${tag}: answer và wrongAnswers bị trùng lặp.`); return; }
        valid.push({ id: ensureId(raw.id, prefix), language: currentGameLang, level, code, answer, wrongAnswers: wrongs, explanation });
      } else {
        const lineCount = code.split('\n').length;
        const buggyLine = parseInt(raw.buggyLine, 10);
        const bugName = String(raw.bugName || '').trim();
        const title = String(raw.title || 'Tìm lỗi').trim();
        if (!Number.isInteger(buggyLine) || buggyLine < 1 || buggyLine > lineCount) { errors.push(`${tag}: buggyLine (${raw.buggyLine}) ngoài phạm vi ${lineCount} dòng.`); return; }
        if (!bugName) { errors.push(`${tag}: thiếu bugName.`); return; }
        valid.push({ id: ensureId(raw.id, prefix), language: currentGameLang, level, code, title, buggyLine, bugName, explanation });
      }
    }
  });
  return { valid, errors };
}
function previewJsonImport() {
  const raw = ($('jsonImportTextarea').value || '').trim();
  const summary = $('jsonImportSummary');
  const errBox = $('jsonImportErrors');
  const submitBtn = $('btnCommitJsonImport');
  jsonImportValidItems = [];
  if (!raw) {
    summary.className = 'field-hint';
    summary.textContent = 'Chưa có dữ liệu để kiểm tra.';
    errBox.hidden = true;
    submitBtn.disabled = true;
    submitBtn.textContent = 'Thêm vào danh sách';
    return;
  }
  let parsed;
  try {
    parsed = JSON.parse(raw);
  } catch (err) {
    summary.className = 'field-hint error-text';
    summary.textContent = 'JSON sai cú pháp.';
    errBox.hidden = false;
    errBox.textContent = `Lỗi cú pháp JSON: ${err.message}`;
    submitBtn.disabled = true;
    return;
  }
  const list = Array.isArray(parsed) ? parsed : (Array.isArray(parsed?.questions) ? parsed.questions : null);
  if (!list || !list.length) {
    summary.className = 'field-hint error-text';
    summary.textContent = 'Cần là một mảng JSON [...] chứa ít nhất 1 câu hỏi.';
    errBox.hidden = true;
    submitBtn.disabled = true;
    return;
  }
  const { valid, errors } = validateImportPayload(list);
  jsonImportValidItems = valid;
  summary.className = `field-hint${errors.length ? ' warn-text' : ''}`;
  summary.textContent = `Hợp lệ: ${valid.length} / ${list.length} câu hỏi${errors.length ? ` (${errors.length} câu bị bỏ qua)` : ''}.`;
  if (errors.length) {
    errBox.hidden = false;
    errBox.textContent = errors.slice(0, 6).join('\n') + (errors.length > 6 ? `\n… và ${errors.length - 6} lỗi khác.` : '');
  } else {
    errBox.hidden = true;
  }
  submitBtn.disabled = valid.length === 0;
  submitBtn.textContent = valid.length ? `Thêm ${valid.length} câu vào danh sách` : 'Thêm vào danh sách';
}
function commitJsonImport(event) {
  event?.preventDefault();
  if (!jsonImportValidItems.length) return;
  const count = jsonImportValidItems.length;
  if (jsonImportMode === 'curriculum') {
    const lesson = getActiveLesson();
    if (!lesson) return;
    lesson.questions.push(...jsonImportValidItems);
    selectedQuestionIndex = lesson.questions.length - count;
    markModified();
    renderTree();
    renderQuestions();
    showToast(`Đã nhập ${count} câu hỏi vào bài “${lesson.title}”. Bấm “Lưu và xuất bản” để phát hành.`);
  } else {
    if (!currentGameCatalog) return;
    currentGameCatalog.questions.push(...jsonImportValidItems);
    markGameUnsaved();
    renderGameQuestions();
    showToast(`Đã nhập ${count} câu hỏi trò chơi. Bấm “Xuất bản” để lưu.`);
  }
  jsonImportValidItems = [];
  $('jsonImportModal').close();
}
