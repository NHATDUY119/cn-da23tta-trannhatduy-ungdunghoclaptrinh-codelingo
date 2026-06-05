package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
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
    QUEST           // Bảng nhiệm vụ hàng ngày
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║                     KHỞI TẠO DATABASE & DAO                        ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    private val database = AppDatabase.getDatabase(application)      // Singleton database instance
    private val userProgressDao = database.userProgressDao()          // DAO quản lý tiến độ người dùng
    private val lessonProgressDao = database.lessonProgressDao()      // DAO quản lý trạng thái bài học
    private val mistakeDao = database.mistakeDao()                    // DAO quản lý sổ lỗi

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║              STATE STREAMS (Luồng dữ liệu phản ứng)               ║
    // ║                                                                    ║
    // ║  Biến Flow từ Room DB thành StateFlow cho Compose UI thu thập.    ║
    // ║  stateIn() chuyển đổi cold Flow → hot StateFlow:                  ║
    // ║  - viewModelScope: tự hủy khi ViewModel bị destroy                ║
    // ║  - WhileSubscribed(5000): giữ active 5 giây sau khi UI ngừng lắng ║
    // ║  - Giá trị khởi tạo: null/emptyList() (trước khi DB trả dữ liệu) ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /** Tiến độ tổng thể: XP, hearts, streak, ngôn ngữ đang học */
    val userProgress: StateFlow<UserProgress?> = userProgressDao.getUserProgressFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Danh sách trạng thái hoàn thành của tất cả bài học */
    val lessonProgressList: StateFlow<List<LessonProgress>> = lessonProgressDao.getAllLessonProgressFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Danh sách câu hỏi trả lời sai (Sổ lỗi) */
    val mistakesList: StateFlow<List<MistakeEntity>> = mistakeDao.getAllMistakesFlow()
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
    private val prefs = application.getSharedPreferences("codelingo_prefs", android.content.Context.MODE_PRIVATE)
    
    /** Chế độ giao diện tối - đọc từ SharedPreferences khi khởi tạo */
    var isDarkMode by mutableStateOf(prefs.getBoolean("is_dark_mode", false))
        private set

    /** Cờ bật/tắt âm thanh - đồng bộ với SoundPlayer.isSoundEnabled */
    var isSoundEnabled by mutableStateOf(prefs.getBoolean("is_sound_enabled", true))
        private set

    /** Bật/tắt Dark Mode → lưu ngay vào SharedPreferences */
    fun toggleTheme() {
        val nextMode = !isDarkMode
        isDarkMode = nextMode
        prefs.edit().putBoolean("is_dark_mode", nextMode).apply()
        SoundPlayer.playClick()
    }

    /** Bật/tắt âm thanh → đồng bộ SharedPreferences + SoundPlayer */
    fun toggleSound() {
        val nextState = !isSoundEnabled
        isSoundEnabled = nextState
        prefs.edit().putBoolean("is_sound_enabled", nextState).apply()
        SoundPlayer.isSoundEnabled = nextState
        if (nextState) SoundPlayer.playClick() // Phát 1 tiếng click để xác nhận bật
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║                    KHỐI KHỞI TẠO (init block)                        ║
    // ║                                                                      ║
    // ║  Chạy 1 lần khi ViewModel được tạo (lần đầu mở app hoặc sau khi      ║
    // ║  Activity bị destroy rồi tạo lại).                                   ║
    // ╚══════════════════════════════════════════════════════════════════════╝
    init {
        // Đồng bộ cờ âm thanh từ SharedPreferences sang SoundPlayer singleton
        SoundPlayer.isSoundEnabled = isSoundEnabled

        // [1] Khởi tạo dữ liệu người dùng lần đầu hoặc kiểm tra hồi mạng
        viewModelScope.launch {
            val existing = userProgressDao.getUserProgressDirect()
            if (existing == null) {
                // Lần đầu mở app → tạo bản ghi UserProgress mặc định
                // Tặng 50 XP khởi đầu để người dùng có thể trải nghiệm Cửa hàng ngay
                userProgressDao.saveUserProgress(UserProgress(
                    xp = 50,             // XP khởi đầu (Starter boost)
                    hearts = 10,          // Mạng sống đầy
                    streak = 0,           // Chưa có chuỗi streak
                    lastActiveDate = ""   // Chưa hoạt động ngày nào
                ))
            } else {
                // Đã có dữ liệu → kiểm tra hồi mạng và cập nhật streak
                checkAndRecoverHearts(existing)
                updateStreakIfNeeded(existing)
            }
        }

        // [2] Khởi động vòng lặp kiểm tra hồi mạng tự động (chạy ngầm mỗi 15 giây)
        // Coroutine này sống cùng viewModelScope → tự hủy khi ViewModel bị destroy
        viewModelScope.launch {
            while (true) {
                delay(15000) // Kiểm tra mỗi 15 giây
                userProgressDao.getUserProgressDirect()?.let {
                    checkAndRecoverHearts(it)
                }
            }
        }

        // [3] Thiết lập hệ thống thông báo nhắc nhở
        NotificationHelper.createNotificationChannel(application) // Tạo kênh thông báo (Android 8+)
        NotificationHelper.scheduleDailyReminder(application)     // Đặt alarm 20:00 hàng ngày
        
        // [4] Tải nhiệm vụ hàng ngày từ SharedPreferences
        loadDailyQuests()
    }

    /** Lấy ngày hôm nay dưới dạng chuỗi ISO ("yyyy-MM-dd") */
    private fun getTodayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    /**
     * Kiểm tra và reset chuỗi streak nếu người dùng bỏ lỡ quá 1 ngày.
     *
     * Logic:
     * - Nếu lastActiveDate != hôm nay VÀ khoảng cách > 1 ngày → streak = 0
     * - Nếu khoảng cách = 1 ngày (hôm qua) → giữ nguyên streak (sẽ cộng khi hoàn thành bài)
     * - lastActiveDate chỉ được cập nhật khi hoàn thành bài học (trong nextQuestion)
     */
    private fun updateStreakIfNeeded(progress: UserProgress) {
        val today = getTodayDate()
        if (progress.lastActiveDate != today && progress.lastActiveDate.isNotEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            try {
                val d1 = sdf.parse(progress.lastActiveDate)
                val d2 = sdf.parse(today)
                val diffDays = (d2.time - d1.time) / (24 * 60 * 60 * 1000)
                
                // Nếu bỏ lỡ hơn 1 ngày (không học hôm qua), chuỗi bị gãy, reset về 0
                if (diffDays > 1L) {
                    viewModelScope.launch {
                        userProgressDao.saveUserProgress(progress.copy(
                            streak = 0
                            // Không cập nhật lastActiveDate ở đây, chỉ cập nhật khi học xong bài.
                        ))
                    }
                }
            } catch (e: Exception) {
            }
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║                 ĐIỀU HƯỚNG MÀN HÌNH (Navigation)                     ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /**
     * Chuyển đến màn hình mới + dọn dẹp trạng thái tạm thời.
     * Khi quay về HOME → reset bài học đang làm dở.
     */
    fun navigateTo(screen: AppScreen) {
        SoundPlayer.playClick()
        currentScreen = screen
        shopMessage = null // Xóa thông báo cửa hàng khi rời đi
        if (screen == AppScreen.HOME) {
            activeLesson = null              // Hủy bài học đang làm
            showLessonFinishedScreen = false  // Ẩn màn hình hoàn thành
        }
    }

    /**
     * Chuyển ngôn ngữ lập trình đang học.
     * Lưu vào DB → Flow tự phát lại → HomeScreen tự cập nhật giáo trình mới.
     */
    fun switchLanguage(language: String) {
        SoundPlayer.playClick()
        viewModelScope.launch {
            val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
            userProgressDao.saveUserProgress(progress.copy(currentLanguage = language))
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║           CƠ CHẾ TỰ ĐỘNG HỒI MẠNG (Heart Recovery Engine)            ║
    // ║                                                                      ║
    // ║  Quy tắc: Mỗi 10 phút hồi 1 mạng, tối đa 10 mạng.                    ║
    // ║  Mốc tính = lastHeartLostTimeMillis (lần cuối bị mất mạng).          ║
    // ║  Khi mạng đầy (10/10) → lastHeartLostTimeMillis = 0 (ngừng tính).    ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /**
     * Kiểm tra và hồi phục mạng dựa trên thời gian đã trôi qua.
     *
     * Công thức: recovered = (now - lastHeartLostTimeMillis) / 10_phút
     * Ví dụ: Mất mạng lúc 14:00, hiện tại 14:35 → hồi 3 mạng (35/10 = 3)
     */
    private fun checkAndRecoverHearts(progress: UserProgress) {
        if (progress.hearts >= 10) return                    // Đã đầy → không cần hồi
        if (progress.lastHeartLostTimeMillis <= 0L) return   // Chưa từng mất mạng → bỏ qua

        val now = System.currentTimeMillis()
        val elapsed = now - progress.lastHeartLostTimeMillis
        val recoveryInterval = 10 * 60 * 1000L               // 10 phút = 600.000ms
        val recovered = (elapsed / recoveryInterval).toInt()  // Số mạng được hồi

        if (recovered > 0) {
            val nextHearts = minOf(10, progress.hearts + recovered) // Giới hạn tối đa 10
            // Nếu đầy mạng → reset timestamp. Nếu chưa → dịch timestamp lên.
            val nextLastLostTime = if (nextHearts >= 10) 0L else progress.lastHeartLostTimeMillis + (recovered * recoveryInterval)
            viewModelScope.launch {
                userProgressDao.saveUserProgress(progress.copy(
                    hearts = nextHearts,
                    lastHeartLostTimeMillis = nextLastLostTime
                ))
            }
            Log.d("CodeLingoVM", "Automatically recovered $recovered hearts! Total: $nextHearts")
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
            val correctAns = currentQuestion.getCorrectTextAnswer()
            isCorrectAnswer = (inputTextAnswer.trim().equals(correctAns.trim(), ignoreCase = true))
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

            // [Hành động 1] Tự động ghi câu sai vào Sổ lỗi (Room DB)
            viewModelScope.launch {
                val optionsString = currentQuestion.options.joinToString("||") // Serialize options
                mistakeDao.insertMistake(MistakeEntity(
                    questionId = currentQuestion.id,
                    chapterId = activeChapter?.id ?: "unknown",
                    lessonId = lesson.id,
                    lessonTitle = lesson.title,
                    questionText = currentQuestion.questionText,
                    codeSnippet = currentQuestion.codeSnippet,
                    optionsJson = optionsString,
                    correctAnswerIdx = currentQuestion.correctAnswerIdx,
                    explanation = currentQuestion.explanation
                ))
            }

            // [Hành động 2] Trừ 1 mạng sống
            viewModelScope.launch {
                val currentProgress = userProgressDao.getUserProgressDirect() ?: UserProgress()
                val currentHearts = currentProgress.hearts
                val newHearts = maxOf(0, currentHearts - 1) // Không cho xuống dưới 0
                
                // Nếu lần đầu mất mạng từ 10/10 → khởi động đồng hồ hồi mạng
                val lastLostTick = if (currentHearts == 10 && newHearts < 10) {
                    System.currentTimeMillis() // Bắt đầu đếm thời gian hồi mạng
                } else {
                    currentProgress.lastHeartLostTimeMillis // Giữ nguyên mốc cũ
                }

                userProgressDao.saveUserProgress(currentProgress.copy(
                    hearts = newHearts,
                    lastHeartLostTimeMillis = lastLostTick
                ))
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
                // Luyện lại: 2 XP/câu đúng + 4 XP bonus nếu hoàn hảo
                lessonXPEarned = lessonCorrectCount * 2 + (if (isPerfect) 4 else 0)
            } else {
                // Lần đầu: 5 XP/câu đúng + 10 XP bonus nếu hoàn hảo
                lessonXPEarned = lessonCorrectCount * 5 + (if (isPerfect) 10 else 0)
            }
            
            // [3] Cập nhật Streak + XP + Lesson Progress trong DB
            viewModelScope.launch {
                val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
                
                // ── Logic cập nhật Streak ──
                // Streak chỉ được cập nhật KHI HOÀN THÀNH bài học (không phải khi mở app)
                val today = getTodayDate()
                var newStreak = progress.streak
                
                if (progress.lastActiveDate != today) {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    if (progress.lastActiveDate.isNotEmpty()) {
                        try {
                            val d1 = sdf.parse(progress.lastActiveDate)
                            val d2 = sdf.parse(today)
                            val diffDays = (d2.time - d1.time) / (24 * 60 * 60 * 1000)
                            
                            if (diffDays == 1L) {
                                newStreak += 1   // Học liên tiếp ngày hôm qua → nối chuỗi
                            } else if (diffDays > 1L) {
                                newStreak = 1     // Bỏ lỡ ≥ 2 ngày → bắt đầu chuỗi mới
                            } else if (diffDays == 0L && newStreak == 0) {
                                newStreak = 1     // Cùng ngày + streak = 0 → khởi tạo chuỗi
                            }
                        } catch (e: Exception) {
                            newStreak = 1
                        }
                    } else {
                        newStreak = 1 // Chưa từng học → bắt đầu chuỗi đầu tiên
                    }
                }

                // Cập nhật XP, Streak, ngày hoạt động cuối
                userProgressDao.saveUserProgress(progress.copy(
                    xp = progress.xp + lessonXPEarned,
                    streak = newStreak,
                    lastActiveDate = today
                ))

                // Tính điểm phần trăm và lưu Best Score
                val currentScore = ((lessonCorrectCount.toFloat() / lesson.questions.size.toFloat()) * 100).toInt()
                val oldScore = lessonProgressList.value.find { it.lessonId == lesson.id }?.lastScorePercent ?: 0
                val bestScore = kotlin.math.max(oldScore, currentScore) // Giữ điểm cao nhất

                // Lưu trạng thái "Đã hoàn thành" vào DB
                lessonProgressDao.saveLessonProgress(LessonProgress(
                    lessonId = lesson.id,
                    completed = true,
                    lastScorePercent = bestScore,
                    unlockTime = System.currentTimeMillis()
                ))
            }

            // [4] Cập nhật quest "Chăm chỉ" (id=1): hoàn thành +1 bài
            updateQuestProgress(1, 1)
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
                val currentProgress = userProgressDao.getUserProgressDirect() ?: UserProgress()
                userProgressDao.saveUserProgress(currentProgress.copy(
                    xp = currentProgress.xp + 2
                ))
            }
        } else {
            SoundPlayer.playIncorrect()
            // Quy tắc trừ mạng nhẹ nhàng: chỉ trừ khi hearts > 1 (bảo vệ mạng cuối)
            viewModelScope.launch {
                val currentProgress = userProgressDao.getUserProgressDirect() ?: UserProgress()
                if (currentProgress.hearts > 1) {
                    val lastLost = if (currentProgress.hearts == 10) System.currentTimeMillis() else currentProgress.lastHeartLostTimeMillis
                    userProgressDao.saveUserProgress(currentProgress.copy(
                        hearts = currentProgress.hearts - 1,
                        lastHeartLostTimeMillis = lastLost
                    ))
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
                mistakeDao.deleteMistake(currentMistake.questionId)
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
    // ║  3 sản phẩm: Mua 1 mạng (15 XP), Nạp đầy mạng (100 XP),              ║
    // ║                Rương may mắn (30 XP - random XP hoặc Hearts).        ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /** Xóa thông báo nổi trên ShopScreen */
    fun clearShopMessage() {
        shopMessage = null
    }

    /** Mua +1 mạng sống với giá 15 XP */
    fun buyOneHeart() {
        viewModelScope.launch {
            val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
            if (progress.xp < 15) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn không có đủ XP! Làm thêm bài tập để tích lũy nhé! 🔥"
            } else if (progress.hearts >= 10) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn đã đạt tối đa 10 mạng sống rồi! Không cần mua thêm."
            } else {
                SoundPlayer.playCorrect()
                val nextHearts = progress.hearts + 1
                val nextLastLostTime = if (nextHearts >= 10) 0L else progress.lastHeartLostTimeMillis
                userProgressDao.saveUserProgress(progress.copy(
                    xp = progress.xp - 15,
                    hearts = nextHearts,
                    lastHeartLostTimeMillis = nextLastLostTime
                ))
                shopMessage = "Đã mua thành công +1 Mạng Sống! ❤️"
            }
        }
    }

    /** Nạp đầy mạng sống (10/10) với giá 100 XP */
    fun refillAllHearts() {
        viewModelScope.launch {
            val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
            if (progress.xp < 100) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn không đủ 100 XP để hồi phục toàn bộ!"
            } else if (progress.hearts >= 10) {
                SoundPlayer.playIncorrect()
                shopMessage = "Mạng sống của bạn đã đầy sẵn (10/10)!"
            } else {
                SoundPlayer.playCorrect()
                userProgressDao.saveUserProgress(progress.copy(
                    xp = progress.xp - 100,
                    hearts = 10,
                    lastHeartLostTimeMillis = 0L // Đầy mạng → ngừng đồng hồ hồi
                ))
                shopMessage = "Đã hồi phục tối đa 10 Mạng Sống! Học tẹt ga thôi! 🎉"
            }
        }
    }

    /**
     * Mở Rương May Mắn với giá 30 XP.
     *
     * Cơ chế random (50/50):
     * - Trúng XP:    Random từ +10 đến +60 XP (net profit = -20 đến +30 XP)
     * - Trúng Hearts: Random từ +1 đến +3 mạng sống
     */
    fun openLuckyChest() {
        viewModelScope.launch {
            val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
            if (progress.xp < 30) {
                SoundPlayer.playIncorrect()
                shopMessage = "Không có đủ 30 XP để mở Rương May Mắn!"
            } else {
                SoundPlayer.playCorrect()
                val isXPReward = Random.nextBoolean() // 50% XP, 50% Hearts
                var updatedProgress = progress.copy(xp = progress.xp - 30) // Trừ phí 30 XP
                
                if (isXPReward) {
                    val bonusXP = Random.nextInt(10, 60) // Random 10-59 XP
                    updatedProgress = updatedProgress.copy(xp = updatedProgress.xp + bonusXP)
                    shopMessage = "🎁 Bạn mở Rương May Mắn và nhận thêm +$bonusXP XP!"
                } else {
                    val bonusHearts = Random.nextInt(1, 4) // Random 1-3 hearts
                    val candidateHearts = updatedProgress.hearts + bonusHearts
                    val nextHearts = minOf(10, candidateHearts) // Giới hạn 10
                    val nextLastLostTime = if (nextHearts >= 10) 0L else updatedProgress.lastHeartLostTimeMillis
                    updatedProgress = updatedProgress.copy(
                        hearts = nextHearts,
                        lastHeartLostTimeMillis = nextLastLostTime
                    )
                    shopMessage = "🎁 Bạn mở Rương May Mắn và nhận thêm +$bonusHearts Mạng sống! ❤️"
                }
                userProgressDao.saveUserProgress(updatedProgress)
            }
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║           HỆ THỐNG NHIỆM VỤ HÀNG NGÀY (Daily Quests)              ║
    // ║                                                                    ║
    // ║  3 nhiệm vụ mặc định, reset mỗi ngày mới.                        ║
    // ║  Tiến độ lưu trong SharedPreferences (không dùng Room).           ║
    // ║  Mapping questId:                                                  ║
    // ║    1 = "Chăm chỉ"         → Hoàn thành bài học                    ║
    // ║    2 = "Học giả"           → Trả lời đúng câu hỏi                ║
    // ║    3 = "Thợ sửa ống nước" → Sửa lỗi sai trong Sổ lỗi            ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /**
     * Tải nhiệm vụ hàng ngày từ SharedPreferences.
     * Nếu ngày mới (khác quest_date) → reset về mặc định.
     * Nếu cùng ngày → khôi phục tiến độ đã lưu.
     */
    private fun loadDailyQuests() {
        val today = getTodayDate()
        val savedDate = prefs.getString("quest_date", "")
        
        if (savedDate != today) {
            // Ngày mới → reset toàn bộ nhiệm vụ
            val defaultQuests = listOf(
                DailyQuest(1, "Chăm chỉ", "Hoàn thành 2 bài học", 2, 0, false, "HEART", 1),
                DailyQuest(2, "Học giả", "Trả lời chính xác 10 câu hỏi", 10, 0, false, "XP", 10),
                DailyQuest(3, "Thợ sửa ống nước", "Sửa thành công 2 lỗi sai", 2, 0, false, "XP", 5)
            )
            dailyQuests = defaultQuests
            saveDailyQuests(defaultQuests, today)
        } else {
            // Cùng ngày → khôi phục tiến độ từ SharedPreferences
            val q1Prog = prefs.getInt("quest_1_prog", 0)
            val q1Claimed = prefs.getBoolean("quest_1_claimed", false)
            val q2Prog = prefs.getInt("quest_2_prog", 0)
            val q2Claimed = prefs.getBoolean("quest_2_claimed", false)
            val q3Prog = prefs.getInt("quest_3_prog", 0)
            val q3Claimed = prefs.getBoolean("quest_3_claimed", false)
            
            dailyQuests = listOf(
                DailyQuest(1, "Chăm chỉ", "Hoàn thành 2 bài học", 2, q1Prog, q1Claimed, "HEART", 1),
                DailyQuest(2, "Học giả", "Trả lời chính xác 10 câu hỏi", 10, q2Prog, q2Claimed, "XP", 10),
                DailyQuest(3, "Thợ sửa ống nước", "Sửa thành công 2 lỗi sai", 2, q3Prog, q3Claimed, "XP", 5)
            )
        }
    }

    /** Lưu tiến độ nhiệm vụ vào SharedPreferences */
    private fun saveDailyQuests(quests: List<DailyQuest>, date: String = getTodayDate()) {
        prefs.edit().apply {
            putString("quest_date", date)
            quests.forEach { q ->
                putInt("quest_${q.id}_prog", q.progress)
                putBoolean("quest_${q.id}_claimed", q.isClaimed)
            }
            apply()
        }
    }

    /**
     * Cập nhật tiến độ nhiệm vụ (được gọi từ checkAnswer, nextQuestion, checkMistakeAnswer).
     *
     * @param questId ID nhiệm vụ cần cập nhật (1, 2, hoặc 3)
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
     * Phần thưởng tùy loại: XP (cộng vào tổng XP) hoặc HEART (cộng mạng, tối đa 10).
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
                val progress = userProgressDao.getUserProgressDirect() ?: return@launch
                if (q.rewardType == "XP") {
                    userProgressDao.saveUserProgress(progress.copy(xp = progress.xp + q.rewardAmount))
                } else if (q.rewardType == "HEART") {
                    userProgressDao.saveUserProgress(progress.copy(hearts = minOf(10, progress.hearts + q.rewardAmount)))
                }
            }
        }
    }
}
