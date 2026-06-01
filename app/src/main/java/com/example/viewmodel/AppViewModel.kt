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

enum class AppScreen {
    HOME,
    LESSON,
    MISTAKE_BOOK,
    SHOP,
    QUEST
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val userProgressDao = database.userProgressDao()
    private val lessonProgressDao = database.lessonProgressDao()
    private val mistakeDao = database.mistakeDao()

    // --- State Streams ---
    val userProgress: StateFlow<UserProgress?> = userProgressDao.getUserProgressFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val lessonProgressList: StateFlow<List<LessonProgress>> = lessonProgressDao.getAllLessonProgressFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mistakesList: StateFlow<List<MistakeEntity>> = mistakeDao.getAllMistakesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Navigation State ---
    var currentScreen by mutableStateOf(AppScreen.HOME)
        private set

    // --- Quest State ---
    var dailyQuests by mutableStateOf<List<DailyQuest>>(emptyList())
        private set

    // --- Lesson Quiz State ---
    var activeChapter by mutableStateOf<Chapter?>(null)
        private set
    var activeLesson by mutableStateOf<Lesson?>(null)
        private set
    var currentQuestionIdx by mutableStateOf(0)
        private set
    var selectedOptionIdx by mutableStateOf<Int?>(null)
        private set
    var inputTextAnswer by mutableStateOf("")
        private set
        
    fun updateInputTextAnswer(text: String) {
        inputTextAnswer = text
    }
    var isAnswerChecked by mutableStateOf(false)
        private set
    var isCorrectAnswer by mutableStateOf(false)
        private set
    var showLessonFinishedScreen by mutableStateOf(false)
        private set
    var lessonXPEarned by mutableStateOf(0)
        private set
    var lessonCorrectCount by mutableStateOf(0)
        private set
    var lessonTotalTimeSec by mutableStateOf(0)
        private set
    private var lessonStartTimeMillis = 0L

    // --- Mistake Book Review State ---
    var activeMistakeIndex by mutableStateOf(0)
        private set
    var selectedMistakeOptionIdx by mutableStateOf<Int?>(null)
        private set
    var isMistakeAnswerChecked by mutableStateOf(false)
        private set
    var isMistakeCorrect by mutableStateOf(false)
        private set

    // --- Shop Messages / Event State ---
    var shopMessage by mutableStateOf<String?>(null)
        private set

    // --- Theme State ---
    private val prefs = application.getSharedPreferences("codelingo_prefs", android.content.Context.MODE_PRIVATE)
    
    var isDarkMode by mutableStateOf(prefs.getBoolean("is_dark_mode", true))
        private set
        
    var isSoundEnabled by mutableStateOf(prefs.getBoolean("is_sound_enabled", true))
        private set

    fun toggleTheme() {
        val nextMode = !isDarkMode
        isDarkMode = nextMode
        prefs.edit().putBoolean("is_dark_mode", nextMode).apply()
        SoundPlayer.playClick()
    }
    
    fun toggleSound() {
        val nextState = !isSoundEnabled
        isSoundEnabled = nextState
        prefs.edit().putBoolean("is_sound_enabled", nextState).apply()
        SoundPlayer.isSoundEnabled = nextState
        if (nextState) SoundPlayer.playClick()
    }

    init {
        SoundPlayer.isSoundEnabled = isSoundEnabled

        // Initialize User Progress if empty, check heart recoveries, and schedule notifications
        viewModelScope.launch {
            val existing = userProgressDao.getUserProgressDirect()
            if (existing == null) {
                userProgressDao.saveUserProgress(UserProgress(
                    xp = 50, // Starter dynamic boost
                    hearts = 10,
                    streak = 1,
                    lastActiveDate = getTodayDate()
                ))
            } else {
                checkAndRecoverHearts(existing)
                updateStreakIfNeeded(existing)
            }
        }

        // Start Periodic Heart auto-recovery and timer update ticks
        viewModelScope.launch {
            while (true) {
                delay(15000) // check every 15 seconds
                userProgressDao.getUserProgressDirect()?.let {
                    checkAndRecoverHearts(it)
                }
            }
        }

        // Enable Oreo notifications channel & alarm config
        NotificationHelper.createNotificationChannel(application)
        NotificationHelper.scheduleDailyReminder(application)
        
        loadDailyQuests()
    }

    private fun getTodayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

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

    // --- Screen Transitions ---
    fun navigateTo(screen: AppScreen) {
        SoundPlayer.playClick()
        currentScreen = screen
        // Clean temporary states
        shopMessage = null
        if (screen == AppScreen.HOME) {
            activeLesson = null
            showLessonFinishedScreen = false
        }
    }

    // --- Core Language Switching ---
    fun switchLanguage(language: String) {
        SoundPlayer.playClick()
        viewModelScope.launch {
            val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
            userProgressDao.saveUserProgress(progress.copy(currentLanguage = language))
        }
    }

    // --- Automatic Heart Recovery Engine ---
    private fun checkAndRecoverHearts(progress: UserProgress) {
        if (progress.hearts >= 10) return
        if (progress.lastHeartLostTimeMillis <= 0L) return

        val now = System.currentTimeMillis()
        val elapsed = now - progress.lastHeartLostTimeMillis
        val recoveryInterval = 10 * 60 * 1000L // 10 minutes
        val recovered = (elapsed / recoveryInterval).toInt()

        if (recovered > 0) {
            val nextHearts = minOf(10, progress.hearts + recovered)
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

    // --- Lesson Gameplay Loop ---
    fun startLesson(chapter: Chapter, lesson: Lesson) {
        val currentProgress = userProgress.value ?: UserProgress()
        if (currentProgress.hearts <= 0) {
            SoundPlayer.playIncorrect()
            shopMessage = "Bạn đã hết mạng sống! Vào Cửa hàng để hồi phục ngay! ❤️"
            navigateTo(AppScreen.SHOP)
            return
        }

        val shuffledQuestions = lesson.questions.shuffled().map { q ->
            if (q.isTextInput()) {
                q
            } else {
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
        lessonStartTimeMillis = System.currentTimeMillis()
        currentScreen = AppScreen.LESSON
    }

    fun selectLessonOption(idx: Int) {
        if (!isAnswerChecked) {
            SoundPlayer.playClick()
            selectedOptionIdx = idx
        }
    }

    fun checkAnswer() {
        val lesson = activeLesson ?: return
        val currentQuestion = lesson.questions.getOrNull(currentQuestionIdx) ?: return
        
        isAnswerChecked = true
        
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
            updateQuestProgress(2, 1)
        } else {
            SoundPlayer.playIncorrect()
            // Automate mistake logging into Mistake Book
            viewModelScope.launch {
                val optionsString = currentQuestion.options.joinToString("||")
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

            // Deduct a Heart
            viewModelScope.launch {
                val currentProgress = userProgressDao.getUserProgressDirect() ?: UserProgress()
                val currentHearts = currentProgress.hearts
                val newHearts = maxOf(0, currentHearts - 1)
                
                // Set the last-lost recovery stopwatch
                val lastLostTick = if (currentHearts == 10 && newHearts < 10) {
                    System.currentTimeMillis()
                } else {
                    currentProgress.lastHeartLostTimeMillis
                }

                userProgressDao.saveUserProgress(currentProgress.copy(
                    hearts = newHearts,
                    lastHeartLostTimeMillis = lastLostTick
                ))
            }
        }
    }

    fun nextQuestion() {
        SoundPlayer.playClick()
        val lesson = activeLesson ?: return
        if (currentQuestionIdx < lesson.questions.size - 1) {
            currentQuestionIdx++
            selectedOptionIdx = null
            inputTextAnswer = ""
            isAnswerChecked = false
            isCorrectAnswer = false
        } else {
            // Finished last question! Calculate totals
            lessonTotalTimeSec = ((System.currentTimeMillis() - lessonStartTimeMillis) / 1000).toInt()
            
            // Gain XP rewards dynamically based on performance and history
            val hasCompletedBefore = lessonProgressList.value.any { it.lessonId == lesson.id && it.completed }
            val isPerfect = lessonCorrectCount == lesson.questions.size && lesson.questions.isNotEmpty()
            
            if (hasCompletedBefore) {
                // Practice run: 2 XP per correct answer, +4 XP for perfect score
                lessonXPEarned = lessonCorrectCount * 2 + (if (isPerfect) 4 else 0)
            } else {
                // First time run: 5 XP per correct answer, +10 XP for perfect score
                lessonXPEarned = lessonCorrectCount * 5 + (if (isPerfect) 10 else 0)
            }
            
            viewModelScope.launch {
                val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
                
                // Logic cập nhật Streak thực sự diễn ra khi học xong bài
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
                                newStreak += 1 // Nối tiếp chuỗi
                            } else if (diffDays > 1L) {
                                newStreak = 1 // Bắt đầu chuỗi mới
                            } else if (diffDays == 0L && newStreak == 0) {
                                newStreak = 1
                            }
                        } catch (e: Exception) {
                            newStreak = 1
                        }
                    } else {
                        newStreak = 1
                    }
                }

                // Update User Progress
                userProgressDao.saveUserProgress(progress.copy(
                    xp = progress.xp + lessonXPEarned,
                    streak = newStreak,
                    lastActiveDate = today
                ))
                val currentScore = ((lessonCorrectCount.toFloat() / lesson.questions.size.toFloat()) * 100).toInt()
                val oldScore = lessonProgressList.value.find { it.lessonId == lesson.id }?.lastScorePercent ?: 0
                val bestScore = kotlin.math.max(oldScore, currentScore)

                // Save Completed Lesson State in DB
                lessonProgressDao.saveLessonProgress(LessonProgress(
                    lessonId = lesson.id,
                    completed = true,
                    lastScorePercent = bestScore,
                    unlockTime = System.currentTimeMillis()
                ))
            }
            updateQuestProgress(1, 1)
            showLessonFinishedScreen = true
        }
    }

    // --- Mistake Book Review Loop ---
    fun selectMistakeOption(idx: Int) {
        if (!isMistakeAnswerChecked) {
            SoundPlayer.playClick()
            selectedMistakeOptionIdx = idx
        }
    }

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
            updateQuestProgress(3, 1)
            // Chỉ cộng 2 XP, CHƯA xóa khỏi DB ngay lập tức để giữ UI ổn định
            viewModelScope.launch {
                val currentProgress = userProgressDao.getUserProgressDirect() ?: UserProgress()
                userProgressDao.saveUserProgress(currentProgress.copy(
                    xp = currentProgress.xp + 2
                ))
            }
        } else {
            SoundPlayer.playIncorrect()
            // Deduction rule inside Mistake Book: protect lives, don't kill progress, or deduct one light life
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

    fun nextMistakePage(currentMistake: MistakeEntity?, listSize: Int) {
        SoundPlayer.playClick()
        
        // Nếu trả lời đúng ở bước trước, tiến hành xóa khỏi database ngay bây giờ
        if (isMistakeAnswerChecked && isMistakeCorrect && currentMistake != null) {
            viewModelScope.launch {
                mistakeDao.deleteMistake(currentMistake.questionId)
            }
            // Mảng sẽ tự động co lại, nên ta KHÔNG tăng activeMistakeIndex
            // Trừ khi activeMistakeIndex vượt quá size mới thì đưa về 0
            if (listSize > 1) {
                if (activeMistakeIndex >= listSize - 1) {
                    activeMistakeIndex = 0
                }
            } else {
                activeMistakeIndex = 0
            }
        } else {
            // Nếu sai hoặc bỏ qua, mảng giữ nguyên kích thước, ta phải tăng index lên 1 để sang câu tiếp
            if (listSize > 0) {
                activeMistakeIndex = if (activeMistakeIndex >= listSize - 1) 0 else activeMistakeIndex + 1
            } else {
                activeMistakeIndex = 0
            }
        }
        
        selectedMistakeOptionIdx = null
        inputTextAnswer = ""
        isMistakeAnswerChecked = false
        isMistakeCorrect = false
    }

    // --- Shop System Actions ---
    fun clearShopMessage() {
        shopMessage = null
    }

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

    fun refillAllHearts() {
        viewModelScope.launch {
            val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
            if (progress.xp < 50) {
                SoundPlayer.playIncorrect()
                shopMessage = "Bạn không đủ 50 XP để hồi phục toàn bộ!"
            } else if (progress.hearts >= 10) {
                SoundPlayer.playIncorrect()
                shopMessage = "Mạng sống của bạn đã đầy sẵn (10/10)!"
            } else {
                SoundPlayer.playCorrect()
                userProgressDao.saveUserProgress(progress.copy(
                    xp = progress.xp - 50,
                    hearts = 10,
                    lastHeartLostTimeMillis = 0L // fully restored
                ))
                shopMessage = "Đã hồi phục tối đa 10 Mạng Sống! Học tẹt ga thôi! 🎉"
            }
        }
    }

    fun openLuckyChest() {
        viewModelScope.launch {
            val progress = userProgressDao.getUserProgressDirect() ?: UserProgress()
            if (progress.xp < 30) {
                SoundPlayer.playIncorrect()
                shopMessage = "Không có đủ 30 XP để mở Rương May Mắn!"
            } else {
                SoundPlayer.playCorrect()
                val isXPReward = Random.nextBoolean()
                var updatedProgress = progress.copy(xp = progress.xp - 30)
                
                if (isXPReward) {
                    val bonusXP = Random.nextInt(10, 60) // 10 to 60 XP
                    updatedProgress = updatedProgress.copy(xp = updatedProgress.xp + bonusXP)
                    shopMessage = "🎁 Bạn mở Rương May Mắn và nhận thêm +$bonusXP XP!"
                } else {
                    val bonusHearts = Random.nextInt(1, 4) // 1 to 3 hearts
                    val candidateHearts = updatedProgress.hearts + bonusHearts
                    val nextHearts = minOf(10, candidateHearts)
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

    // --- Daily Quests System ---
    private fun loadDailyQuests() {
        val today = getTodayDate()
        val savedDate = prefs.getString("quest_date", "")
        
        if (savedDate != today) {
            // New Day: Reset quests
            val defaultQuests = listOf(
                DailyQuest(1, "Chăm chỉ", "Hoàn thành 2 bài học", 2, 0, false, "HEART", 1),
                DailyQuest(2, "Học giả", "Trả lời chính xác 10 câu hỏi", 10, 0, false, "XP", 10),
                DailyQuest(3, "Thợ sửa ống nước", "Sửa thành công 2 lỗi sai", 2, 0, false, "XP", 5)
            )
            dailyQuests = defaultQuests
            saveDailyQuests(defaultQuests, today)
        } else {
            // Load from prefs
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

    private fun updateQuestProgress(questId: Int, amount: Int = 1) {
        var changed = false
        val newQuests = dailyQuests.map { q ->
            if (q.id == questId && q.progress < q.target) {
                changed = true
                q.copy(progress = minOf(q.progress + amount, q.target))
            } else q
        }
        if (changed) {
            dailyQuests = newQuests
            saveDailyQuests(newQuests)
        }
    }

    fun claimQuestReward(questId: Int) {
        val q = dailyQuests.find { it.id == questId } ?: return
        if (q.progress >= q.target && !q.isClaimed) {
            SoundPlayer.playCorrect()
            val newQuests = dailyQuests.map { 
                if (it.id == questId) it.copy(isClaimed = true) else it 
            }
            dailyQuests = newQuests
            saveDailyQuests(newQuests)
            
            // Add Reward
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
