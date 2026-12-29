package com.example.data

import kotlin.random.Random

// ============================================================================
// FILE: BugHuntModels.kt
// MÔ TẢ: Mô hình dữ liệu và quy tắc mini-game "Bug Hunt" (Truy tìm dòng code lỗi).
// ============================================================================

enum class BugHuntPhase {
    READY,      // Màn hình chuẩn bị: xem luật, chọn ngôn ngữ và mốc thưởng
    PLAYING,    // Đang chơi: chạm dòng code gây lỗi trước khi hết giờ
    FINISHED    // Kết thúc: hết giờ, hết mạng hoặc hoàn thành vòng
}

enum class BugHuntEndReason { TIME_UP, OUT_OF_LIVES, COMPLETED }

/** Một thử thách tìm bug: đoạn code gồm nhiều dòng và vị trí dòng gây lỗi. */
data class BugHuntQuestion(
    val id: String,
    val language: String,       // "python" hoặc "c"
    val level: Int,             // 1 = dễ, 2 = vừa, 3 = khó
    val title: String,          // Tiêu đề/chủ đề lỗi (vd: "Khai báo hàm", "Con trỏ NULL")
    val code: String,
    val buggyLine: Int,         // Chỉ số dòng bị lỗi (1-indexed: 1, 2, 3...)
    val bugName: String,        // Tên ngắn gọn của lỗi
    val explanation: String     // Giải thích chi tiết dòng lỗi và cách sửa
) {
    /** Tách đoạn code thành danh sách từng dòng để hiển thị và chọn dòng */
    fun lines(): List<String> = code.split("\n")
}

/** Mốc thưởng theo số bug bắt được trong một ván. Giá trị khớp với server/data/bug_hunt_catalog.json. */
enum class BugHuntTier(val rank: Int, val label: String, val minCorrect: Int, val rewardXp: Int, val rewardGems: Int) {
    BRONZE(1, "Đồng", 4, 10, 5),
    SILVER(2, "Bạc", 8, 20, 10),
    GOLD(3, "Vàng", 12, 35, 20);

    companion object {
        fun fromRank(rank: Int): BugHuntTier? = entries.firstOrNull { it.rank == rank }
    }
}

data class BugHuntMistake(
    val question: BugHuntQuestion,
    val selectedLine: Int
)

data class BugHuntHistoryItem(
    val question: BugHuntQuestion,
    val selectedLine: Int,
    val isCorrect: Boolean
)

data class BugHuntResult(
    val score: Int,
    val correct: Int,
    val wrong: Int,
    val bestStreak: Int,
    val reason: BugHuntEndReason,
    val tier: BugHuntTier?,
    val tierAlreadyClaimed: Boolean,
    val isNewBest: Boolean,
    val history: List<BugHuntHistoryItem> = emptyList(),
    val mistakes: List<BugHuntMistake> = history.filter { !it.isCorrect }.map { BugHuntMistake(it.question, it.selectedLine) },
    val newlyClaimedTiers: List<BugHuntTier> = emptyList(),
    val earnedXp: Int = 0,
    val earnedGems: Int = 0
)

object BugHuntRules {
    const val ROUND_SECONDS = 75
    const val MAX_LIVES = 3
    const val MAX_ANSWERS = 30
    const val BASE_POINTS = 10

    private const val LEVEL_1_COUNT = 8
    private const val LEVEL_2_COUNT = 8
    private const val LEVEL_3_COUNT = 8

    /** Hệ số nhân điểm theo chuỗi đúng liên tiếp. */
    fun multiplierFor(streak: Int): Int = when {
        streak >= 9 -> 4
        streak >= 6 -> 3
        streak >= 3 -> 2
        else -> 1
    }

    fun pointsFor(streak: Int): Int = BASE_POINTS * multiplierFor(streak)

    /** Mốc cao nhất đạt được, hoặc null nếu chưa đủ số bug cho mốc Đồng. */
    fun tierFor(correct: Int): BugHuntTier? = BugHuntTier.entries.lastOrNull { correct >= it.minCorrect }

    /** Số bug còn thiếu để lên mốc kế tiếp. */
    fun correctToNextTier(correct: Int): Int? =
        BugHuntTier.entries.firstOrNull { correct < it.minCorrect }?.let { it.minCorrect - correct }

    /** Dựng thứ tự câu hỏi cho một ván: mức 1 trước, mức 2, mức 3, mỗi mức xáo ngẫu nhiên. */
    fun buildRound(pool: List<BugHuntQuestion>, random: Random = Random.Default): List<BugHuntQuestion> {
        fun pick(level: Int, count: Int) = pool.filter { it.level == level }.shuffled(random).take(count)
        return (pick(1, LEVEL_1_COUNT) + pick(2, LEVEL_2_COUNT) + pick(3, LEVEL_3_COUNT)).take(MAX_ANSWERS)
    }

    fun questionsFor(language: String): List<BugHuntQuestion> =
        BugHuntQuestionBank.ALL.filter { it.language.equals(language, ignoreCase = true) }
}

