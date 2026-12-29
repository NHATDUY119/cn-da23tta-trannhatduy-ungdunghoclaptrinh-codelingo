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
        // Arrange: 8 tim, mất tim từ 10 phút trước (10 * 60 * 1000 ms)
        val lostTime = System.currentTimeMillis() - (10 * 60 * 1000L)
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
    fun userProgress_defaultGemsIsOneHundred() {
        val progress = UserProgress()
        assertEquals(100, progress.gems)
        assertEquals(0, progress.xp)
    }

    @Test
    fun saveUserProgress_preservesGemsAndXpIndependently() = runTest {
        // Arrange
        val progress = UserProgress(xp = 250, gems = 85, hearts = 7)
        
        // Act
        repository.saveUserProgress(progress)
        
        // Assert: XP và Gems lưu độc lập, không bị ghi đè lẫn nhau
        val saved = fakeDao.savedProgress
        assertEquals(250, saved?.xp)
        assertEquals(85, saved?.gems)
        assertEquals(7, saved?.hearts)
    }

    @Test
    fun checkAndRecoverHearts_initializesTimestampWhenMissingBelowMax() = runTest {
        val initial = UserProgress(hearts = 7, lastHeartLostTimeMillis = 0L)
        fakeDao.savedProgress = initial

        repository.checkAndRecoverHearts(initial)

        val updated = fakeDao.savedProgress
        assertEquals(7, updated?.hearts)
        org.junit.Assert.assertTrue((updated?.lastHeartLostTimeMillis ?: 0L) > 0L)
    }

    @Test
    fun formatHeartRecoveryCountdown_usesTenMinuteInterval() {
        val now = 10_000_000L
        assertEquals("10:00", UserProgressRepository.formatHeartRecoveryCountdown(8, 0L, now))
        assertEquals("09:00", UserProgressRepository.formatHeartRecoveryCountdown(8, now - 60_000L, now))
        assertEquals("00:00", UserProgressRepository.formatHeartRecoveryCountdown(8, now - 10 * 60_000L, now))
        assertEquals("00:00", UserProgressRepository.formatHeartRecoveryCountdown(10, 0L, now))
    }
}
