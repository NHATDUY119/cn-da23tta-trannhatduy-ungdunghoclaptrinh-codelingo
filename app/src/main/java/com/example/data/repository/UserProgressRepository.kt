package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.UserProgress
import com.example.data.UserProgressDao
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.example.data.api.ApiClient
import com.example.data.api.UpdateUserStateRequest

// ============================================================================
// FILE: UserProgressRepository.kt
// MÔ TẢ: Repository quản lý toàn bộ dữ liệu tiến độ người dùng (XP, Hearts, Streak, Gems)
//        và các cài đặt SharedPreferences (Dark Mode, Sound, Daily Quests).
//        KIẾN TRÚC 3 TẦNG: Lưu trữ Room DB và đồng bộ Node.js REST API & PostgreSQL 100%
// ============================================================================
class UserProgressRepository(
    private val userProgressDao: UserProgressDao,
    private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("codelingo_prefs", Context.MODE_PRIVATE)

    val userProgressFlow: Flow<UserProgress?> = userProgressDao.getUserProgressFlow()

    suspend fun getUserProgressDirect(): UserProgress? {
        return userProgressDao.getUserProgressDirect()
    }

    suspend fun saveUserProgress(progress: UserProgress, userId: String? = null, isGuest: Boolean = false) {
        // [1] Luôn luôn lưu vào SQLite Room Database cục bộ (Local-First SSOT)
        userProgressDao.saveUserProgress(progress)

        // [2] Đẩy tiến độ (Gems, Hearts, XP, Streak) lên Cloud nếu đã đăng nhập tài khoản
        if (!userId.isNullOrBlank() && !isGuest && !userId.startsWith("guest_")) {
            try {
                val apiService = ApiClient.getService(context)
                val response = apiService.updateUserState(
                    UpdateUserStateRequest(
                        gems = progress.gems,
                        hearts = progress.hearts,
                        xp = progress.xp,
                        streak = progress.streak
                    )
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    Log.d("UserProgressRepo", "Đã đồng bộ trạng thái lên Cloud: Gems=${progress.gems}, XP=${progress.xp}, Hearts=${progress.hearts}")
                } else {
                    Log.w("UserProgressRepo", "Đồng bộ trạng thái Cloud cảnh báo (HTTP ${response.code()})")
                }
            } catch (e: Exception) {
                Log.w("UserProgressRepo", "Ngoại tuyến: Chưa thể đẩy trạng thái lên Cloud (${e.localizedMessage})")
            }
        }
    }

    /**
     * Cập nhật thông tin hồ sơ người dùng
     */
    suspend fun uploadUserProfile(userId: String, displayName: String, email: String? = null, isGuest: Boolean = false) {
        // Với kiến trúc 3 tầng, thông tin đã được gửi qua REST API khi Đăng ký/Đăng nhập
    }

    /**
     * Đồng bộ tiến độ 2 chiều với Cloud Serverless & PostgreSQL
     */
    suspend fun syncWithCloud(userId: String, displayName: String = "", isGuest: Boolean = false): Result<UserProgress> {
        val local = getUserProgressDirect() ?: UserProgress(id = 1, xp = 0, hearts = 10, streak = 0)

        // Tài khoản khách (Guest Mode) hoạt động hoàn toàn độc lập trên máy, không gọi Cloud
        if (userId.isBlank() || isGuest || userId.startsWith("guest_")) {
            return Result.success(local)
        }

        return try {
            val apiService = ApiClient.getService(context)
            val res = apiService.getProgressSummary()
            if (res.isSuccessful && res.body()?.success == true) {
                val cloudUser = res.body()?.user
                if (cloudUser != null) {
                    // [HỢP NHẤT AN TOÀN] Không ghi đè làm mất Gems, XP hoặc Streak người dùng kiếm được lúc Offline
                    val finalXp = maxOf(local.xp, cloudUser.xp)
                    val finalGems = maxOf(local.gems, cloudUser.gems)
                    val finalStreak = maxOf(local.streak, cloudUser.streak)
                    // Hearts: Giữ tim hiện tại của máy nếu đang trong quá trình chơi (không để cloud ghi đè nếu đã mất tim)
                    val finalHearts = if (local.hearts < 10) local.hearts else cloudUser.hearts
                    val finalLanguage = if (!cloudUser.currentLanguage.isNullOrBlank()) cloudUser.currentLanguage else local.currentLanguage

                    val merged = local.copy(
                        xp = finalXp,
                        gems = finalGems,
                        hearts = finalHearts,
                        streak = finalStreak,
                        currentLanguage = finalLanguage
                    )
                    userProgressDao.saveUserProgress(merged)

                    // Nếu local có chỉ số cao hơn Cloud (do cày lúc Offline) -> Đẩy chỉ số mới nhất lên Cloud PostgreSQL
                    if (local.xp > cloudUser.xp || local.gems > cloudUser.gems || local.streak > cloudUser.streak) {
                        try {
                            apiService.updateUserState(
                                UpdateUserStateRequest(
                                    gems = finalGems,
                                    hearts = finalHearts,
                                    xp = finalXp,
                                    streak = finalStreak
                                )
                            )
                            Log.d("UserProgressRepo", "Đã đẩy chỉ số cập nhật từ Offline lên Cloud: Gems=$finalGems, XP=$finalXp, Streak=$finalStreak")
                        } catch (e: Exception) {
                            Log.w("UserProgressRepo", "Không thể cập nhật chỉ số lên Cloud: ${e.message}")
                        }
                    }

                    Log.d("UserProgressRepo", "Đã đồng bộ 2 chiều tiến độ người dùng: Gems=${merged.gems}, Hearts=${merged.hearts}, XP=${merged.xp}, Streak=${merged.streak}")
                    Result.success(merged)
                } else {
                    Result.success(local)
                }
            } else {
                Log.w("UserProgressRepo", "Không thể lấy tóm tắt tiến độ từ Cloud: HTTP ${res.code()}")
                Result.success(local)
            }
        } catch (e: Exception) {
            Log.w("UserProgressRepo", "Lỗi mạng khi đồng bộ tiến độ với Cloud: ${e.localizedMessage}")
            Result.success(local)
        }
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║               LOGIC TRÒ CHƠI & QUẢN TRỊ CÀI ĐẶT CỤC BỘ              ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    fun getPrefs(): SharedPreferences = prefs

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", true)
    fun setDarkMode(enabled: Boolean) = prefs.edit().putBoolean("dark_mode", enabled).apply()

    fun isSoundEnabled(): Boolean = prefs.getBoolean("sound_enabled", true)
    fun setSoundEnabled(enabled: Boolean) = prefs.edit().putBoolean("sound_enabled", enabled).apply()

    fun getTodayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    /** Kiểm tra và tự động hồi mạng sống (1 tim / 30 phút, tối đa 10 tim) */
    suspend fun checkAndRecoverHearts(progress: UserProgress) {
        if (progress.hearts >= 10) return
        val lastLost = progress.lastHeartLostTimeMillis
        if (lastLost <= 0L) return

        val now = System.currentTimeMillis()
        val elapsed = now - lastLost
        val recoverInterval = 30 * 60 * 1000L // 30 phút = 1 tim

        if (elapsed >= recoverInterval) {
            val heartsToRecover = (elapsed / recoverInterval).toInt()
            val newHearts = minOf(10, progress.hearts + heartsToRecover)
            val newLastLost = if (newHearts >= 10) 0L else (lastLost + heartsToRecover * recoverInterval)

            saveUserProgress(progress.copy(
                hearts = newHearts,
                lastHeartLostTimeMillis = newLastLost
            ))
        }
    }

    /** Cập nhật chuỗi Streak theo ngày học */
    suspend fun updateStreakIfNeeded(progress: UserProgress) {
        val today = getTodayDate()
        if (progress.lastActiveDate.isEmpty()) return

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        try {
            val lastDate = sdf.parse(progress.lastActiveDate)
            val todayDate = sdf.parse(today)
            if (lastDate != null && todayDate != null) {
                val diffDays = (todayDate.time - lastDate.time) / (24 * 60 * 60 * 1000)
                if (diffDays > 1L) {
                    if (progress.streakFreezeCount > 0 && diffDays == 2L) {
                        // Bỏ lỡ đúng 1 ngày nhưng có Streak Freeze -> Tiêu thụ 1 lượt, bảo vệ streak
                        Log.d("UserProgressRepo", "Streak Freeze used! Preserved streak: ${progress.streak}")
                        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(java.util.Date(todayDate.time - 24 * 60 * 60 * 1000))
                        saveUserProgress(progress.copy(
                            streakFreezeCount = progress.streakFreezeCount - 1,
                            lastActiveDate = yesterday
                        ))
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
