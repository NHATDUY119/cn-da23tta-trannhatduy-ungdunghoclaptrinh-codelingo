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
    userDisplayName: String = "Khách (Guest)",
    userEmail: String? = null,
    isGuest: Boolean = true,
    onSignOutClick: () -> Unit = {},
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neonGlow(color = CyberPrimary.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.5f, backgroundAlpha = 0.5f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "CÀI ĐẶT HỆ THỐNG",
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CyberPrimary
                )
                
                // ── THÔNG TIN TÀI KHOẢN ──
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, CyberSurfaceLight)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "User Avatar",
                            tint = CyberPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userDisplayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberText
                            )
                            Text(
                                text = if (!userEmail.isNullOrBlank()) userEmail else if (isGuest) "Tài khoản Khách (Guest Mode)" else "Đã đăng nhập",
                                fontSize = 11.sp,
                                color = CyberMuted
                            )
                        }
                    }
                }

                // ── SWITCH BẬT / TẮT ÂM THANH ──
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

                // ── NÚT ĐĂNG XUẤT / ĐĂNG NHẬP LẠI ──
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onSignOutClick()
                    },
                    border = BorderStroke(1.dp, CyberAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isGuest) Icons.Default.Login else Icons.Default.Logout,
                        contentDescription = "Auth Action",
                        tint = CyberAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isGuest) "ĐĂNG NHẬP / ĐĂNG KÝ EMAIL" else "ĐĂNG XUẤT TÀI KHOẢN",
                        color = CyberAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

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
