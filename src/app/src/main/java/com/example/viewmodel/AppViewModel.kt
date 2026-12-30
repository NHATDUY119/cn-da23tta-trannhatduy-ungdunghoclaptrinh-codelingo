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
import com.example.domain.ChestReward
import com.example.utils.NotificationHelper
import com.example.utils.SoundPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/** Phiên, điều hướng và các trạng thái dùng chung; luồng chuyên biệt giao cho ViewModel tương ứng. */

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
    OUTPUT_RUSH,    // Mini-game đoán output code trong 75 giây (Output Rush)
    BUG_HUNT        // Mini-game chạm dòng code gây lỗi trong 75 giây (Bug Hunt)
}

class AppViewModel @JvmOverloads constructor(application: Application, private val enableBackgroundWork:Boolean=true) : AndroidViewModel(application) {

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║                KHỞI TẠO REPOSITORIES & DATA SOURCES                  ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    private val container = AppContainer(application)
    private val toolsRepository = container.tools
    private val progressSyncRepo = container.sync

    private fun recordAction(kind: String, payload: org.json.JSONObject, transform: (UserProgress) -> UserProgress = { it }) {
        val owner = authRepo.getCurrentUserId() ?: return
        viewModelScope.launch {
            try { progressSyncRepo.record(kind,payload,owner,transform=transform) }
            catch(e: kotlinx.coroutines.CancellationException) { throw e }
            catch(e: Exception) { syncMessage = e.localizedMessage }
        }
    }

    val authRepo = container.auth
    val pendingActions=combine(authRepo.currentUserFlow,progressSyncRepo.pendingFlow) { user,actions -> actions.filter { it.userId==user?.uid } }
        .stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
    private val learningTools = LearningToolsViewModel(application,authRepo) { awardStudyXp(2) }
    val leaderboardRepo = container.leaderboard
    val curriculumRepo = container.curriculum
    val gameRepo = container.games
    private val guestDataManager = com.example.utils.GuestDataManager(application)
    private val authModel = AuthViewModel(authRepo, {
        if(isGuestUser) userProgressRepo.getUserProgressDirect()?.let { guestDataManager.saveGuestSnapshot(it,lessonProgressList.value) }
    }, { user -> resetLocalUserData(user);syncWithCloud() }, ::restoreGuestData, { navigateTo(AppScreen.LOGIN) })

    /** Luồng bí kíp AI được cô lập và tự động phản ứng chuyển đổi theo tài khoản hiện tại */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val aiNotesList: StateFlow<List<AiNoteEntity>> = authRepo.currentUserFlow.flatMapLatest { user ->
        val uid = user?.uid ?: "guest_local"
        toolsRepository.notes(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val userProgressRepo = container.progress
    private val lessonRepo = container.lessons
    private val lessonModel = LessonViewModel(progressSyncRepo, { authRepo.getCurrentUserId() }, { userProgress.value },
        { lessonProgressList.value }, { currentCurriculumVersion }, { currentScreen=AppScreen.LESSON },
        { shopMessage="Bạn đã hết tim. Vào Cửa hàng để hồi phục.";navigateTo(AppScreen.SHOP) },
        { syncMessage=it }, { id,amount -> updateQuestProgress(id,amount) }, ::backupCurrentGuestSnapshot, ::clearCodeRunOutput)
    private val questModel = QuestViewModel(container.quests,progressSyncRepo,{authRepo.getCurrentUserId()},{isGuestUser},{syncMessage=it})
    private val shopModel = ShopViewModel(progressSyncRepo,{authRepo.getCurrentUserId()},{isGuestUser},::backupCurrentGuestSnapshot) {
        if (lessonModel.isOutOfHearts) lessonModel.clearOutOfHearts()
    }
    private val mistakeRepo = container.mistakes
    private val reviewModel=MistakeReviewViewModel(mistakeRepo,progressSyncRepo,{authRepo.getCurrentUserId()},{id,amount->updateQuestProgress(id,amount)},{syncMessage=it})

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

    /** Luồng trạng thái người dùng hiện tại (AppUser Flow từ Node.js REST API & Session) */
    val currentUser = authRepo.currentUserFlow

    /** Kiểm tra xem người dùng hiện tại có phải là tài khoản Khách hay không */
    val isGuestUser: Boolean get() = authRepo.isGuestUser()

    /** Luồng Bảng Xếp Hạng Toàn Cầu Thời Gian Thực (Tài khoản Khách KHÔNG ĐƯỢC xếp hạng) */
    private val leaderboardModel=LeaderboardViewModel(leaderboardRepo,currentUser)
    val leaderboardUsers=leaderboardModel.leaderboardUsers

    /** Trạng thái đang đồng bộ Cloud */
    var isSyncingCloud by mutableStateOf(false)
        private set

    /** Thông báo trạng thái đồng bộ (Sync Status Message) */
    var syncMessage by mutableStateOf<String?>(null)
        private set

    enum class SyncStatus { IDLE, SUCCESS, ERROR }
    var syncStatus by mutableStateOf(SyncStatus.IDLE)
        private set

    private var loadedChaptersLanguage: String? = null

    /**
     * Làm mới danh sách bài học từ Cache hoặc Assets theo ngôn ngữ được chỉ định.
     */
    fun refreshCurriculum(language: String? = null) {
        val lang = language ?: userProgress.value?.currentLanguage ?: "Python"
        val chapters = curriculumRepo.loadChapters(lang)
        _currentChapters.value = chapters
        currentCurriculumVersion = curriculumRepo.getLocalVersion(lang)
        loadedChaptersLanguage = lang
    }

    /**
     * Kích hoạt đồng bộ 2 chiều với Node.js REST API & PostgreSQL.
     */
    fun syncWithCloud(onComplete: ((Boolean) -> Unit)? = null) {
        if(isSyncingCloud)return
        val uid = authRepo.getCurrentUserId() ?: return
        viewModelScope.launch {
            isSyncingCloud = true
            try {
                val displayName = authRepo.getUserDisplayName()
                val isGuest = authRepo.isGuestUser()
                userProgressRepo.syncWithCloud(uid, displayName, isGuest).getOrThrow()
                lessonRepo.syncLessonsWithCloud(uid)
                mistakeRepo.syncMistakesWithCloud(uid)

                // Đồng bộ giáo trình OTA trực tiếp từ REST API Server
                val lang = userProgress.value?.currentLanguage ?: "Python"
                val curriculumResult = curriculumRepo.syncCurriculumWithCloud(lang)
                if(!curriculumResult.success)error(curriculumResult.message)
                if (curriculumResult.hasUpdate) {
                    refreshCurriculum(lang)
                }

                syncStatus = SyncStatus.SUCCESS
                syncMessage = when {
                    curriculumResult.hasUpdate -> curriculumResult.message
                    isGuest -> "Tiến độ Khách lưu trên máy. Đăng nhập để lưu Cloud!"
                    else -> "Đã đồng bộ 2 chiều dữ liệu với Cloud!"
                }
                onComplete?.invoke(true)
            } catch(e:kotlinx.coroutines.CancellationException){throw e
            } catch (e: Exception) {
                syncStatus = SyncStatus.ERROR
                syncMessage = "Lỗi đồng bộ: ${e.localizedMessage}"
                onComplete?.invoke(false)
            } finally {
                isSyncingCloud = false
                delay(3000)
                syncMessage = null
                syncStatus = SyncStatus.IDLE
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
                val result = curriculumRepo.syncCurriculumWithCloud(language)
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

    // ── TÍNH NĂNG ĐỘT PHÁ: GIA SƯ AI TOÀN DIỆN (MULTI-TURN CHAT THREAD + BÍ KÍP ROOM DB) ──
    val isAskingAi get() = learningTools.isAskingAi
    val isAskingFollowUp get() = learningTools.isAskingFollowUp
    val aiExplanation get() = learningTools.aiExplanation
    val aiChatHistory get() = learningTools.aiChatHistory
    val lastAiQuestion get() = learningTools.lastAiQuestion
    val lastAiUserAnswer get() = learningTools.lastAiUserAnswer
    val lastAiLanguage get() = learningTools.lastAiLanguage
    val aiNoteSavedMessage get() = learningTools.aiNoteSavedMessage
    val isRunningCode get() = learningTools.isRunningCode
    val codeRunOutput get() = learningTools.codeRunOutput
    val codeRunSuccess get() = learningTools.codeRunSuccess
    val codeRunExecutionTime get() = learningTools.codeRunExecutionTime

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

    fun awardStudyXp(amount:Int=2) {
        val source=(lastAiQuestion?.id ?: "theory")+":"+(aiExplanation ?: currentChapters.value.toString())
        val hash=java.security.MessageDigest.getInstance("SHA-256").digest(source.toByteArray()).joinToString("") { "%02x".format(it) }
        recordAction("study",org.json.JSONObject().put("sourceId",hash)) { it.copy(xp=it.xp+2) }
    }
    fun askAiTutor(question: Question, userAnswer: String, language: String) = learningTools.askAiTutor(question, userAnswer, language)
    fun retryAiTutor() = learningTools.retryAiTutor()
    fun askAiFollowUp(followUpQuestion: String) = learningTools.askAiFollowUp(followUpQuestion)
    fun saveCurrentAiNote(customExplanation: String? = null) = learningTools.saveCurrentAiNote(customExplanation)
    fun deleteAiNote(note: AiNoteEntity) = learningTools.deleteAiNote(note)
    fun clearAiNoteSavedMessage() = learningTools.clearAiNoteSavedMessage()
    fun clearAiExplanation() = learningTools.clearAiExplanation()
    fun warmUpTerminalServer() = learningTools.warmUpServer()
    fun runCodeOnline(code: String, language: String, stdin: String = "") = learningTools.runCodeOnline(code, language, stdin)
    fun clearCodeRunOutput() = learningTools.clearCodeRunOutput()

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
        adminPublishMessage = "Vui lòng sử dụng Web Admin CMS tại https://codelingo-server.vercel.app/admin để cập nhật giáo trình!"
        viewModelScope.launch {
            delay(4000)
            adminPublishMessage = null
        }
    }

    /**
     * Tự động sao lưu tiến trình của Khách vào bộ nhớ an toàn (Guest Snapshot)
     */
    fun backupCurrentGuestSnapshot() {
        val owner=authRepo.getCurrentUserId() ?: return
        if (isGuestUser) {
            viewModelScope.launch {
                val snapshot=progressSyncRepo.snapshot(owner) ?: return@launch
                guestDataManager.saveGuestSnapshot(snapshot.first,snapshot.second)
            }
        }
    }

    /**
     * Khôi phục toàn bộ tiến trình, vật phẩm và bài học của Khách từ Snapshot
     */
    suspend fun restoreGuestData() {
        val uid = authRepo.getCurrentUserId()?.takeIf { it.startsWith("guest_") }
            ?: authRepo.getPersistentGuestId()
        val existed = progressSyncRepo.hasAccount(uid)
        progressSyncRepo.selectAccount(uid)
        if (!existed && guestDataManager.hasGuestSnapshot()) {
            userProgressRepo.saveUserProgress(guestDataManager.getGuestUserProgress(),uid)
            guestDataManager.getGuestLessons().forEach { lessonRepo.saveLessonProgress(it,uid) }
        }
        activeLesson=null; activeChapter=null
    }

    suspend fun resetLocalUserData(initialUser: UserDto? = null) {
        val uid=authRepo.getCurrentUserId() ?: return
        progressSyncRepo.selectAccount(uid,initialUser)
        activeLesson=null; activeChapter=null
    }

    fun signUpWithEmail(email: String, pass: String, displayName: String, onResult: (Boolean, String?) -> Unit) = authModel.register(email,pass,displayName,onResult)
    fun signInWithEmail(email: String, pass: String, onResult: (Boolean, String?) -> Unit) = authModel.login(email,pass,onResult)
    fun continueAsGuest(onResult: (Boolean, String?) -> Unit) = authModel.guest(onResult)
    fun signOut() = authModel.logout()
    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║              STATE STREAMS (Luồng dữ liệu phản ứng)               ║
    // ║                                                                    ║
    // ║  Biến Flow từ Repositories thành StateFlow cho Compose UI thu thập ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /** Tiến độ tổng thể: XP, hearts, streak, ngôn ngữ đang học */
    private val optimisticLanguage = MutableStateFlow<Pair<String, String>?>(null)
    private val lastCurriculumCheckMillis = mutableMapOf<String, Long>()
    private var languageRecordJob: kotlinx.coroutines.Job? = null
    private var languageCurriculumJob: kotlinx.coroutines.Job? = null

    val userProgress: StateFlow<UserProgress?> = combine(
        authRepo.currentUserFlow,
        userProgressRepo.userProgressFlow,
        optimisticLanguage
    ) { user, progress, optLang ->
        progress?.takeIf { it.userId == user?.uid }?.let { p ->
            if (optLang != null && optLang.first == p.userId) p.copy(currentLanguage = optLang.second) else p
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Danh sách trạng thái hoàn thành của tất cả bài học */
    val lessonProgressList: StateFlow<List<LessonProgress>> = combine(authRepo.currentUserFlow,lessonRepo.allLessonProgressFlow) { user,lessons -> lessons.filter { it.userId==user?.uid } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Danh sách câu hỏi trả lời sai (Sổ lỗi) */
    val mistakesList: StateFlow<List<MistakeEntity>> = combine(authRepo.currentUserFlow,mistakeRepo.allMistakesFlow) { user,mistakes -> mistakes.filter { it.userId==user?.uid } }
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
    val dailyQuests get()=questModel.dailyQuests

    // ── Trạng thái Bài học đang làm (Lesson Quiz State) ──
    var activeChapter: Chapter?
        get()=lessonModel.activeChapter
        private set(value){lessonModel.activeChapter=value}
    var activeLesson: Lesson?
        get()=lessonModel.activeLesson
        private set(value){lessonModel.activeLesson=value}
    var currentQuestionIdx: Int
        get()=lessonModel.currentQuestionIdx
        private set(value){lessonModel.currentQuestionIdx=value}
    var selectedOptionIdx: Int?
        get()=lessonModel.selectedOptionIdx
        private set(value){lessonModel.selectedOptionIdx=value}
    var inputTextAnswer: String
        get()=if(currentScreen==AppScreen.MISTAKE_BOOK)reviewModel.inputTextAnswer else lessonModel.inputTextAnswer
        private set(value){if(currentScreen==AppScreen.MISTAKE_BOOK)reviewModel.inputTextAnswer=value else lessonModel.inputTextAnswer=value}
    var isAnswerChecked: Boolean
        get()=lessonModel.isAnswerChecked
        private set(value){lessonModel.isAnswerChecked=value}
    var isCorrectAnswer: Boolean
        get()=lessonModel.isCorrectAnswer
        private set(value){lessonModel.isCorrectAnswer=value}
    var showLessonFinishedScreen: Boolean
        get()=lessonModel.showLessonFinishedScreen
        private set(value){lessonModel.showLessonFinishedScreen=value}
    var lessonXPEarned: Int
        get()=lessonModel.lessonXPEarned
        private set(value){lessonModel.lessonXPEarned=value}
    var lessonGemsEarned: Int
        get()=lessonModel.lessonGemsEarned
        private set(value){lessonModel.lessonGemsEarned=value}
    var lessonCorrectCount: Int
        get()=lessonModel.lessonCorrectCount
        private set(value){lessonModel.lessonCorrectCount=value}
    var lessonTotalTimeSec: Int
        get()=lessonModel.lessonTotalTimeSec
        private set(value){lessonModel.lessonTotalTimeSec=value}
    val isOutOfHearts: Boolean
        get() = lessonModel.isOutOfHearts
    val lessonAnswerReviews: List<LessonAnswerReview>
        get() = lessonModel.answerReviews
    val isPurchasingShop: Boolean
        get() = shopModel.isPurchasing
    val purchasingShopProduct: String?
        get() = shopModel.purchasingProduct
    fun abandonLessonToHome() {
        lessonModel.abandonLesson()
        shopMessage = null
        navigateTo(AppScreen.HOME)
    }
    fun goToShopFromOutOfHearts() {
        lessonModel.abandonLesson()
        shopMessage = "Bạn đã hết tim. Vào Cửa hàng để hồi phục."
        navigateTo(AppScreen.SHOP)
    }
    fun updateInputTextAnswer(text: String) { inputTextAnswer=text }

    // ── Trạng thái Sổ lỗi (Mistake Book Review) ──
    var activeMistakeIndex: Int
        get()=reviewModel.activeMistakeIndex
        private set(value){reviewModel.activeMistakeIndex=value}
    var selectedMistakeOptionIdx: Int?
        get()=reviewModel.selectedMistakeOptionIdx
        private set(value){reviewModel.selectedMistakeOptionIdx=value}
    var isMistakeAnswerChecked: Boolean
        get()=reviewModel.isMistakeAnswerChecked
        private set(value){reviewModel.isMistakeAnswerChecked=value}
    var isMistakeCorrect: Boolean
        get()=reviewModel.isMistakeCorrect
        private set(value){reviewModel.isMistakeCorrect=value}
    val mistakeLastAwardedXp: Int
        get() = reviewModel.lastAwardedXp

    // ── Trạng thái Cửa hàng ──
    /** Thông báo nổi (Snackbar-like) hiển thị kết quả mua hàng */
    var shopMessage:String?
        get()=shopModel.message
        private set(value){shopModel.message=value}

    /** Phần thưởng nhận được khi mở Rương May Mắn */
    val openedChestReward: ChestReward?
        get() = shopModel.openedChestReward

    /** Trạng thái đang chạy hiệu ứng quay ngẫu nhiên Rương May Mắn */
    val isOpeningChest: Boolean
        get() = shopModel.isOpeningChest

    fun clearChestReward() = shopModel.clearChestReward()

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║            CÀI ĐẶT ỨNG DỤNG (SharedPreferences)                      ║
    // ║                                                                      ║
    // ║  Lưu trạng thái Dark Mode và Sound Enable vào SharedPreferences      ║
    // ║  để duy trì cài đặt giữa các lần mở app.                             ║
    // ╚══════════════════════════════════════════════════════════════════════╝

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

        if(enableBackgroundWork) {
            viewModelScope.launch {
                if (!authRepo.isUserLoggedIn()) authRepo.signInAnonymously { _, _ -> }
                if (authRepo.isGuestUser()) restoreGuestData() else {
                    resetLocalUserData()
                    syncWithCloud()
                }
                userProgressRepo.getUserProgressDirect()?.let {
                    userProgressRepo.checkAndRecoverHearts(it)
                    userProgressRepo.getUserProgressDirect()?.let { fresh -> userProgressRepo.updateStreakIfNeeded(fresh) }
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
                while (true) {
                    delay(15000)
                    userProgressRepo.getUserProgressDirect()?.let { current ->
                        userProgressRepo.checkAndRecoverHearts(current)
                        val refreshed = userProgressRepo.getUserProgressDirect()
                        if (refreshed != null && refreshed.hearts > 0 && lessonModel.isOutOfHearts) {
                            lessonModel.clearOutOfHearts()
                        }
                    }
                }
            }

            NotificationHelper.createNotificationChannel(application)
            // Lắng nghe thay đổi tài khoản để nạp đúng bảng nhiệm vụ và xóa sạch trạng thái phiên cũ
            viewModelScope.launch {
                authRepo.currentUserFlow.collect { user ->
                    loadDailyQuests()
                    lessonModel.abandonLesson()
                    reviewModel.reset()
                    shopModel.clearMessage()
                    shopModel.clearChestReward()
                    learningTools.clearAiExplanation()
                    learningTools.clearCodeRunOutput()
                    clearPlaygroundInitialData()
                    optimisticLanguage.value = null
                    syncMessage = null
                    syncStatus = SyncStatus.IDLE
                }
            }

            // Khởi tạo giáo trình và lắng nghe thay đổi ngôn ngữ học
            refreshCurriculum()
            // Chỉ xóa optimisticLanguage khi Room thực sự phát ra đúng ngôn ngữ vừa chọn (tránh giật 1 frame)
            viewModelScope.launch {
                userProgressRepo.userProgressFlow.collect { progress ->
                    val opt = optimisticLanguage.value
                    if (progress != null && opt != null &&
                        progress.userId == opt.first && progress.currentLanguage == opt.second
                    ) {
                        optimisticLanguage.value = null
                    }
                }
            }
            viewModelScope.launch {
                userProgress.map { it?.currentLanguage }.distinctUntilChanged().collect { language ->
                    if (language != null && language != loadedChaptersLanguage) {
                        refreshCurriculum(language)
                    }
                }
            }

            // TỰ ĐỘNG KIỂM TRA VÀ CẬP NHẬT GIÁO TRÌNH OTA TỪ CLOUD
            viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                kotlinx.coroutines.delay(1000)
                val lang = userProgress.value?.currentLanguage ?: "Python"
                try {
                    val result = curriculumRepo.syncCurriculumWithCloud(lang)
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
        if(!enableBackgroundWork)refreshCurriculum()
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
        if (screen == AppScreen.HOME || (screen != AppScreen.LESSON && showLessonFinishedScreen)) {
            lessonModel.abandonLesson()
        }
    }

    /**
     * Đồng bộ trạng thái màn hình khi điều hướng bằng phím Back hệ thống hoặc Navigation Compose
     */
    fun syncCurrentScreen(screen: AppScreen) {
        if (currentScreen != screen) {
            currentScreen = screen
            shopMessage = null
            if (screen == AppScreen.HOME || (screen != AppScreen.LESSON && showLessonFinishedScreen)) {
                lessonModel.abandonLesson()
            }
        }
    }

    fun switchLanguage(language: String) {
        SoundPlayer.playClick()
        reviewModel.reset()
        val uid = authRepo.getCurrentUserId()
        if (uid != null) {
            optimisticLanguage.value = uid to language
        }
        // Cập nhật UI và giáo trình từ cache/assets ngay lập tức, không chờ mutex đồng bộ Cloud
        refreshCurriculum(language)

        languageRecordJob?.cancel()
        languageRecordJob = viewModelScope.launch {
            try {
                if (uid != null) {
                    progressSyncRepo.record(
                        "language",
                        org.json.JSONObject().put("language", language),
                        uid
                    ) { it.copy(currentLanguage = language) }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("AppViewModel", "Lỗi lưu ngôn ngữ: ${e.message}")
                if (uid != null && optimisticLanguage.value == (uid to language)) {
                    optimisticLanguage.value = null
                }
            }
        }

        // Chỉ kiểm tra cập nhật giáo trình OTA nền tối đa 1 lần / 5 phút mỗi ngôn ngữ
        val langKey = language.lowercase().trim()
        val now = System.currentTimeMillis()
        val lastCheck = lastCurriculumCheckMillis[langKey] ?: 0L
        if (now - lastCheck >= 300_000L) {
            lastCurriculumCheckMillis[langKey] = now
            languageCurriculumJob?.cancel()
            languageCurriculumJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val result = curriculumRepo.syncCurriculumWithCloud(language)
                    if (result.hasUpdate) {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            refreshCurriculum(language)
                        }
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastCurriculumCheckMillis[langKey] = 0L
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

    fun refreshHeartsIfNeeded() {
        viewModelScope.launch {
            userProgressRepo.getUserProgressDirect()?.let { userProgressRepo.checkAndRecoverHearts(it) }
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
    fun startLesson(chapter: Chapter, lesson: Lesson) = lessonModel.startLesson(chapter,lesson)
    fun selectLessonOption(idx: Int) = lessonModel.selectLessonOption(idx)
    fun checkAnswer() = lessonModel.checkAnswer()
    fun nextQuestion() = lessonModel.nextQuestion()

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║         VÒNG LẶP ÔN TẬP SỔ LỖI (Mistake Book Review Loop)        ║
    // ║                                                                    ║
    // ║  Người dùng xem lại câu sai theo questionId cố định → nếu đúng    ║
    // ║  nhận tối đa +2 XP/câu/ngày và xóa khỏi sổ. Sai không trừ tim.  ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    fun resolveActiveMistake(mistakes: List<MistakeEntity>): MistakeEntity? =
        reviewModel.resolveDisplayedMistake(mistakes)

    fun bindMistakeState(mistake: MistakeEntity?, mistakes: List<MistakeEntity>) =
        reviewModel.bindMistake(mistake, mistakes)

    fun mistakeSelectedOptionFor(questionId: String): Int? =
        reviewModel.selectedOptionFor(questionId)

    fun mistakeInputTextFor(questionId: String): String =
        reviewModel.inputTextFor(questionId)

    fun isMistakeCheckedFor(questionId: String): Boolean =
        reviewModel.isCheckedFor(questionId)

    fun isMistakeCorrectFor(questionId: String): Boolean =
        reviewModel.isCorrectFor(questionId)

    /** Chọn đáp án trong Sổ lỗi gắn theo đúng ID câu hỏi */
    fun selectMistakeOption(idx: Int, questionId: String? = null) = reviewModel.selectOption(idx, questionId)
    fun updateMistakeInputText(text: String, questionId: String? = null) = reviewModel.updateInputText(text, questionId)
    fun selectMistakeItem(mistake: MistakeEntity, mistakes: List<MistakeEntity>) = reviewModel.selectMistake(mistake, mistakes)
    fun stepMistake(step: Int, currentMistake: MistakeEntity?, mistakes: List<MistakeEntity>) = reviewModel.stepMistake(step, currentMistake, mistakes)
    fun retryMistake(mistake: MistakeEntity) = reviewModel.retry(mistake)
    fun checkMistakeAnswer(mistake: MistakeEntity) = reviewModel.check(mistake)
    fun nextMistakePage(currentMistake: MistakeEntity?, mistakes: List<MistakeEntity>) = reviewModel.next(currentMistake, mistakes)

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
    fun buyOneHeart() = purchase("heart")
    fun refillAllHearts() = purchase("refill")
    fun openLuckyChest() = purchase("chest")
    fun buyStreakFreeze() = purchase("freeze")
    fun buyDoubleXpBooster() = purchase("booster")

    private fun purchase(product:String) = shopModel.purchase(product)

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║           HỆ THỐNG NHIỆM VỤ HÀNG NGÀY (Daily Quests)              ║
    // ║                                                                    ║
    // ║  4 nhiệm vụ mặc định, reset mỗi ngày mới.                        ║
    // ║  Tiến độ lưu trong SharedPreferences (không dùng Room).           ║
    // ║  Mapping questId:                                                  ║
    // ║    1 = "Hoàn thành bài học"     → Hoàn thành 2 bài học trong ngày ║
    // ║    2 = "Luyện tập chính xác"    → Trả lời đúng 10 câu hỏi bất kỳ  ║
    // ║    3 = "Ôn tập Sổ lỗi"          → Khắc phục 2 câu sai trong Sổ lỗi║
    // ║    4 = "Bài học điểm tuyệt đối" → Đạt 100% độ chính xác 1 bài học ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    fun loadDailyQuests()=questModel.load()
    private fun updateQuestProgress(id:Int,amount:Int=1)=questModel.update(id,amount)

    fun discardRejectedActions() {
        val owner=authRepo.getCurrentUserId() ?: return
        viewModelScope.launch {
            progressSyncRepo.discardRejected(owner)
            syncMessage = null
            syncWithCloud()
        }
    }

    fun claimQuestReward(questId:Int)=questModel.claim(questId)

    /**
     * Ghi nhận thưởng Output Rush. Cập nhật lạc quan XP/Gems ngay trên máy
     * và đồng bộ danh sách đáp án để server xác thực và lưu kết quả ván chơi.
     */
    fun awardRushReward(
        tier: RushTier,
        language: String,
        commands: org.json.JSONArray,
        score: Int = 0,
        bestStreak: Int = 0,
        endReason: String = "completed",
        earnedXp: Int = tier.rewardXp,
        earnedGems: Int = tier.rewardGems
    ) {
        val payload = org.json.JSONObject()
            .put("language", language.lowercase())
            .put("commands", commands)
            .put("score", score)
            .put("bestStreak", bestStreak)
            .put("endReason", endReason)
            .put("tierRank", tier.rank)
        recordAction("rush", payload) { p ->
            p.copy(xp = p.xp + earnedXp, gems = p.gems + earnedGems)
        }
    }

    /**
     * Ghi nhận thưởng Bug Hunt. Cập nhật lạc quan XP/Gems ngay trên máy
     * và đồng bộ danh sách đáp án để server xác thực và lưu kết quả ván chơi.
     */
    fun awardBugHuntReward(
        tier: BugHuntTier,
        language: String,
        commands: org.json.JSONArray,
        score: Int = 0,
        bestStreak: Int = 0,
        endReason: String = "completed",
        earnedXp: Int = tier.rewardXp,
        earnedGems: Int = tier.rewardGems
    ) {
        val payload = org.json.JSONObject()
            .put("language", language.lowercase())
            .put("commands", commands)
            .put("score", score)
            .put("bestStreak", bestStreak)
            .put("endReason", endReason)
            .put("tierRank", tier.rank)
        recordAction("bughunt", payload) { p ->
            p.copy(xp = p.xp + earnedXp, gems = p.gems + earnedGems)
        }
    }
    override fun onCleared() { learningTools.close(); lessonModel.close(); authModel.close(); shopModel.close(); questModel.close(); reviewModel.close(); leaderboardModel.close(); super.onCleared() }



}
