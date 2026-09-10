package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.UserProgress
import com.example.data.UserProgressDao
import com.example.utils.awaitTask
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

    suspend fun saveUserProgress(progress: UserProgress, userId: String? = null, isGuest: Boolean = false) {
        // [1] Lưu vào Room Database local trước (Local-First SSOT)
        userProgressDao.saveUserProgress(progress)

        // [2] Đồng bộ lên Cloud Firestore nếu có userId/người dùng đã đăng nhập và Firestore sẵn sàng
        if (!userId.isNullOrEmpty() && firestore != null) {
            try {
                val progressData = mapOf(
                    "xp" to progress.xp,
                    "gems" to progress.gems,
                    "hearts" to progress.hearts,
                    "streak" to progress.streak,
                    "lastActiveDate" to progress.lastActiveDate,
                    "currentLanguage" to progress.currentLanguage,
                    "lastHeartLostTimeMillis" to progress.lastHeartLostTimeMillis,
                    "isGuest" to isGuest,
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

                // Cập nhật Leaderboard Document CHỈ KHI KHÔNG PHẢI TÀI KHOẢN KHÁCH
                if (!isGuest) {
                    val leaderboardData = mapOf(
                        "userId" to userId,
                        "xp" to progress.xp,
                        "streak" to progress.streak,
                        "lastActiveDate" to progress.lastActiveDate,
                        "isGuest" to false,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    firestore?.collection("users")?.document(userId)
                        ?.set(leaderboardData, com.google.firebase.firestore.SetOptions.merge())
                } else {
                    // Đánh dấu rõ ràng tài khoản khách trên root doc để không bao giờ lọt vào bảng xếp hạng
                    firestore?.collection("users")?.document(userId)
                        ?.set(mapOf("isGuest" to true, "userId" to userId), com.google.firebase.firestore.SetOptions.merge())
                }
            } catch (e: Exception) {
                Log.e("UserProgressRepository", "Firestore sync exception", e)
            }
        }
    }

    /**
     * Cập nhật thông tin hồ sơ người dùng lên Cloud Firestore.
     */
    suspend fun uploadUserProfile(userId: String, displayName: String, email: String? = null, isGuest: Boolean = false) {
        if (firestore == null) return
        try {
            val profile = mutableMapOf<String, Any>(
                "userId" to userId,
                "displayName" to displayName,
                "isGuest" to isGuest,
                "updatedAt" to System.currentTimeMillis()
            )
            if (!email.isNullOrBlank()) {
                profile["email"] = email.trim().lowercase()
            }
            firestore?.collection("users")?.document(userId)
                ?.set(profile, com.google.firebase.firestore.SetOptions.merge())
        } catch (e: Exception) {
            Log.e("UserProgressRepository", "Error uploading user profile", e)
        }
    }

    /**
     * Tự động quét và xóa các bản ghi mồ côi (orphaned documents) trong Firestore có cùng email cũ
     * (thường xảy ra khi người quản trị vào Firebase Console xóa tài khoản Auth nhưng Firestore vẫn giữ doc).
     */
    suspend fun cleanupOrphanedAccounts(email: String, currentUid: String) {
        val fs = firestore ?: return
        if (email.isBlank()) return
        try {
            val normalizedEmail = email.trim().lowercase()
            val querySnapshot = fs.collection("users")
                .whereEqualTo("email", normalizedEmail)
                .get()
                .awaitTask()

            for (doc in querySnapshot.documents) {
                if (doc.id != currentUid) {
                    doc.reference.delete()
                    Log.d("UserProgressRepository", "Đã dọn dẹp tài khoản mồ côi: ${doc.id} (email: $normalizedEmail)")
                }
            }
        } catch (e: Exception) {
            Log.e("UserProgressRepository", "Lỗi khi dọn dẹp tài khoản mồ côi", e)
        }
    }

    /**
     * Đồng bộ hai chiều với Cloud Firestore khi đăng nhập hoặc mở ứng dụng.
     * Thuật toán Smart Merge:
     * - XP: Lấy giá trị lớn nhất max(local.xp, cloud.xp) để không bị mất thành tích học tập.
     * - Gems: Lấy giá trị lớn nhất max(local.gems, cloud.gems).
     * - Streak: Lấy giá trị lớn nhất.
     * - Hearts: Nếu cloud hợp lệ thì lấy, hoặc giữ nguyên theo chu kỳ phục hồi của local.
     */
    suspend fun syncWithCloud(userId: String, displayName: String? = null, isGuest: Boolean = false): Result<UserProgress> {
        val fs = firestore ?: return Result.failure(Exception("Firestore không khả dụng"))
        return try {
            val docRef = fs.collection("users").document(userId)
                .collection("progress").document("user_progress")
            
            val snapshot = docRef.get().awaitTask()
            val localProgress = userProgressDao.getUserProgressDirect() ?: UserProgress()

            if (snapshot.exists()) {
                val cloudXp = (snapshot.getLong("xp") ?: 0L).toInt()
                val cloudGems = (snapshot.getLong("gems") ?: 100L).toInt()
                val cloudHearts = (snapshot.getLong("hearts") ?: 10L).toInt()
                val cloudStreak = (snapshot.getLong("streak") ?: 0L).toInt()
                val cloudLanguage = snapshot.getString("currentLanguage") ?: localProgress.currentLanguage
                val cloudLastActiveDate = snapshot.getString("lastActiveDate") ?: localProgress.lastActiveDate
                val cloudLastLostTime = snapshot.getLong("lastHeartLostTimeMillis") ?: localProgress.lastHeartLostTimeMillis

                val mergedXp = maxOf(localProgress.xp, cloudXp)
                val mergedGems = maxOf(localProgress.gems, cloudGems)
                val mergedStreak = maxOf(localProgress.streak, cloudStreak)
                val mergedLastActive = if (cloudLastActiveDate > localProgress.lastActiveDate) cloudLastActiveDate else localProgress.lastActiveDate
                val mergedHearts = if (cloudHearts in 0..10) cloudHearts else localProgress.hearts

                val mergedProgress = localProgress.copy(
                    xp = mergedXp,
                    gems = mergedGems,
                    hearts = mergedHearts,
                    streak = mergedStreak,
                    currentLanguage = cloudLanguage,
                    lastActiveDate = mergedLastActive,
                    lastHeartLostTimeMillis = cloudLastLostTime
                )

                // 1. Ghi đè bản hợp nhất vào Room DB
                userProgressDao.saveUserProgress(mergedProgress)

                // 2. Ghi bản hợp nhất ngược lại lên Cloud
                val syncBackMap = mapOf(
                    "xp" to mergedXp,
                    "gems" to mergedGems,
                    "hearts" to mergedHearts,
                    "streak" to mergedStreak,
                    "currentLanguage" to cloudLanguage,
                    "lastActiveDate" to mergedLastActive,
                    "lastHeartLostTimeMillis" to cloudLastLostTime,
                    "isGuest" to isGuest,
                    "updatedAt" to System.currentTimeMillis()
                )
                docRef.set(syncBackMap, com.google.firebase.firestore.SetOptions.merge())

                // 3. Cập nhật Leaderboard document CHỈ KHI KHÔNG PHẢI TÀI KHOẢN KHÁCH
                if (!isGuest) {
                    val leaderboardMap = mutableMapOf<String, Any>(
                        "userId" to userId,
                        "xp" to mergedXp,
                        "streak" to mergedStreak,
                        "lastActiveDate" to mergedLastActive,
                        "isGuest" to false,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    if (!displayName.isNullOrBlank()) {
                        leaderboardMap["displayName"] = displayName
                    }
                    fs.collection("users").document(userId).set(leaderboardMap, com.google.firebase.firestore.SetOptions.merge())
                } else {
                    fs.collection("users").document(userId).set(mapOf("isGuest" to true, "userId" to userId), com.google.firebase.firestore.SetOptions.merge())
                }

                Log.d("UserProgressRepository", "Cloud sync succeeded: XP=$mergedXp, Streak=$mergedStreak")
                Result.success(mergedProgress)
            } else {
                // Cloud chưa có dữ liệu (User mới) -> Khởi tạo dữ liệu trên Cloud từ local
                saveUserProgress(localProgress, userId, isGuest)
                if (!displayName.isNullOrBlank()) {
                    uploadUserProfile(userId, displayName, null, isGuest)
                }
                Result.success(localProgress)
            }
        } catch (e: Exception) {
            Log.e("UserProgressRepository", "syncWithCloud error", e)
            Result.failure(e)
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
