package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.glassmorphism
import com.example.ui.neonGlow
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel

// ============================================================================
// FILE: SettingsScreen.kt
// MÔ TẢ: Màn hình Cài Đặt Hệ Thống & Quản Lý Tài Khoản (Settings Screen)
//        Thiết kế theo phong cách Cyberpunk Glassmorphism hiện đại.
// ============================================================================
@Composable
fun SettingsScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val isDark = viewModel.isDarkMode
    val isSound = viewModel.isSoundEnabled
    val isGuest = viewModel.isGuestUser
    val displayName = viewModel.authRepo.getUserDisplayName()
    val email = viewModel.authRepo.getCurrentUserEmail()
    val isSyncing = viewModel.isSyncingCloud
    val syncMsg = viewModel.syncMessage

    val currentProgress by viewModel.userProgress.collectAsState()
    val currentLang = currentProgress?.currentLanguage ?: "Python"
    val curriculumVersion = viewModel.currentCurriculumVersion
    val isPublishing = viewModel.isAdminPublishing
    val publishMsg = viewModel.adminPublishMessage

    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showPublishConfirm by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "sync_spin")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── TIÊU ĐỀ TRANG ──
        Column(
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text(
                text = "CÀI ĐẶT HỆ THỐNG",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetBrainsMonoFont,
                color = CyberYellow,
                letterSpacing = 1.sp
            )
            Text(
                text = "Quản lý hồ sơ, giao diện và đồng bộ đám mây",
                fontSize = 13.sp,
                color = CyberMuted
            )
        }

        // ── THÔNG BÁO ĐỒNG BỘ NẾU CÓ ──
        AnimatedVisibility(visible = syncMsg != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CyberPrimary.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, CyberPrimary)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = CyberPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = syncMsg ?: "",
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }
        }

        // ╔══════════════════════════════════════════════════════════════════╗
        // ║            PHẦN 1: HỒ SƠ TÀI KHOẢN & ĐỒNG BỘ ĐÁM MÂY            ║
        // ╚══════════════════════════════════════════════════════════════════╝
        Text(
            text = "HỒ SƠ HỌC VIÊN",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFont,
            color = CyberPrimary
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .neonGlow(CyberPrimary.copy(alpha = 0.15f), radius = 12.dp, shape = RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar đại diện
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(CyberPrimary, CyberSecondary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayName.take(1).uppercase(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberBlack
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberText
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (!isGuest) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = CyberPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = email ?: "Tài khoản khách (Ẩn danh)",
                            fontSize = 12.sp,
                            color = CyberMuted
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Huy hiệu phân loại tài khoản
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isGuest) CyberYellow.copy(alpha = 0.15f) else CyberPrimary.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, if (isGuest) CyberYellow.copy(alpha = 0.5f) else CyberPrimary.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (isGuest) "CHẾ ĐỘ KHÁCH" else "HỌC VIÊN CHÍNH THỨC",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isGuest) CyberYellow else CyberPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Hàng thao tác: Đồng bộ ngay & Đăng xuất / Đăng ký
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.syncWithCloud() },
                        enabled = !isSyncing,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberPrimary),
                        border = BorderStroke(1.dp, CyberPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Sync",
                            modifier = if (isSyncing) Modifier.size(16.dp).rotate(rotationAngle) else Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Đồng bộ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (isGuest) {
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.LOGIN) },
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberYellow)
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, tint = CyberBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Đăng ký", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = CyberBlack)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showSignOutConfirm = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberAccent),
                            border = BorderStroke(1.dp, CyberAccent)
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Đăng xuất", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ╔══════════════════════════════════════════════════════════════════╗
        // ║            PHẦN 2: TÙY CHỈNH GIAO DIỆN & TRẢI NGHIỆM             ║
        // ╚══════════════════════════════════════════════════════════════════╝
        Text(
            text = "TRẢI NGHIỆM HỌC TẬP",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFont,
            color = CyberPrimary
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tùy chọn 1: Chế độ Tối (Dark Mode)
                SettingToggleRow(
                    icon = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                    iconTint = CyberYellow,
                    title = "Chế độ tối (Dark Mode)",
                    subtitle = if (isDark) "Đang bật giao diện Cyber Dark" else "Đang bật giao diện Sáng",
                    checked = isDark,
                    onCheckedChange = { viewModel.toggleTheme() }
                )

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Tùy chọn 2: Âm thanh hiệu ứng
                SettingToggleRow(
                    icon = if (isSound) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    iconTint = CyberSecondary,
                    title = "Âm thanh & Hiệu ứng",
                    subtitle = "Phát âm thanh phản hồi khi trả lời quiz, mở rương",
                    checked = isSound,
                    onCheckedChange = { viewModel.toggleSound() }
                )

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Tùy chọn 3: Thông báo nhắc học bài hàng ngày
                var reminderEnabled by remember { mutableStateOf(true) }
                SettingToggleRow(
                    icon = Icons.Default.NotificationsActive,
                    iconTint = CyberPrimary,
                    title = "Nhắc nhở học tập hàng ngày",
                    subtitle = "Thông báo tự động lúc 20:00 để giữ vững chuỗi Streak",
                    checked = reminderEnabled,
                    onCheckedChange = {
                        reminderEnabled = it
                        Toast.makeText(context, if (it) "Đã bật nhắc nhở lúc 20:00" else "Đã tắt nhắc nhở", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        // ╔══════════════════════════════════════════════════════════════════╗
        // ║            PHẦN 3: QUẢN TRỊ NỘI DUNG (ADMIN CMS & OTA)          ║
        // ╚══════════════════════════════════════════════════════════════════╝
        val serverMode = viewModel.serverMode
        val customServerUrl = viewModel.customServerUrl
        val isPinging = viewModel.isPingingServer
        val pingMsg = viewModel.serverPingMessage

        Text(
            text = "QUẢN TRỊ NỘI DUNG (ADMIN CMS & OTA)",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFont,
            color = CyberSecondary
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .neonGlow(CyberSecondary.copy(alpha = 0.15f), radius = 12.dp, shape = RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // HÀNG TIÊU ĐỀ
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(CyberSecondary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (serverMode == "CUSTOM_SERVER") Icons.Default.Dns else Icons.Default.Cloud,
                                contentDescription = null,
                                tint = CyberSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Giáo trình $currentLang",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberText
                            )
                            Text(
                                text = if (serverMode == "CUSTOM_SERVER") "Máy Chủ Riêng (Node.js REST API)" else "Google Cloud Firestore (OTA)",
                                fontSize = 11.sp,
                                color = if (serverMode == "CUSTOM_SERVER") CyberPrimary else CyberMuted
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberSecondary.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "Phiên bản v$curriculumVersion",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont,
                            color = CyberSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // CHỌN NGUỒN MÁY CHỦ (MULTI-BACKEND PROVIDER)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "NGUỒN MÁY CHỦ KẾT NỐI:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont,
                        color = CyberMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Nút chọn Firebase Cloud
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.switchServerMode("FIREBASE") },
                            shape = RoundedCornerShape(10.dp),
                            color = if (serverMode == "FIREBASE") CyberPrimary.copy(alpha = 0.2f) else CyberBlack.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (serverMode == "FIREBASE") CyberPrimary else CyberSurfaceLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "☁️ Firebase",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (serverMode == "FIREBASE") CyberPrimary else CyberMuted
                                )
                            }
                        }

                        // Nút chọn Máy Chủ Riêng (Node.js)
                        Surface(
                            modifier = Modifier
                                .weight(1.2f)
                                .clickable { viewModel.switchServerMode("CUSTOM_SERVER") },
                            shape = RoundedCornerShape(10.dp),
                            color = if (serverMode == "CUSTOM_SERVER") CyberSecondary.copy(alpha = 0.2f) else CyberBlack.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, if (serverMode == "CUSTOM_SERVER") CyberSecondary else CyberSurfaceLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "🖥️ Máy Chủ Riêng",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (serverMode == "CUSTOM_SERVER") CyberSecondary else CyberMuted
                                )
                            }
                        }
                    }
                }

                // KHU VỰC CẤU HÌNH MÁY CHỦ RIÊNG (NẾU ĐANG CHỌN CUSTOM_SERVER)
                AnimatedVisibility(visible = serverMode == "CUSTOM_SERVER") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberBlack.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .border(1.dp, CyberSecondary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ĐỊA CHỈ REST API MÁY CHỦ (NODE.JS):",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont,
                            color = CyberSecondary
                        )

                        var inputUrl by remember(customServerUrl) { mutableStateOf(customServerUrl) }

                        OutlinedTextField(
                            value = inputUrl,
                            onValueChange = {
                                inputUrl = it
                                viewModel.updateCustomServerUrl(it)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 12.sp,
                                color = Color.White
                            ),
                            singleLine = true,
                            placeholder = { Text("http://192.168.1.X:3000", fontSize = 11.sp, color = CyberMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberSecondary,
                                unfocusedBorderColor = CyberSurfaceLight,
                                focusedContainerColor = CyberBlack,
                                unfocusedContainerColor = CyberBlack
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Web CMS: http://localhost:3000/admin",
                                fontSize = 10.sp,
                                color = CyberMuted,
                                fontFamily = JetBrainsMonoFont
                            )

                            Button(
                                onClick = { viewModel.pingCustomServer() },
                                enabled = !isPinging,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                if (isPinging) {
                                    CircularProgressIndicator(modifier = Modifier.size(12.dp), color = CyberBlack, strokeWidth = 2.dp)
                                } else {
                                    Text("Kiểm tra (Ping)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberBlack)
                                }
                            }
                        }

                        // Phản hồi Ping Test
                        if (pingMsg != null) {
                            Text(
                                text = pingMsg ?: "",
                                fontSize = 11.sp,
                                color = if (pingMsg?.contains("thành công") == true) CyberPrimary else CyberAccent,
                                fontFamily = JetBrainsMonoFont
                            )
                        }
                    }
                }

                // Thông báo trạng thái xuất bản
                AnimatedVisibility(visible = publishMsg != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSecondary.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, CyberSecondary)
                    ) {
                        Text(
                            text = publishMsg ?: "",
                            fontSize = 12.sp,
                            color = Color.White,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Các nút tác vụ
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Nút Tải OTA (Đồng bộ bài học)
                    OutlinedButton(
                        onClick = { viewModel.syncCurriculum(currentLang) },
                        enabled = !isSyncing && !isPublishing,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberPrimary),
                        border = BorderStroke(1.dp, CyberPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Check OTA",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (serverMode == "CUSTOM_SERVER") "Kéo từ Máy Chủ" else "Tải OTA", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Nút Xuất bản lên Cloud
                    if (serverMode == "FIREBASE") {
                        Button(
                            onClick = { showPublishConfirm = true },
                            enabled = !isPublishing,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary)
                        ) {
                            if (isPublishing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = CyberBlack,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Upload,
                                    contentDescription = "Publish",
                                    tint = CyberBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPublishing) "Đang đẩy..." else "Đẩy Lên Cloud",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberBlack
                            )
                        }
                    }
                }
            }
        }

        // ╔══════════════════════════════════════════════════════════════════╗
        // ║            PHẦN 4: THÔNG TIN HỆ THỐNG & ĐỒ ÁN                   ║
        // ╚══════════════════════════════════════════════════════════════════╝
        Text(
            text = "THÔNG TIN HỆ THỐNG",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFont,
            color = CyberPrimary
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoRow(label = "Ứng dụng", value = "CodeLingo (Gamified Coding)")
                InfoRow(label = "Phiên bản", value = "v1.1.0 (Dynamic Cloud OTA)")
                InfoRow(label = "Nền tảng", value = "Kotlin Native + Jetpack Compose")
                InfoRow(label = "Cơ sở dữ liệu", value = "Room SQLite + Cloud Firestore")
                InfoRow(label = "Hệ thống nội dung", value = "Cloud Dynamic Curriculum (OTA)")
                InfoRow(label = "Kiến trúc", value = "MVVM + Clean Architecture")
                InfoRow(label = "Đề tài", value = "Đồ án Chuyên ngành / Tốt nghiệp CNTT")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // ── DIALOG XÁC NHẬN XUẤT BẢN GIÁO TRÌNH LÊN CLOUD ──
    if (showPublishConfirm) {
        AlertDialog(
            onDismissRequest = { showPublishConfirm = false },
            title = {
                Text(
                    text = "Xuất bản giáo trình lên Cloud?",
                    fontWeight = FontWeight.Bold,
                    color = CyberSecondary
                )
            },
            text = {
                Text(
                    text = "Hệ thống sẽ lấy nội dung bài học $currentLang và tải lên Cloud Firestore thành phiên bản v${curriculumVersion + 1}.\n\nTất cả học viên trên toàn cầu sẽ tự động tải về cập nhật mới khi có mạng mà không cần cài lại APK!",
                    color = CyberText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPublishConfirm = false
                        viewModel.publishCurriculum(currentLang)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary)
                ) {
                    Text("Xác nhận Đẩy", color = CyberBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPublishConfirm = false }) {
                    Text("Hủy", color = CyberMuted)
                }
            },
            containerColor = CyberSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // ── DIALOG XÁC NHẬN ĐĂNG XUẤT ──
    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = {
                Text(
                    text = "Xác nhận đăng xuất",
                    fontWeight = FontWeight.Bold,
                    color = CyberPrimary
                )
            },
            text = {
                Text(
                    text = "Bạn có chắc chắn muốn đăng xuất? Tiến độ học tập của bạn đã được sao lưu an toàn trên đám mây.",
                    color = CyberText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        viewModel.signOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberAccent)
                ) {
                    Text("Đăng xuất", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("Hủy", color = CyberMuted)
                }
            },
            containerColor = CyberSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun SettingToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CyberText
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = CyberMuted,
                lineHeight = 15.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CyberBlack,
                checkedTrackColor = CyberPrimary,
                uncheckedThumbColor = CyberMuted,
                uncheckedTrackColor = CyberSurfaceLight
            )
        )
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = CyberMuted)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberText)
    }
}
