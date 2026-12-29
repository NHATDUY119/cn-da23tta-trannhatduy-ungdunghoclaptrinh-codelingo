package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameSessionEntity
import com.example.data.OutputRushQuestionBank
import com.example.data.RushEndReason
import com.example.data.RushHistoryItem
import com.example.data.RushMistake
import com.example.data.RushPhase
import com.example.data.RushQuestion
import com.example.data.RushResult
import com.example.data.RushRules
import com.example.data.RushTier
import com.example.data.repository.GameRepository
import com.example.utils.SoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

// ============================================================================
// FILE: OutputRushViewModel.kt
// MÔ TẢ: Logic mini-game Output Rush: đếm giờ, mạng, combo, điểm, kỷ lục và mốc thưởng.
// Phần thưởng chỉ được gửi đi khi kết thúc ván; server chấm lại từ danh sách đáp án.
// ============================================================================

class OutputRushViewModel @JvmOverloads constructor(
    application: Application,
    private val gameRepository: GameRepository = GameRepository(application)
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var accountId = application
        .getSharedPreferences("auth_session_prefs", Context.MODE_PRIVATE)
        .getString("user_uid", null) ?: "guest_local"

    private var _language by mutableStateOf("Python")
    val language: String get() = _language

    private var cachedQuestions: List<RushQuestion> = OutputRushQuestionBank.forLanguage("Python")
    private var loadJob: Job? = null
    private var otaJob: Job? = null

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        val targetLang = language
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val questions = gameRepository.getOutputRushQuestions(targetLang)
            if (questions.isNotEmpty() && language == targetLang) {
                cachedQuestions = questions
            }
        }
    }

    fun syncCatalogOta() {
        val targetLang = language
        otaJob?.cancel()
        otaJob = viewModelScope.launch {
            if (gameRepository.fetchRushCatalogOta(targetLang)) {
                if (phase == RushPhase.READY && language == targetLang) {
                    loadQuestions()
                }
            }
        }
    }

    /** Gọi khi ván kết thúc với mốc thưởng mới; trả về true nếu thưởng đã được ghi nhận. */
    private var rewardHandler: ((RushTier, String, JSONArray, Int, Int, String, Int, Int) -> Boolean)? = null

    var phase by mutableStateOf(RushPhase.READY)
        private set

    var question by mutableStateOf<RushQuestion?>(null)
        private set
    var options by mutableStateOf<List<String>>(emptyList())
        private set
    var chosenAnswer by mutableStateOf<String?>(null)
        private set
    var isLocked by mutableStateOf(false)
        private set

    private var _isPaused by mutableStateOf(false)
    val isPaused: Boolean get() = _isPaused

    var remainingMs by mutableLongStateOf(RushRules.ROUND_SECONDS * 1000L)
        private set
    var lives by mutableIntStateOf(RushRules.MAX_LIVES)
        private set
    var score by mutableIntStateOf(0)
        private set
    var streak by mutableIntStateOf(0)
        private set
    var bestStreak by mutableIntStateOf(0)
        private set
    var correctCount by mutableIntStateOf(0)
        private set
    var wrongCount by mutableIntStateOf(0)
        private set

    var bestScore by mutableIntStateOf(0)
        private set
    var maxCorrectToday by mutableIntStateOf(0)
        private set
    var claimedRanks by mutableStateOf<Set<Int>>(emptySet())
        private set
    var result by mutableStateOf<RushResult?>(null)
        private set

    private var queue: List<RushQuestion> = emptyList()
    private var queueIndex = 0
    private var commands = JSONArray()
    private val historyList = mutableListOf<RushHistoryItem>()
    private var timerJob: Job? = null
    private var feedbackJob: Job? = null

    val currentIndex: Int get() = queueIndex + 1

    init {
        reloadStored()
    }

    fun bindRewardHandler(handler: ((RushTier, String, JSONArray) -> Boolean)?) {
        rewardHandler = if (handler == null) null else { tier, lang, cmds, _, _, _, _, _ -> handler(tier, lang, cmds) }
    }

    fun bindRewardHandlerWithMeta(handler: ((RushTier, String, JSONArray, Int, Int, String, Int, Int) -> Boolean)?) {
        rewardHandler = handler
    }

    fun setAccount(userId: String) {
        if (accountId == userId) return
        stopRound()
        val oldId = accountId
        accountId = userId
        if (oldId == "guest_local" && userId.startsWith("guest_")) {
            val oldClaims = prefs.getStringSet("$oldId:claims", null)
            if (!oldClaims.isNullOrEmpty()) {
                val current = prefs.getStringSet("$userId:claims", null) ?: emptySet()
                prefs.edit().putStringSet("$userId:claims", HashSet(current + oldClaims)).apply()
            }
            listOf("python", "c").forEach { lang ->
                val oldMax = prefs.getInt("$oldId:max_correct:$lang:${today()}", 0)
                if (oldMax > 0) {
                    val currentMax = prefs.getInt("$userId:max_correct:$lang:${today()}", 0)
                    if (oldMax > currentMax) {
                        prefs.edit().putInt("$userId:max_correct:$lang:${today()}", oldMax).apply()
                    }
                }
            }
        }
        phase = RushPhase.READY
        reloadStored()
    }

    fun setLanguage(lang: String) {
        val normalized = if (lang.equals("C", ignoreCase = true)) "C" else "Python"
        if (phase == RushPhase.PLAYING || normalized == language) return
        stopRound()
        result = null
        historyList.clear()
        _language = normalized
        cachedQuestions = OutputRushQuestionBank.forLanguage(normalized)
        reloadStored()
        loadQuestions()
    }

    fun startRound() {
        val pool = if (cachedQuestions.isNotEmpty()) cachedQuestions else RushRules.questionsFor(language)
        val round = RushRules.buildRound(pool)
        if (round.isEmpty()) return
        stopRound()
        queue = round
        queueIndex = 0
        commands = JSONArray()
        historyList.clear()
        remainingMs = RushRules.ROUND_SECONDS * 1000L
        lives = RushRules.MAX_LIVES
        score = 0
        streak = 0
        bestStreak = 0
        correctCount = 0
        wrongCount = 0
        result = null
        loadQuestion()
        phase = RushPhase.PLAYING
        SoundPlayer.playClick()
        timerJob = viewModelScope.launch {
            while (phase == RushPhase.PLAYING) {
                delay(TICK_MS)
                if (isLocked || isPaused) continue
                remainingMs = (remainingMs - TICK_MS).coerceAtLeast(0)
                if (remainingMs == 0L) {
                    finishRound(RushEndReason.TIME_UP)
                }
            }
        }
    }

    fun answer(option: String) {
        val current = question ?: return
        if (phase != RushPhase.PLAYING || isLocked || isPaused || option !in options) return
        isLocked = true
        chosenAnswer = option
        commands.put(JSONObject().put("id", current.id).put("answer", option))

        val isCorrect = option == current.answer
        historyList.add(RushHistoryItem(current, option, isCorrect))
        if (isCorrect) {
            streak++
            bestStreak = maxOf(bestStreak, streak)
            correctCount++
            score += RushRules.pointsFor(streak)
            SoundPlayer.playCorrect()
        } else {
            streak = 0
            wrongCount++
            lives--
            SoundPlayer.playIncorrect()
        }

        feedbackJob = viewModelScope.launch {
            delay(if (isCorrect) CORRECT_FEEDBACK_MS else WRONG_FEEDBACK_MS)
            when {
                lives <= 0 -> finishRound(RushEndReason.OUT_OF_LIVES)
                queueIndex + 1 >= queue.size -> finishRound(RushEndReason.COMPLETED)
                else -> {
                    queueIndex++
                    loadQuestion()
                }
            }
        }
    }

    /** Tạm dừng đồng hồ khi đang hiện hộp thoại xác nhận thoát. */
    fun setPaused(paused: Boolean) {
        if (phase == RushPhase.PLAYING) _isPaused = paused
    }

    /** Thoát giữa ván: không tính thưởng, quay lại màn hình chuẩn bị. */
    fun quitRound() {
        if (phase != RushPhase.PLAYING) return
        stopRound()
        historyList.clear()
        phase = RushPhase.READY
        reloadStored()
    }

    fun backToReady() {
        stopRound()
        phase = RushPhase.READY
        result = null
        historyList.clear()
        reloadStored()
    }

    private fun loadQuestion() {
        val next = queue[queueIndex]
        question = next
        options = next.shuffledOptions()
        chosenAnswer = null
        isLocked = false
    }

    private fun finishRound(reason: RushEndReason) {
        if (phase != RushPhase.PLAYING) return
        timerJob?.cancel()
        feedbackJob?.cancel()
        isLocked = true
        _isPaused = false

        val eligibleTiers = RushTier.entries.filter { correctCount >= it.minCorrect }
        val highestTier = eligibleTiers.lastOrNull()
        val currentClaims = storedClaims()
        val newlyClaimed = eligibleTiers.filter { claimKey(language, it) !in currentClaims }
        val alreadyClaimed = highestTier != null && newlyClaimed.isEmpty()

        // Không tự động nhận thưởng: người dùng sẽ bấm "Nhận" thủ công trên Result screen hoặc sảnh chờ
        val totalEarnedXp = newlyClaimed.sumOf { it.rewardXp }
        val totalEarnedGems = newlyClaimed.sumOf { it.rewardGems }

        if (correctCount > maxCorrectToday) {
            maxCorrectToday = correctCount
            prefs.edit().putInt(maxCorrectKey(language), correctCount).commit()
        }

        val previousBest = bestScore
        val isNewBest = score > previousBest
        if (isNewBest) {
            bestScore = score
            prefs.edit().putInt(bestKey(language), score).commit()
        }
        claimedRanks = claimedRanksToday()

        // Lưu lịch sử ván chơi vào Room Database
        val sessionId = UUID.randomUUID().toString()
        viewModelScope.launch {
            gameRepository.saveSession(
                GameSessionEntity(
                    id = sessionId,
                    userId = accountId,
                    gameType = "rush",
                    language = language.lowercase(),
                    score = score,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    bestStreak = bestStreak,
                    endReason = reason.name,
                    tierRank = highestTier?.rank ?: 0,
                    commandsJson = commands.toString()
                )
            )
        }

        result = RushResult(
            score = score,
            correct = correctCount,
            wrong = wrongCount,
            bestStreak = bestStreak,
            reason = reason,
            tier = highestTier,
            tierAlreadyClaimed = alreadyClaimed,
            isNewBest = isNewBest,
            history = historyList.toList(),
            newlyClaimedTiers = newlyClaimed,
            earnedXp = totalEarnedXp,
            earnedGems = totalEarnedGems
        )
        phase = RushPhase.FINISHED
        if (highestTier != null) SoundPlayer.playVictory() else SoundPlayer.playClick()
    }

    private fun stopRound() {
        timerJob?.cancel()
        feedbackJob?.cancel()
        isLocked = false
        _isPaused = false
        chosenAnswer = null
        score = 0
        streak = 0
        bestStreak = 0
        correctCount = 0
        wrongCount = 0
        commands = JSONArray()
    }

    private fun reloadStored() {
        bestScore = prefs.getInt(bestKey(language), 0)
        maxCorrectToday = prefs.getInt(maxCorrectKey(language), 0)
        claimedRanks = claimedRanksToday()
    }

    private fun bestKey(lang: String) = "$accountId:best:${lang.lowercase()}"
    private fun maxCorrectKey(lang: String) = "$accountId:max_correct:${lang.lowercase()}:${today()}"
    private fun claimsKey() = "$accountId:claims"
    private fun claimKey(lang: String, tier: RushTier) = "${lang.lowercase()}:${today()}:${tier.rank}"

    private fun storedClaims(): Set<String> {
        val raw = prefs.getStringSet(claimsKey(), null) ?: return emptySet()
        return HashSet(raw)
    }

    private fun saveClaims(keys: Collection<String>) {
        if (keys.isEmpty()) return
        val current = storedClaims().toMutableSet()
        current.addAll(keys)
        prefs.edit().putStringSet(claimsKey(), HashSet(current)).commit()
    }

    private fun saveClaim(key: String) = saveClaims(listOf(key))

    private fun claimedRanksToday(): Set<Int> {
        val prefix = "${language.lowercase()}:${today()}:"
        return storedClaims().filter { it.startsWith(prefix) }
            .mapNotNull { it.removePrefix(prefix).toIntOrNull() }.toSet()
    }

    /**
     * Nhận phần thưởng thủ công cho một mốc khi người dùng bấm nút [Nhận].
     * Trả về true nếu nhận thành công và cập nhật trạng thái sang [Đã nhận].
     */
    fun claimReward(tier: RushTier): Boolean {
        val key = claimKey(language, tier)
        if (key in storedClaims()) return false
        val bestToday = maxOf(maxCorrectToday, correctCount)
        if (bestToday < tier.minCorrect) return false

        saveClaim(key)
        claimedRanks = claimedRanksToday()

        rewardHandler?.invoke(
            tier,
            language,
            JSONArray(commands.toString()),
            score,
            bestStreak,
            "manual_claim",
            tier.rewardXp,
            tier.rewardGems
        )

        result?.let { r ->
            val remaining = r.newlyClaimedTiers.filter { it != tier }
            result = r.copy(
                newlyClaimedTiers = remaining,
                tierAlreadyClaimed = remaining.isEmpty() && r.tier != null,
                earnedXp = remaining.sumOf { it.rewardXp },
                earnedGems = remaining.sumOf { it.rewardGems }
            )
        }
        SoundPlayer.playVictory()
        return true
    }

    /** Nhận toàn bộ các mốc thưởng đã mở khóa hôm nay mà chưa nhận. */
    fun claimAllPendingRewards(): Boolean {
        val bestToday = maxOf(maxCorrectToday, correctCount)
        val eligible = RushTier.entries.filter {
            bestToday >= it.minCorrect && it.rank !in claimedRanks
        }
        if (eligible.isEmpty()) return false
        var any = false
        for (tier in eligible) {
            if (claimReward(tier)) any = true
        }
        return any
    }

    fun getRecentSessions(): kotlinx.coroutines.flow.Flow<List<GameSessionEntity>> =
        gameRepository.getRecentSessionsByGame(accountId, "rush")

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        feedbackJob?.cancel()
    }

    companion object {
        const val PREFS_NAME = "output_rush_prefs"
        private const val TICK_MS = 100L
        private const val CORRECT_FEEDBACK_MS = 450L
        private const val WRONG_FEEDBACK_MS = 1600L

        /** Ngày theo múi giờ của server (Asia/Bangkok) để khớp khóa nhận thưởng 1 lần/ngày. */
        fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("Asia/Bangkok") }.format(Date())
    }
}
