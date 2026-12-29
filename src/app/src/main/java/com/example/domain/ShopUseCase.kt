package com.example.domain

import com.example.data.UserProgress
import kotlin.random.Random

data class ChestReward(
    val type: String, // "xp", "gems", "hearts"
    val amount: Int,
    val description: String
)

data class PurchaseResult(
    val progress: UserProgress,
    val message: String,
    val chestReward: ChestReward? = null
)

/** Chính sách Shop cục bộ cho Khách; tài khoản đăng nhập được server xác nhận. */
class ShopUseCase(
    private val random: Random = Random.Default,
    private val now: () -> Long = System::currentTimeMillis
) {
    fun rollChestReward(): ChestReward {
        return when (random.nextInt(100)) {
            in 0..39 -> {
                val amount = random.nextInt(15, 61)
                ChestReward(type = "xp", amount = amount, description = "+$amount XP ⚡")
            }
            in 40..74 -> {
                val amount = random.nextInt(20, 51)
                ChestReward(type = "gems", amount = amount, description = "+$amount Kim cương 💎")
            }
            else -> {
                val amount = random.nextInt(1, 4)
                ChestReward(type = "hearts", amount = amount, description = "+$amount Tim ❤️")
            }
        }
    }

    fun purchaseWithDetails(
        p: UserProgress,
        product: String,
        presetChestReward: ChestReward? = null
    ): PurchaseResult {
        val cost = when (product) {
            "heart" -> 15
            "refill" -> 100
            "chest" -> 30
            "freeze" -> 50
            "booster" -> 45
            else -> error("Sản phẩm không hợp lệ.")
        }
        check(p.gems >= cost) { "Không đủ Kim cương." }
        check(product !in listOf("heart", "refill") || p.hearts < 10) { "Tim đã đầy." }
        check(product != "freeze" || p.streakFreezeCount < 2) { "Đã có tối đa 2 lượt Đóng băng chuỗi." }

        var result = p.copy(gems = p.gems - cost)
        var chestReward: ChestReward? = null
        val message = when (product) {
            "heart" -> {
                result = result.copy(hearts = p.hearts + 1)
                "Đã mua +1 Tim! ❤️"
            }
            "refill" -> {
                result = result.copy(hearts = 10)
                "Đã nạp đầy 10 Tim! ❤️"
            }
            "freeze" -> {
                result = result.copy(streakFreezeCount = p.streakFreezeCount + 1)
                "Đã trang bị 1 lượt Đóng băng chuỗi! ❄️"
            }
            "booster" -> {
                result = result.copy(doubleXpEndTimeMillis = maxOf(now(), p.doubleXpEndTimeMillis) + 900000)
                "Đã kích hoạt Nhân đôi XP trong 15 phút! ⚡"
            }
            "chest" -> {
                val reward = presetChestReward ?: rollChestReward()
                chestReward = reward
                result = when (reward.type) {
                    "xp" -> result.copy(xp = p.xp + reward.amount)
                    "gems" -> result.copy(gems = result.gems + reward.amount)
                    "hearts" -> result.copy(hearts = minOf(10, p.hearts + reward.amount))
                    else -> result
                }
                "🎁 Bạn mở được: ${reward.description}"
            }
            else -> "Đã mua vật phẩm thành công!"
        }

        val finalProgress = if (result.hearts == 10) result.copy(lastHeartLostTimeMillis = 0) else result
        return PurchaseResult(finalProgress, message, chestReward)
    }

    fun purchase(p: UserProgress, product: String): UserProgress {
        return purchaseWithDetails(p, product).progress
    }
}
