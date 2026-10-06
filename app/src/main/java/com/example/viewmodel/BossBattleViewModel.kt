package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BossBattleRepository
import com.example.data.BossBattleState
import com.example.data.BossData
import com.example.data.BugQuiz
import com.example.utils.SoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ============================================================================
// FILE: BossBattleViewModel.kt
// MÔ TẢ: ViewModel quản lý toàn bộ logic trận chiến Diệt Trùm Bug Monster RPG
// ============================================================================

class BossBattleViewModel(application: Application) : AndroidViewModel(application) {

    private var accountId = application.getSharedPreferences("auth_session_prefs", Context.MODE_PRIVATE).getString("user_uid",null) ?: "guest_local"
    private var commands = org.json.JSONArray()
    fun setAccount(userId: String) {
        if(accountId!=userId){exitBattle();accountId=userId;loadDefeatedBosses()}
    }
    private val prefs = application.getSharedPreferences("boss_battle_prefs", Context.MODE_PRIVATE)

    // Danh sách các Boss trong Game
    val bosses = BossBattleRepository.ALL_BOSSES

    // Trạng thái trận đấu
    var battleState by mutableStateOf(BossBattleState.SELECTING_BOSS)
        private set

    var currentBoss by mutableStateOf<BossData?>(null)
        private set

    // Chỉ số Hero
    var heroHp by mutableIntStateOf(100)
        private set
    val maxHeroHp = 100

    var heroEnergy by mutableIntStateOf(0) // 0 đến 100
        private set

    var hasShield by mutableStateOf(false)
        private set

    var hasHealed by mutableStateOf(false)
        private set

    // Chỉ số Boss
    var bossHp by mutableIntStateOf(100)
        private set

    // Câu hỏi hiện tại
    var shuffledQuizzes by mutableStateOf<List<BugQuiz>>(emptyList())
        private set

    var currentQuizIndex by mutableIntStateOf(0)
        private set

    val currentQuiz: BugQuiz?
        get() = shuffledQuizzes.getOrNull(currentQuizIndex)

    // Đồng hồ đếm ngược mỗi hiệp (15s)
    var timeRemaining by mutableIntStateOf(15)
        private set
    private var timerJob: Job? = null
    private var battleJob: Job? = null
    private var rewardClaimedBeforeBattle=false

    // Lời thoại & Hiệu ứng chiến đấu
    var bossSpeech by mutableStateOf("")
        private set

    var floatingText by mutableStateOf<String?>(null)
        private set

    var isBossShaking by mutableStateOf(false)
        private set

    var isHeroShaking by mutableStateOf(false)
        private set

    var isActionInProgress by mutableStateOf(false)
        private set

    // Ngôn ngữ thi đấu hiện tại ("Python" hoặc "C")
    var battleLanguage by mutableStateOf("Python")
        private set

    // Lưu danh sách ID các boss đã bị tiêu diệt theo ngôn ngữ
    var defeatedBossIds by mutableStateOf<Set<String>>(emptySet())
        private set

    init {
        loadDefeatedBosses()
    }

    fun setLanguage(lang: String) {
        val normalized = if (lang.equals("C", ignoreCase = true)) "C" else "Python"
        if (battleLanguage != normalized) {
            battleLanguage = normalized
            loadDefeatedBosses()
        }
    }

    private fun loadDefeatedBosses() {
        val key = "${accountId}:defeated_bosses_${battleLanguage.lowercase()}"
        val saved = prefs.getStringSet(key, emptySet()) ?: emptySet()
        defeatedBossIds = saved
    }

    private fun saveBossDefeated(bossId: String) {
        val updated = defeatedBossIds.toMutableSet().apply { add(bossId) }
        defeatedBossIds = updated
        val key = "${accountId}:defeated_bosses_${battleLanguage.lowercase()}"
        prefs.edit().putStringSet(key, updated).apply()
    }

    /**
     * Bắt đầu khiêu chiến một Boss
     */
    fun startBattle(boss: BossData) {
        currentBoss = boss
        commands = org.json.JSONArray()
        bossHp = boss.maxHp
        heroHp = maxHeroHp
        heroEnergy = 0
        hasShield = false
        hasHealed = false
        rewardClaimedBeforeBattle=boss.id in defeatedBossIds
        currentQuizIndex = 0

        // Lọc câu hỏi 100% theo ngôn ngữ người chơi đã chọn (Python hoặc C)
        val langQuizzes = boss.quizzes.filter { it.language.equals(battleLanguage, ignoreCase = true) }
        shuffledQuizzes = if (langQuizzes.isNotEmpty()) langQuizzes.shuffled() else boss.quizzes.shuffled()

        bossSpeech = boss.introQuote
        floatingText = null
        isActionInProgress = false
        battleState = BossBattleState.INTRO

        SoundPlayer.playClick()

        // Sau 1.8s intro, chuyển sang lượt người chơi và bắt đầu đếm giờ
        battleJob?.cancel()
        battleJob=viewModelScope.launch {
            delay(1800)
            battleState = BossBattleState.PLAYER_TURN
            startTimer()
        }
    }

    /**
     * Quay về màn hình chọn Boss
     */
    fun exitBattle() {
        battleJob?.cancel()
        timerJob?.cancel()
        currentBoss = null
        battleState = BossBattleState.SELECTING_BOSS
        SoundPlayer.playClick()
    }

    /**
     * Bắt đầu đếm ngược 15 giây cho hiệp đấu
     */
    private fun startTimer() {
        timerJob?.cancel()
        timeRemaining = 15
        timerJob = viewModelScope.launch {
            while (timeRemaining > 0 && battleState == BossBattleState.PLAYER_TURN) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining <= 0 && battleState == BossBattleState.PLAYER_TURN) {
                // Hết giờ -> tính như trả lời sai
                handleTimeout()
            }
        }
    }

    /**
     * Xử lý khi hết 15s mà người chơi chưa chọn đáp án
     */
    private fun handleTimeout() {
        if (isActionInProgress) return
        answerQuiz(-1, appViewModel = null) // -1 là hết giờ / sai
    }

    /**
     * Người chơi trả lời câu hỏi Debugging
     */
    fun answerQuiz(selectedIndex: Int, appViewModel: AppViewModel?) {
        if (isActionInProgress || battleState != BossBattleState.PLAYER_TURN) return
        isActionInProgress = true
        timerJob?.cancel()

        val quiz = currentQuiz
        val boss = currentBoss ?: return

        commands.put(org.json.JSONObject().put("type","answer").put("id",quiz?.id).put("index",selectedIndex))
        val isCorrect = (selectedIndex == quiz?.correctIndex)

        battleJob=viewModelScope.launch {
            if (isCorrect) {
                // ── TRẢ LỜI ĐÚNG: HERO TẤN CÔNG REFACTOR SLASH ──
                val damage = 45
                bossHp = (bossHp - damage).coerceAtLeast(0)
                heroEnergy = (heroEnergy + 35).coerceAtMost(100)

                floatingText = "-$damage HP (REFACTOR SLASH!)"
                isBossShaking = true
                bossSpeech = boss.hurtQuotes.random()
                SoundPlayer.playBossSlash()
                delay(150)
                SoundPlayer.playBossHurt()

                delay(700)
                isBossShaking = false

                // Kiểm tra Boss đã bị tiêu diệt chưa
                if (bossHp <= 0) {
                    bossSpeech = boss.defeatQuote
                    saveBossDefeated(boss.id)
                    SoundPlayer.playVictory()

                    // Cộng thưởng Gems và XP cho người chơi
                    appViewModel?.let { vm ->
                        awardBossRewardToApp(vm, boss.rewardXp, boss.rewardGems)
                    }

                    delay(1200)
                    battleState = BossBattleState.VICTORY
                    isActionInProgress = false
                    return@launch
                }
            } else {
                // ── TRẢ LỜI SAI HOẶC HẾT GIỜ: BOSS TẤN CÔNG PHẢN CÔNG ──
                if (hasShield) {
                    // Có khiên Try-Catch Shield -> Chặn 100% sát thương
                    hasShield = false
                    floatingText = "🛡️ TRY-CATCH CẢN ĐÒN THÀNH CÔNG!"
                    bossSpeech = "Chết tiệt! Khiên Try-Catch của ngươi đã bắt được ngoại lệ!"
                    SoundPlayer.playShield()
                    delay(1000)
                } else {
                    // Không có khiên -> Bị trúng đòn phản công của Boss
                    val bossDmg = boss.baseDamage
                    heroHp = (heroHp - bossDmg).coerceAtLeast(0)
                    floatingText = "-$bossDmg HP (${boss.specialAttackName})"
                    isHeroShaking = true
                    bossSpeech = boss.attackQuotes.random()
                    SoundPlayer.playIncorrect()

                    delay(700)
                    isHeroShaking = false

                    // Kiểm tra Hero hết máu (Game Over)
                    if (heroHp <= 0) {
                        SoundPlayer.playDefeat()
                        delay(1000)
                        battleState = BossBattleState.DEFEAT
                        isActionInProgress = false
                        return@launch
                    }
                }
            }

            // Chuyển sang câu hỏi tiếp theo
            delay(1200)
            floatingText = null
            if (currentQuizIndex + 1 < shuffledQuizzes.size) {
                currentQuizIndex++
            } else {
                // Xáo trộn lại nếu hết ngân hàng câu đố theo đúng ngôn ngữ
                val langQuizzes = boss.quizzes.filter { it.language.equals(battleLanguage, ignoreCase = true) }
                shuffledQuizzes = if (langQuizzes.isNotEmpty()) langQuizzes.shuffled() else boss.quizzes.shuffled()
                currentQuizIndex = 0
            }

            isActionInProgress = false
            battleState = BossBattleState.PLAYER_TURN
            startTimer()
        }
    }

    /**
     * Kỹ năng Khiên Ngoại Lệ: Try-Catch Shield (Phòng thủ 1 lượt kế tiếp)
     */
    fun useShieldSkill() {
        if (hasShield || isActionInProgress || battleState != BossBattleState.PLAYER_TURN) return
        commands.put(org.json.JSONObject().put("type","shield"))
        hasShield = true
        floatingText = "🛡️ ĐÃ KÍCH HOẠT TRY-CATCH SHIELD!"
        SoundPlayer.playShield()
        viewModelScope.launch {
            delay(1000)
            if (floatingText?.startsWith("🛡️") == true) {
                floatingText = null
            }
        }
    }

    /**
     * Kỹ năng Hồi Máu: Hot-Reload Potion (+40 HP, dùng 1 lần/trận)
     */
    fun useHealSkill() {
        if (hasHealed || isActionInProgress || battleState != BossBattleState.PLAYER_TURN) return
        commands.put(org.json.JSONObject().put("type","heal"))
        hasHealed = true
        val healAmount = 40
        heroHp = (heroHp + healAmount).coerceAtMost(maxHeroHp)
        floatingText = "+$healAmount HP (HOT-RELOAD POTION!)"
        SoundPlayer.playHeal()
        viewModelScope.launch {
            delay(1000)
            if (floatingText?.startsWith("+") == true) {
                floatingText = null
            }
        }
    }

    /**
     * Kỹ năng Tối Thượng: KILL -9 TERMINAL ULTIMATE (Đòi hỏi 100% Năng lượng)
     */
    fun useUltimateKill9(appViewModel: AppViewModel?) {
        if (heroEnergy < 100 || isActionInProgress || battleState != BossBattleState.PLAYER_TURN) return
        isActionInProgress = true
        timerJob?.cancel()
        commands.put(org.json.JSONObject().put("type","ultimate"))
        heroEnergy = 0

        val boss = currentBoss ?: return

        battleJob=viewModelScope.launch {
            floatingText = "⚡ KILL -9 ULTIMATE TERMINAL: -100 HP!"
            SoundPlayer.playUltimate()
            delay(400)

            val ultimateDmg = 100
            bossHp = (bossHp - ultimateDmg).coerceAtLeast(0)
            isBossShaking = true
            bossSpeech = "ÁAAA! TIẾN TRÌNH CỦA TA BỊ KILL -9 ÉP DỪNG ĐỘT NGỘT!"
            SoundPlayer.playBossHurt()

            delay(800)
            isBossShaking = false

            if (bossHp <= 0) {
                bossSpeech = boss.defeatQuote
                saveBossDefeated(boss.id)
                SoundPlayer.playVictory()

                appViewModel?.let { vm ->
                    awardBossRewardToApp(vm, boss.rewardXp, boss.rewardGems)
                }

                delay(1200)
                battleState = BossBattleState.VICTORY
                isActionInProgress = false
                return@launch
            }

            delay(1000)
            floatingText = null
            isActionInProgress = false
            battleState = BossBattleState.PLAYER_TURN
            startTimer()
        }
    }

    /**
     * Cộng thưởng cho tiến trình người chơi trong AppViewModel
     */
    private fun awardBossRewardToApp(appViewModel: AppViewModel, xpEarned: Int, gemsEarned: Int) {
        if(accountId!=appViewModel.authRepo.getCurrentUserId() || rewardClaimedBeforeBattle)return
        appViewModel.awardBossReward(xpEarned, gemsEarned,currentBoss?.id ?: "",battleLanguage,org.json.JSONArray(commands.toString()))
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        battleJob?.cancel()
    }
}
