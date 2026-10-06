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

        if(pendingActions.isNotEmpty()) {
            Surface(shape=RoundedCornerShape(12.dp),color=CyberPrimary.copy(alpha=0.1f),modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text("Có ${pendingActions.count { it.error.isEmpty() }} thao tác đang chờ đồng bộ.",color=CyberMuted)
                    pendingActions.filter { it.error.isNotEmpty() }.take(5).forEach { action -> Text(action.error,color=CyberRed,fontSize=12.sp) }
                    TextButton(onClick={viewModel.syncWithCloud()},enabled=!isSyncing){Text("Đồng bộ lại")}
                    if(pendingActions.any { it.error.isNotEmpty() }) TextButton(onClick={viewModel.discardRejectedActions()},enabled=!isSyncing){Text("Bỏ thao tác bị từ chối")}
                }
            }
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.syncWithCloud() },
                        enabled = !isSyncing,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberPrimary),
                        border = BorderStroke(1.dp, CyberPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Sync",
                            modifier = if (isSyncing) Modifier.size(15.dp).rotate(rotationAngle) else Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Đồng bộ", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }

                    if (isGuest) {
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.LOGIN) },
                            modifier = Modifier.weight(1.1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberYellow)
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, tint = CyberBlack, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Đăng ký", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = CyberBlack, maxLines = 1, softWrap = false)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showSignOutConfirm = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberAccent),
                            border = BorderStroke(1.dp, CyberAccent)
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Đăng xuất", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HỒ SƠ NĂNG LỰC LẬP TRÌNH",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFont,
                color = CyberSecondary
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = CyberSecondary.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "RADAR ANALYTICS",
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Bold,
                    color = CyberSecondary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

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
                // Header danh hiệu năng lực
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ĐÁNH GIÁ KỸ NĂNG TỔNG QUAN",
                            fontSize = 10.sp,
                            fontFamily = JetBrainsMonoFont,
                            color = CyberMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = competency.overallLevel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMonoFont,
                            color = CyberYellow,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberPrimary.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, CyberPrimary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = CyberPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Mạnh: ${competency.strongestSkill}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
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
                    text = "CHI TIẾT CHỈ SỐ KỸ NĂNG",
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMonoFont,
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

                // Hộp gợi ý sư phạm cá nhân hóa (Thích ứng cả Light Mode & Dark Mode)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceLight,
                    border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TipsAndUpdates,
                            contentDescription = null,
                            tint = CyberYellow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = competency.suggestion,
                            fontSize = 11.sp,
                            color = CyberText,
                            lineHeight = 16.sp
                        )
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

                // Tùy chọn 3: Thông báo nhắc học bài hàng ngày (WorkManager)
                var reminderEnabled by remember { mutableStateOf(true) }
                SettingToggleRow(
                    icon = Icons.Default.NotificationsActive,
                    iconTint = CyberPrimary,
                    title = "Nhắc nhở học tập hàng ngày",
                    subtitle = "Tự động chạy ngầm bằng WorkManager lúc 20:00 để giữ vững Streak",
                    checked = reminderEnabled,
                    onCheckedChange = {
                        reminderEnabled = it
                        if (it) {
                            com.example.utils.NotificationHelper.scheduleStreakReminderWork(context)
                            Toast.makeText(context, "Đã bật thông báo ngầm WorkManager lúc 20:00", Toast.LENGTH_SHORT).show()
                        } else {
                            com.example.utils.NotificationHelper.cancelStreakReminderWork(context)
                            Toast.makeText(context, "Đã tắt nhắc nhở Streak", Toast.LENGTH_SHORT).show()
                        }
                    }
                )

                // Kiểm tra trạng thái đã nối chuỗi hôm nay chưa
                val todayStr = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()) }
                val isCompletedToday = currentProgress?.lastActiveDate == todayStr

                if (isCompletedToday) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberGreen.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("✓", color = CyberGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Hôm nay bạn đã nối chuỗi (${currentProgress?.streak ?: 0} ngày 🔥) → Không cần nhắc nhở!",
                                color = CyberGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberYellow.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⚠️", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Hôm nay chưa học bài → Sẽ có thông báo nhắc giữ Streak lúc 20:00 tối!",
                                color = CyberYellow,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Hàng nút tương tác: Kiểm tra thực tế & Mô phỏng demo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isCompletedToday) {
                                Toast.makeText(
                                    context,
                                    "🎉 Hôm nay bạn đã hoàn thành bài học và nối chuỗi thành công rồi! Hệ thống KHÔNG gửi thông báo làm phiền.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                val streak = currentProgress?.streak ?: 0
                                com.example.utils.NotificationHelper.triggerTestNotification(context, streak)
                                Toast.makeText(
                                    context,
                                    "🔥 Hôm nay bạn CHƯA học bài! Đã gửi thông báo nhắc nhở giữ chuỗi Streak lên đỉnh màn hình.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompletedToday) CyberGreen.copy(alpha = 0.2f) else CyberYellow.copy(alpha = 0.25f)
                        ),
                        border = BorderStroke(1.dp, if (isCompletedToday) CyberGreen else CyberYellow),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.3f).height(36.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = if (isCompletedToday) "✓ Đã an toàn hôm nay" else "🔔 Kiểm tra nhắc Streak",
                            color = if (isCompletedToday) CyberGreen else CyberYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val streak = currentProgress?.streak ?: 3
                            com.example.utils.NotificationHelper.triggerTestNotification(context, streak)
                            Toast.makeText(context, "📢 Đã gửi thông báo mô phỏng (Demo) lên thanh trạng thái!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberMuted.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f).height(36.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Mô phỏng 📢",
                            color = CyberText,
                            fontSize = 10.5.sp,
                            fontFamily = JetBrainsMonoFont
                        )
                    }
                }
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
                                imageVector = Icons.Default.Dns,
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
                                text = "Máy Chủ Riêng (Node.js REST API & PostgreSQL)",
                                fontSize = 11.sp,
                                color = CyberPrimary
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

                // ── BẢNG ĐIỀU KHIỂN MÁY CHỦ TRUNG TÂM (NODE.JS + POSTGRESQL) ──
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberBlack.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .border(1.dp, CyberSecondary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ĐỊA CHỈ REST API SERVER:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont,
                            color = CyberSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF00E676)))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PostgreSQL Cloud", fontSize = 10.sp, color = Color(0xFF00E676), fontFamily = JetBrainsMonoFont)
                        }
                    }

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
                        placeholder = { Text("http://10.0.2.2:3000 hoặc IP LAN", fontSize = 11.sp, color = CyberMuted) },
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
                            text = "CMS: http://localhost:3000/admin",
                            fontSize = 10.sp,
                            color = CyberMuted,
                            fontFamily = JetBrainsMonoFont
                        )

                        Button(
                            onClick = { viewModel.pingCustomServer() },
                            enabled = !isPinging,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            if (isPinging) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), color = CyberBlack, strokeWidth = 2.dp)
                            } else {
                                Text("Kiểm tra", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberBlack, maxLines = 1, softWrap = false)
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

                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                // Các nút tác vụ
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Nút Tải / Cập nhật giáo trình từ Server
                    Button(
                        onClick = { viewModel.clearAndReloadCurriculum() },
                        enabled = !isSyncing,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync",
                            tint = CyberBlack,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ĐỒNG BỘ GIÁO TRÌNH (OTA)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberBlack,
                            maxLines = 1,
                            softWrap = false
                        )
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
                InfoRow(label = "Phiên bản", value = "v2.0.0 (3-Tier Enterprise)")
                InfoRow(label = "Nền tảng", value = "Kotlin Native + Jetpack Compose")
                InfoRow(label = "Cơ sở dữ liệu", value = "Room SQLite + PostgreSQL Cloud (Supabase)")
                InfoRow(label = "Máy chủ API", value = "Node.js REST API (Express + JWT)")
                InfoRow(label = "Kiến trúc", value = "3-Tier (Compose + Node.js + PostgreSQL)")
                InfoRow(label = "Đề tài", value = "Đồ án Tốt nghiệp CNTT / KTPM")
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
                    text = "Cập nhật giáo trình lên Máy chủ?",
                    fontWeight = FontWeight.Bold,
                    color = CyberSecondary
                )
            },
            text = {
                Text(
                    text = "Hệ thống sẽ lấy nội dung bài học $currentLang và cập nhật lên Node.js REST API Server thành phiên bản v${curriculumVersion + 1}.\n\nTất cả học viên sẽ tự động nhận bản cập nhật mới nhất qua mạng!",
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
