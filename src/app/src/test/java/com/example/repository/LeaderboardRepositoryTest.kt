package com.example.repository

import com.example.data.repository.LeaderboardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// ============================================================================
// FILE: LeaderboardRepositoryTest.kt
// MÔ TẢ: Unit Test kiểm thử logic Bảng Xếp Hạng Đám Mây & Cơ chế Fallback Offline.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LeaderboardRepositoryTest {

    private lateinit var repository: LeaderboardRepository

    @Before
    fun setUp() {
        repository = LeaderboardRepository()
    }

    @Test
    fun getFallbackLeaderboard_excludesGuestUserFromRankings() {
        val guestUserId = "guest_uid_123"
        val list = repository.getFallbackLeaderboard(guestUserId, isGuest = true)

        // Phải có 7 người chơi mẫu, không có tài khoản khách
        assertEquals(7, list.size)

        // Không có user nào là tài khoản khách
        val guestInList = list.find { it.userId == guestUserId }
        assertTrue(guestInList == null)
        assertTrue(list.none { it.isCurrentUser })
    }

    @Test
    fun getFallbackLeaderboard_includesRegisteredUserInRankings() {
        val registeredUserId = "registered_uid_456"
        val list = repository.getFallbackLeaderboard(registeredUserId, isGuest = false)

        // Có 8 người chơi (7 mẫu + 1 người dùng hiện tại)
        assertEquals(8, list.size)

        val currentUser = list.find { it.userId == registeredUserId }
        assertTrue(currentUser != null)
        assertTrue(currentUser?.isCurrentUser == true)
        assertEquals(8, currentUser?.rank)
    }

    @Test
    fun getLeaderboardFlow_emitsValidList() = runTest {
        val flowList = repository.getLeaderboardFlow("my_uid", isGuest = false).first()

        assertTrue(flowList.isNotEmpty())
        // Kiểm tra phần tử đầu bảng có XP cao nhất
        assertTrue(flowList.first().xp >= flowList.last().xp)
    }
}
