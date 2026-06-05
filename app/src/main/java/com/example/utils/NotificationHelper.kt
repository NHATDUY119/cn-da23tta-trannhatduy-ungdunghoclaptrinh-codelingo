package com.example.utils

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import java.util.Calendar

// ============================================================================
// FILE: NotificationHelper.kt
// MÔ TẢ: Quản lý hệ thống thông báo đẩy (Push Notification) cục bộ.
//
// CHỨC NĂNG:
//   1. Tạo Notification Channel (bắt buộc trên Android 8.0+ Oreo).
//   2. Hiển thị thông báo nhắc nhở học tập khi alarm kích hoạt.
//   3. Lên lịch báo thức lặp lại hàng ngày vào lúc 20:00 (8 giờ tối).
//
// LUỒNG HOẠT ĐỘNG:
//   MainActivity.onCreate()
//     → NotificationHelper.createNotificationChannel()  // Tạo kênh 1 lần
//     → NotificationHelper.scheduleDailyReminder()      // Đặt báo thức 20:00
//
//   Khi đến 20:00 hàng ngày:
//     → AlarmManager kích hoạt DailyReminderReceiver.onReceive()
//     → DailyReminderReceiver gọi NotificationHelper.showNotification()
//     → Hiển thị thông báo trên thanh trạng thái
// ============================================================================

/**
 * [DailyReminderReceiver] - BroadcastReceiver nhận sự kiện từ AlarmManager.
 *
 * Khi AlarmManager phát broadcast tại thời điểm đã lên lịch (20:00 mỗi ngày),
 * hệ thống Android sẽ gọi [onReceive] của Receiver này.
 * Receiver sau đó gọi [NotificationHelper.showNotification] để hiển thị thông báo.
 *
 * Lưu ý: Receiver này cần được khai báo trong AndroidManifest.xml.
 */
class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Log.d("CodeLingoNotification", "Daily reminder alarm triggered!")
        NotificationHelper.showNotification(context)
    }
}

/**
 * [NotificationHelper] - Singleton quản lý toàn bộ logic thông báo.
 */
object NotificationHelper {
    private const val CHANNEL_ID = "codelingo_notifications"       // ID kênh thông báo (duy nhất)
    private const val CHANNEL_NAME = "CodeLingo Daily Reminders"   // Tên kênh hiển thị trong Settings
    private const val NOTIFICATION_ID = 2026                        // ID thông báo (dùng để cập nhật/hủy)

    /**
     * Tạo Notification Channel cho Android 8.0+ (Oreo).
     *
     * Từ Android 8.0 trở lên, mọi thông báo BẮT BUỘC phải thuộc một Channel.
     * Channel cho phép người dùng tùy chỉnh hành vi thông báo (âm thanh, rung, ưu tiên)
     * trong phần Cài đặt → Thông báo của thiết bị.
     *
     * Hàm này an toàn khi gọi nhiều lần - nếu Channel đã tồn tại, Android sẽ bỏ qua.
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val descriptionText = "Nhắc nhở học lập trình hàng ngày cùn CodeLingo"
            val importance = NotificationManager.IMPORTANCE_DEFAULT // Mức ưu tiên trung bình
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = descriptionText
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Hiển thị thông báo nhắc nhở trên thanh trạng thái.
     *
     * Khi người dùng bấm vào thông báo → mở ứng dụng CodeLingo (MainActivity).
     * [setAutoCancel(true)]: Thông báo tự biến mất sau khi bấm vào.
     */
    fun showNotification(context: Context) {
        createNotificationChannel(context) // Đảm bảo channel tồn tại trước khi gửi
        
        // Tạo Intent để mở MainActivity khi bấm vào thông báo
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE // Immutable bắt buộc trên API 31+
        )

        // Xây dựng nội dung thông báo
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Icon mặc định của Android
            .setContentTitle("Học Python thôi...")
            .setContentText("Đã đến giờ lướt CodeLingo và tích XP rồi! Đừng để đứt chuỗi hàng ngày của bạn nhé! 🔥")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Tự hủy thông báo khi người dùng bấm vào

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    /**
     * Lên lịch thông báo nhắc nhở học tập lặp lại mỗi ngày vào lúc 20:00.
     *
     * Sử dụng [AlarmManager.setInexactRepeating]:
     * - RTC_WAKEUP: Đánh thức thiết bị ngay cả khi đang ngủ (Doze mode).
     * - setInexactRepeating: Cho phép Android gom nhóm alarm để tiết kiệm pin.
     *   (Có thể lệch vài phút so với thời gian chính xác, nhưng tiết kiệm pin hơn nhiều.)
     *
     * Nếu 20:00 hôm nay đã qua → tự động lên lịch cho ngày mai.
     */
    fun scheduleDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Tạo PendingIntent trỏ tới DailyReminderReceiver
        val intent = Intent(context, DailyReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1,                  // Request code = 1 (phân biệt với PendingIntent khác)
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Thiết lập thời gian báo thức: 20:00 hàng ngày
        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 20) // 20 giờ (8 giờ tối)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            
            // Nếu 20:00 hôm nay đã qua → chuyển sang ngày mai
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        try {
            // Đặt báo thức lặp lại không chính xác (tiết kiệm pin, hoạt động offline)
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,       // Đánh thức thiết bị nếu đang ngủ
                calendar.timeInMillis,          // Thời điểm kích hoạt lần đầu
                AlarmManager.INTERVAL_DAY,      // Lặp lại mỗi 24 giờ
                pendingIntent                   // Intent sẽ được broadcast khi alarm kích hoạt
            )
            Log.d("CodeLingoNotification", "Daily reminder successfully scheduled for 8:00 PM")
        } catch (e: Exception) {
            Log.e("CodeLingoNotification", "Failed to schedule alarm", e)
        }
    }
}

