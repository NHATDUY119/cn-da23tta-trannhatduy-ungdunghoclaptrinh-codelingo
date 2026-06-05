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
// ║              DIALOG CÀI ĐẶT HỆ THỐNG (SettingsDialog)               ║
// ║                                                                      ║
// ║  Bật lên khi người dùng bấm icon Settings (⚙️) trên LingoHeader.   ║
// ║  Cho phép bật/tắt:                                                   ║
// ║    - Âm thanh (isSoundEnabled) → Lưu vào SharedPreferences          ║
// ║    - Chế độ tối (isDarkMode)   → Lưu vào SharedPreferences          ║
// ║  Các Callback được truyền từ AppNavigationContainer:                 ║
// ║    onSoundToggle → gọi viewModel.toggleSound()                       ║
// ║    onThemeToggle → gọi viewModel.toggleTheme()                       ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun SettingsDialog(
    isSoundEnabled: Boolean,
    onSoundToggle: (Boolean) -> Unit,
    isDarkMode: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    // Dialog là Composable tạo cửa sổ nổi lên phía trên màn hình hiện tại
    // onDismissRequest sẽ được gọi khi người dùng bấm ra ngoài vùng Dialog
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // neonGlow: hiệu ứng phát sáng màu CyberPrimary (xanh cyber) xung quanh viền
                .neonGlow(color = CyberPrimary.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                // glassmorphism: hiệu ứng kính mờ, nền bán trong suốt kiểu kính frosted glass
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.5f, backgroundAlpha = 0.5f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = "CÀI ĐẶT HỆ THỐNG",
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CyberPrimary
                )
                
                // ── SWITCH BẬT / TẮT ÂM THANH ──
                // Switch từ Material3 — khi người dùng gạt, callback onSoundToggle(newValue)
                // được gọi → ViewModel lưu trạng thái vào SharedPreferences + cập nhật SoundPlayer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔊 Âm thanh",
                        color = CyberText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isSoundEnabled,
                        onCheckedChange = onSoundToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberSurface,
                            checkedTrackColor = CyberPrimary,
                            uncheckedThumbColor = CyberMuted,
                            uncheckedTrackColor = CyberSurfaceLight
                        )
                    )
                }

                // ── SWITCH BẬT / TẮT DARK MODE ──
                // Khi bật → Theme.kt áp dụng DarkColorScheme, toàn bộ UI đổi màu ngay lập tức
                // nhờ cơ chế Recomposition của Jetpack Compose (không cần restart app)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🌙 Chế độ Tối",
                        color = CyberText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onThemeToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberSurface,
                            checkedTrackColor = CyberPrimary,
                            uncheckedThumbColor = CyberMuted,
                            uncheckedTrackColor = CyberSurfaceLight
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                
                // Nút đóng Dialog — KeycapButton là Composable tùy chỉnh
                // mô phỏng hiệu ứng nhấn như phím cơ học (keycap mechanical effect)
                KeycapButton(
                    onClick = onDismiss,
                    containerColor = CyberPrimary,
                    accentColor = CyberPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ĐÓNG", color = CyberBlack, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}
