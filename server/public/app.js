// ============================================================================
// FILE: app.js
// MÔ TẢ: Client-side Logic cho Hệ Thống Quản Lý Đào Tạo CodeLingo
//        Hỗ trợ: Xác thực Quản trị viên (Admin Auth Gateway), Nền Trắng Mặc Định,
//                Dark Mode, Quản Trị Giáo Trình, Quản Trị Học Viên & Trợ Lý Tạo Đề AI
// ============================================================================

let currentLanguage = 'python';
let currentCurriculum = { version: 1, chapters: [] };
let selectedChapterId = null;
let selectedLessonId = null;
let hasUnsavedChanges = false;
let allStudentsList = [];
let currentAiGeneratedQuestion = null;

// Thông tin phiên xác thực Quản trị viên
let adminToken = localStorage.getItem('codelingo_admin_token') || null;
let adminUser = null;
try {
  adminUser = JSON.parse(localStorage.getItem('codelingo_admin_user') || 'null');
} catch (e) {
  adminUser = null;
}

// Khởi chạy khi tải xong trang web
document.addEventListener('DOMContentLoaded', () => {
  initTheme();
  startClock();
  fetchServerStatus();
  checkAdminAuth();
});

// ── 0. QUẢN LÝ XÁC THỰC QUẢN TRỊ VIÊN (ADMIN AUTH GATEWAY) ──
function checkAdminAuth() {
  const loginScreen = document.getElementById('adminLoginScreen');
  const appContainer = document.getElementById('adminAppContainer');
  const profileName = document.getElementById('adminUserFullName');

  // Kiểm tra token và role
  if (!adminToken || !adminUser || adminUser.role !== 'ADMIN') {
    // Chưa xác thực -> Hiện màn hình đăng nhập, ẩn toàn bộ app
    if (loginScreen) loginScreen.style.display = 'flex';
    if (appContainer) appContainer.style.display = 'none';
  } else {
    // Đã xác thực thành công -> Mở bảng điều khiển
    if (loginScreen) loginScreen.style.display = 'none';
    if (appContainer) appContainer.style.display = 'block';
    if (profileName) {
      profileName.textContent = adminUser.full_name || adminUser.email;
    }

    // Nạp dữ liệu
    fetchStats();
    loadCurriculum(currentLanguage);
  }
}

async function handleAdminLogin(event) {
  event.preventDefault();

  const emailInput = document.getElementById('loginEmail');
  const passwordInput = document.getElementById('loginPassword');
  const submitBtn = document.getElementById('btnLoginSubmit');
  const errorBox = document.getElementById('loginErrorBox');

  const email = emailInput.value.trim();
  const password = passwordInput.value;

  if (!email || !password) {
    errorBox.textContent = 'Vui lòng điền đầy đủ email và mật khẩu!';
    errorBox.style.display = 'block';
    return;
  }

  submitBtn.disabled = true;
  submitBtn.innerHTML = `<span>⏳</span> Đang xác thực quyền quản trị...`;
  errorBox.style.display = 'none';

  try {
    const res = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    });

    const data = await res.json();

    if (!res.ok || !data.success) {
      throw new Error(data.error || 'Email hoặc mật khẩu không chính xác!');
    }

    // KIỂM TRA PHÂN QUYỀN: Bắt buộc tài khoản phải có vai trò 'ADMIN'
    if (data.user.role !== 'ADMIN') {
      throw new Error('⛔ Quyền truy cập bị từ chối: Tài khoản này là Học viên, không có thẩm quyền Quản trị viên (ADMIN)!');
    }

    // Đăng nhập thành công
    adminToken = data.token;
    adminUser = data.user;
    localStorage.setItem('codelingo_admin_token', adminToken);
    localStorage.setItem('codelingo_admin_user', JSON.stringify(adminUser));

    showToast(`🛡️ Xin chào Quản Trị Viên: ${adminUser.full_name}!`);
    checkAdminAuth();
  } catch (err) {
    errorBox.textContent = err.message;
    errorBox.style.display = 'block';
  } finally {
    submitBtn.disabled = false;
    submitBtn.innerHTML = `<span>🔒</span> Đăng Nhập Quản Trị`;
  }
}

function handleAdminLogout() {
  if (confirm('Bạn có chắc chắn muốn đăng xuất khỏi trang quản trị không?')) {
    adminToken = null;
    adminUser = null;
    localStorage.removeItem('codelingo_admin_token');
    localStorage.removeItem('codelingo_admin_user');

    showToast('Đã đăng xuất khỏi tài khoản quản trị.');
    checkAdminAuth();
  }
}

// Helper sinh HTTP Headers đính kèm JWT Bearer Token
function getAuthHeaders() {
  const headers = {
    'Content-Type': 'application/json'
  };
  if (adminToken) {
    headers['Authorization'] = `Bearer ${adminToken}`;
  }
  return headers;
}

// Xử lý khi Token hết hạn hoặc bị từ chối quyền
function handleAuthExpired() {
  showToast('⚠️ Phiên làm việc của Quản trị viên đã hết hạn. Vui lòng đăng nhập lại!', 'var(--rose)');
  adminToken = null;
  adminUser = null;
  localStorage.removeItem('codelingo_admin_token');
  localStorage.removeItem('codelingo_admin_user');
  checkAdminAuth();
}

// ── 1. QUẢN LÝ GIAO DIỆN SÁNG / TỐI (THEME MANAGER) ──
function initTheme() {
  // Mặc định là 'light' (Nền trắng) nếu người dùng chưa chọn trước đó
  const savedTheme = localStorage.getItem('codelingo_theme') || 'light';
  applyTheme(savedTheme);
}

function toggleTheme() {
  const currentTheme = document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
  const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
  applyTheme(newTheme);
  localStorage.setItem('codelingo_theme', newTheme);
}

function applyTheme(theme) {
  const iconEl = document.getElementById('themeIcon');
  const textEl = document.getElementById('themeText');

  if (theme === 'dark') {
    document.documentElement.setAttribute('data-theme', 'dark');
    if (iconEl) iconEl.textContent = '☀️';
    if (textEl) textEl.textContent = 'Sáng';
  } else {
    document.documentElement.removeAttribute('data-theme');
    if (iconEl) iconEl.textContent = '🌙';
    if (textEl) textEl.textContent = 'Tối';
  }
}

// ── 2. ĐỒNG HỒ THỜI GIAN THỰC ──
function startClock() {
  const clockEl = document.getElementById('liveClock');
  setInterval(() => {
    const now = new Date();
    clockEl.textContent = now.toLocaleTimeString('vi-VN', { hour12: false });
  }, 1000);
}

// ── 3. TRẠNG THÁI MÁY CHỦ & THỐNG KÊ TỔNG QUAN ──
async function fetchServerStatus() {
  try {
    const res = await fetch('/api/status');
    const data = await res.json();
    if (data.status === 'online') {
      document.getElementById('serverStatusBadge').innerHTML = `
        <span class="status-dot"></span>
        <span class="status-text">Trực tuyến • Cổng ${data.port}</span>
      `;
      document.getElementById('serverIpAddress').textContent = `http://${data.localIp}:${data.port}`;
    }
  } catch (err) {
    document.getElementById('serverStatusBadge').innerHTML = `
      <span class="status-dot" style="background: var(--rose); box-shadow: 0 0 8px var(--rose);"></span>
      <span class="status-text" style="color: var(--rose);">Mất kết nối máy chủ</span>
    `;
  }
}

async function fetchStats() {
  try {
    const res = await fetch('/api/stats', {headers:getAuthHeaders()});
    const json = await res.json();
    if (json.success && json.stats) {
      const py = json.stats.python;
      if (py) {
        document.getElementById('pyVersionBadge').textContent = `Bản v${py.version}`;
        document.getElementById('pyChaptersCount').textContent = py.totalChapters;
        document.getElementById('pyLessonsCount').textContent = py.totalLessons;
        document.getElementById('pyQuestionsCount').textContent = py.totalQuestions;
      }
      const c = json.stats.c;
      if (c) {
        document.getElementById('cVersionBadge').textContent = `Bản v${c.version}`;
        document.getElementById('cChaptersCount').textContent = c.totalChapters;
        document.getElementById('cLessonsCount').textContent = c.totalLessons;
        document.getElementById('cQuestionsCount').textContent = c.totalQuestions;
      }
    }
  } catch (err) {
    console.error('Lỗi khi tải thông số thống kê:', err);
  }
}

// ── 4. CHUYỂN ĐỔI NGÔN NGỮ GIÁO TRÌNH (PYTHON / C) ──
function switchLanguage(lang) {
  if (hasUnsavedChanges) {
    if (!confirm('Bạn có thay đổi chưa đồng bộ. Bạn có chắc muốn chuyển ngôn ngữ không?')) {
      return;
    }
  }
  currentLanguage = lang;
  document.getElementById('tabPython').classList.toggle('active', lang === 'python');
  document.getElementById('tabC').classList.toggle('active', lang === 'c');

  selectedChapterId = null;
  selectedLessonId = null;
  hasUnsavedChanges = false;
  updateUnsavedIndicator();

  loadCurriculum(lang);
}

// ── 5. TẢI DỮ LIỆU GIÁO TRÌNH TỪ SERVER ──
async function loadCurriculum(lang) {
  try {
    const res = await fetch(`/api/curriculum/${lang}`);
    if (!res.ok) throw new Error('Không thể tải giáo trình');
    currentCurriculum = await res.json();
    renderTree();
    resetEditorView();
  } catch (err) {
    showToast('❌ Lỗi tải dữ liệu giáo trình: ' + err.message, 'var(--rose)');
  }
}

// ── 6. HIỂN THỊ CÂY BÀI HỌC (SIDEBAR TREE) ──
function renderTree() {
  const treeContainer = document.getElementById('curriculumTree');
  treeContainer.innerHTML = '';

  const chapters = currentCurriculum.chapters || [];
  let totalLessonsCount = 0;

  chapters.forEach((chapter, chIdx) => {
    totalLessonsCount += (chapter.lessons || []).length;

    const chapterNode = document.createElement('div');
    chapterNode.className = 'chapter-node';

    const titleRow = document.createElement('div');
    titleRow.className = 'chapter-title-row';
    titleRow.innerHTML = `
      <span class="chapter-name" title="${escapeHtml(chapter.title || '')}">📁 ${escapeHtml(chapter.title || 'Chương ' + (chIdx + 1))}</span>
      <button class="btn-sm-primary" style="padding: 2px 7px; font-size: 10px;" onclick="addNewLessonToChapter('${chapter.id}')" title="Thêm bài học vào chương này">➕ Bài</button>
    `;

    const lessonsList = document.createElement('div');
    lessonsList.className = 'lessons-list';

    (chapter.lessons || []).forEach((lesson) => {
      const lessonItem = document.createElement('div');
      lessonItem.className = 'lesson-item' + (lesson.id === selectedLessonId ? ' active' : '');
      lessonItem.innerHTML = `
        <span style="white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-right: 6px;" title="${escapeHtml(lesson.title || '')}">📄 ${escapeHtml(lesson.title || 'Bài học')}</span>
        <span style="font-size: 10px; color: var(--text-muted); font-weight: 600; flex-shrink: 0; background: var(--bg-card); padding: 1px 6px; border-radius: 8px; border: 1px solid var(--border-card);">${(lesson.questions || []).length} câu</span>
      `;
      lessonItem.onclick = () => selectLesson(chapter.id, lesson.id);
      lessonsList.appendChild(lessonItem);
    });

    chapterNode.appendChild(titleRow);
    chapterNode.appendChild(lessonsList);
    treeContainer.appendChild(chapterNode);
  });

  document.getElementById('treeLessonCount').textContent = `${totalLessonsCount} bài học`;
}

// ── 7. CHỌN BÀI HỌC ĐỂ CHỈNH SỬA ──
function selectLesson(chapterId, lessonId) {
  selectedChapterId = chapterId;
  selectedLessonId = lessonId;

  renderTree(); // Cập nhật trạng thái active ở cột danh sách

  const chapter = (currentCurriculum.chapters || []).find(c => c.id === chapterId);
  if (!chapter) return;
  const lesson = (chapter.lessons || []).find(l => l.id === lessonId);
  if (!lesson) return;

  // Cập nhật thông tin tiêu đề bài học
  document.getElementById('currentChapterSubtitle').textContent = chapter.title;
  document.getElementById('currentLessonTitle').textContent = lesson.title;
  document.getElementById('currentLessonDesc').textContent = lesson.description || 'Chưa có mô tả cho bài học này';
  document.getElementById('lessonActions').style.display = 'flex';

  renderQuestions(lesson);
}

function resetEditorView() {
  document.getElementById('currentChapterSubtitle').textContent = 'Vui lòng chọn bài học';
  document.getElementById('currentLessonTitle').textContent = 'Chọn một bài học từ danh sách bên trái để chỉnh sửa';
  document.getElementById('currentLessonDesc').textContent = 'Biên soạn câu hỏi trắc nghiệm, đoạn mã ví dụ và thiết lập đáp án chính xác cho học viên.';
  document.getElementById('lessonActions').style.display = 'none';
  document.getElementById('questionsContainer').innerHTML = `
    <div class="empty-state">
      <span class="empty-icon">📂</span>
      <p>Vui lòng chọn một bài học ở danh sách bên trái để bắt đầu chỉnh sửa</p>
    </div>
  `;
}

// ── 8. HIỂN THỊ DANH SÁCH CÂU HỎI TRONG BÀI ──
function renderQuestions(lesson) {
  const container = document.getElementById('questionsContainer');
  container.innerHTML = '';

  const questions = lesson.questions || [];

  if (questions.length === 0) {
    container.innerHTML = `
      <div class="empty-state">
        <span class="empty-icon">📝</span>
        <p>Bài học này chưa có câu hỏi nào. Nhấn "+ Thêm Câu Hỏi Mới" hoặc "AI Tạo Nhanh" để bắt đầu!</p>
      </div>
    `;
    return;
  }

  questions.forEach((q, qIdx) => {
    const card = document.createElement('div');
    card.className = 'question-card';

    card.innerHTML = `
      <div class="q-header">
        <div style="display: flex; align-items: center; gap: 8px;">
          <span class="q-badge">CÂU HỎI #${qIdx + 1}</span>
          <span style="font-size: 11px; color: var(--text-muted); font-family: var(--font-code);">${escapeHtml(q.id)}</span>
        </div>
        <button class="btn-delete-q" title="Xóa câu hỏi này" onclick="deleteQuestion(${qIdx})">🗑️ Xóa</button>
      </div>

      <!-- Nội dung câu hỏi -->
      <div class="form-group">
        <label class="form-label">Nội dung câu hỏi:</label>
        <textarea class="form-textarea" rows="2" oninput="updateQuestionText(${qIdx}, this.value)">${escapeHtml(q.questionText || '')}</textarea>
      </div>

      <!-- Mã code mẫu -->
      <div class="form-group">
        <label class="form-label">Đoạn mã lập trình mẫu (nếu có):</label>
        <textarea class="form-textarea code-editor" rows="3" oninput="updateCodeSnippet(${qIdx}, this.value)">${escapeHtml(q.codeSnippet || '')}</textarea>
      </div>

      <!-- 4 Đáp án lựa chọn -->
      <div class="form-group">
        <label class="form-label">Các phương án trả lời (Chọn nút tròn để đánh dấu đáp án ĐÚNG):</label>
        <div class="options-grid">
          ${(q.options || ['', '', '', '']).slice(0, 4).map((opt, optIdx) => `
            <div class="option-row ${q.correctAnswerIdx === optIdx ? 'correct' : ''}">
              <input type="radio" name="q_${qIdx}_correct" class="option-radio" ${q.correctAnswerIdx === optIdx ? 'checked' : ''} onchange="setCorrectAnswer(${qIdx}, ${optIdx})">
              <input type="text" class="form-input" style="flex: 1;" value="${escapeHtml(opt)}" oninput="updateOptionText(${qIdx}, ${optIdx}, this.value)">
            </div>
          `).join('')}
        </div>
      </div>

      <!-- Lời giải thích -->
      <div class="form-group">
        <label class="form-label">Giải thích chi tiết (Hiển thị cho học viên sau khi hoàn thành câu hỏi):</label>
        <textarea class="form-textarea" rows="2" oninput="updateExplanation(${qIdx}, this.value)">${escapeHtml(q.explanation || '')}</textarea>
      </div>
    `;

    container.appendChild(card);
  });
}

// ── 9. CẬP NHẬT DỮ LIỆU CÂU HỎI ──
function getActiveLesson() {
  const chapter = (currentCurriculum.chapters || []).find(c => c.id === selectedChapterId);
  if (!chapter) return null;
  return (chapter.lessons || []).find(l => l.id === selectedLessonId);
}

function markModified() {
  hasUnsavedChanges = true;
  updateUnsavedIndicator();
}

function updateUnsavedIndicator() {
  const el = document.getElementById('unsavedIndicator');
  if (hasUnsavedChanges) {
    el.textContent = '● Có thay đổi chưa đồng bộ!';
    el.className = 'unsaved-indicator modified';
  } else {
    el.textContent = '● Đã đồng bộ với máy chủ';
    el.className = 'unsaved-indicator';
  }
}

function updateQuestionText(qIdx, val) {
  const lesson = getActiveLesson();
  if (lesson && lesson.questions[qIdx]) {
    lesson.questions[qIdx].questionText = val;
    markModified();
  }
}

function updateCodeSnippet(qIdx, val) {
  const lesson = getActiveLesson();
  if (lesson && lesson.questions[qIdx]) {
    lesson.questions[qIdx].codeSnippet = val;
    markModified();
  }
}

function updateOptionText(qIdx, optIdx, val) {
  const lesson = getActiveLesson();
  if (lesson && lesson.questions[qIdx]) {
    lesson.questions[qIdx].options[optIdx] = val;
    markModified();
  }
}

function setCorrectAnswer(qIdx, optIdx) {
  const lesson = getActiveLesson();
  if (lesson && lesson.questions[qIdx]) {
    lesson.questions[qIdx].correctAnswerIdx = optIdx;
    markModified();
    renderQuestions(lesson);
  }
}

function updateExplanation(qIdx, val) {
  const lesson = getActiveLesson();
  if (lesson && lesson.questions[qIdx]) {
    lesson.questions[qIdx].explanation = val;
    markModified();
  }
}

function deleteQuestion(qIdx) {
  const lesson = getActiveLesson();
  if (!lesson) return;
  if (confirm(`Bạn có chắc muốn xóa câu hỏi #${qIdx + 1}?`)) {
    lesson.questions.splice(qIdx, 1);
    markModified();
    renderQuestions(lesson);
    renderTree();
    showToast('🗑️ Đã xóa câu hỏi thành công.');
  }
}

// ── 10. THÊM CÂU HỎI MỚI ──
function addNewQuestion() {
  const lesson = getActiveLesson();
  if (!lesson) return;

  const newId = `${lesson.id}_q${(lesson.questions || []).length + 1}_${Date.now().toString().slice(-4)}`;
  const newQuestion = {
    id: newId,
    questionText: "Nhập nội dung câu hỏi trắc nghiệm tại đây...",
    codeSnippet: "# Ví dụ: print('Xin chào CodeLingo')",
    options: ["Đáp án chính xác", "Phương án sai 1", "Phương án sai 2", "Phương án sai 3"],
    correctAnswerIdx: 0,
    explanation: "Giải thích chi tiết nguyên nhân đáp án trên là chính xác..."
  };

  if (!lesson.questions) lesson.questions = [];
  lesson.questions.push(newQuestion);
  markModified();
  renderQuestions(lesson);
  renderTree();
  showToast('➕ Đã thêm câu hỏi mới. Vui lòng chỉnh sửa nội dung bên dưới!');
}

// ── 11. THÊM BÀI HỌC MỚI VÀO CHƯƠNG ──
function addNewLessonToChapter(chapterId) {
  const chapter = (currentCurriculum.chapters || []).find(c => c.id === chapterId);
  if (!chapter) return;

  const lessonTitle = prompt('Nhập tên bài học mới:', `Bài ${chapter.lessons.length + 1}: Bài học mới`);
  if (!lessonTitle) return;

  const newLessonId = `${chapter.id}_l${chapter.lessons.length + 1}`;
  const newLesson = {
    id: newLessonId,
    title: lessonTitle,
    description: "Mô tả nội dung bài học",
    estimatedMinutes: 5,
    questions: []
  };

  chapter.lessons.push(newLesson);
  markModified();
  renderTree();
  selectLesson(chapter.id, newLesson.id);
  showToast(`✅ Đã tạo bài học "${lessonTitle}"`);
}

// ── 12. THÊM CHƯƠNG MỚI (MODAL) ──
function openAddChapterModal() {
  document.getElementById('newChapterId').value = `${currentLanguage === 'c' ? 'c' : 'py'}_ch${(currentCurriculum.chapters || []).length + 1}`;
  document.getElementById('newChapterTitle').value = `Chương ${(currentCurriculum.chapters || []).length + 1}: Chủ đề mới`;
  document.getElementById('newChapterSubtitle').value = "Mô tả tóm tắt nội dung chương này";
  document.getElementById('addChapterModal').classList.add('active');
}

function closeModal(modalId) {
  document.getElementById(modalId).classList.remove('active');
}

function confirmAddChapter() {
  const id = document.getElementById('newChapterId').value.trim();
  const title = document.getElementById('newChapterTitle').value.trim();
  const subtitle = document.getElementById('newChapterSubtitle').value.trim();

  if (!id || !title) {
    alert('Vui lòng điền đầy đủ Mã ID và Tiêu đề chương!');
    return;
  }

  const newChapter = {
    id,
    title,
    subtitle,
    lessons: []
  };

  if (!currentCurriculum.chapters) currentCurriculum.chapters = [];
  currentCurriculum.chapters.push(newChapter);

  closeModal('addChapterModal');
  markModified();
  renderTree();
  showToast(`🎉 Đã tạo chương mới: ${title}`);
}

// ── 13. ĐỒNG BỘ LÊN MÁY CHỦ (PUBLISH) ──
async function saveAndPublish() {
  const btn = document.getElementById('btnPublishTop');
  btn.disabled = true;
  btn.innerHTML = `<span>⏳</span> ĐANG ĐỒNG BỘ...`;

  try {
    const payload = {
      chapters: currentCurriculum.chapters || [],
      expectedRevision: currentCurriculum.revision ?? currentCurriculum.version
    };

    const res = await fetch(`/api/curriculum/${currentLanguage}`, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(payload)
    });

    if (res.status === 401 || res.status === 403) {
      handleAuthExpired();
      return;
    }

    const json = await res.json();
    if (!res.ok) throw new Error(json.error || 'Lỗi từ máy chủ');

    if (json.revision) { currentCurriculum.revision = json.revision; currentCurriculum.version = json.revision; }
    hasUnsavedChanges = false;
    updateUnsavedIndicator();
    showToast(`🚀 Đã đồng bộ giáo trình lên máy chủ thành công!`);
    fetchStats();
  } catch (err) {
    showToast(`❌ Đồng bộ thất bại: ${err.message}`, 'var(--rose)');
  } finally {
    btn.disabled = false;
    btn.innerHTML = `<span>🚀</span> Đồng Bộ Lên Máy Chủ`;
  }
}

// ── 14. TIỆN ÍCH HIỂN THỊ THÔNG BÁO (TOAST) ──
function showToast(msg, borderColor = 'var(--primary)') {
  const container = document.getElementById('toastContainer');
  const toast = document.createElement('div');
  toast.className = 'toast';
  toast.style.borderLeftColor = borderColor;
  toast.textContent = msg;

  container.appendChild(toast);
  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transform = 'translateY(10px)';
    toast.style.transition = 'all 0.3s ease';
    setTimeout(() => toast.remove(), 300);
  }, 4000);
}

function escapeHtml(text) {
  if (!text) return '';
  return text
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;");
}

// ============================================================================
// ĐIỀU HƯỚNG VIEW, QUẢN LÝ HỌC VIÊN & TRỢ LÝ TẠO ĐỀ AI
// ============================================================================

// ── 15. CHUYỂN ĐỔI GIỮA CÁC MÀN HÌNH CHÍNH ──
function switchMainView(viewName) {
  document.getElementById('btnNavCurriculum').classList.toggle('active', viewName === 'curriculum');
  document.getElementById('btnNavAnalytics').classList.toggle('active', viewName === 'analytics');
  document.getElementById('btnNavAi').classList.toggle('active', viewName === 'ai');

  document.getElementById('viewCurriculum').style.display = viewName === 'curriculum' ? 'grid' : 'none';
  document.getElementById('viewAnalytics').style.display = viewName === 'analytics' ? 'block' : 'none';
  document.getElementById('viewAiStudio').style.display = viewName === 'ai' ? 'block' : 'none';

  if (viewName === 'analytics') {
    fetchAnalytics();
    fetchStudentsList();
  } else if (viewName === 'ai') {
    populateAiTargetLessons();
  }
}

// ── 16. TẢI THỐNG KÊ HỌC VIÊN TỪ CƠ SỞ DỮ LIỆU ──
async function fetchAnalytics() {
  try {
    const res = await fetch('/api/admin/analytics', {
      headers: getAuthHeaders()
    });

    if (res.status === 401 || res.status === 403) {
      handleAuthExpired();
      return;
    }

    const data = await res.json();
    if (data.success && data.summary) {
      document.getElementById('analyticTotalUsers').textContent = data.summary.totalUsers || 0;
      document.getElementById('analyticAvgXp').textContent = (data.summary.averageXp || 0) + ' XP';
      document.getElementById('analyticCompletedLessons').textContent = data.summary.totalLessonsCompleted || 0;
      document.getElementById('analyticActiveMistakes').textContent = data.summary.activeMistakes || 0;
    }
  } catch (err) {
    console.error('Lỗi tải dữ liệu thống kê học viên:', err);
  }
}

// ── 17. TẢI VÀ KẺ BẢNG DANH SÁCH HỌC VIÊN ──
async function fetchStudentsList() {
  const tbody = document.getElementById('studentsTableBody');
  tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--text-secondary); padding: 24px;">⏳ Đang tải dữ liệu từ máy chủ cơ sở dữ liệu...</td></tr>`;

  try {
    const res = await fetch('/api/admin/users', {
      headers: getAuthHeaders()
    });

    if (res.status === 401 || res.status === 403) {
      handleAuthExpired();
      return;
    }

    const data = await res.json();

    if (data.success && data.users) {
      allStudentsList = data.users;
      renderStudentsTable(allStudentsList);
    } else {
      tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--rose); padding: 24px;">Không thể tải danh sách học viên</td></tr>`;
    }
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--rose); padding: 24px;">Lỗi kết nối: ${err.message}</td></tr>`;
  }
}

function renderStudentsTable(users) {
  const tbody = document.getElementById('studentsTableBody');
  tbody.innerHTML = '';

  if (users.length === 0) {
    tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--text-secondary); padding: 32px;">Chưa có học viên nào phù hợp</td></tr>`;
    return;
  }

  users.forEach((u, index) => {
    const tr = document.createElement('tr');

    let rankClass = 'rank-other';
    if (index === 0) rankClass = 'rank-1';
    else if (index === 1) rankClass = 'rank-2';
    else if (index === 2) rankClass = 'rank-3';

    const roleClass = u.role === 'ADMIN' ? 'role-admin' : 'role-student';
    const roleText = u.role === 'ADMIN' ? 'Quản trị' : 'Học viên';
    const statusText = u.is_active ? 'Hoạt động' : 'Bị khóa';
    const statusClass = u.is_active ? 'status-active' : 'status-locked';
    const btnActionText = u.is_active ? 'Khóa' : 'Kích hoạt';

    // Tạo chữ cái viết tắt avatar (2 chữ cái)
    const words = (u.full_name || 'Học viên').trim().split(/\s+/);
    const initials = words.length > 1
      ? (words[words.length - 2][0] + words[words.length - 1][0]).toUpperCase()
      : (words[0].slice(0, 2)).toUpperCase();

    tr.innerHTML = `
      <td><span class="rank-badge ${rankClass}">${index + 1}</span></td>
      <td>
        <div style="display: flex; align-items: center; gap: 10px;">
          <div style="width: 32px; height: 32px; border-radius: 50%; background: var(--bg-card-subtle); color: var(--primary); display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 11px; border: 1px solid var(--border-card); flex-shrink: 0;">${escapeHtml(initials)}</div>
          <div>
            <div style="font-weight: 700; color: var(--text-main);">${escapeHtml(u.full_name)}</div>
            <div style="font-size: 11px; color: var(--text-secondary);">${escapeHtml(u.email)}</div>
          </div>
        </div>
      </td>
      <td><span class="role-pill ${roleClass}">${roleText}</span></td>
      <td style="font-weight: 700; color: var(--amber);">${u.xp} XP</td>
      <td style="color: var(--sky); font-weight: 600;">💎 ${u.gems}</td>
      <td style="color: #f97316; font-weight: 600;">🔥 ${u.streak} ngày</td>
      <td><span style="color: var(--emerald); font-weight: 600;">${u.completed_lessons_count || 0} bài</span></td>
      <td style="color: var(--text-secondary); font-size: 12px;">${u.last_active_date || 'Chưa học'}</td>
      <td><span class="${statusClass}">● ${statusText}</span></td>
      <td>
        <button class="btn-sm-action" onclick="toggleStudentStatus('${u.id}')">${btnActionText}</button>
      </td>
    `;
    tbody.appendChild(tr);
  });
}

function filterStudents() {
  const query = (document.getElementById('studentSearchInput').value || '').toLowerCase().trim();
  if (!query) {
    renderStudentsTable(allStudentsList);
    return;
  }
  const filtered = allStudentsList.filter(u => 
    (u.full_name && u.full_name.toLowerCase().includes(query)) ||
    (u.email && u.email.toLowerCase().includes(query))
  );
  renderStudentsTable(filtered);
}

async function toggleStudentStatus(userId) {
  try {
    const res = await fetch(`/api/admin/users/${userId}/toggle-status`, {
      method: 'PATCH',
      headers: getAuthHeaders()
    });

    if (res.status === 401 || res.status === 403) {
      handleAuthExpired();
      return;
    }

    const data = await res.json();
    if (data.success) {
      showToast(`🛡️ ${data.message}`);
      fetchStudentsList();
    } else {
      showToast(`❌ ${data.error}`, 'var(--rose)');
    }
  } catch (err) {
    showToast(`❌ Lỗi: ${err.message}`, 'var(--rose)');
  }
}

// ── 18. TRỢ LÝ TẠO ĐỀ THÔNG MINH (GEMINI AI QUIZ STUDIO) ──
function populateAiTargetLessons(preselectLessonId = null) {
  const select = document.getElementById('aiTargetLessonSelect');
  select.innerHTML = '';

  const chapters = currentCurriculum.chapters || [];
  let foundAny = false;

  chapters.forEach(ch => {
    (ch.lessons || []).forEach(l => {
      foundAny = true;
      const opt = document.createElement('option');
      opt.value = l.id;
      opt.textContent = `${ch.title} ➜ ${l.title}`;
      if (preselectLessonId && l.id === preselectLessonId) {
        opt.selected = true;
      }
      select.appendChild(opt);
    });
  });

  if (!foundAny) {
    select.innerHTML = '<option value="">(Chưa có bài học nào, vui lòng tạo bài học trước)</option>';
  }
}

function openAiModalForCurrentLesson() {
  if (!selectedLessonId) {
    showToast('⚠️ Vui lòng chọn một bài học ở danh sách bên trái trước!', 'var(--amber)');
    return;
  }

  const lessonTitle = document.getElementById('currentLessonTitle').textContent;
  switchMainView('ai');

  document.getElementById('aiLangSelect').value = currentLanguage === 'c' ? 'C' : 'Python';
  document.getElementById('aiTopicInput').value = lessonTitle.replace(/^Bài \d+(\.\d+)?:?\s*/i, '');
  populateAiTargetLessons(selectedLessonId);
}

async function generateAiQuestion() {
  const lang = document.getElementById('aiLangSelect').value;
  const topic = document.getElementById('aiTopicInput').value.trim();
  const difficulty = document.getElementById('aiDifficultySelect').value;
  const qType = document.getElementById('aiQuestionTypeSelect').value;

  if (!topic) {
    showToast('⚠️ Vui lòng nhập chủ đề hoặc khái niệm kiến thức cần tạo đề!', 'var(--amber)');
    return;
  }

  const btn = document.getElementById('btnTriggerAi');
  btn.disabled = true;
  btn.innerHTML = `<span>⏳</span> ĐANG BIÊN SOẠN BẰNG AI...`;

  const statusBadge = document.getElementById('previewStatusBadge');
  statusBadge.textContent = 'AI đang biên soạn đề...';
  statusBadge.style.color = 'var(--amber)';

  const previewContent = document.getElementById('aiPreviewContent');
  previewContent.innerHTML = `
    <div class="ai-placeholder">
      <span class="ai-placeholder-icon">⚡</span>
      <p>Trí tuệ nhân tạo Gemini đang biên soạn câu hỏi cho chủ đề <strong>"${escapeHtml(topic)}"</strong>...</p>
    </div>
  `;

  try {
    const res = await fetch('/api/ai/generate-question', {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify({ language: lang, topic, difficulty, questionType: qType })
    });

    if (res.status === 401 || res.status === 403) {
      handleAuthExpired();
      return;
    }

    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Lỗi khi tạo câu hỏi');

    currentAiGeneratedQuestion = data.question;

    statusBadge.textContent = 'Đã tạo đề thành công ✨';
    statusBadge.style.color = 'var(--emerald)';

    renderAiQuestionPreview(currentAiGeneratedQuestion);
    document.getElementById('aiPreviewFooter').style.display = 'flex';
    populateAiTargetLessons(selectedLessonId);

    showToast(`🤖 ${data.message || 'Tạo đề thành công!'}`);
  } catch (err) {
    statusBadge.textContent = 'Tạo đề thất bại ❌';
    statusBadge.style.color = 'var(--rose)';
    previewContent.innerHTML = `<div class="ai-placeholder" style="color: var(--rose);"><p>Lỗi: ${escapeHtml(err.message)}</p></div>`;
    showToast(`❌ ${err.message}`, 'var(--rose)');
  } finally {
    btn.disabled = false;
    btn.innerHTML = `<span>✨</span> Sinh Đề Bằng AI`;
  }
}

function renderAiQuestionPreview(q) {
  const container = document.getElementById('aiPreviewContent');
  let optionsHtml = '';

  if (q.questionType === 'MULTIPLE_CHOICE' && Array.isArray(q.options)) {
    optionsHtml = `
      <div style="margin-top: 14px;">
        <label style="font-size: 12px; color: var(--text-secondary); font-weight: 600; display: block; margin-bottom: 8px;">CÁC PHƯƠNG ÁN TRẮC NGHIỆM:</label>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 8px;">
          ${q.options.map((opt, i) => `
            <div style="padding: 10px 12px; background: var(--bg-card-subtle); border-radius: var(--radius-md); border: 1px solid ${i === q.correctAnswerIdx ? 'var(--emerald)' : 'var(--border-card)'}; font-size: 13px; display: flex; align-items: center; gap: 8px;">
              <span style="font-weight: 700; color: ${i === q.correctAnswerIdx ? 'var(--emerald)' : 'var(--text-secondary)'};">${String.fromCharCode(65 + i)}.</span>
              <span style="color: var(--text-main); flex: 1;">${escapeHtml(opt)}</span>
              ${i === q.correctAnswerIdx ? ' <span style="color: var(--emerald); font-size: 11px; font-weight: 600;">✓ Đáp án đúng</span>' : ''}
            </div>
          `).join('')}
        </div>
      </div>
    `;
  } else if (q.questionType === 'FILL_BLANK') {
    optionsHtml = `
      <div style="margin-top: 12px; padding: 10px 14px; background: var(--emerald-light); border-radius: var(--radius-md); border-left: 3px solid var(--emerald);">
        <span style="font-size: 12px; color: var(--text-secondary);">Đáp án chuẩn điền từ:</span>
        <strong style="color: var(--emerald); margin-left: 8px; font-family: var(--font-code);">${escapeHtml(q.options?.[0] || '')}</strong>
      </div>
    `;
  }

  let codeSnippetHtml = '';
  if (q.codeSnippet) {
    codeSnippetHtml = `
      <div style="margin-top: 12px;">
        <label style="font-size: 12px; color: var(--text-secondary); font-weight: 600; display: block; margin-bottom: 6px;">ĐOẠN MÃ MINH HỌA:</label>
        <pre style="background: var(--code-bg); border: 1px solid var(--code-border); padding: 12px; border-radius: var(--radius-md); font-family: var(--font-code); font-size: 12px; color: var(--code-text); overflow-x: auto; margin: 0;"><code>${escapeHtml(q.codeSnippet)}</code></pre>
      </div>
    `;
  }

  container.innerHTML = `
    <div style="display: flex; flex-direction: column; gap: 12px;">
      <div style="display: flex; align-items: center; justify-content: space-between;">
        <span class="role-pill role-student">${q.questionType}</span>
      </div>
      <h4 style="font-size: 15px; color: var(--text-main); line-height: 1.5; font-weight: 700;">${escapeHtml(q.questionText)}</h4>
      ${codeSnippetHtml}
      ${optionsHtml}
      <div style="margin-top: 12px; padding: 12px 14px; background: var(--primary-light); border-radius: var(--radius-md); border: 1px solid rgba(79, 70, 229, 0.15); font-size: 13px;">
        <strong style="color: var(--primary); display: block; margin-bottom: 4px;">💡 Lời giải thích chi tiết:</strong>
        <p style="color: var(--text-secondary); line-height: 1.5; margin: 0;">${escapeHtml(q.explanation || '')}</p>
      </div>
    </div>
  `;
}

function insertAiQuestionToLesson() {
  if (!currentAiGeneratedQuestion) {
    showToast('⚠️ Chưa có câu hỏi nào được sinh ra!', 'var(--amber)');
    return;
  }

  const targetLessonId = document.getElementById('aiTargetLessonSelect').value;
  if (!targetLessonId) {
    showToast('⚠️ Vui lòng chọn bài học cần chèn câu hỏi vào!', 'var(--amber)');
    return;
  }

  // Tìm bài học và chương học trong currentCurriculum
  let targetLesson = null;
  let targetChapterId = null;
  for (const ch of (currentCurriculum.chapters || [])) {
    for (const l of (ch.lessons || [])) {
      if (l.id === targetLessonId) {
        targetLesson = l;
        targetChapterId = ch.id;
        break;
      }
    }
    if (targetLesson) break;
  }

  if (!targetLesson) {
    showToast('❌ Không tìm thấy bài học tương ứng trong giáo trình!', 'var(--rose)');
    return;
  }

  if (!targetLesson.questions) targetLesson.questions = [];

  const newQuestion = {
    id: `${targetLessonId}_q${targetLesson.questions.length + 1}`,
    questionText: currentAiGeneratedQuestion.questionText,
    codeSnippet: currentAiGeneratedQuestion.codeSnippet || '',
    options: currentAiGeneratedQuestion.options || [],
    correctAnswerIdx: currentAiGeneratedQuestion.correctAnswerIdx !== undefined ? currentAiGeneratedQuestion.correctAnswerIdx : 0,
    explanation: currentAiGeneratedQuestion.explanation || '',
    questionType: currentAiGeneratedQuestion.questionType || 'MULTIPLE_CHOICE',
    starterCode: currentAiGeneratedQuestion.starterCode || '',
    testCases: currentAiGeneratedQuestion.testCases || []
  };

  targetLesson.questions.push(newQuestion);
  markModified();

  showToast(`🎉 Đã thêm thành công câu hỏi do AI tạo vào bài: ${targetLesson.title}! Vui lòng nhấn "Đồng Bộ Lên Máy Chủ" để lưu lại.`);

  // Quay lại màn hình giáo trình và mở bài học đó ra
  switchMainView('curriculum');
  if (targetChapterId) {
    selectLesson(targetChapterId, targetLessonId);
  }
}
