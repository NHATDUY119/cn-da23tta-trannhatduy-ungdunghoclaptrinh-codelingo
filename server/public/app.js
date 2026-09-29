// ============================================================================
// FILE: app.js
// MÔ TẢ: Client-side Logic cho Web Admin CMS CodeLingo
// ============================================================================

let currentLanguage = 'python';
let currentCurriculum = { version: 1, chapters: [] };
let selectedChapterId = null;
let selectedLessonId = null;
let hasUnsavedChanges = false;

// Khởi chạy khi tải trang
document.addEventListener('DOMContentLoaded', () => {
  startClock();
  fetchServerStatus();
  fetchStats();
  loadCurriculum(currentLanguage);
});

// ── 1. ĐỒNG HỒ THỜI GIAN THỰC ──
function startClock() {
  const clockEl = document.getElementById('liveClock');
  setInterval(() => {
    const now = new Date();
    clockEl.textContent = now.toLocaleTimeString('vi-VN', { hour12: false });
  }, 1000);
}

// ── 2. TRẠNG THÁI MÁY CHỦ & STATS ──
async function fetchServerStatus() {
  try {
    const res = await fetch('/api/status');
    const data = await res.json();
    if (data.status === 'online') {
      document.getElementById('serverStatusBadge').innerHTML = `
        <span class="status-dot"></span>
        <span class="status-text">Online • Port ${data.port}</span>
      `;
      document.getElementById('serverIpAddress').textContent = `http://${data.localIp}:${data.port}`;
    }
  } catch (err) {
    document.getElementById('serverStatusBadge').innerHTML = `
      <span class="status-dot" style="background: var(--rose); box-shadow: 0 0 8px var(--rose);"></span>
      <span class="status-text" style="color: var(--rose);">Mất kết nối server</span>
    `;
  }
}

async function fetchStats() {
  try {
    const res = await fetch('/api/stats');
    const json = await res.json();
    if (json.success && json.stats) {
      const py = json.stats.python;
      if (py) {
        document.getElementById('pyVersionBadge').textContent = `v${py.version}`;
        document.getElementById('pyChaptersCount').textContent = py.totalChapters;
        document.getElementById('pyLessonsCount').textContent = py.totalLessons;
        document.getElementById('pyQuestionsCount').textContent = py.totalQuestions;
      }
      const c = json.stats.c;
      if (c) {
        document.getElementById('cVersionBadge').textContent = `v${c.version}`;
        document.getElementById('cChaptersCount').textContent = c.totalChapters;
        document.getElementById('cLessonsCount').textContent = c.totalLessons;
        document.getElementById('cQuestionsCount').textContent = c.totalQuestions;
      }
    }
  } catch (err) {
    console.error('Lỗi tải stats:', err);
  }
}

// ── 3. CHUYỂN TAB NGÔN NGỮ ──
function switchLanguage(lang) {
  if (hasUnsavedChanges) {
    if (!confirm('Bạn có thay đổi chưa xuất bản. Bạn có chắc muốn đổi ngôn ngữ không?')) {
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

// ── 4. NẠP GIÁO TRÌNH TỪ SERVER ──
async function loadCurriculum(lang) {
  try {
    const res = await fetch(`/api/curriculum/${lang}`);
    if (!res.ok) throw new Error('Không thể tải giáo trình');
    currentCurriculum = await res.json();
    renderTree();
    resetEditorView();
  } catch (err) {
    showToast('❌ Lỗi nạp giáo trình: ' + err.message, '#ff4444');
  }
}

// ── 5. RENDER CÂY BÀI HỌC (SIDEBAR TREE) ──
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
      <span class="chapter-name">${escapeHtml(chapter.title || 'Chương ' + (chIdx + 1))}</span>
      <button class="btn-action" style="padding: 2px 8px; font-size: 10px;" onclick="addNewLessonToChapter('${chapter.id}')">➕ Bài</button>
    `;

    const lessonsList = document.createElement('div');
    lessonsList.className = 'lessons-list';

    (chapter.lessons || []).forEach((lesson) => {
      const lessonItem = document.createElement('div');
      lessonItem.className = 'lesson-item' + (lesson.id === selectedLessonId ? ' active' : '');
      lessonItem.innerHTML = `
        <span>${escapeHtml(lesson.title || 'Bài học')}</span>
        <span style="font-size: 10px; color: var(--text-muted);">${(lesson.questions || []).length} câu</span>
      `;
      lessonItem.onclick = () => selectLesson(chapter.id, lesson.id);
      lessonsList.appendChild(lessonItem);
    });

    chapterNode.appendChild(titleRow);
    chapterNode.appendChild(lessonsList);
    treeContainer.appendChild(chapterNode);
  });

  document.getElementById('treeLessonCount').textContent = `${totalLessonsCount} bài`;
}

// ── 6. CHỌN BÀI HỌC ĐỂ SOẠN THẢO ──
function selectLesson(chapterId, lessonId) {
  selectedChapterId = chapterId;
  selectedLessonId = lessonId;

  renderTree(); // Cập nhật active class ở sidebar

  const chapter = (currentCurriculum.chapters || []).find(c => c.id === chapterId);
  if (!chapter) return;
  const lesson = (chapter.lessons || []).find(l => l.id === lessonId);
  if (!lesson) return;

  // Cập nhật Meta Header
  document.getElementById('currentChapterSubtitle').textContent = chapter.title;
  document.getElementById('currentLessonTitle').textContent = lesson.title;
  document.getElementById('currentLessonDesc').textContent = lesson.description || 'Chưa có mô tả';
  document.getElementById('lessonActions').style.display = 'flex';

  renderQuestions(lesson);
}

function resetEditorView() {
  document.getElementById('currentChapterSubtitle').textContent = 'Chưa chọn bài học';
  document.getElementById('currentLessonTitle').textContent = 'Chọn một bài học từ danh sách bên trái';
  document.getElementById('currentLessonDesc').textContent = 'Chọn bài học để xem trước và chỉnh sửa câu hỏi trắc nghiệm, code mẫu hoặc đáp án đúng.';
  document.getElementById('lessonActions').style.display = 'none';
  document.getElementById('questionsContainer').innerHTML = `
    <div class="empty-state">
      <span class="empty-icon">📂</span>
      <p>Vui lòng chọn một bài học ở danh sách bên trái để bắt đầu chỉnh sửa</p>
    </div>
  `;
}

// ── 7. RENDER DANH SÁCH CÂU HỎI ──
function renderQuestions(lesson) {
  const container = document.getElementById('questionsContainer');
  container.innerHTML = '';

  const questions = lesson.questions || [];

  if (questions.length === 0) {
    container.innerHTML = `
      <div class="empty-state">
        <span class="empty-icon">📝</span>
        <p>Bài học này chưa có câu hỏi nào. Bấm "+ Thêm Câu Hỏi Mới" để bắt đầu soạn bài!</p>
      </div>
    `;
    return;
  }

  questions.forEach((q, qIdx) => {
    const card = document.createElement('div');
    card.className = 'question-card';

    const isTextInput = q.correctAnswerIdx === -1;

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

      <!-- Code mẫu -->
      <div class="form-group">
        <label class="form-label">Đoạn code snippet mẫu (tùy chọn):</label>
        <textarea class="form-textarea code-editor" rows="3" oninput="updateCodeSnippet(${qIdx}, this.value)">${escapeHtml(q.codeSnippet || '')}</textarea>
      </div>

      <!-- 4 Đáp án lựa chọn -->
      <div class="form-group">
        <label class="form-label">Các đáp án lựa chọn (Chọn nút tròn để đánh dấu đáp án ĐÚNG):</label>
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
        <label class="form-label">Giải thích chi tiết (Hiển thị cho học viên sau khi nộp bài):</label>
        <textarea class="form-textarea" rows="2" oninput="updateExplanation(${qIdx}, this.value)">${escapeHtml(q.explanation || '')}</textarea>
      </div>
    `;

    container.appendChild(card);
  });
}

// ── 8. CẬP NHẬT DỮ LIỆU CÂU HỎI ──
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
    el.textContent = '● Có thay đổi chưa xuất bản!';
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

// ── 9. THÊM CÂU HỎI MỚI ──
function addNewQuestion() {
  const lesson = getActiveLesson();
  if (!lesson) return;

  const newId = `${lesson.id}_q${(lesson.questions || []).length + 1}_${Date.now().toString().slice(-4)}`;
  const newQuestion = {
    id: newId,
    questionText: "Nhập nội dung câu hỏi mới ở đây...",
    codeSnippet: "# Ví dụ: print('CodeLingo')",
    options: ["Đáp án đúng", "Đáp án sai 1", "Đáp án sai 2", "Đáp án sai 3"],
    correctAnswerIdx: 0,
    explanation: "Giải thích tại sao đáp án trên là chính xác..."
  };

  if (!lesson.questions) lesson.questions = [];
  lesson.questions.push(newQuestion);
  markModified();
  renderQuestions(lesson);
  renderTree();
  showToast('➕ Đã thêm câu hỏi mới. Hãy chỉnh sửa nội dung bên dưới!');
}

// ── 10. THÊM BÀI HỌC MỚI VÀO CHƯƠNG ──
function addNewLessonToChapter(chapterId) {
  const chapter = (currentCurriculum.chapters || []).find(c => c.id === chapterId);
  if (!chapter) return;

  const lessonTitle = prompt('Nhập tiêu đề bài học mới:', `Bài ${chapter.lessons.length + 1}: Bài học mới`);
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

// ── 11. THÊM CHƯƠNG MỚI (MODAL) ──
function openAddChapterModal() {
  document.getElementById('newChapterId').value = `${currentLanguage === 'c' ? 'c' : 'py'}_ch${(currentCurriculum.chapters || []).length + 1}`;
  document.getElementById('newChapterTitle').value = `Chương ${(currentCurriculum.chapters || []).length + 1}: Chủ đề mới`;
  document.getElementById('newChapterSubtitle').value = "Mô tả ngắn về chương này";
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

// ── 12. XUẤT BẢN LÊN MÁY CHỦ (PUBLISH) ──
async function saveAndPublish() {
  const btn = document.getElementById('btnPublishTop');
  btn.disabled = true;
  btn.innerHTML = `<span>⏳</span> ĐANG XUẤT BẢN...`;

  try {
    const payload = {
      chapters: currentCurriculum.chapters || []
    };

    const res = await fetch(`/api/curriculum/${currentLanguage}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(payload)
    });

    const json = await res.json();
    if (!res.ok) throw new Error(json.error || 'Lỗi từ máy chủ');

    hasUnsavedChanges = false;
    updateUnsavedIndicator();
    showToast(`🚀 ${json.message}`);
    fetchStats();
  } catch (err) {
    showToast(`❌ Xuất bản thất bại: ${err.message}`, '#ff4444');
  } finally {
    btn.disabled = false;
    btn.innerHTML = `<span>🚀</span> XUẤT BẢN LÊN CLOUD`;
  }
}

// ── 13. TIỆN ÍCH HIỂN THỊ TOAST ──
function showToast(msg, borderColor = '#00f2fe') {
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
// LOGIC MỚI: ĐIỀU HƯỚNG TAB CHÍNH, STUDENT ANALYTICS & AI QUIZ STUDIO
// ============================================================================

let allStudentsList = [];
let currentAiGeneratedQuestion = null;

// ── 14. CHUYỂN ĐỔI GIỮA CÁC VIEW CHÍNH ──
function switchMainView(viewName) {
  // Cập nhật nút tab
  document.getElementById('btnNavCurriculum').classList.toggle('active', viewName === 'curriculum');
  document.getElementById('btnNavAnalytics').classList.toggle('active', viewName === 'analytics');
  document.getElementById('btnNavAi').classList.toggle('active', viewName === 'ai');

  // Cập nhật màn hình hiển thị
  document.getElementById('viewCurriculum').style.display = viewName === 'curriculum' ? 'block' : 'none';
  document.getElementById('viewAnalytics').style.display = viewName === 'analytics' ? 'block' : 'none';
  document.getElementById('viewAiStudio').style.display = viewName === 'ai' ? 'block' : 'none';

  if (viewName === 'analytics') {
    fetchAnalytics();
    fetchStudentsList();
  } else if (viewName === 'ai') {
    populateAiTargetLessons();
  }
}

// ── 15. TẢI THỐNG KÊ ANALYTICS TỪ POSTGRESQL ──
async function fetchAnalytics() {
  try {
    const res = await fetch('/api/admin/analytics');
    const data = await res.json();
    if (data.success && data.summary) {
      document.getElementById('analyticTotalUsers').textContent = data.summary.totalUsers || 0;
      document.getElementById('analyticAvgXp').textContent = (data.summary.averageXp || 0) + ' XP';
      document.getElementById('analyticCompletedLessons').textContent = data.summary.totalLessonsCompleted || 0;
      document.getElementById('analyticActiveMistakes').textContent = data.summary.activeMistakes || 0;
    }
  } catch (err) {
    console.error('Lỗi tải analytics:', err);
  }
}

// ── 16. TẢI DANH SÁCH SINH VIÊN ──
async function fetchStudentsList() {
  const tbody = document.getElementById('studentsTableBody');
  tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--text-muted); padding: 24px;">⏳ Đang tải dữ liệu từ Cloud PostgreSQL...</td></tr>`;

  try {
    const res = await fetch('/api/admin/users');
    const data = await res.json();

    if (data.success && data.users) {
      allStudentsList = data.users;
      renderStudentsTable(allStudentsList);
    } else {
      tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: #ef4444; padding: 24px;">Không thể tải danh sách sinh viên</td></tr>`;
    }
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: #ef4444; padding: 24px;">Lỗi kết nối: ${err.message}</td></tr>`;
  }
}

function renderStudentsTable(users) {
  const tbody = document.getElementById('studentsTableBody');
  tbody.innerHTML = '';

  if (users.length === 0) {
    tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--text-secondary); padding: 32px;">Chưa có sinh viên nào phù hợp</td></tr>`;
    return;
  }

  users.forEach((u, index) => {
    const tr = document.createElement('tr');

    let rankClass = 'rank-other';
    if (index === 0) rankClass = 'rank-1';
    else if (index === 1) rankClass = 'rank-2';
    else if (index === 2) rankClass = 'rank-3';

    const roleClass = u.role === 'ADMIN' ? 'role-admin' : 'role-student';
    const statusText = u.is_active ? 'Hoạt động' : 'Bị khóa';
    const statusClass = u.is_active ? 'status-active' : 'status-locked';
    const btnActionText = u.is_active ? 'Khóa' : 'Kích hoạt';

    // Tạo chữ cái viết tắt avatar (2 chữ cái cuối)
    const words = (u.full_name || 'User').trim().split(/\s+/);
    const initials = words.length > 1
      ? (words[words.length - 2][0] + words[words.length - 1][0]).toUpperCase()
      : (words[0].slice(0, 2)).toUpperCase();

    tr.innerHTML = `
      <td><span class="rank-badge ${rankClass}">${index + 1}</span></td>
      <td>
        <div style="display: flex; align-items: center; gap: 10px;">
          <div style="width: 32px; height: 32px; border-radius: 50%; background: #1e293b; color: #818cf8; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 11px; border: 1px solid rgba(129, 140, 248, 0.25); flex-shrink: 0;">${escapeHtml(initials)}</div>
          <div>
            <div style="font-weight: 600; color: #ffffff;">${escapeHtml(u.full_name)}</div>
            <div style="font-size: 11px; color: var(--text-secondary);">${escapeHtml(u.email)}</div>
          </div>
        </div>
      </td>
      <td><span class="role-pill ${roleClass}">${u.role}</span></td>
      <td style="font-weight: 700; color: var(--amber);">${u.xp} XP</td>
      <td style="color: #38bdf8; font-weight: 600;">💎 ${u.gems}</td>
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
      method: 'PATCH'
    });
    const data = await res.json();
    if (data.success) {
      showToast(`🛡️ ${data.message}`);
      fetchStudentsList();
    } else {
      showToast(`❌ ${data.error}`, '#ff4444');
    }
  } catch (err) {
    showToast(`❌ Lỗi: ${err.message}`, '#ff4444');
  }
}

// ── 17. TRỢ LÝ SOẠN CÂU HỎI AI (GEMINI AI QUIZ STUDIO) ──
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
    select.innerHTML = '<option value="">(Chưa có bài học nào, hãy tạo bài học trước)</option>';
  }
}

function openAiModalForCurrentLesson() {
  if (!selectedLessonId) {
    showToast('⚠️ Vui lòng chọn một bài học ở danh sách bên trái trước!', '#ffe600');
    return;
  }

  // Lấy tiêu đề bài học hiện tại để làm gợi ý chủ đề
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
    showToast('⚠️ Vui lòng nhập chủ đề kiến thức bạn muốn sinh!', '#ffe600');
    return;
  }

  const btn = document.getElementById('btnTriggerAi');
  btn.disabled = true;
  btn.innerHTML = `<span>⏳</span> ĐANG XỬ LÝ PROMPT GEMINI AI...`;

  const statusBadge = document.getElementById('previewStatusBadge');
  statusBadge.textContent = 'AI đang suy nghĩ...';
  statusBadge.style.color = 'var(--yellow-accent)';

  const previewContent = document.getElementById('aiPreviewContent');
  previewContent.innerHTML = `
    <div class="ai-placeholder">
      <span class="ai-placeholder-icon" style="animation: spin 1s infinite linear;">⚡</span>
      <p>Trí tuệ nhân tạo Gemini đang biên soạn câu hỏi cho chủ đề <strong>"${escapeHtml(topic)}"</strong>...</p>
    </div>
  `;

  try {
    const res = await fetch('/api/ai/generate-question', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ language: lang, topic, difficulty, questionType: qType })
    });

    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Lỗi sinh câu hỏi');

    currentAiGeneratedQuestion = data.question;

    statusBadge.textContent = 'Đã sinh thành công ✨';
    statusBadge.style.color = '#10b981';

    renderAiQuestionPreview(currentAiGeneratedQuestion);
    document.getElementById('aiPreviewFooter').style.display = 'flex';
    populateAiTargetLessons(selectedLessonId);

    showToast(`🤖 ${data.message || 'Sinh câu hỏi thành công!'}`);
  } catch (err) {
    statusBadge.textContent = 'Thất bại ❌';
    statusBadge.style.color = '#ef4444';
    previewContent.innerHTML = `<div class="ai-placeholder" style="color: #ef4444;"><p>Lỗi: ${escapeHtml(err.message)}</p></div>`;
    showToast(`❌ ${err.message}`, '#ff4444');
  } finally {
    btn.disabled = false;
    btn.innerHTML = `<span>✨</span> SINH CÂU HỎI BẰNG AI`;
  }
}

function renderAiQuestionPreview(q) {
  const container = document.getElementById('aiPreviewContent');
  let optionsHtml = '';

  if (q.questionType === 'MULTIPLE_CHOICE' && Array.isArray(q.options)) {
    optionsHtml = `
      <div style="margin-top: 14px;">
        <label style="font-size: 12px; color: var(--text-secondary); font-weight: 600; display: block; margin-bottom: 8px;">CÁC LỰA CHỌN TRẮC NGHIỆM:</label>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 8px;">
          ${q.options.map((opt, i) => `
            <div style="padding: 10px 12px; background: var(--bg-main); border-radius: var(--radius-md); border: 1px solid ${i === q.correctAnswerIdx ? 'var(--emerald)' : 'var(--border-card)'}; font-size: 13px; display: flex; align-items: center; gap: 8px;">
              <span style="font-weight: 700; color: ${i === q.correctAnswerIdx ? 'var(--emerald)' : 'var(--text-secondary)'};">${String.fromCharCode(65 + i)}.</span>
              <span style="color: #ffffff; flex: 1;">${escapeHtml(opt)}</span>
              ${i === q.correctAnswerIdx ? ' <span style="color: var(--emerald); font-size: 11px; font-weight: 600;">✓ Đáp án đúng</span>' : ''}
            </div>
          `).join('')}
        </div>
      </div>
    `;
  } else if (q.questionType === 'FILL_BLANK') {
    optionsHtml = `
      <div style="margin-top: 12px; padding: 10px 14px; background: rgba(16, 185, 129, 0.08); border-radius: var(--radius-md); border-left: 3px solid var(--emerald);">
        <span style="font-size: 12px; color: var(--text-secondary);">Đáp án chuẩn điền từ:</span>
        <strong style="color: var(--emerald); margin-left: 8px; font-family: var(--font-code);">${escapeHtml(q.options?.[0] || '')}</strong>
      </div>
    `;
  }

  let codeSnippetHtml = '';
  if (q.codeSnippet) {
    codeSnippetHtml = `
      <div style="margin-top: 12px;">
        <label style="font-size: 12px; color: var(--text-secondary); font-weight: 600; display: block; margin-bottom: 6px;">CODE MINH HỌA:</label>
        <pre style="background: #050811; border: 1px solid var(--border-card); padding: 12px; border-radius: var(--radius-md); font-family: var(--font-code); font-size: 12px; color: #38bdf8; overflow-x: auto; margin: 0;"><code>${escapeHtml(q.codeSnippet)}</code></pre>
      </div>
    `;
  }

  container.innerHTML = `
    <div style="display: flex; flex-direction: column; gap: 12px;">
      <div style="display: flex; align-items: center; justify-content: space-between;">
        <span class="role-pill role-student">${q.questionType}</span>
      </div>
      <h4 style="font-size: 15px; color: #ffffff; line-height: 1.5; font-weight: 700;">${escapeHtml(q.questionText)}</h4>
      ${codeSnippetHtml}
      ${optionsHtml}
      <div style="margin-top: 12px; padding: 12px 14px; background: rgba(99, 102, 241, 0.06); border-radius: var(--radius-md); border: 1px solid rgba(99, 102, 241, 0.2); font-size: 13px;">
        <strong style="color: #818cf8; display: block; margin-bottom: 4px;">💡 Lời giải thích:</strong>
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

  showToast(`🎉 Đã thêm thành công câu hỏi do AI tạo vào bài: ${targetLesson.title}! Nhớ nhấn "Xuất bản lên Cloud" nhé.`);

  // Quay lại view giáo trình và mở bài học đó ra
  switchMainView('curriculum');
  if (targetChapterId) {
    selectLesson(targetChapterId, targetLessonId);
  }
}

