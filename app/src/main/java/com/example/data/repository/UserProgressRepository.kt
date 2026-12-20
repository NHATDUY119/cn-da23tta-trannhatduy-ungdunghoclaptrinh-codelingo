package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.UserProgress
import com.example.data.UserProgressDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


// ============================================================================
// FILE: UserProgressRepository.kt
// MÔ TẢ: Repository quản lý toàn bộ dữ liệu tiến độ người dùng (XP, Hearts, Streak, Gems)
//        và các cài đặt SharedPreferences (Dark Mode, Sound, Daily Quests).
//        KIẾN TRÚC 3 TẦNG: Lưu trữ Room DB và đồng bộ Node.js REST API & PostgreSQL 100%
// ============================================================================
class UserProgressRepository(
    private val userProgressDao: UserProgressDao,
    private val context: Context,
    private val nowMillis: () -> Long = System::currentTimeMillis
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("codelingo_prefs", Context.MODE_PRIVATE)

    val userProgressFlow: Flow<UserProgress?> = userProgressDao.getUserProgressFlow()

    suspend fun getUserProgressDirect(): UserProgress? {
        return userProgressDao.getUserProgressDirect()
    }

    suspend fun saveUserProgress(progress: UserProgress, userId: String? = null, isGuest: Boolean = false) {
        // Chỉ ghi cục bộ. Mọi thay đổi Cloud phải đi qua giao dịch có định danh.
        userProgressDao.saveUserProgress(progress.copy(userId = userId ?: progress.userId))
    }

    suspend fun uploadUserProfile(userId: String, displayName: String, email: String? = null, isGuest: Boolean = false) = Unit

    suspend fun syncWithCloud(userId: String, displayName: String = "", isGuest: Boolean = false): Result<UserProgress> {
        if (isGuest || userId.startsWith("guest_")) return Result.success(getUserProgressDirect() ?: UserProgress(userId=userId))
        return ProgressSyncRepository(context).sync(userId).mapCatching {
            com.example.data.AppDatabase.getDatabase(context).syncDao().progress(userId) ?: error("Không có dữ liệu tài khoản.")
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║               LOGIC TRÒ CHƠI & QUẢN TRỊ CÀI ĐẶT CỤC BỘ              ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    fun getPrefs(): SharedPreferences = prefs

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", false)
    fun setDarkMode(enabled: Boolean) = prefs.edit().putBoolean("dark_mode", enabled).apply()

    fun isSoundEnabled(): Boolean = prefs.getBoolean("sound_enabled", true)
    fun setSoundEnabled(enabled: Boolean) = prefs.edit().putBoolean("sound_enabled", enabled).apply()

    fun getTodayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("Asia/Bangkok") }.format(Date(nowMillis()))
    }

    /** Kiểm tra và tự động hồi mạng sống (1 tim / 10 phút, tối đa 10 tim) */
    suspend fun checkAndRecoverHearts(previous: UserProgress) = SessionTransactions.mutex.withLock {
        val progress = userProgressDao.getUserProgressDirect()?.takeIf { it.userId == previous.userId } ?: return@withLock
        if (progress.hearts >= MAX_HEARTS) {
            if (progress.lastHeartLostTimeMillis != 0L) {
                saveUserProgress(progress.copy(lastHeartLostTimeMillis = 0L))
            }
            return@withLock
        }

        val now = nowMillis()
        val lastLost = progress.lastHeartLostTimeMillis
        if (lastLost <= 0L) {
            saveUserProgress(progress.copy(lastHeartLostTimeMillis = now))
            return@withLock
        }

        val elapsed = now - lastLost
        if (elapsed >= HEART_RECOVERY_INTERVAL_MS) {
            val heartsToRecover = (elapsed / HEART_RECOVERY_INTERVAL_MS).toInt()
            val newHearts = minOf(MAX_HEARTS, progress.hearts + heartsToRecover)
            val newLastLost = if (newHearts >= MAX_HEARTS) 0L else (lastLost + heartsToRecover * HEART_RECOVERY_INTERVAL_MS)

            saveUserProgress(progress.copy(
                hearts = newHearts,
                lastHeartLostTimeMillis = newLastLost
            ))
        }
    }

    companion object {
        const val MAX_HEARTS = 10
        const val HEART_RECOVERY_INTERVAL_MS = 10 * 60 * 1000L // 10 phút = 1 tim

        fun formatHeartRecoveryCountdown(hearts: Int, lastHeartLostTimeMillis: Long, nowMillis: Long): String {
            if (hearts >= MAX_HEARTS) return "00:00"
            if (lastHeartLostTimeMillis <= 0L) return "10:00"
            val elapsed = nowMillis - lastHeartLostTimeMillis
            if (elapsed < 0L) return "10:00"
            if (elapsed >= HEART_RECOVERY_INTERVAL_MS) return "00:00"

            val remainingMs = HEART_RECOVERY_INTERVAL_MS - elapsed
            val secondsTotal = (remainingMs + 999L) / 1000L
            val minutes = secondsTotal / 60
            val seconds = secondsTotal % 60
            return String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    /** Cập nhật chuỗi Streak theo ngày học */
    suspend fun updateStreakIfNeeded(progress: UserProgress) {
        val today = getTodayDate()
        if (progress.lastActiveDate.isEmpty()) return

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("Asia/Bangkok")
        }
        try {
            val lastDate = sdf.parse(progress.lastActiveDate)
            val todayDate = sdf.parse(today)
            if (lastDate != null && todayDate != null) {
                val diffDays = (todayDate.time - lastDate.time) / (24 * 60 * 60 * 1000)
                if (diffDays > 1L) {
                    if (progress.streakFreezeCount > 0 && diffDays == 2L) {
                        // Chỉ tiêu thụ Freeze khi hoàn thành bài học, không tiêu khi mở ứng dụng.
                    } else {
                        // Quá 1 ngày không học và không có Streak Freeze -> Reset streak về 0
                        saveUserProgress(progress.copy(streak = 0))
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("UserProgressRepo", "Error updating streak", e)
        }
    }
}
