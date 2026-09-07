package com.example.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.UserProgress
import com.example.data.UserProgressDao
import com.example.data.repository.UserProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// ============================================================================
// FILE: UserProgressRepositoryTest.kt
// MÔ TẢ: Unit Tests cho UserProgressRepository kiểm tra logic hồi tim & streak bằng Robolectric.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UserProgressRepositoryTest {

    private class FakeUserProgressDao : UserProgressDao {
        var savedProgress: UserProgress? = null

        override fun getUserProgressFlow(): Flow<UserProgress?> {
            return flowOf(savedProgress)
        }

        override suspend fun getUserProgressDirect(): UserProgress? {
            return savedProgress
        }

        override suspend fun saveUserProgress(progress: UserProgress) {
            savedProgress = progress
        }
    }

    private lateinit var fakeDao: FakeUserProgressDao
    private lateinit var repository: UserProgressRepository

    @Before
    fun setUp() {
        fakeDao = FakeUserProgressDao()
        val context = ApplicationProvider.getApplicationContext<Context>()
        repository = UserProgressRepository(fakeDao, context)
    }

    @Test
    fun checkAndRecoverHearts_recoversOneHeartAfterTenMinutes() = runTest {
        // Arrange: 8 tim, mất tim từ 15 phút trước (15 * 60 * 1000 ms)
        val lostTime = System.currentTimeMillis() - (15 * 60 * 1000L)
        val initialProgress = UserProgress(hearts = 8, lastHeartLostTimeMillis = lostTime)
        fakeDao.savedProgress = initialProgress

        // Act
        repository.checkAndRecoverHearts(initialProgress)

        // Assert: hồi 1 tim -> thành 9 tim
        val updated = fakeDao.savedProgress
        assertEquals(9, updated?.hearts)
    }

    @Test
    fun checkAndRecoverHearts_capsHeartsAtTenAndResetsTimestamp() = runTest {
        // Arrange: 9 tim, mất tim từ 60 phút trước (60 * 60 * 1000 ms)
        val lostTime = System.currentTimeMillis() - (60 * 60 * 1000L)
        val initialProgress = UserProgress(hearts = 9, lastHeartLostTimeMillis = lostTime)
        fakeDao.savedProgress = initialProgress

        // Act
        repository.checkAndRecoverHearts(initialProgress)

        // Assert: max 10 tim và reset lastHeartLostTimeMillis = 0L
        val updated = fakeDao.savedProgress
        assertEquals(10, updated?.hearts)
        assertEquals(0L, updated?.lastHeartLostTimeMillis)
    }

    @Test
    fun updateStreakIfNeeded_resetsStreakWhenMissedMoreThanOneDay() = runTest {
        // Arrange: lastActiveDate là 3 ngày trước
        val oldDate = "2026-08-28"
        val initialProgress = UserProgress(streak = 5, lastActiveDate = oldDate)
        fakeDao.savedProgress = initialProgress

        // Act
        repository.updateStreakIfNeeded(initialProgress)

        // Assert: streak bị reset về 0
        val updated = fakeDao.savedProgress
        assertEquals(0, updated?.streak)
    }
}
