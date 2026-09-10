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
        <span class="status-text">SERVER: ONLINE (PORT ${data.port})</span>
      `;
      document.getElementById('serverIpAddress').textContent = `http://${data.localIp}:${data.port}`;
    }
  } catch (err) {
    document.getElementById('serverStatusBadge').innerHTML = `
      <span class="status-dot" style="background: #ff4444; box-shadow: 0 0 10px #ff4444;"></span>
      <span class="status-text" style="color: #ff4444;">SERVER: MẤT KẾT NỐI</span>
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
