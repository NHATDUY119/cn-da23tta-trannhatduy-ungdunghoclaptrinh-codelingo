package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.JetBrainsMonoFont
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import com.example.data.*
import com.example.ui.theme.*
import com.example.utils.SoundPlayer
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.*

// ╔══════════════════════════════════════════════════════════════════════╗
// ║             MÀN HÌNH KHỞI ĐỘNG (Splash Screen)                      ║
// ║                                                                      ║
// ║  Hiển thị ngay lập tức khi app được mở.                             ║
// ║  Trong khi màn hình này đang hiện, MainActivity sẽ chạy ngầm:       ║
// ║   1. Load dữ liệu từ Room Database (bài học, tiến độ người dùng)    ║
// ║   2. Khởi tạo ViewModel, NotificationHelper, SoundPlayer            ║
// ║  Khi dữ liệu sẵn sàng → AppViewModel sẽ tắt Splash và chuyển sang  ║
// ║  AppNavigationContainer (màn hình chính của app).                   ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun CodeLingoSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyHeroBg),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = NavyHeroSurface,
                modifier = Modifier.size(168.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mascot_cyber_cat),
                    contentDescription = "Linh vật LingoBot",
                    modifier = Modifier.padding(12.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Text("CodeLingo", style = MaterialTheme.typography.displayLarge, color = NavyHeroText, fontWeight = FontWeight.ExtraBold)
            Text("Mỗi ngày một chút, cùng nhau học code", style = MaterialTheme.typography.bodyLarge, color = NavyHeroMuted)
            CircularProgressIndicator(color = NavyHeroAccent, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
        }
    }
}
