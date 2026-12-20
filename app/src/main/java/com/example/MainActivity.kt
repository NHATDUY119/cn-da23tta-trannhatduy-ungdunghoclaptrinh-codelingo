package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.screens.*
import com.example.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    requestNotificationPermission()
    
    // Chỉ lên lịch nhắc học 20:00 khi người dùng chưa tắt trong Cài đặt
    val prefs = getSharedPreferences("codelingo_prefs", MODE_PRIVATE)
    if (prefs.getBoolean("reminder_enabled", true)) {
      com.example.utils.NotificationHelper.scheduleStreakReminderWork(this)
    } else {
      com.example.utils.NotificationHelper.cancelStreakReminderWork(this)
    }

    setContent {
      val viewModel: AppViewModel = viewModel()
      
      MyApplicationTheme(isDarkTheme = viewModel.isDarkMode) {
        AppNavigationContainer(viewModel)
      }
    }
  }

  private fun requestNotificationPermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
      ) {
        ActivityCompat.requestPermissions(
          this,
          arrayOf(Manifest.permission.POST_NOTIFICATIONS),
          101
        )
      }
    }
  }
}
