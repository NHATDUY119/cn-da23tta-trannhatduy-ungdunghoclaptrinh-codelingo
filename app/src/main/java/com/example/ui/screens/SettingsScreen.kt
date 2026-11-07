package com.example.ui.screens

import com.example.ui.PageIntro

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
import com.example.ui.CompetencyRadarChart
import com.example.ui.CompetencyMetricBar
import com.example.ui.theme.*
import com.example.data.UserCompetency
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
    val pendingActions by viewModel.pendingActions.collectAsState()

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
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageIntro("Cài đặt", "Quản lý tài khoản, giao diện và đồng bộ tiến độ.")

        val hasRejected = pendingActions.any { it.error.isNotEmpty() } || (syncMsg?.contains("từ chối") == true)
        val pendingCount = pendingActions.count { it.error.isEmpty() }

        if (hasRejected || pendingCount > 0 || syncMsg != null) {
            val isError = hasRejected || (syncMsg != null && !syncMsg.contains("thành công", ignoreCase = true))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isError) CyberRed.copy(alpha = 0.12f) else IceBlueContainer,
                border = BorderStroke(1.dp, if (isError) CyberRed.copy(alpha = 0.4f) else CyberSurfaceLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isError) Icons.Default.Warning else Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = if (isError) CyberRed else CyberPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasRejected) "Xung đột đồng bộ Cloud" else if (pendingCount > 0) "Đang chờ đồng bộ" else "Trạng thái Cloud",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isError) CyberRed else CyberText
                            )
                            if (syncMsg != null) {
                                Text(
                                    text = syncMsg,
                                    fontSize = 12.sp,
                                    color = if (isError) CyberRed.copy(alpha = 0.9f) else CyberMuted
                                )
                            } else if (pendingCount > 0) {
                                Text(
                                    text = "Có $pendingCount thao tác đang chờ gửi lên máy chủ...",
                                    fontSize = 12.sp,
                                    color = CyberMuted
                                )
                            }
                        }
                    }

                    if (hasRejected) {
                        pendingActions.filter { it.error.isNotEmpty() }.take(3).forEach { action ->
                            Text(
                                text = "• " + action.error,
                                color = CyberRed,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasRejected) {
                            Button(
                                onClick = { viewModel.discardRejectedActions() },
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Bỏ thao tác lỗi & Đồng bộ lại", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = { viewModel.syncWithCloud() },
                            enabled = !isSyncing,
                            shape = RoundedCornerShape(12.dp),
                            modifier = if (hasRejected) Modifier else Modifier.fillMaxWidth()
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Đang đồng bộ...", fontSize = 12.sp)
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Đồng bộ lại", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // ╔══════════════════════════════════════════════════════════════════╗
        // ║            PHẦN 1: HỒ SƠ TÀI KHOẢN & ĐỒNG BỘ ĐÁM MÂY            ║
        // ╚══════════════════════════════════════════════════════════════════╝
        Text(
            text = "Tài khoản",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AppFont,
            color = CyberPrimary
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = NavyHeroBg
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar đại diện ở giữa (giống thẻ Profile Richard A. Bachmann trong mẫu 2)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(NavyHeroSurface)
                        .border(2.dp, NavyHeroAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = displayName.take(1).uppercase(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavyHeroText
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyHeroText
                        )
                        if (!isGuest && email != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified",
                                tint = NavyHeroAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = email ?: "Tài khoản khách (Ẩn danh)",
                        fontSize = 13.sp,
                        color = NavyHeroMuted
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Huy hiệu phân loại tài khoản
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NavyHeroSurface
                    ) {
                        Text(
                            text = if (isGuest || email == null) "CHẾ ĐỘ KHÁCH" else "HỌC VIÊN CHÍNH THỨC",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyHeroAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                // 3 cột thống kê nhanh (XP | Streak | Gems)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavyHeroSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${currentProgress?.xp ?: 0}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavyHeroText
                            )
                            Text("Tổng XP", fontSize = 12.sp, color = NavyHeroMuted)
                        }
                        Box(Modifier.width(1.dp).height(28.dp).background(NavyHeroMuted.copy(alpha = 0.25f)))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${currentProgress?.streak ?: 0} ngày",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavyHeroText
                            )
                            Text("Chuỗi Streak", fontSize = 12.sp, color = NavyHeroMuted)
                        }
                        Box(Modifier.width(1.dp).height(28.dp).background(NavyHeroMuted.copy(alpha = 0.25f)))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${currentProgress?.gems ?: 0}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavyHeroText
                            )
                            Text("Ví Gems", fontSize = 12.sp, color = NavyHeroMuted)
                        }
                    }
                }

                // Hàng thao tác: Đồng bộ ngay & Đăng xuất / Đăng ký
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.syncWithCloud() },
                        enabled = !isSyncing,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyHeroText),
                        border = BorderStroke(1.dp, NavyHeroMuted.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Sync",
                            modifier = if (isSyncing) Modifier.size(15.dp).rotate(rotationAngle) else Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Đồng bộ", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }

                    if (isGuest || email == null) {
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.LOGIN) },
                            modifier = Modifier.weight(1.1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0B2240))
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, tint = Color(0xFF0B2240), modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Đăng ký", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0B2240), maxLines = 1, softWrap = false)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showSignOutConfirm = true },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFCA5A5)),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Đăng xuất", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // ╔══════════════════════════════════════════════════════════════════╗
        // ║        PHẦN 1.5: HỒ SƠ NĂNG LỰC LẬP TRÌNH (RADAR CHART)          ║
        // ╚══════════════════════════════════════════════════════════════════╝
        val completedLessonsList by viewModel.lessonProgressList.collectAsState()
        val mistakesListState by viewModel.mistakesList.collectAsState()
        val competency: UserCompetency = remember(currentProgress, completedLessonsList, mistakesListState) {
            viewModel.getUserCompetency()
        }

        Text("Kỹ năng của bạn", style = MaterialTheme.typography.titleLarge, color = CyberText, fontWeight = FontWeight.ExtraBold)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Đánh giá tổng quan", style = MaterialTheme.typography.labelLarge, color = CyberMuted)
                    Text(
                        competency.overallLevel.replace(Regex("[\\p{So}\\p{Cn}]"), "").trim(),
                        style = MaterialTheme.typography.titleLarge,
                        color = CyberText,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(shape = RoundedCornerShape(16.dp), color = IceBlueContainer) {
                        Text(
                            "Điểm mạnh: ${competency.strongestSkill}",
                            style = MaterialTheme.typography.bodyMedium, color = CyberPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        )
                    }
                }

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Biểu đồ ngũ giác Radar Chart Canvas
                CompetencyRadarChart(
                    competency = competency,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Danh sách 5 chỉ số chi tiết
                Text(
                    text = "Tiến độ từng kỹ năng",
                    fontSize = 12.sp,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    color = CyberText
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CompetencyMetricBar(
                        name = "1. Cú pháp & Kiểu dữ liệu",
                        score = competency.syntaxScore,
                        accentColor = CyberPrimary
                    )
                    CompetencyMetricBar(
                        name = "2. Cấu trúc Rẽ nhánh (If/Else)",
                        score = competency.conditionalsScore,
                        accentColor = CyberSecondary
                    )
                    CompetencyMetricBar(
                        name = "3. Vòng lặp & Luồng (Loops)",
                        score = competency.loopsScore,
                        accentColor = CyberYellow
                    )
                    CompetencyMetricBar(
                        name = "4. Mảng & Cấu trúc dữ liệu",
                        score = competency.dataStructuresScore,
                        accentColor = CyberPink
                    )
                    CompetencyMetricBar(
                        name = "5. Hàm & Đóng gói thuật toán",
                        score = competency.functionsScore,
                        accentColor = CyberAccent
                    )
                }

                // Hộp gợi ý sư phạm cá nhân hóa
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IceBlueContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TipsAndUpdates,
                            contentDescription = null,
                            tint = CyberPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = competency.suggestion,
                            fontSize = 12.sp,
                            color = CyberText,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        // ╔══════════════════════════════════════════════════════════════════╗
        // ║            PHẦN 2: TÙY CHỈNH GIAO DIỆN & TRẢI NGHIỆM             ║
        // ╚══════════════════════════════════════════════════════════════════╝
        Text(
            text = "Trải nghiệm học tập",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = CyberText
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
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
                    iconTint = CyberPrimary,
                    title = "Chế độ tối (Dark Mode)",
                    subtitle = if (isDark) "Đang dùng giao diện tối" else "Đang dùng giao diện sáng",
                    checked = isDark,
                    onCheckedChange = { viewModel.toggleTheme() }
                )

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Tùy chọn 2: Âm thanh hiệu ứng
                SettingToggleRow(
                    icon = if (isSound) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    iconTint = CyberSecondary,
                    title = "Âm thanh & Hiệu ứng",
                    subtitle = "Phát âm thanh phản hồi khi trả lời câu hỏi, mở rương",
                    checked = isSound,
                    onCheckedChange = { viewModel.toggleSound() }
                )

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Tùy chọn 3: Thông báo nhắc học bài hàng ngày (WorkManager)
                var reminderEnabled by remember { mutableStateOf(true) }
                SettingToggleRow(
                    icon = Icons.Default.NotificationsActive,
                    iconTint = CyberPrimary,
                    title = "Nhắc nhở học tập hàng ngày",
                    subtitle = "Tự động nhắc học lúc 20:00 để duy trì chuỗi Streak",
                    checked = reminderEnabled,
                    onCheckedChange = {
                        reminderEnabled = it
                        if (it) {
                            com.example.utils.NotificationHelper.scheduleStreakReminderWork(context)
                            Toast.makeText(context, "Đã bật thông báo nhắc học lúc 20:00", Toast.LENGTH_SHORT).show()
                        } else {
                            com.example.utils.NotificationHelper.cancelStreakReminderWork(context)
                            Toast.makeText(context, "Đã tắt nhắc nhở Streak", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }

        // ╔══════════════════════════════════════════════════════════════════╗
        // ║            PHẦN 3: ĐỒNG BỘ GIÁO TRÌNH & MÁY CHỦ (OTA)            ║
        // ╚══════════════════════════════════════════════════════════════════╝
        val customServerUrl = viewModel.customServerUrl
        val isPinging = viewModel.isPingingServer
        val pingMsg = viewModel.serverPingMessage

        Text(
            text = "Đồng bộ giáo trình (OTA)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = CyberText
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IceBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Dns,
                                contentDescription = null,
                                tint = CyberPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Giáo trình $currentLang",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberText
                            )
                            Text(
                                text = "Cập nhật bài học mới từ máy chủ",
                                fontSize = 12.sp,
                                color = CyberMuted
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = IceBlueContainer
                    ) {
                        Text(
                            text = "v$curriculumVersion",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont,
                            color = CyberPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                var inputUrl by remember(customServerUrl) { mutableStateOf(customServerUrl) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputUrl,
                        onValueChange = {
                            inputUrl = it
                            viewModel.updateCustomServerUrl(it)
                        },
                        modifier = Modifier.weight(1f),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = AppFont,
                            fontSize = 13.sp,
                            color = CyberText
                        ),
                        singleLine = true,
                        placeholder = { Text("http://10.0.2.2:3000", fontSize = 12.sp, color = CyberMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberPrimary,
                            unfocusedBorderColor = CyberSurfaceLight
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Button(
                        onClick = { viewModel.pingCustomServer() },
                        enabled = !isPinging,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IceBlueContainer, contentColor = CyberPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        if (isPinging) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = CyberPrimary, strokeWidth = 2.dp)
                        } else {
                            Text("Kiểm tra", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = CyberPrimary, maxLines = 1, softWrap = false)
                        }
                    }
                }

                if (pingMsg != null) {
                    Text(
                        text = pingMsg,
                        fontSize = 12.sp,
                        color = if (pingMsg.contains("thành công")) StatusSuccess else StatusError,
                        fontFamily = AppFont
                    )
                }

                Button(
                    onClick = { viewModel.clearAndReloadCurriculum() },
                    enabled = !isSyncing,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyHeroBg, contentColor = NavyHeroText)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Sync",
                        tint = NavyHeroText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cập nhật giáo trình ngay",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavyHeroText,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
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
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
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
            shape = RoundedCornerShape(24.dp)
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
                .clip(RoundedCornerShape(14.dp))
                .background(IceBlueContainer),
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
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberText
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = CyberMuted,
                lineHeight = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NavyHeroBg,
                uncheckedThumbColor = CyberMuted,
                uncheckedTrackColor = IceBlueContainer
            )
        )
    }
}
