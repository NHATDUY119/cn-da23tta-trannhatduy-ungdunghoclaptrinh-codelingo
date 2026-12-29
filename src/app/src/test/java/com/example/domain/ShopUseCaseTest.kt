package com.example.domain

import com.example.data.UserProgress
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class ShopUseCaseTest {

    private val baseProgress = UserProgress(
        userId = "test_user",
        gems = 100,
        hearts = 5,
        xp = 50,
        streakFreezeCount = 0
    )

    @Test
    fun `mua tim tang 1 tim va tru 15 gems`() {
        val useCase = ShopUseCase()
        val result = useCase.purchaseWithDetails(baseProgress, "heart")

        assertEquals(85, result.progress.gems)
        assertEquals(6, result.progress.hearts)
        assertTrue(result.message.contains("+1 Tim"))
    }

    @Test
    fun `mua refill nap day 10 tim va tru 100 gems`() {
        val useCase = ShopUseCase()
        val result = useCase.purchaseWithDetails(baseProgress, "refill")

        assertEquals(0, result.progress.gems)
        assertEquals(10, result.progress.hearts)
        assertTrue(result.message.contains("10 Tim"))
    }

    @Test
    fun `mo ruong may man nhan duoc XP va hien thi dung phan thuong`() {
        val useCase = ShopUseCase()
        val preset = ChestReward("xp", 45, "+45 XP ⚡")
        val result = useCase.purchaseWithDetails(baseProgress, "chest", preset)

        assertEquals(70, result.progress.gems) // 100 - 30
        assertEquals(95, result.progress.xp) // 50 + 45
        assertNotNull(result.chestReward)
        assertEquals(45, result.chestReward?.amount)
        assertTrue(result.message.contains("+45 XP ⚡"))
    }

    @Test
    fun `mo ruong may man nhan duoc Gems va hien thi dung phan thuong`() {
        val useCase = ShopUseCase()
        val preset = ChestReward("gems", 35, "+35 Gems 💎")
        val result = useCase.purchaseWithDetails(baseProgress, "chest", preset)

        assertEquals(105, result.progress.gems) // 100 - 30 + 35
        assertNotNull(result.chestReward)
        assertEquals("gems", result.chestReward?.type)
        assertTrue(result.message.contains("+35 Gems 💎"))
    }

    @Test
    fun `mo ruong may man nhan duoc Tim va hien thi dung phan thuong`() {
        val useCase = ShopUseCase()
        val preset = ChestReward("hearts", 2, "+2 Tim ❤️")
        val result = useCase.purchaseWithDetails(baseProgress, "chest", preset)

        assertEquals(70, result.progress.gems) // 100 - 30
        assertEquals(7, result.progress.hearts) // 5 + 2
        assertNotNull(result.chestReward)
        assertEquals("hearts", result.chestReward?.type)
        assertTrue(result.message.contains("+2 Tim ❤️"))
    }

    @Test
    fun `rollChestReward tao phan thuong hop le`() {
        val useCase = ShopUseCase()
        repeat(50) {
            val reward = useCase.rollChestReward()
            assertTrue(reward.type in setOf("xp", "gems", "hearts"))
            when (reward.type) {
                "xp" -> assertTrue(reward.amount in 15..60)
                "gems" -> assertTrue(reward.amount in 20..50)
                "hearts" -> assertTrue(reward.amount in 1..4)
            }
            assertTrue(reward.description.isNotEmpty())
        }
    }

    @Test(expected = IllegalStateException::class)
    fun `khong du gems nem ra loi`() {
        val useCase = ShopUseCase()
        useCase.purchaseWithDetails(baseProgress.copy(gems = 10), "chest")
    }

    @Test(expected = IllegalStateException::class)
    fun `tim da day 10 khong cho mua tim`() {
        val useCase = ShopUseCase()
        useCase.purchaseWithDetails(baseProgress.copy(hearts = 10), "heart")
    }

    @Test(expected = IllegalStateException::class)
    fun `da co 2 freeze khong cho mua them`() {
        val useCase = ShopUseCase()
        useCase.purchaseWithDetails(baseProgress.copy(streakFreezeCount = 2), "freeze")
    }
}

