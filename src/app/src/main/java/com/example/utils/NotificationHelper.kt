package com.example.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.MainActivity
import com.example.R
import java.util.Calendar
import java.util.concurrent.TimeUnit

// ============================================================================
// FILE: NotificationHelper.kt
// MÔ TẢ: Quản lý toàn bộ hệ thống Thông Báo Cục Bộ (Local Push Notification)
//        kết hợp AndroidX WorkManager để nhắc nhở học tập và duy trì Streak.
// ============================================================================
object NotificationHelper {

    private const val TAG = "NotificationHelper"
    private const val CHANNEL_STREAK_ID = "codelingo_streak_channel"
    private const val CHANNEL_STREAK_NAME = "Nhắc nhở chuỗi ngày học (Streak)"
    private const val STREAK_NOTIFICATION_ID = 2027
    const val WORK_NAME_STREAK = "CodeLingoStreakPeriodicWork"

    /**
     * Tạo Kênh thông báo chuẩn Android 8.0+ (Oreo) với mức ưu tiên cao
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_STREAK_ID, CHANNEL_STREAK_NAME, importance).apply {
                description = "Kênh thông báo nhắc nhở duy trì chuỗi Streak và rèn luyện kỹ năng lập trình mỗi ngày"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 150, 250)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Bắn thông báo nhắc nhở giữ Streak trên thanh thông báo của điện thoại.
     * @param streak Số ngày streak hiện tại của người học
     */
    fun showStreakReminderNotification(context: Context, streak: Int) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (streak > 0) {
            "🔥 Giữ ngọn lửa Streak $streak ngày của bạn!"
        } else {
            "🚀 Khởi động chuỗi Streak lập trình của bạn!"
        }

        val content = if (streak > 0) {
            "Bạn chưa hoàn thành bài học hôm nay. Dành 3 phút lướt CodeLingo để không bị dập tắt ngọn lửa nhé ⚡"
        } else {
            "Chỉ 3 phút rèn luyện mỗi ngày sẽ giúp bạn bứt phá tư duy lập trình. Vào học bài ngay thôi!"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_STREAK_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(STREAK_NOTIFICATION_ID, builder.build())
        Log.d(TAG, "Đã gửi thông báo nhắc nhở Streak thành công!")
    }

    /**
     * Lên lịch công việc chạy ngầm định kỳ bằng WorkManager vào mỗi 20:00 tối.
     */
    fun scheduleStreakReminderWork(context: Context) {
        try {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()

            // Tính toán initialDelay để kích hoạt vào khoảng 20:00 tối mỗi ngày
            val calendar = Calendar.getInstance()
            val now = calendar.timeInMillis
            calendar.set(Calendar.HOUR_OF_DAY, 20)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)

            if (calendar.timeInMillis <= now) {
                // Nếu 20:00 hôm nay đã qua -> hẹn 20:00 ngày mai
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            val initialDelayMillis = calendar.timeInMillis - now

            val periodicRequest = PeriodicWorkRequestBuilder<StreakReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
                .setConstraints(constraints)
                .addTag("streak_daily_reminder")
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME_STREAK,
                ExistingPeriodicWorkPolicy.UPDATE,
                periodicRequest
            )
            Log.d(TAG, "Đã lên lịch WorkManager nhắc nhở Streak (Initial delay: ${initialDelayMillis / 1000 / 60} phút)")
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi lên lịch WorkManager", e)
        }
    }

    /**
     * Tương thích ngược với các lời gọi cũ
     */
    fun scheduleDailyReminder(context: Context) {
        scheduleStreakReminderWork(context)
    }

    /**
     * Hủy lịch chạy ngầm nhắc nhở
     */
    fun cancelStreakReminderWork(context: Context) {
        try {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME_STREAK)
            Log.d(TAG, "Đã hủy lịch WorkManager nhắc nhở Streak.")
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi hủy WorkManager", e)
        }
    }

    /**
     * Bắn thông báo thử nghiệm ngay lập tức (dành cho chấm thi / demo).
     */
    fun triggerTestNotification(context: Context, streak: Int = 3) {
        showStreakReminderNotification(context, streak)
    }
}
