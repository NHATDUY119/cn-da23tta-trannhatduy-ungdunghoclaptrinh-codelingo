package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.R
import kotlinx.coroutines.isActive
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.JetBrainsMonoFont
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import com.example.ui.theme.*
import com.example.data.UserCompetency
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.utils.CodeHighlighter
import com.example.utils.SoundPlayer
import kotlinx.coroutines.delay
import java.util.Locale

// ============================================================================
// FILE: Components.kt
// MÔ TẢ: Thư viện UI Components tái sử dụng cho toàn bộ ứng dụng.
//
// CÁC THÀNH PHẦN CHÍNH:
//   1. KeycapButton        → Nút bấm phong cách phím cơ (mechanical keyboard)
//   2. LingoHeader         → Thanh header hiển thị XP, Hearts, Streak, Settings
//   3. IDELoadingProgressBar → Thanh tiến trình gradient (kiểu IDE loading bar)
//   4. TerminalCodeBlock   → Khối code với syntax highlighting + cursor nhấp nháy
//   5. HeartStatusDialog   → Dialog hiển thị trạng thái mạng sống + đếm ngược hồi mạng
//   6. TypewriterText      → Hiệu ứng đánh máy (typewriter) cho text
//
// CÁC MODIFIER TÙY CHỈNH:
//   7. glassmorphism()     → Hiệu ứng kính mờ (frosted glass)
//   8. neonGlow()          → Hiệu ứng quầng sáng Neon (Dark) / Bóng đổ (Light)
//   9. shake()             → Hiệu ứng rung lắc khi trả lời sai
//
// HIỆU ỨNG PARTICLE:
//   10. MatrixConfetti      → Pháo giấy rơi (confetti) khi hoàn thành bài
// ============================================================================


/**
 * [KeycapButton] - Nút bấm phong cách phím cơ (Mechanical Keycap).
 *
 * Thiết kế 2 lớp:
 * - Lớp dưới (shadow): Bóng đổ tối tạo chiều sâu 3D.
 * - Lớp trên (keycap): Nút thật, dịch xuống 4dp khi bấm (hiệu ứng nhấn phím).
 *
 * Tương tác:
 * - Bấm → rung haptic + phát âm thanh click + animation spring.
 * - Disabled → mờ đi, không phản hồi.
 *
 * @param containerColor Màu nền nút (mặc định: CyberSurface)
 * @param accentColor Màu viền khi nhấn (mặc định: CyberPrimary)
 */
@Composable
fun KeycapButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CyberSurface,
    accentColor: Color = CyberPrimary,
    enabled: Boolean = true,
    testTag: String = "",
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    // Physical depression depth
    val translationY by animateDpAsState(
        targetValue = if (isPressed && enabled) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "depress"
    )
    
    val shadowHeight = 5.dp
    
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    
    Box(
        modifier = modifier
            .testTag(testTag)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                    SoundPlayer.playClick()
                    onClick()
                }
            )
            .height(IntrinsicSize.Min)
    ) {
        // 1. Bottom Shadow Layer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(top = shadowHeight)
                .offset(y = (-2).dp)
                .background(
                    if (enabled) KeycapShadow else CyberBlack.copy(alpha = 0.5f),
                    RoundedCornerShape(24.dp)
                )
        )
        
        // 2. Active Push Keycap Layer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = translationY)
                .padding(bottom = shadowHeight)
                .background(
                    if (enabled) containerColor else CyberSurfaceLight.copy(alpha = 0.5f),
                    RoundedCornerShape(24.dp)
                )
                .border(
                    BorderStroke(
                        2.dp, 
                        if (enabled) {
                            if (isPressed) accentColor else containerColor.copy(alpha = 0.5f)
                        } else CyberMuted.copy(alpha = 0.2f)
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(contentPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides (if (enabled) CyberText else CyberMuted)
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * [LingoHeader] - Thanh header chính hiển thị trên mọi màn hình.
 *
 * Hiển thị 5 capsule ngang hàng:
 * 1. Ngôn ngữ (🐍 PY / 💾 C) → bấm để đổi ngôn ngữ
 * 2. Mạng sống (❤️) → bấm vào Cửa hàng, nhấp nháy khi hearts < 3
 * 3. XP (✨) → bấm hiển thị dialog giải thích XP
 * 4. Streak (🔥) → bấm hiển thị dialog chuỗi ngày học
 * 5. Settings (⚙️) → bấm mở trang cài đặt
 *
 * Nền glassmorphism bo tròn 32dp, padding theo status bar.
 */
@Composable
fun LingoHeader(
    xp: Int,
    hearts: Int,
    streak: Int,
    currentLanguage: String,
    onLangClick: () -> Unit,
    onShopClick: () -> Unit,
    gems: Int = 100,
    modifier: Modifier = Modifier,
    onHeartClick: () -> Unit = onShopClick,
    onSettingsClick: () -> Unit = {}
) {
    var showStreakDialog by remember { mutableStateOf(false) }
    var showXpDialog by remember { mutableStateOf(false) }
    var showGemsDialog by remember { mutableStateOf(false) }

    // Pulse animation for low hearts (< 3)
    val infiniteTransition = rememberInfiniteTransition(label = "heartbeat")
    val heartbeatScale by if (hearts < 3) {
        infiniteTransition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .glassmorphism(shape = RoundedCornerShape(32.dp), borderAlpha = 0.3f, backgroundAlpha = 0.15f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Language selector button (Stylised like the IDE file switcher tab)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.15f)), RoundedCornerShape(50.dp))
                    .background(CyberText.copy(alpha = 0.06f))
                    .clickable { onLangClick() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (currentLanguage == "Python") "🐍 PY" else "💾 C",
                    color = if (currentLanguage == "Python") CyberPrimary else CyberSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = JetBrainsMonoFont
                )
            }

            // Heart Count Capsule
            Row(
                modifier = Modifier
                    .scale(heartbeatScale)
                    .clip(RoundedCornerShape(50.dp))
                    .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)), RoundedCornerShape(50.dp))
                    .background(CyberText.copy(alpha = 0.05f))
                    .clickable { onHeartClick() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "❤️",
                    fontSize = 11.sp
                )
                Text(
                    text = if (hearts >= 10) "MAX" else "$hearts/10",
                    color = if (hearts > 0) CyberAccent else CyberMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFont
                )
            }

            // Gems Currency Capsule (Kim Cương 💎)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .border(BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.3f)), RoundedCornerShape(50.dp))
                    .background(CyberPrimary.copy(alpha = 0.08f))
                    .clickable { showGemsDialog = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "💎",
                    fontSize = 11.sp
                )
                Text(
                    text = "$gems",
                    color = CyberPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFont
                )
            }

            // XP Score Capsule
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)), RoundedCornerShape(50.dp))
                    .background(CyberText.copy(alpha = 0.05f))
                    .clickable { showXpDialog = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "✨",
                    fontSize = 11.sp
                )
                Text(
                    text = "$xp XP",
                    color = CyberYellow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFont
                )
            }

            // Streak Fire Capsule
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)), RoundedCornerShape(50.dp))
                    .background(CyberText.copy(alpha = 0.05f))
                    .clickable { showStreakDialog = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "🔥",
                    fontSize = 11.sp
                )
                Text(
                    text = "${streak}D",
                    color = CyberYellow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFont
                )
            }
        }
    }

    if (showStreakDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showStreakDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = CyberYellow.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.5f, backgroundAlpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "🔥 CHUỖI HỌC TẬP (STREAK)",
                        color = CyberYellow,
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Bạn đang có chuỗi $streak ngày liên tiếp vào học! Hãy tiếp tục duy trì mỗi ngày để không bị mất ngọn lửa nhiệt huyết này nhé.",
                        color = CyberText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    KeycapButton(
                        onClick = { showStreakDialog = false },
                        containerColor = CyberYellow,
                        accentColor = CyberYellow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ĐÃ RÕ", color = CyberBlack, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    if (showXpDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showXpDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = CyberPrimary.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.5f, backgroundAlpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "✨ ĐIỂM KINH NGHIỆM",
                        color = CyberPrimary,
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Bạn đang có $xp XP. Điểm kinh nghiệm nhận được khi hoàn thành bài học hoặc ôn tập trong Sổ lỗi. XP dùng để nâng cấp độ học viên và xếp hạng toàn cầu trên Leaderboard!",
                        color = CyberText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    KeycapButton(
                        onClick = { showXpDialog = false },
                        containerColor = CyberPrimary,
                        accentColor = CyberPrimary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("TUYỆT VỜI", color = CyberBlack, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    if (showGemsDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showGemsDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = CyberPrimary.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.5f, backgroundAlpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "💎 KIM CƯƠNG (CYBER GEMS)",
                        color = CyberPrimary,
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Bạn đang sở hữu $gems Kim Cương! Kim Cương được dùng làm đơn vị tiền tệ để mua thêm Mạng sống hoặc mở Rương quà may mắn trong Cửa hàng mà KHÔNG làm ảnh hưởng đến điểm số hay thứ hạng XP của bạn.",
                        color = CyberText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showGemsDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberMuted)
                        ) {
                            Text("ĐÃ HIỂU", color = CyberText, fontFamily = JetBrainsMonoFont, fontSize = 12.sp)
                        }
                        KeycapButton(
                            onClick = {
                                showGemsDialog = false
                                onShopClick()
                            },
                            containerColor = CyberPrimary,
                            accentColor = CyberPrimary,
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text("VÀO SHOP 🛒", color = CyberBlack, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
 * [IDELoadingProgressBar] - Thanh tiến trình gradient phong cách IDE.
 *
 * @param progress Giá trị tiến trình từ 0.0f đến 1.0f.
 * Hiển thị thanh ngang gradient (Cyan → Blue) + phần trăm bên phải.
 */
@Composable
fun IDELoadingProgressBar(
    progress: Float, // 0.0f đến 1.0f
    modifier: Modifier = Modifier
) {
    val percentage = (progress * 100).toInt()
    
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Premium slim progress bar with horizontal gradient from cyan to blue
        Row(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .background(CyberSurfaceLight, RoundedCornerShape(50.dp))
                .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)), RoundedCornerShape(50.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(SystemProgressStart, SystemProgressEnd)
                        ),
                        shape = RoundedCornerShape(50.dp)
                    )
            )
        }
        
        Text(
            text = "$percentage%",
            color = CyberMuted,
            fontSize = 11.sp,
            fontFamily = JetBrainsMonoFont,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * [TerminalCodeBlock] - Khối hiển thị code với syntax highlighting.
 *
 * Giao diện mô phỏng cửa sổ Terminal/IDE:
 * - Header: 3 chấm đỏ/vàng/xanh (macOS style) + tên file + version.
 * - Body: Code được tô màu bởi CodeHighlighter + con trỏ nhấp nháy xanh.
 *
 * @param code Đoạn mã nguồn cần hiển thị.
 * @param language Ngôn ngữ ("Python" hoặc "C") - ảnh hưởng syntax highlighting.
 */
@Composable
fun TerminalCodeBlock(
    code: String,
    language: String = "Python",
    isEditable: Boolean = false,
    onCodeChange: ((String) -> Unit)? = null,
    onRunCode: (() -> Unit)? = null,
    isRunningCode: Boolean = false,
    output: String? = null,
    onCloseOutput: (() -> Unit)? = null,
    executionTimeMs: Long? = null,
    isSuccess: Boolean? = null,
    runButtonEnabled: Boolean = true,
    runButtonTooltip: String? = null,
    modifier: Modifier = Modifier
) {
    val highlightedText = remember(code, language) {
        CodeHighlighter.highlightCode(code, language)
    }
    
    // Blinking pixel cursor at the end (khi ở chế độ đọc)
    val infiniteTransition = rememberInfiniteTransition(label = "blinker")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )

    // Nhận diện Light Mode để bo viền nổi khối sắc sảo hơn
    val isLight = (CyberText.red * 0.299f + CyberText.green * 0.587f + CyberText.blue * 0.114f) < 0.5f
    val ideAccent = Color(0xFF00F0FF) // Cyan neon luôn rực rỡ trên nền tối của IDE
    val ideSuccess = Color(0xFF00E676)
    val ideError = Color(0xFFFF5252)
    val ideMuted = Color(0xFF94A3B8)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Nền Dark IDE chuẩn
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp, 
            if (isLight) Color(0xFF64748B).copy(alpha = 0.6f) else (if (isEditable) ideAccent.copy(alpha = 0.5f) else Color(0xFF334155))
        ) 
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // ── TOP HEADER BAR (Window controls + Lang badge + Run Button) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Nhóm nút macOS và tên file
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFFF5F56).copy(alpha = 0.8f), CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFFFBD2E).copy(alpha = 0.8f), CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF27C93F).copy(alpha = 0.8f), CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (language.lowercase() == "c") "main.c (C)" else "main.py (Python)",
                        color = if (isEditable) ideAccent else ideMuted,
                        fontSize = 11.sp,
                        fontWeight = if (isEditable) FontWeight.Bold else FontWeight.Normal,
                        fontFamily = JetBrainsMonoFont,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Nhóm Compiler info + Nút Chạy thử chuẩn hóa
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (language.lowercase() == "c") "GCC 13" else "Python 3.12",
                        color = ideMuted.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontFamily = JetBrainsMonoFont,
                        maxLines = 1,
                        softWrap = false
                    )

                    if (onRunCode != null) {
                        Button(
                            onClick = onRunCode,
                            enabled = runButtonEnabled && !isRunningCode,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (runButtonEnabled) ideAccent.copy(alpha = 0.22f) else Color(0xFF334155).copy(alpha = 0.35f),
                                disabledContainerColor = Color(0xFF1E293B)
                            ),
                            border = BorderStroke(
                                1.dp, 
                                if (runButtonEnabled) ideAccent else ideMuted.copy(alpha = 0.35f)
                            ),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            if (isRunningCode) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(10.dp),
                                    color = ideAccent,
                                    strokeWidth = 1.5.dp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Đang chạy...",
                                    fontSize = 9.sp,
                                    color = ideAccent,
                                    fontFamily = JetBrainsMonoFont,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            } else {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = "Run code",
                                    tint = if (runButtonEnabled) ideAccent else ideMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    runButtonTooltip ?: "Chạy thử",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (runButtonEnabled) ideAccent else ideMuted,
                                    fontFamily = JetBrainsMonoFont,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
            
            // ── CODE VIEW / EDIT AREA ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (isEditable && onCodeChange != null) {
                    // Chế độ gõ/sửa code trực tiếp trong Terminal IDE (Inline Interactive Code Editor)
                    BasicTextField(
                        value = code,
                        onValueChange = onCodeChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp),
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 13.sp,
                            color = Color(0xFFF8FAFC),
                            lineHeight = 18.sp
                        ),
                        cursorBrush = SolidColor(ideAccent),
                        decorationBox = { innerTextField ->
                            Box {
                                if (code.isEmpty()) {
                                    Text(
                                        text = if (language.lowercase() == "c") "// Gõ mã lệnh C của bạn tại đây (ví dụ: printf(\"Hello\");)..." else "# Gõ mã lệnh Python của bạn tại đây...",
                                        color = ideMuted.copy(alpha = 0.6f),
                                        fontSize = 12.sp,
                                        fontFamily = JetBrainsMonoFont
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                } else {
                    // Chế độ chỉ đọc hiển thị highlight cú pháp (dành cho trắc nghiệm)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = highlightedText,
                            color = Color(0xFFF8FAFC),
                            fontSize = 13.sp,
                            fontFamily = JetBrainsMonoFont,
                            lineHeight = 18.sp,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        
                        // The flashing cursor
                        Box(
                            modifier = Modifier
                                .padding(start = 2.dp, top = 2.dp)
                                .size(7.dp, 13.dp)
                                .background(ideAccent.copy(alpha = alpha))
                        )
                    }
                }
            }

            // ── INTEGRATED CONSOLE OUTPUT DRAWER ──
            // Tích hợp liền khối dưới chân code block, có nút đóng và giới hạn chiều cao
            if (!output.isNullOrBlank()) {
                HorizontalDivider(color = Color(0xFF334155), thickness = 1.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF090D16))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    // Thanh trạng thái Console
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(
                                        when (isSuccess) {
                                            true -> ideSuccess
                                            false -> ideError
                                            else -> ideAccent
                                        },
                                        CircleShape
                                    )
                            )
                            Text(
                                text = "TERMINAL OUTPUT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont,
                                color = when (isSuccess) {
                                    true -> ideSuccess
                                    false -> Color(0xFFFF7B72)
                                    else -> ideAccent
                                },
                                maxLines = 1,
                                softWrap = false
                            )
                            if (executionTimeMs != null && executionTimeMs > 0) {
                                Text(
                                    text = "⚡ ${executionTimeMs}ms",
                                    fontSize = 9.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    color = ideMuted,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        if (onCloseOutput != null) {
                            IconButton(
                                onClick = onCloseOutput,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Đóng Terminal Console",
                                    tint = ideMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Text nội dung output có thể cuộn, không choán hết màn hình
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 130.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = output,
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 11.sp,
                            color = if (isSuccess == false) Color(0xFFFF7B72) else Color(0xFFF1F5F9),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * [HeartStatusDialog] - Dialog hiển thị trạng thái mạng sống chi tiết.
 *
 * Hiển thị:
 * - 10 trái tim (❤️ còn sống, 🖤 đã mất)
 * - Đếm ngược thời gian hồi mạng tiếp theo (cập nhật mỗi giây)
 * - Nút "VÀO CỬA HÀNG" và "ĐÓNG"
 *
 * @param lastHeartLostTimeMillis Mốc thời gian cuối bị mất mạng (dùng để tính đếm ngược)
 */
@Composable
fun HeartStatusDialog(
    hearts: Int,
    lastHeartLostTimeMillis: Long,
    onDismiss: () -> Unit,
    onShopClick: () -> Unit
) {
    var timeLeftString by remember { mutableStateOf("") }
    
    // Ticker chạy mỗi giây để cập nhật thời gian đếm ngược
    if (hearts < 10 && lastHeartLostTimeMillis > 0L) {
        LaunchedEffect(key1 = lastHeartLostTimeMillis) {
            while (true) {
                val now = System.currentTimeMillis()
                val elapsed = now - lastHeartLostTimeMillis
                val recoveryInterval = 10 * 60 * 1000L // 10 phút
                
                if (elapsed < 0) {
                    timeLeftString = "10:00"
                } else {
                    val remainingInCurrentInterval = elapsed % recoveryInterval
                    val timeLeftToNextHeart = recoveryInterval - remainingInCurrentInterval
                    
                    val secondsTotal = timeLeftToNextHeart / 1000
                    val minutes = secondsTotal / 60
                    val seconds = secondsTotal % 60
                    timeLeftString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                }
                delay(1000)
            }
        }
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neonGlow(color = CyberAccent.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.5f, backgroundAlpha = 0.5f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "TRẠNG THÁI SINH LỰC",
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CyberAccent
                )

                // Hiển thị số mạng sống dưới dạng các trái tim
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(10) { index ->
                        Text(
                            text = if (index < hearts) "❤️" else "🖤",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(horizontal = 1.dp)
                        )
                    }
                }
                
                Text(
                    text = "Mạng sống hiện tại: $hearts/10",
                    color = CyberText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                if (hearts < 10) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberSurfaceLight),
                        border = BorderStroke(1.dp, CyberAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                      ) {
                          Column(
                              modifier = Modifier.padding(12.dp),
                              horizontalAlignment = Alignment.CenterHorizontally
                          ) {
                              Text(
                                  text = "HỒI PHỤC TIM TIẾP THEO SAU",
                                  color = CyberMuted,
                                  fontSize = 10.sp,
                                  fontFamily = JetBrainsMonoFont,
                                  fontWeight = FontWeight.Bold
                              )
                              Spacer(modifier = Modifier.height(4.dp))
                              Text(
                                  text = timeLeftString,
                                  color = CyberAccent,
                                  fontSize = 24.sp,
                                  fontWeight = FontWeight.Bold,
                                  fontFamily = JetBrainsMonoFont
                              )
                          }
                      }
                  } else {
                      Text(
                          text = "Sinh lực của bạn đã đạt mức tối đa. Sẵn sàng cho mọi thử thách! 🚀",
                          color = CyberMuted,
                          fontSize = 12.sp,
                          textAlign = TextAlign.Center
                      )
                  }

                Spacer(modifier = Modifier.height(8.dp))
                
                // Nút Shop
                KeycapButton(
                    onClick = {
                        onShopClick()
                        onDismiss()
                    },
                    containerColor = CyberYellow,
                    accentColor = CyberYellow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "VÀO CỬA HÀNG",
                        color = CyberBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Nút Đóng
                KeycapButton(
                    onClick = onDismiss,
                    containerColor = CyberAccent,
                    accentColor = CyberAccent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ĐÓNG", color = CyberBlack, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}

// ══════════════════════════════════════════
// HIỆU ỨNG ĐÁNH MÁY (Typewriter Effect)
// ══════════════════════════════════════════
/**
 * [TypewriterText] - Text với hiệu ứng đánh máy từng ký tự.
 *
 * Mỗi ký tự xuất hiện tuần tự với delay [delayPerChar] ms, tạo cảm giác
 * đang gõ code trong terminal. Mặc định 15ms/ký tự (tốc độ nhanh).
 */
@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = CyberText,
    fontSize: TextUnit = 12.sp,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    delayPerChar: Long = 15L
) {
    var displayedText by remember { mutableStateOf("") }
    
    LaunchedEffect(text) {
        displayedText = ""
        for (i in text.indices) {
            displayedText += text[i]
            delay(delayPerChar)
        }
    }
    
    Text(
        text = displayedText,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        lineHeight = lineHeight,
        textAlign = textAlign
    )
}

// ══════════════════════════════════════════
// MODIFIER TÙY CHỈNH (Custom Modifiers)
// ══════════════════════════════════════════
/**
 * Hiệu ứng Glassmorphism (kính mờ) - tạo nền bán trong suốt + viền gradient.
 * Phong cách thiết kế UI hiện đại, tạo chiều sâu cho các card/panel.
 */
fun Modifier.glassmorphism(
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    borderAlpha: Float = 0.2f,
    backgroundAlpha: Float = 0.15f
): Modifier = composed {
    val glassBgColor = com.example.ui.theme.CyberSurface
    val glassBorderColor = com.example.ui.theme.CyberText

    this
        .clip(shape)
        .background(
            androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(
                    glassBgColor.copy(alpha = backgroundAlpha * 3),
                    glassBgColor.copy(alpha = backgroundAlpha * 1.5f)
                )
            )
        )
        .border(
            width = 1.dp,
            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(
                    glassBorderColor.copy(alpha = borderAlpha),
                    glassBorderColor.copy(alpha = 0f)
                )
            ),
            shape = shape
        )
}

/**
 * Hiệu ứng quầng sáng Neon (Dark Mode) hoặc Bóng đổ mờ (Light Mode).
 * - Dark: 3 lớp border với alpha giảm dần tạo hiệu ứng glow.
 * - Light: Drop shadow + viền mỏng tạo hiệu ứng nổi.
 */
fun Modifier.neonGlow(
    color: Color,
    radius: androidx.compose.ui.unit.Dp = 16.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp)
): Modifier = composed {
    if (color == Color.Transparent || color.alpha == 0f) {
        return@composed this
    }
    
    val isDark = CyberBlack == Color(0xFF0A0B0D)
    
    if (isDark) {
        // Dark Mode: Hiệu ứng quầng sáng Neon Glow
        this
            .border(width = 6.dp, color = color.copy(alpha = 0.05f), shape = shape)
            .border(width = 3.dp, color = color.copy(alpha = 0.15f), shape = shape)
            .border(width = 1.dp, color = color.copy(alpha = 0.4f), shape = shape)
    } else {
        // Light Mode: Hiệu ứng bóng đổ mờ (Soft Drop Shadow) kết hợp viền mỏng
        this
            .shadow(
                elevation = 16.dp, 
                shape = shape, 
                clip = false,
                ambientColor = color.copy(alpha = 0.5f), 
                spotColor = color
            )
            .border(width = 1.dp, color = color.copy(alpha = 0.2f), shape = shape)
    }
}
/**
 * Hiệu ứng rung lắc ngang (shake) khi trả lời sai.
 * Lắc 6 lần sang trái/phải (±15px) trong ~350ms.
 */
fun Modifier.shake(isShaking: Boolean): Modifier = composed {
    val translationX = remember { Animatable(0f) }

    LaunchedEffect(isShaking) {
        if (isShaking) {
            for (i in 0..5) {
                translationX.animateTo(
                    targetValue = if (i % 2 == 0) 15f else -15f,
                    animationSpec = tween(durationMillis = 50, easing = LinearEasing)
                )
            }
            translationX.animateTo(0f, animationSpec = tween(durationMillis = 50))
        }
    }
    
    this.graphicsLayer {
        this.translationX = translationX.value
    }
}

// ══════════════════════════════════════════
// HIỆU ỨNG HẠT (Particle Effects)
// ══════════════════════════════════════════

/**
 * [MatrixConfetti] - Hiệu ứng pháo giấy rơi (Confetti rain).
 *
 * 120 mảnh giấy hình chữ nhật rơi từ trên xuống với:
 * - Dao động ngang (oscillation) mô phỏng gió.
 * - Xoay ngẫu nhiên (rotation) mô phỏng mảnh giấy lật.
 * - 5 màu Neon (Primary, Secondary, Pink, Yellow, Accent).
 *
 * Dùng Canvas API + withFrameNanos cho animation 60fps mượt mà.
 * Hiển thị trên LessonFinishedScreen khi hoàn thành bài.
 */
@Composable
fun MatrixConfetti(modifier: Modifier = Modifier) {
    var ticks by remember { mutableStateOf(0f) }
    
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { time ->
                ticks = time / 10000000f
            }
        }
    }

    val colors = listOf(CyberPrimary, CyberSecondary, CyberPink, CyberYellow, CyberAccent)

    val particles = remember {
        List(120) { 
            object {
                val x = Math.random().toFloat()
                val speedY = (Math.random() * 1.5f + 1f).toFloat() // Rơi chậm nhẹ nhàng
                val size = (Math.random() * 10f + 6f).toFloat() // Kích thước mảnh giấy
                val offset = (Math.random() * 2000f).toFloat()
                val color = colors[(Math.random() * colors.size).toInt()]
                val oscillationSpeed = (Math.random() * 30f + 20f).toFloat() // Tốc độ gió lắc
                val oscillationRange = (Math.random() * 40f + 10f).toFloat() // Biên độ gió
                val rotationSpeed = (Math.random() * 5f - 2.5f).toFloat() // Tốc độ xoay mảnh giấy
            }
        }
    }

    androidx.compose.foundation.Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        
        particles.forEach { p ->
            val curY = ((ticks * p.speedY + p.offset) % h)
            val curX = p.x * w + Math.sin((ticks / p.oscillationSpeed + p.offset).toDouble()).toFloat() * p.oscillationRange
            
            withTransform({
                translate(left = curX, top = curY)
                rotate(degrees = ticks * p.rotationSpeed)
            }) {
                drawRect(
                    color = p.color.copy(alpha = 0.8f),
                    size = androidx.compose.ui.geometry.Size(p.size, p.size * 1.6f) // Hình chữ nhật pháo giấy
                )
            }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║        11. CompetencyRadarChart (Biểu đồ Năng lực Học tập 5 trục)    ║
// ╚══════════════════════════════════════════════════════════════════════╝
/**
 * [CompetencyRadarChart] - Biểu đồ mạng nhện đánh giá 5 trục năng lực lập trình:
 * 1. Cú pháp & Kiểu dữ liệu (Syntax)
 * 2. Cấu trúc Rẽ nhánh (Conditionals)
 * 3. Vòng lặp & Luồng (Loops)
 * 4. Mảng & Cấu trúc dữ liệu (Arrays)
 * 5. Hàm & Đóng gói (Functions)
 *
 * Vẽ bằng Jetpack Compose Canvas thuần túy kết hợp Android Native Canvas cho text labels.
 */
@Composable
fun CompetencyRadarChart(
    competency: UserCompetency,
    modifier: Modifier = Modifier
) {
    val labels = remember(competency) {
        listOf(
            "Cú pháp" to competency.syntaxScore,
            "Rẽ nhánh" to competency.conditionalsScore,
            "Vòng lặp" to competency.loopsScore,
            "Mảng" to competency.dataStructuresScore,
            "Hàm" to competency.functionsScore
        )
    }

    // Animation chuyển động từ tâm nở ra
    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(competency) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val primaryColor = CyberPrimary
    val secondaryColor = CyberSecondary
    val textColor = CyberText
    // Nhận biết Light Mode: khi textColor là màu sẫm (luminance < 0.5f)
    val isLightMode = (textColor.red * 0.299f + textColor.green * 0.587f + textColor.blue * 0.114f) < 0.5f
    // Ở Light Mode dùng màu Slate 600 rõ nét, Dark Mode dùng Slate 700
    val gridColor = if (isLightMode) Color(0xFF64748B) else Color(0xFF334155)

    androidx.compose.foundation.Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val maxRadius = (minOf(size.width, size.height) / 2f) - 38.dp.toPx()

        val sides = 5
        val angleStep = (2 * Math.PI / sides).toFloat()
        val startAngle = (-Math.PI / 2).toFloat() // Đỉnh đầu tiên hướng thẳng lên 12h

        // 1. Vẽ các vòng lưới đa giác đồng tâm (25%, 50%, 75%, 100%)
        val levels = listOf(0.25f, 0.5f, 0.75f, 1.0f)
        levels.forEach { level ->
            val levelRadius = maxRadius * level
            val gridPath = androidx.compose.ui.graphics.Path()
            for (i in 0 until sides) {
                val angle = startAngle + i * angleStep
                val x = centerX + levelRadius * kotlin.math.cos(angle)
                val y = centerY + levelRadius * kotlin.math.sin(angle)
                if (i == 0) gridPath.moveTo(x, y) else gridPath.lineTo(x, y)
            }
            gridPath.close()
            drawPath(
                path = gridPath,
                color = gridColor.copy(alpha = if (level == 1.0f) (if (isLightMode) 0.85f else 0.65f) else (if (isLightMode) 0.45f else 0.3f)),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = if (level == 1.0f) 1.5.dp.toPx() else 1.dp.toPx()
                )
            )
        }

        // 2. Vẽ các trục nan hoa từ tâm ra 5 đỉnh
        for (i in 0 until sides) {
            val angle = startAngle + i * angleStep
            val endX = centerX + maxRadius * kotlin.math.cos(angle)
            val endY = centerY + maxRadius * kotlin.math.sin(angle)
            drawLine(
                color = gridColor.copy(alpha = if (isLightMode) 0.6f else 0.45f),
                start = androidx.compose.ui.geometry.Offset(centerX, centerY),
                end = androidx.compose.ui.geometry.Offset(endX, endY),
                strokeWidth = 1.dp.toPx()
            )
        }

        // 3. Vẽ vùng đa giác năng lực người dùng (Filled Area)
        val dataPath = androidx.compose.ui.graphics.Path()
        val dataPoints = mutableListOf<androidx.compose.ui.geometry.Offset>()

        for (i in 0 until sides) {
            val angle = startAngle + i * angleStep
            val rawScore = labels[i].second
            val normalizedScore = (rawScore / 100f).coerceIn(0.12f, 1.0f) * animatedProgress.value
            val r = maxRadius * normalizedScore
            val px = centerX + r * kotlin.math.cos(angle)
            val py = centerY + r * kotlin.math.sin(angle)
            val point = androidx.compose.ui.geometry.Offset(px, py)
            dataPoints.add(point)

            if (i == 0) dataPath.moveTo(px, py) else dataPath.lineTo(px, py)
        }
        dataPath.close()

        // Tô màu nền đa giác dạng radial gradient: ở Light Mode dùng tông màu tím thanh tao
        drawPath(
            path = dataPath,
            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                colors = if (isLightMode) {
                    listOf(
                        primaryColor.copy(alpha = 0.28f),
                        primaryColor.copy(alpha = 0.08f)
                    )
                } else {
                    listOf(
                        primaryColor.copy(alpha = 0.45f),
                        secondaryColor.copy(alpha = 0.18f)
                    )
                },
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                radius = maxRadius
            )
        )

        // Viền neon/đậm rực rỡ
        drawPath(
            path = dataPath,
            color = primaryColor,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 2.5.dp.toPx()
            )
        )

        // 4. Vẽ các chấm tròn tại 5 đỉnh dữ liệu
        dataPoints.forEach { pt ->
            // Quầng sáng mờ
            drawCircle(
                color = primaryColor.copy(alpha = 0.35f),
                radius = 6.dp.toPx(),
                center = pt
            )
            // Điểm tròn chính
            drawCircle(
                color = primaryColor,
                radius = 3.5.dp.toPx(),
                center = pt
            )
            // Tâm trắng
            drawCircle(
                color = Color.White,
                radius = 1.5.dp.toPx(),
                center = pt
            )
        }

        // 5. Vẽ nhãn văn bản tại 5 góc
        val textPaint = android.graphics.Paint().apply {
            color = if (isLightMode) android.graphics.Color.parseColor("#0F172A") else textColor.toArgb()
            textSize = 10.5.sp.toPx()
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }

        val scorePaint = android.graphics.Paint().apply {
            color = primaryColor.toArgb()
            textSize = 9.5.sp.toPx()
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }

        for (i in 0 until sides) {
            val angle = startAngle + i * angleStep
            val labelRadius = maxRadius + 20.dp.toPx()
            val lx = centerX + labelRadius * kotlin.math.cos(angle)
            val ly = centerY + labelRadius * kotlin.math.sin(angle)

            val name = labels[i].first
            val scoreText = "${labels[i].second.toInt()}%"

            // Tùy theo vị trí đỉnh để bố trí chữ không bị đè vào đa giác
            when (i) {
                0 -> {
                    // Đỉnh 12h: nhãn ở trên, điểm ở dưới
                    drawContext.canvas.nativeCanvas.drawText(name, lx, ly - 5.dp.toPx(), textPaint)
                    drawContext.canvas.nativeCanvas.drawText(scoreText, lx, ly + 8.dp.toPx(), scorePaint)
                }
                2, 3 -> {
                    // Đỉnh 5h và 7h (dưới đáy): nhãn đẩy xuống nhẹ để tách bạch
                    drawContext.canvas.nativeCanvas.drawText(name, lx, ly + 4.dp.toPx(), textPaint)
                    drawContext.canvas.nativeCanvas.drawText(scoreText, lx, ly + 16.dp.toPx(), scorePaint)
                }
                else -> {
                    // Đỉnh 2h và 10h (hai bên hông)
                    drawContext.canvas.nativeCanvas.drawText(name, lx, ly - 2.dp.toPx(), textPaint)
                    drawContext.canvas.nativeCanvas.drawText(scoreText, lx, ly + 10.dp.toPx(), scorePaint)
                }
            }
        }
    }
}

/**
 * [CompetencyMetricBar] - Thanh tiến trình mini hiển thị chi tiết điểm số từng kỹ năng.
 */
@Composable
fun CompetencyMetricBar(
    name: String,
    score: Float,
    accentColor: Color = CyberPrimary
) {
    val isLightMode = (CyberText.red * 0.299f + CyberText.green * 0.587f + CyberText.blue * 0.114f) < 0.5f

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = JetBrainsMonoFont,
                color = CyberText,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "${score.toInt()}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMonoFont,
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (isLightMode) Color(0xFFE2E8F0) else CyberSurfaceLight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (score / 100f).coerceIn(0.05f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(accentColor.copy(alpha = 0.6f), accentColor)
                        )
                    )
            )
        }
    }
}

// ============================================================================
// RUNNING MASCOT LOADER (Hoạt ảnh linh vật chạy từ 15 khung hình Frame-by-Frame)
// ============================================================================

val MASCOT_RUN_FRAMES = listOf(
    R.drawable.mascot_run_01,
    R.drawable.mascot_run_02,
    R.drawable.mascot_run_03,
    R.drawable.mascot_run_04,
    R.drawable.mascot_run_05,
    R.drawable.mascot_run_06,
    R.drawable.mascot_run_07,
    R.drawable.mascot_run_08,
    R.drawable.mascot_run_09,
    R.drawable.mascot_run_10,
    R.drawable.mascot_run_11,
    R.drawable.mascot_run_12,
    R.drawable.mascot_run_13,
    R.drawable.mascot_run_14,
    R.drawable.mascot_run_15,
)

/**
 * Hoạt ảnh linh vật chạy mượt mà từ chuỗi 15 Frame liên tiếp
 */
@Composable
fun RunningMascotAnimation(
    modifier: Modifier = Modifier,
    frameDurationMs: Long = 75L,
    size: Dp = 100.dp
) {
    var frameIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(frameDurationMs)
            frameIndex = (frameIndex + 1) % MASCOT_RUN_FRAMES.size
        }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = MASCOT_RUN_FRAMES[frameIndex]),
            contentDescription = "Running Mascot",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

/**
 * Trình hiển thị Loading sinh động kết hợp chú mèo đang chạy nước rút
 */
@Composable
fun RunningMascotLoader(
    text: String = "LingoBot đang tăng tốc xử lý...",
    modifier: Modifier = Modifier,
    subText: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RunningMascotAnimation(size = 110.dp, frameDurationMs = 70L)
        Text(
            text = text,
            color = CyberYellow,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFont,
            textAlign = TextAlign.Center
        )
        if (subText != null) {
            Text(
                text = subText,
                color = CyberMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
    }
}
