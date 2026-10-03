package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.api.UserDto
import com.example.utils.NotificationHelper
import com.example.utils.SoundPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

// ============================================================================
// FILE: AppViewModel.kt
// MÔ TẢ: ĐÂY LÀ "TRÁI TIM" CỦA TOÀN BỘ ỨNG DỤNG CODELINGO.
//
// Chứa toàn bộ Business Logic và State Management:
//   1. Quản lý trạng thái điều hướng (Navigation State)
//   2. Kết nối với Room Database qua DAO và phơi bày StateFlow cho UI
//   3. Xử lý logic trò chơi: bắt đầu bài, kiểm tra đáp án, tính XP, trừ mạng
//   4. Cơ chế tự động hồi mạng (Heart Recovery Engine)
//   5. Quản lý chuỗi học liên tiếp (Streak System)
//   6. Hệ thống cửa hàng (Shop System): mua mạng, mở rương
//   7. Hệ thống nhiệm vụ hàng ngày (Daily Quests)
//   8. Cài đặt ứng dụng: Dark Mode, Sound
//
// KIẾN TRÚC:
//   - Kế thừa AndroidViewModel (có access Application context cho Room + Prefs)
//   - UI gọi các hàm public → ViewModel cập nhật State → UI tự recompose
//   - Luồng dữ liệu đơn hướng (Unidirectional Data Flow):
//     EVENT (từ UI) → STATE (cập nhật trong ViewModel) → UI (recompose)
// ============================================================================

/**
 * Enum định nghĩa các màn hình chính trong ứng dụng.
 * Dùng cho hệ thống điều hướng nội bộ (không dùng Navigation Component).
 */
enum class AppScreen {
    HOME,           // Trang chủ - Lộ trình học (Skill Map)
    LESSON,         // Màn hình làm bài quiz
    MISTAKE_BOOK,   // Sổ lỗi - Ôn tập câu sai
    SHOP,           // Cửa hàng - Đổi XP lấy mạng/rương
    QUEST,          // Bảng nhiệm vụ hàng ngày
    LOGIN,          // Màn hình Đăng nhập / Đăng ký
    LEADERBOARD,    // Bảng xếp hạng toàn cầu Realtime
    SETTINGS,       // Màn hình Cài đặt hệ thống & Tài khoản
    PLAYGROUND,     // Sân chơi lập trình tự do (Interactive Code Playground)
    BOSS_BATTLE     // Đấu trường Diệt Trùm Bug Monster (Cyber RPG Boss Fight)
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║                KHỞI TẠO REPOSITORIES & DATA SOURCES                  ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    private val database = AppDatabase.getDatabase(application)
    private val aiNoteDao = database.aiNoteDao()
    val authRepo = com.example.data.repository.AuthRepository(application)
    val leaderboardRepo = com.example.data.repository.LeaderboardRepository(application)
    val curriculumRepo = com.example.data.repository.CurriculumRepository(application)
    private val guestDataManager = com.example.utils.GuestDataManager(application)

    /** Luồng bí kíp AI được cô lập và tự động phản ứng chuyển đổi theo tài khoản hiện tại */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val aiNotesList: StateFlow<List<AiNoteEntity>> = authRepo.currentUserFlow.flatMapLatest { user ->
        val uid = user?.uid ?: "guest_local"
        aiNoteDao.getAiNotesFlowByUserId(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val userProgressRepo = com.example.data.repository.UserProgressRepository(database.userProgressDao(), application)
    private val lessonRepo = com.example.data.repository.LessonRepository(database.lessonProgressDao(), application)
    private val mistakeRepo = com.example.data.repository.MistakeRepository(database.mistakeDao(), application)

    /** Luồng giáo trình bài học động theo thời gian thực (Remote Dynamic Curriculum StateFlow) */
    private val _currentChapters = MutableStateFlow<List<Chapter>>(emptyList())
    val currentChapters: StateFlow<List<Chapter>> = _currentChapters.asStateFlow()

    /** Phiên bản giáo trình cục bộ hiện tại (v1, v2...) */
    var currentCurriculumVersion by mutableStateOf(1)
        private set

    /** Trạng thái Admin CMS đang cập nhật giáo trình lên REST API Server */
    var isAdminPublishing by mutableStateOf(false)
        private set

    /** Thông báo trạng thái thao tác Admin CMS */
    var adminPublishMessage by mutableStateOf<String?>(null)
        private set

    /** Chế độ máy chủ hiện tại: "CUSTOM_SERVER" (Node.js REST API + PostgreSQL) */
    var serverMode by mutableStateOf("CUSTOM_SERVER")
        private set

    /** URL máy chủ riêng (Node.js Express REST API) */
    var customServerUrl by mutableStateOf(curriculumRepo.getCustomServerUrl())
        private set

    /** Trạng thái đang Ping kiểm tra kết nối tới Máy Chủ Riêng */
    var isPingingServer by mutableStateOf(false)
        private set

    /** Thông điệp phản hồi từ Ping Test */
    var serverPingMessage by mutableStateOf<String?>(null)
        private set

    /** Luồng trạng thái người dùng hiện tại (AppUser Flow từ Node.js REST API & Session) */
    val currentUser = authRepo.currentUserFlow

    /** Kiểm tra xem người dùng hiện tại có phải là tài khoản Khách hay không */
    val isGuestUser: Boolean get() = authRepo.isGuestUser()

    /** Luồng Bảng Xếp Hạng Toàn Cầu Thời Gian Thực (Tài khoản Khách KHÔNG ĐƯỢC xếp hạng) */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val leaderboardUsers: StateFlow<List<LeaderboardUser>> = currentUser.flatMapLatest { user ->
        val uid = user?.uid
        val isGuest = user == null || user.isAnonymous
        leaderboardRepo.getLeaderboardFlow(uid, isGuest)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), leaderboardRepo.getFallbackLeaderboard(authRepo.getCurrentUserId(), authRepo.isGuestUser()))

    /** Trạng thái đang đồng bộ Cloud */
    var isSyncingCloud by mutableStateOf(false)
        private set

    /** Thông báo trạng thái đồng bộ (Sync Status Message) */
    var syncMessage by mutableStateOf<String?>(null)
        private set

    /**
     * Làm mới danh sách bài học từ Cache hoặc Assets theo ngôn ngữ được chỉ định.
     */
    fun refreshCurriculum(language: String? = null) {
        val lang = language ?: userProgress.value?.currentLanguage ?: "Python"
        val chapters = curriculumRepo.loadChapters(lang)
        _currentChapters.value = chapters
        currentCurriculumVersion = curriculumRepo.getLocalVersion(lang)
    }

    /**
     * Kích hoạt đồng bộ 2 chiều với Node.js REST API & PostgreSQL.
     */
    fun syncWithCloud(onComplete: ((Boolean) -> Unit)? = null) {
        val uid = authRepo.getCurrentUserId() ?: return
        viewModelScope.launch {
            isSyncingCloud = true
            try {
                val displayName = authRepo.getUserDisplayName()
                val isGuest = authRepo.isGuestUser()
                userProgressRepo.syncWithCloud(uid, displayName, isGuest)
                lessonRepo.syncLessonsWithCloud(uid)
                mistakeRepo.syncMistakesWithCloud(uid)

                // Đồng bộ giáo trình OTA trực tiếp từ REST API Server
                val lang = userProgress.value?.currentLanguage ?: "Python"
                val curriculumResult = curriculumRepo.syncCurriculumWithCustomServer(customServerUrl, lang)
                if (curriculumResult.hasUpdate) {
                    refreshCurriculum(lang)
                }

                syncMessage = when {
                    curriculumResult.hasUpdate -> curriculumResult.message
                    isGuest -> "Tiến độ Khách lưu trên máy. Đăng nhập để lưu Cloud!"
                    else -> "Đã đồng bộ 2 chiều dữ liệu với Cloud!"
                }
                onComplete?.invoke(true)
            } catch (e: Exception) {
                syncMessage = "Lỗi đồng bộ: ${e.localizedMessage}"
                onComplete?.invoke(false)
            } finally {
                isSyncingCloud = false
                delay(3000)
                syncMessage = null
            }
        }
    }

    /**
     * Đồng bộ riêng giáo trình từ REST API Server.
     */
    fun syncCurriculum(language: String) {
        viewModelScope.launch {
            isSyncingCloud = true
            try {
                val result = curriculumRepo.syncCurriculumWithCustomServer(customServerUrl, language)
                if (result.hasUpdate) {
                    refreshCurriculum(language)
                }
                syncMessage = result.message
            } catch (e: Exception) {
                syncMessage = "Lỗi tải giáo trình: ${e.localizedMessage}"
            } finally {
                isSyncingCloud = false
                delay(3500)
                syncMessage = null
            }
        }
    }

    /** Cập nhật chế độ máy chủ */
    fun switchServerMode(mode: String) {
        serverMode = "CUSTOM_SERVER"
        curriculumRepo.setServerMode("CUSTOM_SERVER")
    }

    /** Cập nhật URL máy chủ riêng */
    fun updateCustomServerUrl(url: String) {
        customServerUrl = url
        curriculumRepo.setCustomServerUrl(url)
        com.example.data.api.ApiClient.setBaseUrl(getApplication(), url)
    }

    /** Kiểm tra kết nối tới Máy Chủ Riêng (Ping Test) */
    fun pingCustomServer() {
        viewModelScope.launch {
            isPingingServer = true
            serverPingMessage = "Đang kiểm tra kết nối tới máy chủ..."
            try {
                val (success, msg) = com.example.data.api.ApiClient.pingServer(getApplication())
                serverPingMessage = msg
            } catch (e: Exception) {
                serverPingMessage = "Lỗi: ${e.localizedMessage} 🔴"
            } finally {
                isPingingServer = false
            }
        }
    }

    // ── TÍNH NĂNG ĐỘT PHÁ: GIA SƯ AI TOÀN DIỆN (MULTI-TURN CHAT THREAD + BÍ KÍP ROOM DB) ──
    var isAskingAi by mutableStateOf(false)
        private set
    var isAskingFollowUp by mutableStateOf(false)
        private set
    var aiExplanation by mutableStateOf<String?>(null)
        private set
    val aiChatHistory = mutableStateListOf<AiChatMessage>()
    var lastAiQuestion by mutableStateOf<Question?>(null)
        private set
    var lastAiUserAnswer by mutableStateOf("")
        private set
    var lastAiLanguage by mutableStateOf("python")
        private set
    var aiNoteSavedMessage by mutableStateOf<String?>(null)
        private set

    // Trạng thái Sân chơi Lập trình (Code Playground Bridge)
    var playgroundInitialCode by mutableStateOf<String?>(null)
        private set
    var playgroundInitialLanguage by mutableStateOf<String?>(null)
        private set
    var playgroundPreviousScreen by mutableStateOf(AppScreen.HOME)

    // Tab đang chọn trong Trung tâm Ôn tập & Bí kíp (0: Câu hỏi sai, 1: Bí kíp AI)
    var mistakeBookActiveTab by mutableStateOf(0)

    fun launchPlaygroundWithCode(code: String, language: String, returnScreen: AppScreen = AppScreen.MISTAKE_BOOK) {
        playgroundInitialCode = code
        playgroundInitialLanguage = language
        playgroundPreviousScreen = returnScreen
        clearAiExplanation()
        navigateTo(AppScreen.PLAYGROUND)
    }

    fun clearPlaygroundInitialData() {
        playgroundInitialCode = null
        playgroundInitialLanguage = null
    }

    fun askAiTutor(question: Question, userAnswer: String, language: String) {
        lastAiQuestion = question
        lastAiUserAnswer = userAnswer
        lastAiLanguage = language
        aiNoteSavedMessage = null
        aiChatHistory.clear()
        viewModelScope.launch {
            isAskingAi = true
            isAskingFollowUp = false
            aiExplanation = null
            try {
                val service = com.example.data.api.ApiClient.getService(getApplication())
                val res = service.explainQuestion(
                    com.example.data.api.AiExplainRequest(
                        questionText = question.questionText,
                        codeSnippet = question.codeSnippet,
                        userAnswer = userAnswer,
                        correctAnswer = if (question.isTextInput()) question.getCorrectTextAnswer() else question.options.getOrNull(question.correctAnswerIdx) ?: "",
                        explanation = question.explanation,
                        language = language
                    )
                )
                val resp = res.body()?.tutorResponse
                if (res.isSuccessful && !resp.isNullOrBlank()) {
                    aiExplanation = resp
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = resp))
                } else {
                    val fallback = question.explanation.ifBlank { "Không thể kết nối Trợ lý AI. Vui lòng thử lại sau!" }
                    aiExplanation = fallback
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = fallback))
                }
            } catch (e: Exception) {
                val errFallback = when (e) {
                    is java.net.SocketTimeoutException ->
                        "⏱️ [Kết nối quá hạn / Timeout]\nMáy chủ AI đang phản hồi lâu hơn thường lệ do mạng chậm. Bạn có thể nhấn Thử lại hoặc tham khảo giải thích sẵn có:\n\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}"
                    is java.net.UnknownHostException ->
                        "🌐 [Mất kết nối Internet]\nKhông thể kết nối đến máy chủ. Bạn vui lòng kiểm tra lại kết nối Wi-Fi hoặc 4G nhé!\n\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}"
                    else ->
                        "🤖 [Thông tin bài học]\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}"
                }
                aiExplanation = errFallback
                aiChatHistory.add(AiChatMessage(sender = "AI", content = errFallback))
            } finally {
                isAskingAi = false
            }
        }
    }

    /**
     * Thử lại truy vấn Gia sư AI cho bài học hiện tại nếu vừa bị timeout hoặc mất mạng
     */
    fun retryAiTutor() {
        val q = lastAiQuestion ?: return
        askAiTutor(q, lastAiUserAnswer, lastAiLanguage)
    }

    /**
     * Hỏi sâu hơn câu hỏi hiện tại (Contextual Multi-turn Follow-up).
     * Lưu câu hỏi vào lịch sử chat và hiển thị tiếp nối mà không làm mất câu trả lời trước đó.
     */
    fun askAiFollowUp(followUpQuestion: String) {
        val question = lastAiQuestion ?: return
        val trimmed = followUpQuestion.trim()
        if (trimmed.isBlank()) return

        // Thêm ngay câu hỏi của học viên vào luồng chat
        aiChatHistory.add(AiChatMessage(sender = "USER", content = trimmed))
        aiNoteSavedMessage = null

        viewModelScope.launch {
            isAskingFollowUp = true
            try {
                val service = com.example.data.api.ApiClient.getService(getApplication())
                val res = service.explainQuestion(
                    com.example.data.api.AiExplainRequest(
                        questionText = question.questionText,
                        codeSnippet = question.codeSnippet,
                        userAnswer = lastAiUserAnswer,
                        correctAnswer = if (question.isTextInput()) question.getCorrectTextAnswer() else question.options.getOrNull(question.correctAnswerIdx) ?: "",
                        explanation = question.explanation,
                        language = lastAiLanguage,
                        followUpQuestion = trimmed
                    )
                )
                val resp = res.body()?.tutorResponse
                if (res.isSuccessful && !resp.isNullOrBlank()) {
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = resp))
                    aiExplanation = aiChatHistory.joinToString("\n\n---\n\n") {
                        if (it.sender == "USER") "💬 **Bạn hỏi:** ${it.content}" else it.content
                    }
                } else {
                    val errMsg = "⚠️ Chưa nhận được câu trả lời cho thắc mắc này. Vui lòng thử lại sau!"
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = errMsg))
                }
            } catch (e: Exception) {
                val netErr = when (e) {
                    is java.net.SocketTimeoutException -> "⏱️ [Quá hạn phản hồi] Câu hỏi tiếp theo chưa nhận được phản hồi kịp thời do mạng chậm. Bạn hãy bấm gửi lại nhé!"
                    is java.net.UnknownHostException -> "🌐 [Mất kết nối Internet] Không có kết nối mạng Internet. Vui lòng kiểm tra lại đường truyền!"
                    else -> "🤖 Lỗi kết nối: ${e.localizedMessage ?: "Vui lòng thử lại sau!"}"
                }
                aiChatHistory.add(AiChatMessage(sender = "AI", content = netErr))
            } finally {
                isAskingFollowUp = false
            }
        }
    }

    /**
     * Lưu toàn bộ chuỗi hội thoại của Gia sư AI vào Room Database (Bí kíp AI) và thưởng +2 XP Tự học.
     */
    fun saveCurrentAiNote(customExplanation: String? = null) {
        val textToSave = customExplanation ?: if (aiChatHistory.isNotEmpty()) {
            aiChatHistory.joinToString("\n\n---\n\n") { msg ->
                if (msg.sender == "USER") "❓ **Học viên hỏi thêm:** ${msg.content}"
                else msg.content
            }
        } else {
            aiExplanation
        } ?: return

        val q = lastAiQuestion
        val qText = q?.questionText ?: "Kiến thức lập trình cốt lõi"
        val code = q?.codeSnippet ?: ""
        val lang = lastAiLanguage

        viewModelScope.launch {
            try {
                val currentUid = authRepo.getCurrentUserId() ?: "guest_local"
                aiNoteDao.insertAiNote(
                    AiNoteEntity(
                        userId = currentUid,
                        questionText = qText,
                        codeSnippet = code,
                        language = lang,
                        explanation = textToSave,
                        timestamp = System.currentTimeMillis()
                    )
                )
                awardStudyXp(2)
                aiNoteSavedMessage = "Đã lưu vào Bí kíp AI! (+2 XP Tự học) ⭐"
            } catch (e: Exception) {
                aiNoteSavedMessage = "Lỗi khi lưu bí kíp: ${e.localizedMessage}"
            }
        }
    }

    fun deleteAiNote(note: AiNoteEntity) {
        viewModelScope.launch {
            aiNoteDao.deleteAiNote(note.id)
        }
    }

    fun clearAiNoteSavedMessage() {
        aiNoteSavedMessage = null
    }

    fun awardStudyXp(amount: Int = 2) {
        viewModelScope.launch {
            val currentProgress = userProgressRepo.getUserProgressDirect() ?: userProgress.value
            if (currentProgress != null) {
                userProgressRepo.saveUserProgress(
                    currentProgress.copy(
                        xp = currentProgress.xp + amount
                    ),
                    authRepo.getCurrentUserId()
                )
            }
        }
    }

    fun clearAiExplanation() {
        aiExplanation = null
        aiChatHistory.clear()
        isAskingAi = false
        isAskingFollowUp = false
        aiNoteSavedMessage = null
    }

    // ── TÍNH NĂNG ĐỘT PHÁ: TRÌNH THỰC THI CODE TRỰC TUYẾN (CODE RUNNER) ──
    var isRunningCode by mutableStateOf(false)
        private set
    var codeRunOutput by mutableStateOf<String?>(null)
        private set
    var codeRunSuccess by mutableStateOf<Boolean?>(null)
        private set
    var codeRunExecutionTime by mutableStateOf<Long?>(null)
        private set

    fun runCodeOnline(code: String, language: String, stdin: String = "") {
        viewModelScope.launch {
            isRunningCode = true
            codeRunOutput = "Đang kết nối Cloud Sandbox & thực thi mã nguồn..."
            codeRunSuccess = null
            codeRunExecutionTime = null
            try {
                val service = com.example.data.api.ApiClient.getService(getApplication())
                val res = service.runCode(
                    com.example.data.api.CodeRunRequest(
                        language = language.lowercase(),
                        code = code,
                        stdin = stdin
                    )
                )
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    codeRunOutput = body.output
                    codeRunSuccess = body.success
                    codeRunExecutionTime = body.executionTimeMs
                } else {
                    codeRunOutput = "Lỗi thực thi: HTTP ${res.code()}"
                    codeRunSuccess = false
                }
            } catch (e: Exception) {
                codeRunOutput = "Lỗi kết nối máy chủ thực thi: ${e.localizedMessage}"
                codeRunSuccess = false
            } finally {
                isRunningCode = false
            }
        }
    }

    fun clearCodeRunOutput() {
        codeRunOutput = null
        codeRunSuccess = null
        codeRunExecutionTime = null
        isRunningCode = false
    }

    /**
     * Thuật toán phân tích dữ liệu học tập (Learning Analytics Engine):
     * Tính toán 5 trục năng lực (Competency Radar) dựa trên bài học đã hoàn thành,
     * số câu sai trong Sổ lỗi và lịch sử học tập.
     */
    fun getUserCompetency(): UserCompetency {
        val completed = lessonProgressList.value
        val mistakes = mistakesList.value
        val totalCompletedCount = completed.count { it.completed }
        
        // Trọng số cơ sở từ tiến độ chung
        val baseScore = (totalCompletedCount * 12f).coerceAtMost(50f)

        // Trục 1: Cú pháp cơ bản & Kiểu dữ liệu
        val syntaxLessons = completed.filter { it.lessonId.contains("l1") && it.completed }.size
        val syntaxMistakes = mistakes.filter { it.lessonId.contains("l1") }.size
        val syntax = ((baseScore + syntaxLessons * 25f) - syntaxMistakes * 4f).coerceIn(25f, 100f)

        // Trục 2: Cấu trúc Rẽ nhánh & Điều kiện
        val condLessons = completed.filter { it.lessonId.contains("l2") && it.completed }.size
        val condMistakes = mistakes.filter { it.lessonId.contains("l2") }.size
        val cond = ((baseScore * 0.8f + condLessons * 30f) - condMistakes * 4f).coerceIn(20f, 100f)

        // Trục 3: Vòng lặp For & While
        val loopLessons = completed.filter { it.lessonId.contains("l3") && it.completed }.size
        val loopMistakes = mistakes.filter { it.lessonId.contains("l3") }.size
        val loops = ((baseScore * 0.6f + loopLessons * 35f) - loopMistakes * 4f).coerceIn(15f, 100f)

        // Trục 4: Cấu trúc Dữ liệu (Mảng, Danh sách)
        val dsLessons = completed.filter { it.lessonId.contains("l4") || it.lessonId.contains("array") || it.lessonId.contains("list") }.size
        val ds = ((baseScore * 0.5f + dsLessons * 40f)).coerceIn(15f, 100f)

        // Trục 5: Hàm & Thuật toán
        val fnLessons = completed.filter { it.lessonId.contains("l5") || it.lessonId.contains("func") || it.lessonId.contains("pointer") }.size
        val fn = ((baseScore * 0.4f + fnLessons * 40f)).coerceIn(15f, 100f)

        val skills = listOf(
            "Cú pháp & Kiểu dữ liệu" to syntax,
            "Cấu trúc Rẽ nhánh" to cond,
            "Vòng lặp Lặp lại" to loops,
            "Cấu trúc Dữ liệu" to ds,
            "Hàm & Thuật toán" to fn
        )

        val strongest = skills.maxByOrNull { it.second }?.first ?: "Cú pháp & Kiểu dữ liệu"
        val weakest = skills.minByOrNull { it.second }?.first ?: "Hàm & Thuật toán"

        val avg = (syntax + cond + loops + ds + fn) / 5f
        val level = when {
            avg >= 85f -> "Bậc thầy Thuật toán 🏆"
            avg >= 70f -> "Chiến binh Code VIP ⭐"
            avg >= 50f -> "Lập trình viên Tiềm năng 🚀"
            avg >= 35f -> "Người học Chăm chỉ 📚"
            else -> "Tân binh Nhập môn 🌱"
        }

        val suggestion = "Bạn đang vượt trội ở phần [$strongest]. Hãy rèn luyện thêm bài tập về [$weakest] để hoàn thiện kỹ năng!"

        return UserCompetency(
            syntaxScore = syntax,
            conditionalsScore = cond,
            loopsScore = loops,
            dataStructuresScore = ds,
            functionsScore = fn,
            overallLevel = level,
            strongestSkill = strongest,
            suggestion = suggestion
        )
    }

    /**
     * Thông báo xuất bản giáo trình
     */
    fun publishCurriculum(language: String) {
        adminPublishMessage = "Vui lòng sử dụng Web Admin CMS tại cổng http://localhost:3000/admin để cập nhật giáo trình!"
        viewModelScope.launch {
            delay(4000)
            adminPublishMessage = null
        }
    }

    /**
     * Tự động sao lưu tiến trình của Khách vào bộ nhớ an toàn (Guest Snapshot)
     */
    fun backupCurrentGuestSnapshot() {
        if (isGuestUser) {
            viewModelScope.launch {
                val prog = userProgressRepo.getUserProgressDirect() ?: return@launch
                val lessons = lessonProgressList.value
                guestDataManager.saveGuestSnapshot(prog, lessons)
            }
        }
    }

    /**
     * Khôi phục toàn bộ tiến trình, vật phẩm và bài học của Khách từ Snapshot
     */
    suspend fun restoreGuestData() {
        val guestProg = guestDataManager.getGuestUserProgress()
        val guestLessons = guestDataManager.getGuestLessons()
        userProgressRepo.saveUserProgress(guestProg)
        lessonRepo.clearLessonProgress()
        for (l in guestLessons) {
            lessonRepo.saveLessonProgress(l)
        }
        mistakeRepo.clearAllMistakes()
        activeLesson = null
        activeChapter = null
        Log.d("AppViewModel", "Đã khôi phục hoàn chỉnh dữ liệu Khách: Gems=${guestProg.gems}, StreakFreeze=${guestProg.streakFreezeCount}, DoubleXP=${guestProg.doubleXpEndTimeMillis}, Lessons=${guestLessons.size}")
    }

    /**
     * Xóa sạch toàn bộ dữ liệu cục bộ trên máy để cô lập phiên làm việc giữa các tài khoản (Session Isolation),
     * hoặc khởi tạo trạng thái với thông tin tài khoản vừa đăng nhập từ Server (Gems, XP, Hearts, Streak).
     */
    suspend fun resetLocalUserData(initialUser: UserDto? = null) {
        userProgressRepo.saveUserProgress(
            UserProgress(
                id = 1,
                xp = initialUser?.xp ?: 0,
                gems = initialUser?.gems ?: 100,
                hearts = initialUser?.hearts ?: 10,
                streak = initialUser?.streak ?: 0,
                lastActiveDate = initialUser?.lastActiveDate ?: "",
                currentLanguage = if (!initialUser?.currentLanguage.isNullOrBlank()) initialUser!!.currentLanguage else "Python"
            )
        )
        lessonRepo.clearLessonProgress()
        mistakeRepo.clearAllMistakes()
        activeLesson = null
        activeChapter = null
    }

    fun signUpWithEmail(email: String, pass: String, displayName: String, onResult: (Boolean, String?) -> Unit) {
        val cleanEmail = email.trim().lowercase()
        viewModelScope.launch {
            // Nếu trước đó đang chơi Khách, sao lưu ngay snapshot trước khi đăng ký tài khoản mới
            if (isGuestUser) {
                val currentProg = userProgressRepo.getUserProgressDirect()
                if (currentProg != null) {
                    guestDataManager.saveGuestSnapshot(currentProg, lessonProgressList.value)
                }
            }

            authRepo.signUpWithEmail(cleanEmail, pass, displayName) { success, err ->
                if (success) {
                    val initialUser = authRepo.latestUserDto
                    viewModelScope.launch {
                        resetLocalUserData(initialUser)
                        syncWithCloud()
                    }
                }
                onResult(success, err)
            }
        }
    }

    fun signInWithEmail(email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            // Nếu trước đó đang chơi Khách, sao lưu ngay snapshot trước khi đăng nhập tài khoản chính thức
            if (isGuestUser) {
                val currentProg = userProgressRepo.getUserProgressDirect()
                if (currentProg != null) {
                    guestDataManager.saveGuestSnapshot(currentProg, lessonProgressList.value)
                }
            }

            authRepo.signInWithEmail(email, pass) { success, err ->
                if (success) {
                    val initialUser = authRepo.latestUserDto
                    viewModelScope.launch {
                        resetLocalUserData(initialUser)
                        syncWithCloud()
                    }
                }
                onResult(success, err)
            }
        }
    }

    fun continueAsGuest(onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            // Tài khoản khách hoạt động độc lập trên thiết bị hiện tại, khôi phục toàn bộ tiến trình và vật phẩm đã có
            authRepo.signInAnonymously { success, err ->
                if (success) {
                    viewModelScope.launch {
                        restoreGuestData()
                    }
                }
                onResult(success, err)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepo.signOut()
            // Khi đăng xuất khỏi tài khoản chính thức, khôi phục lại nguyên vẹn toàn bộ dữ liệu & vật phẩm của Khách!
            restoreGuestData()
            navigateTo(AppScreen.LOGIN)
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║              STATE STREAMS (Luồng dữ liệu phản ứng)               ║
    // ║                                                                    ║
    // ║  Biến Flow từ Repositories thành StateFlow cho Compose UI thu thập ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /** Tiến độ tổng thể: XP, hearts, streak, ngôn ngữ đang học */
    val userProgress: StateFlow<UserProgress?> = userProgressRepo.userProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Danh sách trạng thái hoàn thành của tất cả bài học */
    val lessonProgressList: StateFlow<List<LessonProgress>> = lessonRepo.allLessonProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Danh sách câu hỏi trả lời sai (Sổ lỗi) */
    val mistakesList: StateFlow<List<MistakeEntity>> = mistakeRepo.allMistakesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║             COMPOSE STATE (Trạng thái UI - MutableState)             ║
    // ║                                                                      ║
    // ║  Dùng mutableStateOf() để Compose tự động recompose khi giá trị      ║
    // ║  thay đổi. "private set" = chỉ ViewModel mới được thay đổi giá trị   ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    // ── Trạng thái Điều hướng ──
    /** Màn hình hiện tại đang hiển thị */
    var currentScreen by mutableStateOf(AppScreen.HOME)
        private set

    // ── Trạng thái Nhiệm vụ hàng ngày ──
    /** Danh sách 3 nhiệm vụ hàng ngày (load từ SharedPreferences) */
    var dailyQuests by mutableStateOf<List<DailyQuest>>(emptyList())
        private set

    // ── Trạng thái Bài học đang làm (Lesson Quiz State) ──
    var activeChapter by mutableStateOf<Chapter?>(null)        // Chương đang làm
        private set
    var activeLesson by mutableStateOf<Lesson?>(null)          // Bài học đang làm (đã shuffle)
        private set
    var currentQuestionIdx by mutableStateOf(0)                 // Chỉ số câu hỏi hiện tại (0-based)
        private set
    var selectedOptionIdx by mutableStateOf<Int?>(null)         // Đáp án trắc nghiệm đã chọn (null = chưa chọn)
        private set
    var inputTextAnswer by mutableStateOf("")                   // Nội dung đáp án điền text
        private set

    /** Cập nhật nội dung đáp án điền text - gọi từ OutlinedTextField trong UI */
    fun updateInputTextAnswer(text: String) {
        inputTextAnswer = text
    }
    var isAnswerChecked by mutableStateOf(false)                // Đã bấm "Kiểm tra" chưa?
        private set
    var isCorrectAnswer by mutableStateOf(false)                // Câu trả lời có đúng không?
        private set
    var showLessonFinishedScreen by mutableStateOf(false)       // Hiển thị màn hình hoàn thành?
        private set
    var lessonXPEarned by mutableStateOf(0)                     // Tổng XP kiếm được trong bài
        private set
    var lessonGemsEarned by mutableStateOf(0)                   // Tổng Kim Cương (Gems) kiếm được trong bài
        private set
    var lessonCorrectCount by mutableStateOf(0)                 // Số câu trả lời đúng
        private set
    var lessonTotalTimeSec by mutableStateOf(0)                 // Tổng thời gian làm bài (giây)
        private set
    private var lessonStartTimeMillis = 0L                      // Mốc thời gian bắt đầu (để tính duration)

    // ── Trạng thái Sổ lỗi (Mistake Book Review) ──
    var activeMistakeIndex by mutableStateOf(0)                 // Chỉ số câu sai đang xem
        private set
    var selectedMistakeOptionIdx by mutableStateOf<Int?>(null)  // Đáp án đã chọn trong sổ lỗi
        private set
    var isMistakeAnswerChecked by mutableStateOf(false)         // Đã kiểm tra chưa?
        private set
    var isMistakeCorrect by mutableStateOf(false)               // Trả lời lại đúng không?
        private set

    // ── Trạng thái Cửa hàng ──
    /** Thông báo nổi (Snackbar-like) hiển thị kết quả mua hàng */
    var shopMessage by mutableStateOf<String?>(null)
        private set

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║            CÀI ĐẶT ỨNG DỤNG (SharedPreferences)                      ║
    // ║                                                                      ║
    // ║  Lưu trạng thái Dark Mode và Sound Enable vào SharedPreferences      ║
    // ║  để duy trì cài đặt giữa các lần mở app.                             ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    private val prefs = userProgressRepo.getPrefs()
    
    /** Chế độ giao diện tối - đọc từ SharedPreferences khi khởi tạo */
    var isDarkMode by mutableStateOf(userProgressRepo.isDarkMode())
        private set

    /** Cờ bật/tắt âm thanh - đồng bộ với SoundPlayer.isSoundEnabled */
    var isSoundEnabled by mutableStateOf(userProgressRepo.isSoundEnabled())
        private set

    /** Bật/tắt Dark Mode → lưu ngay vào SharedPreferences */
    fun toggleTheme() {
        val nextMode = !isDarkMode
        isDarkMode = nextMode
        userProgressRepo.setDarkMode(nextMode)
        SoundPlayer.playClick()
    }

    /** Bật/tắt âm thanh → đồng bộ SharedPreferences + SoundPlayer */
    fun toggleSound() {
        val nextState = !isSoundEnabled
        isSoundEnabled = nextState
        userProgressRepo.setSoundEnabled(nextState)
        SoundPlayer.isSoundEnabled = nextState
        if (nextState) SoundPlayer.playClick()
    }

    init {
        SoundPlayer.isSoundEnabled = isSoundEnabled
        com.example.data.api.ApiClient.setBaseUrl(application, customServerUrl)

        // Tự động khởi tạo phiên đăng nhập hoặc nạp tài khoản khách nếu chưa có
        viewModelScope.launch {
            if (!authRepo.isUserLoggedIn()) {
                authRepo.signInAnonymously { success, _ ->
                    if (success) {
                        Log.d("AppViewModel", "Anonymous Guest initialized: ${authRepo.getCurrentUserId()}")
                        // Khách hoạt động độc lập trên máy, không gọi syncWithCloud
                    }
                }
            } else if (!authRepo.isGuestUser()) {
                // Tài khoản chính thức: tự động đồng bộ khi khởi động
                syncWithCloud()
            }
        }

        // Tự động lắng nghe kết nối Internet và kích hoạt đồng bộ 2 chiều (Silent Auto-Sync)
        val networkObserver = com.example.utils.NetworkConnectivityObserver(application)
        viewModelScope.launch {
            networkObserver.observe().collect { isOnline ->
                if (isOnline && !authRepo.isGuestUser() && authRepo.isUserLoggedIn()) {
                    Log.d("AppViewModel", "Phát hiện Internet kết nối trở lại. Tự động kích hoạt đồng bộ 2 chiều...")
                    syncWithCloud()
                }
            }
        }

        viewModelScope.launch {
            val existing = userProgressRepo.getUserProgressDirect()
            if (existing == null) {
                if (guestDataManager.hasGuestSnapshot()) {
                    restoreGuestData()
                } else {
                    userProgressRepo.saveUserProgress(UserProgress(
                        xp = 0,
                        gems = 100,
                        hearts = 10,
                        streak = 0,
                        lastActiveDate = ""
                    ), authRepo.getCurrentUserId())
                }
            } else {
                userProgressRepo.checkAndRecoverHearts(existing)
                userProgressRepo.updateStreakIfNeeded(existing)
            }
        }

        viewModelScope.launch {
            while (true) {
                delay(15000)
                userProgressRepo.getUserProgressDirect()?.let {
                    userProgressRepo.checkAndRecoverHearts(it)
                }
            }
        }

        NotificationHelper.createNotificationChannel(application)
        // Lắng nghe thay đổi tài khoản để tự động nạp đúng bảng nhiệm vụ của tài khoản đó
        viewModelScope.launch {
            authRepo.currentUserFlow.collect { user ->
                loadDailyQuests()
            }
        }

        // Khởi tạo giáo trình và lắng nghe thay đổi ngôn ngữ học
        refreshCurriculum()
        viewModelScope.launch {
            userProgress.collect { progress ->
                if (progress != null) {
                    refreshCurriculum(progress.currentLanguage)
                }
            }
        }

        // TỰ ĐỘNG KIỂM TRA VÀ CẬP NHẬT GIÁO TRÌNH OTA TỪ CLOUD
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay(1000)
            val lang = userProgress.value?.currentLanguage ?: "Python"
            try {
                val result = curriculumRepo.syncCurriculumWithCustomServer(customServerUrl, lang)
                if (result.hasUpdate) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        refreshCurriculum(lang)
                        android.util.Log.d("AppViewModel", "Tự động cập nhật OTA giáo trình $lang thành công!")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("AppViewModel", "Kiểm tra OTA nền thất bại: ${e.message}")
            }
        }
    }

    /** Xóa sạch cache cục bộ và nạp mới giáo trình từ server */
    fun clearAndReloadCurriculum() {
        viewModelScope.launch {
            val lang = userProgress.value?.currentLanguage ?: "Python"
            curriculumRepo.clearCache()
            refreshCurriculum(lang)
            syncCurriculum(lang)
        }
    }

    private fun getTodayDate(): String {
        return userProgressRepo.getTodayDate()
    }

    private fun updateStreakIfNeeded(progress: UserProgress) {
        viewModelScope.launch {
            userProgressRepo.updateStreakIfNeeded(progress)
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║                 ĐIỀU HƯỚNG MÀN HÌNH (Navigation)                     ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    fun navigateTo(screen: AppScreen) {
        SoundPlayer.playClick()
        currentScreen = screen
        shopMessage = null
        if (screen == AppScreen.HOME) {
            activeLesson = null
            showLessonFinishedScreen = false
        }
    }

    /**
     * Đồng bộ trạng thái màn hình khi điều hướng bằng phím Back hệ thống hoặc Navigation Compose
     */
    fun syncCurrentScreen(screen: AppScreen) {
        if (currentScreen != screen) {
            currentScreen = screen
            shopMessage = null
            if (screen == AppScreen.HOME) {
                activeLesson = null
                showLessonFinishedScreen = false
            }
        }
    }

    fun switchLanguage(language: String) {
        SoundPlayer.playClick()
        viewModelScope.launch {
            val progress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
            userProgressRepo.saveUserProgress(progress.copy(currentLanguage = language), authRepo.getCurrentUserId())
            // Tự động kiểm tra OTA cho ngôn ngữ vừa chuyển
            launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val result = curriculumRepo.syncCurriculumWithCustomServer(customServerUrl, language)
                    if (result.hasUpdate) {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            refreshCurriculum(language)
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.w("AppViewModel", "Lỗi sync OTA switchLanguage: ${e.message}")
                }
            }
        }
    }

    private fun checkAndRecoverHearts(progress: UserProgress) {
        viewModelScope.launch {
            userProgressRepo.checkAndRecoverHearts(progress)
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║               VÒNG LẶP TRÒ CHƠI BÀI HỌC (Lesson Gameplay Loop)    ║
    // ║                                                                    ║
    // ║  Luồng: startLesson → selectOption → checkAnswer → nextQuestion    ║
    // ║  Lặp cho đến khi hết câu hỏi → hiển thị màn hình hoàn thành.      ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /**
     * Bắt đầu một bài học mới.
     *
     * Quy trình:
     * 1. Kiểm tra còn mạng sống không → nếu hết → đẩy sang Shop.
     * 2. Xáo trộn (shuffle) thứ tự câu hỏi VÀ thứ tự đáp án.
     *    - Câu hỏi dạng text input → giữ nguyên (không shuffle đáp án).
     *    - Câu trắc nghiệm → shuffle options + cập nhật correctAnswerIdx.
     * 3. Reset toàn bộ state quiz → chuyển sang LESSON screen.
     */
    fun startLesson(chapter: Chapter, lesson: Lesson) {
        // Kiểm tra còn mạng không
        val currentProgress = userProgress.value ?: UserProgress()
        if (currentProgress.hearts <= 0) {
            SoundPlayer.playIncorrect()
            shopMessage = "Bạn đã hết mạng sống! Vào Cửa hàng để hồi phục ngay! ❤️"
            navigateTo(AppScreen.SHOP)
            return
        }

        // Xáo trộn thứ tự câu hỏi + đáp án
        val shuffledQuestions = lesson.questions.shuffled().map { q ->
            if (q.isTextInput()) {
                q // Câu điền text → giữ nguyên
            } else {
                // Câu trắc nghiệm → shuffle options
                val correctOptionStr = q.options.getOrNull(q.correctAnswerIdx) ?: ""
                val shuffledOptions = q.options.shuffled()
                val newCorrectIdx = shuffledOptions.indexOf(correctOptionStr)
                q.copy(
                    options = shuffledOptions,
                    correctAnswerIdx = if (newCorrectIdx >= 0) newCorrectIdx else q.correctAnswerIdx
                )
            }
        }
        val shuffledLesson = lesson.copy(questions = shuffledQuestions)

        // Reset toàn bộ trạng thái quiz
        SoundPlayer.playClick()
        activeChapter = chapter
        activeLesson = shuffledLesson
        currentQuestionIdx = 0
        selectedOptionIdx = null
        inputTextAnswer = ""
        isAnswerChecked = false
        isCorrectAnswer = false
        showLessonFinishedScreen = false
        lessonXPEarned = 0
        lessonGemsEarned = 0
        lessonCorrectCount = 0
        lessonStartTimeMillis = System.currentTimeMillis() // Bắt đầu đồng hồ đo thời gian
        currentScreen = AppScreen.LESSON
    }

    /** Chọn đáp án trắc nghiệm (chỉ cho phép khi chưa bấm kiểm tra) */
    fun selectLessonOption(idx: Int) {
        if (!isAnswerChecked) {
            SoundPlayer.playClick()
            selectedOptionIdx = idx
        }
    }

    /**
     * Kiểm tra đáp án của câu hỏi hiện tại.
     *
     * Logic xử lý:
     * - Câu hỏi điền text → so sánh chuỗi (trim + ignoreCase).
     * - Câu trắc nghiệm → so sánh index đã chọn với correctAnswerIdx.
     *
     * Nếu ĐÚNG: Phát âm thanh + đếm correctCount + cập nhật quest.
     * Nếu SAI:
     *   1. Tự động lưu câu hỏi vào Sổ lỗi (MistakeEntity) để ôn tập sau.
     *   2. Trừ 1 mạng sống (hearts).
     *   3. Nếu đây là lần đầu mất mạng từ 10/10 → bắt đầu đồng hồ hồi mạng.
     */
    fun checkAnswer() {
        val lesson = activeLesson ?: return
        val currentQuestion = lesson.questions.getOrNull(currentQuestionIdx) ?: return
        
        isAnswerChecked = true
        
        // Xác định đúng/sai tùy theo loại câu hỏi
        if (currentQuestion.isTextInput()) {
            val correctAns = currentQuestion.getCorrectTextAnswer().trim()
            val userText = inputTextAnswer.trim()
            val cleanUser = userText.replace("\\s+".toRegex(), "")
            val cleanCorrect = correctAns.replace("\\s+".toRegex(), "")
            isCorrectAnswer = userText.equals(correctAns, ignoreCase = true) || 
                              (cleanCorrect.isNotBlank() && cleanUser.contains(cleanCorrect, ignoreCase = true))
        } else {
            val selectedIdx = selectedOptionIdx ?: return
            isCorrectAnswer = (selectedIdx == currentQuestion.correctAnswerIdx)
        }

        if (isCorrectAnswer) {
            SoundPlayer.playCorrect()
            lessonCorrectCount++
            updateQuestProgress(2, 1) // Cập nhật quest "Học giả" (id=2): +1 câu đúng
        } else {
            SoundPlayer.playIncorrect()

            // [Hành động 1] Tự động ghi câu sai vào Sổ lỗi (Room DB & PostgreSQL Cloud)
            viewModelScope.launch {
                val optionsString = currentQuestion.options.joinToString("||") // Serialize options
                val mistake = MistakeEntity(
                    questionId = currentQuestion.id,
                    chapterId = activeChapter?.id ?: "unknown",
                    lessonId = lesson.id,
                    lessonTitle = lesson.title,
                    questionText = currentQuestion.questionText,
                    codeSnippet = currentQuestion.codeSnippet,
                    optionsJson = optionsString,
                    correctAnswerIdx = currentQuestion.correctAnswerIdx,
                    explanation = currentQuestion.explanation
                )
                mistakeRepo.insertMistake(mistake, authRepo.getCurrentUserId())

                // Đồng bộ lên Node.js Server
                try {
                    val service = com.example.data.api.ApiClient.getService(getApplication())
                    val wrongAns = if (currentQuestion.isTextInput()) inputTextAnswer else currentQuestion.options.getOrNull(selectedOptionIdx ?: -1) ?: ""
                    service.addMistake(com.example.data.api.AddMistakeRequest(currentQuestion.id, wrongAns))
                } catch (e: Exception) {
                    // Offline mode
                }
            }

            // [Hành động 2] Trừ 1 mạng sống
            viewModelScope.launch {
                val currentProgress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
                val currentHearts = currentProgress.hearts
                val newHearts = maxOf(0, currentHearts - 1) // Không cho xuống dưới 0
                
                // Nếu lần đầu mất mạng từ 10/10 → khởi động đồng hồ hồi mạng
                val lastLostTick = if (currentHearts == 10 && newHearts < 10) {
                    System.currentTimeMillis() // Bắt đầu đếm thời gian hồi mạng
                } else {
                    currentProgress.lastHeartLostTimeMillis // Giữ nguyên mốc cũ
                }

                userProgressRepo.saveUserProgress(currentProgress.copy(
                    hearts = newHearts,
                    lastHeartLostTimeMillis = lastLostTick
                ), authRepo.getCurrentUserId())
            }
        }
    }

    /**
     * Chuyển sang câu hỏi tiếp theo hoặc kết thúc bài học.
     *
     * Nếu chưa hết câu: Reset state → hiển thị câu tiếp theo.
     * Nếu đã hết câu (câu cuối cùng):
     *   1. Tính tổng thời gian làm bài.
     *   2. Tính XP dựa trên hiệu suất:
     *      - Lần đầu:    5 XP/câu đúng + 10 XP bonus nếu perfect.
     *      - Luyện lại:   2 XP/câu đúng + 4 XP bonus nếu perfect.
     *   3. Cập nhật Streak (chuỗi ngày học liên tiếp).
     *   4. Lưu tiến độ bài học vào DB (điểm best score, trạng thái completed).
     *   5. Cập nhật quest "Chăm chỉ" (id=1): +1 bài hoàn thành.
     */
    fun nextQuestion() {
        SoundPlayer.playClick()
        val lesson = activeLesson ?: return

        if (currentQuestionIdx < lesson.questions.size - 1) {
            // ── Chưa hết câu → chuyển sang câu tiếp ──
            currentQuestionIdx++
            selectedOptionIdx = null
            inputTextAnswer = ""
            isAnswerChecked = false
            isCorrectAnswer = false
            clearCodeRunOutput()
        } else {
            // ══════════════════════════════════════════
            // ĐÃ HOÀN THÀNH BÀI HỌC (câu cuối cùng)
            // ══════════════════════════════════════════

            // [1] Tính tổng thời gian làm bài
            lessonTotalTimeSec = ((System.currentTimeMillis() - lessonStartTimeMillis) / 1000).toInt()
            
            // [2] Tính XP thưởng dựa trên hiệu suất và lịch sử
            val hasCompletedBefore = lessonProgressList.value.any { it.lessonId == lesson.id && it.completed }
            val isPerfect = lessonCorrectCount == lesson.questions.size && lesson.questions.isNotEmpty()
            
            if (hasCompletedBefore) {
                // Luyện lại: 2 XP/câu đúng + 4 XP bonus nếu hoàn hảo; thưởng 2 Gems
                lessonXPEarned = lessonCorrectCount * 2 + (if (isPerfect) 4 else 0)
                lessonGemsEarned = 2
            } else {
                // Lần đầu: 5 XP/câu đúng + 10 XP bonus nếu hoàn hảo; thưởng 5 Gems (+5 nếu perfect)
                lessonXPEarned = lessonCorrectCount * 5 + (if (isPerfect) 10 else 0)
                lessonGemsEarned = if (isPerfect) 10 else 5
            }
            
            // [3] Cập nhật Streak + XP + Gems + Lesson Progress trong DB
            viewModelScope.launch {
                val progress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
                
                // Hiệu ứng 2X XP Booster nếu vẫn còn hạn
                val now = System.currentTimeMillis()
                if (progress.doubleXpEndTimeMillis > now) {
                    lessonXPEarned *= 2
                }

                // ── Logic cập nhật Streak ──
                // Streak chỉ được cập nhật KHI HOÀN THÀNH bài học (không phải khi mở app)
                val today = getTodayDate()
                var newStreak = progress.streak
                var newStreakFreeze = progress.streakFreezeCount
                
                if (progress.lastActiveDate != today) {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    if (progress.lastActiveDate.isNotEmpty()) {
                        try {
                            val d1 = sdf.parse(progress.lastActiveDate)
                            val d2 = sdf.parse(today)
                            if (d1 != null && d2 != null) {
                                val diffDays = (d2.time - d1.time) / (24 * 60 * 60 * 1000)
                                
                                if (diffDays == 1L) {
                                    newStreak += 1   // Học liên tiếp ngày hôm qua → nối chuỗi
                                } else if (diffDays > 1L) {
                                    if (progress.streakFreezeCount > 0 && diffDays == 2L) {
                                        // Bỏ lỡ đúng 1 ngày hôm qua nhưng có Streak Freeze -> Tiêu thụ 1 lượt và nối chuỗi!
                                        newStreak += 1
                                        newStreakFreeze = progress.streakFreezeCount - 1
                                    } else {
                                        newStreak = 1     // Bỏ lỡ ≥ 2 ngày → bắt đầu chuỗi mới
                                    }
                                } else if (diffDays == 0L && newStreak == 0) {
                                    newStreak = 1     // Cùng ngày + streak = 0 → khởi tạo chuỗi
                                }
                            }
                        } catch (e: Exception) {
                            newStreak = 1
                        }
                    } else {
                        newStreak = 1 // Chưa từng học → bắt đầu chuỗi đầu tiên
                    }
                }

                // Cập nhật XP, Gems, Streak, ngày hoạt động cuối
                userProgressRepo.saveUserProgress(progress.copy(
                    xp = progress.xp + lessonXPEarned,
                    gems = progress.gems + lessonGemsEarned,
                    streak = newStreak,
                    streakFreezeCount = newStreakFreeze,
                    lastActiveDate = today
                ), authRepo.getCurrentUserId())

                // Tính điểm phần trăm và lưu Best Score
                val currentScore = ((lessonCorrectCount.toFloat() / lesson.questions.size.toFloat()) * 100).toInt()
                val oldScore = lessonProgressList.value.find { it.lessonId == lesson.id }?.lastScorePercent ?: 0
                val bestScore = kotlin.math.max(oldScore, currentScore) // Giữ điểm cao nhất

                // Lưu trạng thái "Đã hoàn thành" vào DB local và đồng bộ Cloud
                lessonRepo.saveLessonProgress(LessonProgress(
                    lessonId = lesson.id,
                    completed = true,
                    lastScorePercent = bestScore,
                    unlockTime = System.currentTimeMillis()
                ), authRepo.getCurrentUserId())

                // Đồng bộ lên Node.js Server (PostgreSQL Supabase)
                try {
                    val service = com.example.data.api.ApiClient.getService(getApplication())
                    service.submitLessonProgress(
                        com.example.data.api.LessonProgressRequest(
                            lessonId = lesson.id,
                            score = bestScore,
                            xpGained = lessonXPEarned
                        )
                    )
                } catch (e: Exception) {
                    // Offline mode: dữ liệu đã được bảo đảm an toàn ở Room local
                }
                backupCurrentGuestSnapshot()
            }

            // [4] Cập nhật quest "Chăm chỉ" (id=1): hoàn thành +1 bài
            updateQuestProgress(1, 1)
            // Cập nhật quest "Thợ săn kho báu" (id=4): nếu đạt 100% điểm hoàn hảo
            if (isPerfect) {
                updateQuestProgress(4, 1)
            }
            showLessonFinishedScreen = true
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║         VÒNG LẶP ÔN TẬP SỔ LỖI (Mistake Book Review Loop)        ║
    // ║                                                                    ║
    // ║  Người dùng xem lại câu sai → trả lời lại → nếu đúng → xóa khỏi ║
    // ║  sổ lỗi + nhận 2 XP. Nếu sai → trừ 1 mạng (bảo vệ mạng cuối).  ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /** Chọn đáp án trong Sổ lỗi (chỉ cho phép khi chưa kiểm tra) */
    fun selectMistakeOption(idx: Int) {
        if (!isMistakeAnswerChecked) {
            SoundPlayer.playClick()
            selectedMistakeOptionIdx = idx
        }
    }

    /**
     * Kiểm tra đáp án ôn tập trong Sổ lỗi.
     *
     * Nếu ĐÚNG: +2 XP + cập nhật quest "Thợ sửa ống nước" (id=3).
     *           Chưa xóa khỏi DB ngay → chờ nextMistakePage() để xóa.
     *           (Giữ UI ổn định, tránh list co lại đột ngột)
     *
     * Nếu SAI: Trừ 1 mạng (nhưng BẢO VỆ mạng cuối cùng - không cho xuống 0).
     *          Quy tắc nhẹ nhàng hơn so với LessonScreen.
     */
    fun checkMistakeAnswer(mistake: MistakeEntity) {
        isMistakeAnswerChecked = true
        
        if (mistake.isTextInput()) {
            val correctAns = mistake.getCorrectTextAnswer()
            isMistakeCorrect = (inputTextAnswer.trim().equals(correctAns.trim(), ignoreCase = true))
        } else {
            val selectedIdx = selectedMistakeOptionIdx ?: return
            isMistakeCorrect = (selectedIdx == mistake.correctAnswerIdx)
        }

        if (isMistakeCorrect) {
            SoundPlayer.playCorrect()
            updateQuestProgress(3, 1) // Cập nhật quest "Thợ sửa ống nước" (id=3)
            // Cộng 2 XP thưởng cho việc sửa lỗi thành công
            viewModelScope.launch {
                val currentProgress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
                userProgressRepo.saveUserProgress(currentProgress.copy(
                    xp = currentProgress.xp + 2
                ), authRepo.getCurrentUserId())
            }
        } else {
            SoundPlayer.playIncorrect()
            // Quy tắc trừ mạng nhẹ nhàng: chỉ trừ khi hearts > 1 (bảo vệ mạng cuối)
            viewModelScope.launch {
                val currentProgress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
                if (currentProgress.hearts > 1) {
                    val lastLost = if (currentProgress.hearts == 10) System.currentTimeMillis() else currentProgress.lastHeartLostTimeMillis
                    userProgressRepo.saveUserProgress(currentProgress.copy(
                        hearts = currentProgress.hearts - 1,
                        lastHeartLostTimeMillis = lastLost
                    ), authRepo.getCurrentUserId())
                }
            }
        }
    }

    /**
     * Chuyển sang câu sai tiếp theo trong Sổ lỗi.
     *
     * Xử lý 2 trường hợp:
     * 1. Trả lời ĐÚNG ở bước trước:
     *    → Xóa câu hỏi khỏi DB (Flow tự co lại danh sách).
     *    → Giữ nguyên index (vì phần tử tại index đó đã bị thay thế bởi phần tử tiếp).
     *    → Nếu index vượt quá size mới → quay về đầu (index = 0).
     *
     * 2. Trả lời SAI hoặc bỏ qua:
     *    → Danh sách giữ nguyên kích thước → tăng index lên 1.
     *    → Nếu đã ở cuối → quay về đầu (vòng lặp circular).
     */
    fun nextMistakePage(currentMistake: MistakeEntity?, listSize: Int) {
        SoundPlayer.playClick()
        
        if (isMistakeAnswerChecked && isMistakeCorrect && currentMistake != null) {
            // Trả lời đúng → xóa câu hỏi khỏi sổ lỗi
            viewModelScope.launch {
                mistakeRepo.deleteMistake(currentMistake.questionId, authRepo.getCurrentUserId())
            }
            // Mảng tự co lại → không tăng index
            if (listSize > 1) {
                if (activeMistakeIndex >= listSize - 1) {
                    activeMistakeIndex = 0 // Quay về đầu nếu đang ở cuối
                }
            } else {
                activeMistakeIndex = 0
            }
        } else {
            // Trả lời sai → giữ câu, tăng index sang câu tiếp
            if (listSize > 0) {
                activeMistakeIndex = if (activeMistakeIndex >= listSize - 1) 0 else activeMistakeIndex + 1
            } else {
                activeMistakeIndex = 0
            }
        }
        
        // Reset trạng thái cho câu tiếp theo
        selectedMistakeOptionIdx = null
        inputTextAnswer = ""
        isMistakeAnswerChecked = false
        isMistakeCorrect = false
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║                HỆ THỐNG CỬA HÀNG (Shop System)                       ║
    // ║                                                                      ║
    // ║  3 sản phẩm: Mua 1 mạng (15 💎), Nạp đầy mạng (100 💎),             ║
    // ║                Rương may mắn (30 💎 - random XP, Gems, hoặc Hearts).   ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /** Xóa thông báo nổi trên ShopScreen */
    fun clearShopMessage() {
        shopMessage = null
    }

    /** Mua +1 mạng sống với giá 15 Kim Cương (Gems 💎) */
    fun buyOneHeart() {
        viewModelScope.launch {
            val progress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
            if (progress.gems < 15) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn không có đủ Kim Cương! Hoàn thành bài học để nhận thêm 💎 nhé!"
            } else if (progress.hearts >= 10) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn đã đạt tối đa 10 mạng sống rồi! Không cần mua thêm."
            } else {
                SoundPlayer.playCorrect()
                val nextHearts = progress.hearts + 1
                val nextLastLostTime = if (nextHearts >= 10) 0L else progress.lastHeartLostTimeMillis
                val updated = progress.copy(
                    gems = progress.gems - 15,
                    hearts = nextHearts,
                    lastHeartLostTimeMillis = nextLastLostTime
                )
                userProgressRepo.saveUserProgress(updated, authRepo.getCurrentUserId())
                backupCurrentGuestSnapshot()
                shopMessage = "Đã mua thành công +1 Mạng Sống! ❤️ (-15 💎)"
            }
        }
    }

    /** Nạp đầy mạng sống (10/10) với giá 100 Kim Cương (Gems 💎) */
    fun refillAllHearts() {
        viewModelScope.launch {
            val progress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
            if (progress.gems < 100) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn không đủ 100 Kim Cương 💎 để hồi phục toàn bộ!"
            } else if (progress.hearts >= 10) {
                SoundPlayer.playIncorrect()
                shopMessage = "Mạng sống của bạn đã đầy sẵn (10/10)!"
            } else {
                SoundPlayer.playCorrect()
                val updated = progress.copy(
                    gems = progress.gems - 100,
                    hearts = 10,
                    lastHeartLostTimeMillis = 0L // Đầy mạng → ngừng đồng hồ hồi
                )
                userProgressRepo.saveUserProgress(updated, authRepo.getCurrentUserId())
                backupCurrentGuestSnapshot()
                shopMessage = "Đã hồi phục tối đa 10 Mạng Sống! Học tẹt ga thôi! 🎉 (-100 💎)"
            }
        }
    }

    /**
     * Mở Rương May Mắn với giá 30 Kim Cương (Gems 💎).
     *
     * Cơ chế random 3 cửa trúng thưởng:
     * - 40% trúng XP: Random từ +15 đến +60 XP
     * - 35% trúng Gems: Random từ +20 đến +50 Kim Cương 💎 (hoàn vốn & sinh lời!)
     * - 25% trúng Hearts: Random từ +1 đến +3 mạng sống
     */
    fun openLuckyChest() {
        viewModelScope.launch {
            val progress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
            if (progress.gems < 30) {
                SoundPlayer.playIncorrect()
                shopMessage = "Không có đủ 30 Kim Cương 💎 để mở Rương May Mắn!"
            } else {
                SoundPlayer.playCorrect()
                var updatedProgress = progress.copy(gems = progress.gems - 30) // Trừ phí 30 Gems
                val roll = Random.nextInt(100)
                
                if (roll < 40) {
                    val bonusXP = Random.nextInt(15, 60) // Random 15-59 XP
                    updatedProgress = updatedProgress.copy(xp = updatedProgress.xp + bonusXP)
                    shopMessage = "🎁 Mở rương trúng lớn: +$bonusXP XP! ✨"
                } else if (roll < 75) {
                    val bonusGems = Random.nextInt(20, 50) // Random 20-49 Gems
                    updatedProgress = updatedProgress.copy(gems = updatedProgress.gems + bonusGems)
                    shopMessage = "💎 Mở rương phát tài: +$bonusGems Kim Cương!"
                } else {
                    val bonusHearts = Random.nextInt(1, 4) // Random 1-3 hearts
                    val candidateHearts = updatedProgress.hearts + bonusHearts
                    val nextHearts = minOf(10, candidateHearts) // Giới hạn 10
                    val nextLastLostTime = if (nextHearts >= 10) 0L else updatedProgress.lastHeartLostTimeMillis
                    updatedProgress = updatedProgress.copy(
                        hearts = nextHearts,
                        lastHeartLostTimeMillis = nextLastLostTime
                    )
                    shopMessage = "❤️ Mở rương nhận thêm: +$bonusHearts Mạng sống!"
                }
                userProgressRepo.saveUserProgress(updatedProgress, authRepo.getCurrentUserId())
                backupCurrentGuestSnapshot()
            }
        }
    }

    /** Mua Đóng Băng Chuỗi Ngày (Streak Freeze) với giá 50 Kim Cương 💎 (tối đa dự trữ 2 lượt) */
    fun buyStreakFreeze() {
        viewModelScope.launch {
            val progress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
            if (progress.gems < 50) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn không đủ 50 Kim Cương 💎 để mua Đóng Băng Chuỗi Ngày!"
            } else if (progress.streakFreezeCount >= 2) {
                SoundPlayer.playIncorrect()
                shopMessage = "Túi đồ của bạn đã có tối đa 2 lượt Đóng Băng Chuỗi Ngày! Hãy sử dụng trước khi mua thêm."
            } else {
                SoundPlayer.playCorrect()
                val updated = progress.copy(
                    gems = progress.gems - 50,
                    streakFreezeCount = progress.streakFreezeCount + 1
                )
                userProgressRepo.saveUserProgress(updated, authRepo.getCurrentUserId())
                backupCurrentGuestSnapshot()
                shopMessage = "Đã trang bị ❄️ Đóng Băng Chuỗi Ngày! Bạn được bảo vệ nếu lỡ quên học 1 ngày."
            }
        }
    }

    /** Mua Nhân Đôi Kinh Nghiệm (2X XP Booster 15 Phút) với giá 45 Kim Cương 💎 */
    fun buyDoubleXpBooster() {
        viewModelScope.launch {
            val progress = userProgressRepo.getUserProgressDirect() ?: UserProgress()
            if (progress.gems < 45) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn không đủ 45 Kim Cương 💎 để kích hoạt Nhân Đôi XP!"
            } else {
                val now = System.currentTimeMillis()
                val currentEnd = if (progress.doubleXpEndTimeMillis > now) progress.doubleXpEndTimeMillis else now
                val newEnd = currentEnd + (15 * 60 * 1000L) // +15 phút
                SoundPlayer.playCorrect()
                val updated = progress.copy(
                    gems = progress.gems - 45,
                    doubleXpEndTimeMillis = newEnd
                )
                userProgressRepo.saveUserProgress(updated, authRepo.getCurrentUserId())
                backupCurrentGuestSnapshot()
                shopMessage = "⚡ Đã kích hoạt 2X XP Booster trong 15 phút! Hoàn thành bài học để nhân đôi kinh nghiệm!"
            }
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║           HỆ THỐNG NHIỆM VỤ HÀNG NGÀY (Daily Quests)              ║
    // ║                                                                    ║
    // ║  4 nhiệm vụ mặc định, reset mỗi ngày mới.                        ║
    // ║  Tiến độ lưu trong SharedPreferences (không dùng Room).           ║
    // ║  Mapping questId:                                                  ║
    // ║    1 = "Chăm chỉ"         → Hoàn thành bài học                    ║
    // ║    2 = "Học giả"           → Trả lời đúng câu hỏi                ║
    // ║    3 = "Thợ sửa ống nước" → Sửa lỗi sai trong Sổ lỗi            ║
    // ║    4 = "Thợ săn kho báu"  → Đạt điểm 100% bài học (Thưởng Gems)   ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    private fun getQuestUserPrefix(): String {
        return authRepo.getCurrentUserId() ?: "guest_local"
    }

    /**
     * Tải nhiệm vụ hàng ngày từ SharedPreferences theo tài khoản hiện tại.
     * Nếu ngày mới (khác quest_date) → reset về mặc định.
     * Nếu cùng ngày → khôi phục tiến độ đã lưu của tài khoản này.
     */
    fun loadDailyQuests() {
        val prefix = getQuestUserPrefix()
        val today = getTodayDate()
        val savedDate = prefs.getString("${prefix}_quest_date", "")
        
        if (savedDate != today) {
            // Ngày mới → reset toàn bộ nhiệm vụ cho tài khoản này
            val defaultQuests = listOf(
                DailyQuest(1, "Chăm chỉ", "Hoàn thành 2 bài học", 2, 0, false, "HEART", 1),
                DailyQuest(2, "Học giả", "Trả lời chính xác 10 câu hỏi", 10, 0, false, "XP", 10),
                DailyQuest(3, "Thợ sửa ống nước", "Sửa thành công 2 lỗi sai", 2, 0, false, "XP", 5),
                DailyQuest(4, "Thợ săn kho báu", "Đạt điểm 100% một bài học bất kỳ", 1, 0, false, "GEMS", 20)
            )
            dailyQuests = defaultQuests
            saveDailyQuests(defaultQuests, today)
        } else {
            // Cùng ngày → khôi phục tiến độ từ SharedPreferences của tài khoản này
            val q1Prog = prefs.getInt("${prefix}_quest_1_prog", 0)
            val q1Claimed = prefs.getBoolean("${prefix}_quest_1_claimed", false)
            val q2Prog = prefs.getInt("${prefix}_quest_2_prog", 0)
            val q2Claimed = prefs.getBoolean("${prefix}_quest_2_claimed", false)
            val q3Prog = prefs.getInt("${prefix}_quest_3_prog", 0)
            val q3Claimed = prefs.getBoolean("${prefix}_quest_3_claimed", false)
            val q4Prog = prefs.getInt("${prefix}_quest_4_prog", 0)
            val q4Claimed = prefs.getBoolean("${prefix}_quest_4_claimed", false)
            
            dailyQuests = listOf(
                DailyQuest(1, "Chăm chỉ", "Hoàn thành 2 bài học", 2, q1Prog, q1Claimed, "HEART", 1),
                DailyQuest(2, "Học giả", "Trả lời chính xác 10 câu hỏi", 10, q2Prog, q2Claimed, "XP", 10),
                DailyQuest(3, "Thợ sửa ống nước", "Sửa thành công 2 lỗi sai", 2, q3Prog, q3Claimed, "XP", 5),
                DailyQuest(4, "Thợ săn kho báu", "Đạt điểm 100% một bài học bất kỳ", 1, q4Prog, q4Claimed, "GEMS", 20)
            )
        }
    }

    /** Lưu tiến độ nhiệm vụ vào SharedPreferences của tài khoản hiện tại */
    private fun saveDailyQuests(quests: List<DailyQuest>, date: String = getTodayDate()) {
        val prefix = getQuestUserPrefix()
        prefs.edit().apply {
            putString("${prefix}_quest_date", date)
            quests.forEach { q ->
                putInt("${prefix}_quest_${q.id}_prog", q.progress)
                putBoolean("${prefix}_quest_${q.id}_claimed", q.isClaimed)
            }
            apply()
        }
    }

    /**
     * Cập nhật tiến độ nhiệm vụ (được gọi từ checkAnswer, nextQuestion, checkMistakeAnswer).
     *
     * @param questId ID nhiệm vụ cần cập nhật (1, 2, 3, hoặc 4)
     * @param amount Số lượng tiến độ cần cộng thêm
     */
    private fun updateQuestProgress(questId: Int, amount: Int = 1) {
        var changed = false
        val newQuests = dailyQuests.map { q ->
            if (q.id == questId && q.progress < q.target) {
                changed = true
                q.copy(progress = minOf(q.progress + amount, q.target)) // Giới hạn tối đa = target
            } else q
        }
        if (changed) {
            dailyQuests = newQuests
            saveDailyQuests(newQuests)
        }
    }

    /**
     * Nhận phần thưởng nhiệm vụ khi đã hoàn thành mục tiêu.
     *
     * Điều kiện: progress >= target VÀ chưa nhận (isClaimed = false).
     * Phần thưởng tùy loại: XP, HEART, hoặc GEMS (Kim cương 💎).
     */
    fun claimQuestReward(questId: Int) {
        val q = dailyQuests.find { it.id == questId } ?: return
        if (q.progress >= q.target && !q.isClaimed) {
            SoundPlayer.playCorrect()

            // Đánh dấu đã nhận thưởng
            val newQuests = dailyQuests.map { 
                if (it.id == questId) it.copy(isClaimed = true) else it 
            }
            dailyQuests = newQuests
            saveDailyQuests(newQuests)
            
            // Cộng phần thưởng vào DB
            viewModelScope.launch {
                val progress = userProgressRepo.getUserProgressDirect() ?: return@launch
                when (q.rewardType) {
                    "XP" -> {
                        userProgressRepo.saveUserProgress(progress.copy(xp = progress.xp + q.rewardAmount), authRepo.getCurrentUserId())
                    }
                    "HEART" -> {
                        userProgressRepo.saveUserProgress(progress.copy(hearts = minOf(10, progress.hearts + q.rewardAmount)), authRepo.getCurrentUserId())
                    }
                    "GEMS" -> {
                        userProgressRepo.saveUserProgress(progress.copy(gems = progress.gems + q.rewardAmount), authRepo.getCurrentUserId())
                    }
                }
            }
        }
    }

    /**
     * Trao thưởng Kim Cương (Gems) và XP khi người chơi chiến thắng Trùm Bug Monster.
     * Tự động đồng bộ vào Room DB và sao lưu snapshot cho tài khoản Khách nếu đang dùng Guest Mode.
     */
    fun awardBossReward(xpEarned: Int, gemsEarned: Int) {
        viewModelScope.launch {
            val currentProg = userProgressRepo.getUserProgressDirect() ?: return@launch
            val updated = currentProg.copy(
                xp = currentProg.xp + xpEarned,
                gems = currentProg.gems + gemsEarned
            )
            userProgressRepo.saveUserProgress(updated, authRepo.getCurrentUserId())

            // Cập nhật nhiệm vụ hàng ngày kiếm XP nếu có
            updateQuestProgress(1, xpEarned)

            // Sao lưu nếu là tài khoản Khách
            if (isGuestUser) {
                guestDataManager.saveGuestSnapshot(updated, lessonProgressList.value)
            }
            android.util.Log.d("AppViewModel", "Đã trao thưởng Boss: +$xpEarned XP, +$gemsEarned Gems. Tổng Gems hiện tại = ${updated.gems}")
        }
    }
}
