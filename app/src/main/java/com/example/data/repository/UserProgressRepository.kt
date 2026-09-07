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

// ============================================================================
// FILE: UserProgressRepository.kt
// MÔ TẢ: Repository quản lý toàn bộ dữ liệu tiến độ người dùng (XP, Hearts, Streak)
//        và các cài đặt SharedPreferences (Dark Mode, Sound, Daily Quests).
// ============================================================================
class UserProgressRepository(
    private val userProgressDao: UserProgressDao,
    context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("codelingo_prefs", Context.MODE_PRIVATE)

    private val firestore: com.google.firebase.firestore.FirebaseFirestore? by lazy {
        try {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    val userProgressFlow: Flow<UserProgress?> = userProgressDao.getUserProgressFlow()

    suspend fun getUserProgressDirect(): UserProgress? {
        return userProgressDao.getUserProgressDirect()
    }

    suspend fun saveUserProgress(progress: UserProgress, userId: String? = null) {
        // [1] Lưu vào Room Database local trước (Local-First)
        userProgressDao.saveUserProgress(progress)

        // [2] Đồng bộ lên Cloud Firestore nếu có userId/người dùng đã đăng nhập và Firestore sẵn sàng
        if (!userId.isNullOrEmpty() && firestore != null) {
            try {
                val progressData = mapOf(
                    "xp" to progress.xp,
                    "hearts" to progress.hearts,
                    "streak" to progress.streak,
                    "lastActiveDate" to progress.lastActiveDate,
                    "currentLanguage" to progress.currentLanguage,
                    "lastHeartLostTimeMillis" to progress.lastHeartLostTimeMillis,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore?.collection("users")?.document(userId)
                    ?.collection("progress")?.document("user_progress")
                    ?.set(progressData, com.google.firebase.firestore.SetOptions.merge())
                    ?.addOnSuccessListener {
                        Log.d("UserProgressRepository", "Successfully synced user progress to Cloud Firestore!")
                    }
                    ?.addOnFailureListener { e ->
                        Log.w("UserProgressRepository", "Failed to sync user progress to Cloud Firestore", e)
                    }
            } catch (e: Exception) {
                Log.e("UserProgressRepository", "Firestore sync exception", e)
            }
        }
    }

    // ── CÀI ĐẶT PREFERENCES ──
    fun isDarkMode(): Boolean = prefs.getBoolean("is_dark_mode", false)
    
    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("is_dark_mode", enabled).apply()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean("is_sound_enabled", true)

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("is_sound_enabled", enabled).apply()
    }

    fun getPrefs(): SharedPreferences = prefs

    // ── LOGIC HỒI TIM TỰ ĐỘNG ──
    suspend fun checkAndRecoverHearts(progress: UserProgress) {
        if (progress.hearts >= 10) return
        if (progress.lastHeartLostTimeMillis <= 0L) return

        val now = System.currentTimeMillis()
        val elapsed = now - progress.lastHeartLostTimeMillis
        val recoveryInterval = 10 * 60 * 1000L // 10 phút
        val recovered = (elapsed / recoveryInterval).toInt()

        if (recovered > 0) {
            val nextHearts = minOf(10, progress.hearts + recovered)
            val nextLastLostTime = if (nextHearts >= 10) 0L else progress.lastHeartLostTimeMillis + (recovered * recoveryInterval)
            userProgressDao.saveUserProgress(
                progress.copy(
                    hearts = nextHearts,
                    lastHeartLostTimeMillis = nextLastLostTime
                )
            )
            Log.d("UserProgressRepository", "Auto-recovered $recovered hearts! Total: $nextHearts")
        }
    }

    // ── LOGIC STREAK ──
    fun getTodayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    suspend fun updateStreakIfNeeded(progress: UserProgress) {
        val today = getTodayDate()
        if (progress.lastActiveDate != today && progress.lastActiveDate.isNotEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            try {
                val d1 = sdf.parse(progress.lastActiveDate)
                val d2 = sdf.parse(today)
                val diffDays = (d2.time - d1.time) / (24 * 60 * 60 * 1000)

                if (diffDays > 1L) {
                    userProgressDao.saveUserProgress(progress.copy(streak = 0))
                }
            } catch (e: Exception) {
                Log.e("UserProgressRepository", "Error parsing streak date", e)
            }
        }
    }
}
