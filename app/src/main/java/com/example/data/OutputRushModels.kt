package com.example.data

import kotlin.random.Random

// ============================================================================
// FILE: OutputRushModels.kt
// MÔ TẢ: Mô hình dữ liệu và luật chơi của mini-game "Output Rush" (đoán output code).
// ============================================================================

enum class RushPhase {
    READY,      // Màn hình chuẩn bị: chọn ngôn ngữ, xem luật và mốc thưởng
    PLAYING,    // Đang chơi: đoán output trong thời gian giới hạn
    FINISHED    // Kết thúc: hết giờ hoặc hết mạng
}

enum class RushEndReason { TIME_UP, OUT_OF_LIVES, COMPLETED }

/** Một câu hỏi: đoạn code ngắn và output đúng. */
data class RushQuestion(
    val id: String,
    val language: String,       // "python" hoặc "c"
    val level: Int,             // 1 = dễ, 2 = vừa, 3 = khó
    val code: String,
    val answer: String,
    val wrongAnswers: List<String>,
    val explanation: String
) {
    /** 4 lựa chọn đã xáo thứ tự để đáp án đúng không cố định một vị trí. */
    fun shuffledOptions(random: Random = Random.Default): List<String> =
        (wrongAnswers + answer).shuffled(random)
}

/** Mốc thưởng theo số câu trả lời đúng trong một ván. Giá trị phải khớp server/data/output_rush_catalog.json. */
enum class RushTier(val rank: Int, val label: String, val minCorrect: Int, val rewardXp: Int, val rewardGems: Int) {
    BRONZE(1, "Đồng", 4, 10, 5),
    SILVER(2, "Bạc", 8, 20, 10),
    GOLD(3, "Vàng", 12, 35, 20);

    companion object {
        fun fromRank(rank: Int): RushTier? = entries.firstOrNull { it.rank == rank }
    }
}

data class RushMistake(
    val question: RushQuestion,
    val selectedAnswer: String
)

data class RushHistoryItem(
    val question: RushQuestion,
    val selectedAnswer: String,
    val isCorrect: Boolean
)

data class RushResult(
    val score: Int,
    val correct: Int,
    val wrong: Int,
    val bestStreak: Int,
    val reason: RushEndReason,
    val tier: RushTier?,
    val tierAlreadyClaimed: Boolean,
    val isNewBest: Boolean,
    val history: List<RushHistoryItem> = emptyList(),
    val mistakes: List<RushMistake> = history.filter { !it.isCorrect }.map { RushMistake(it.question, it.selectedAnswer) },
    val newlyClaimedTiers: List<RushTier> = emptyList(),
    val earnedXp: Int = 0,
    val earnedGems: Int = 0
)

object RushRules {
    const val ROUND_SECONDS = 75
    const val MAX_LIVES = 3
    const val MAX_ANSWERS = 30
    const val BASE_POINTS = 10

    private const val LEVEL_1_COUNT = 8
    private const val LEVEL_2_COUNT = 8
    private const val LEVEL_3_COUNT = 8

    /** Hệ số nhân điểm theo chuỗi đúng liên tiếp (đã tính cả câu vừa trả lời). */
    fun multiplierFor(streak: Int): Int = when {
        streak >= 9 -> 4
        streak >= 6 -> 3
        streak >= 3 -> 2
        else -> 1
    }

    fun pointsFor(streak: Int): Int = BASE_POINTS * multiplierFor(streak)

    /** Mốc cao nhất đạt được, hoặc null nếu chưa đủ số câu đúng cho mốc Đồng. */
    fun tierFor(correct: Int): RushTier? = RushTier.entries.lastOrNull { correct >= it.minCorrect }

    /** Số câu đúng còn thiếu để lên mốc kế tiếp (null nếu đã đạt mốc cao nhất). */
    fun correctToNextTier(correct: Int): Int? =
        RushTier.entries.firstOrNull { correct < it.minCorrect }?.let { it.minCorrect - correct }

    /** Dựng thứ tự câu hỏi cho một ván: dễ trước, khó sau, mỗi mức xáo ngẫu nhiên. */
    fun buildRound(pool: List<RushQuestion>, random: Random = Random.Default): List<RushQuestion> {
        fun pick(level: Int, count: Int) = pool.filter { it.level == level }.shuffled(random).take(count)
        return (pick(1, LEVEL_1_COUNT) + pick(2, LEVEL_2_COUNT) + pick(3, LEVEL_3_COUNT)).take(MAX_ANSWERS)
    }

    fun questionsFor(language: String): List<RushQuestion> =
        OutputRushQuestionBank.ALL.filter { it.language.equals(language, ignoreCase = true) }
}
