package com.example.utils

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.AppDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ============================================================================
// FILE: StreakReminderWorker.kt
// MÔ TẢ: Background Worker định kỳ chạy ngầm kiểm tra và nhắc nhở duy trì Streak.
//
// CƠ CHẾ:
//   - Chạy trên luồng nền thông qua AndroidX WorkManager.
//   - Đọc CSDL Room để kiểm tra xem hôm nay học viên đã hoàn thành bài học chưa.
//   - Nếu chưa học (lastActiveDate != today) -> Bắn Local Notification nhắc nhở.
// ============================================================================
class StreakReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "StreakReminderWorker đang chạy ngầm kiểm tra tiến độ học trong ngày...")

        return try {
            val db = AppDatabase.getDatabase(applicationContext)
            val progress = db.userProgressDao().getUserProgressDirect()

            if (progress != null) {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    .apply { timeZone = java.util.TimeZone.getTimeZone("Asia/Bangkok") }
                    .format(Date())

                // Nếu ngày hoạt động cuối cùng khác ngày hôm nay -> Học viên chưa học bài nào hôm nay!
                if (progress.lastActiveDate != today) {
                    Log.d(TAG, "Học viên chưa học bài hôm nay (lastActiveDate: ${progress.lastActiveDate}, today: $today). Bắn thông báo nhắc nhở!")
                    NotificationHelper.showStreakReminderNotification(
                        context = applicationContext,
                        streak = progress.streak
                    )
                } else {
                    Log.d(TAG, "Học viên đã hoàn thành bài học hôm nay! Không làm phiền.")
                }
            }

            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi trong quá trình thực thi StreakReminderWorker", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "StreakReminderWorker"
    }
}
