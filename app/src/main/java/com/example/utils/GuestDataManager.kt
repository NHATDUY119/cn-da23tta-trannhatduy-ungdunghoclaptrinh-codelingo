package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.LessonProgress
import com.example.data.UserProgress
import org.json.JSONArray
import org.json.JSONObject

// ============================================================================
// FILE: GuestDataManager.kt
// MÔ TẢ: Quản lý và bảo toàn độc lập toàn bộ tiến trình của Tài khoản Khách (Guest)
//        (XP, Gems, Hearts, Streak, Vật phẩm Shop, Bài học đã hoàn thành)
//        giúp người dùng không bao giờ bị mất vật phẩm hoặc bài học khi Đăng xuất
//        khỏi tài khoản chính thức và quay lại trải nghiệm Khách.
// ============================================================================
class GuestDataManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("codelingo_guest_snapshot_prefs", Context.MODE_PRIVATE)

    /**
     * Lưu trữ toàn bộ snapshot của tài khoản Khách
     */
    fun saveGuestSnapshot(progress: UserProgress, lessons: List<LessonProgress>) {
        try {
            val editor = prefs.edit()
            editor.putBoolean("has_guest_data", true)
            editor.putInt("guest_xp", progress.xp)
            editor.putInt("guest_gems", progress.gems)
            editor.putInt("guest_hearts", progress.hearts)
            editor.putLong("guest_last_heart_lost", progress.lastHeartLostTimeMillis)
            editor.putString("guest_current_language", progress.currentLanguage)
            editor.putInt("guest_streak", progress.streak)
            editor.putString("guest_last_active_date", progress.lastActiveDate)
            editor.putInt("guest_streak_freeze_count", progress.streakFreezeCount)
            editor.putLong("guest_double_xp_end", progress.doubleXpEndTimeMillis)

            // Lưu danh sách bài học hoàn thành dạng JSON
            val jsonArray = JSONArray()
            for (l in lessons) {
                val obj = JSONObject().apply {
                    put("lessonId", l.lessonId)
                    put("completed", l.completed)
                    put("lastScorePercent", l.lastScorePercent)
                    put("unlockTime", l.unlockTime)
                }
                jsonArray.put(obj)
            }
            editor.putString("guest_lessons_json", jsonArray.toString())
            editor.apply()
            Log.d(TAG, "Đã lưu snapshot Khách an toàn: Gems=${progress.gems}, StreakFreeze=${progress.streakFreezeCount}, Lessons=${lessons.size}")
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi lưu snapshot Khách", e)
        }
    }

    /**
     * Kiểm tra xem trên máy đã có dữ liệu Khách cũ hay chưa
     */
    fun hasGuestSnapshot(): Boolean = prefs.getBoolean("has_guest_data", false)

    /**
     * Khôi phục UserProgress của Khách
     */
    fun getGuestUserProgress(): UserProgress {
        if (!hasGuestSnapshot()) {
            return UserProgress(id = 1, xp = 0, gems = 100, hearts = 10, streak = 0)
        }
        return UserProgress(
            id = 1,
            xp = prefs.getInt("guest_xp", 0),
            gems = prefs.getInt("guest_gems", 100),
            hearts = prefs.getInt("guest_hearts", 10),
            lastHeartLostTimeMillis = prefs.getLong("guest_last_heart_lost", 0L),
            currentLanguage = prefs.getString("guest_current_language", "Python") ?: "Python",
            streak = prefs.getInt("guest_streak", 0),
            lastActiveDate = prefs.getString("guest_last_active_date", "") ?: "",
            streakFreezeCount = prefs.getInt("guest_streak_freeze_count", 0),
            doubleXpEndTimeMillis = prefs.getLong("guest_double_xp_end", 0L)
        )
    }

    /**
     * Khôi phục danh sách bài học của Khách
     */
    fun getGuestLessons(): List<LessonProgress> {
        val jsonStr = prefs.getString("guest_lessons_json", null) ?: return emptyList()
        val list = mutableListOf<LessonProgress>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    LessonProgress(
                        lessonId = obj.getString("lessonId"),
                        completed = obj.optBoolean("completed", false),
                        lastScorePercent = obj.optInt("lastScorePercent", 0),
                        unlockTime = obj.optLong("unlockTime", 0L)
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi đọc danh sách bài học Khách", e)
        }
        return list
    }

    companion object {
        private const val TAG = "GuestDataManager"
    }
}
