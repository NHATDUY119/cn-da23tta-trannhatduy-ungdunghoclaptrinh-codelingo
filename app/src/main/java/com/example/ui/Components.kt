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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.example.data.repository.UserProgressRepository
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
//   1. FriendlyButton      → Nút bo tròn, giữ phản hồi rung và âm thanh
//   2. LingoHeader         → Thanh header hiển thị XP, Hearts, Streak, Settings
//   3. IDELoadingProgressBar → Thanh tiến trình gradient (kiểu IDE loading bar)
//   4. TerminalCodeBlock   → Khối code với syntax highlighting + cursor nhấp nháy
//   5. HeartStatusDialog   → Dialog hiển thị trạng thái mạng sống + đếm ngược hồi mạng
//   6. TypewriterText      → Hiệu ứng đánh máy (typewriter) cho text
//
// CÁC MODIFIER TÙY CHỈNH:
//   7. glassmorphism()     → Nền thẻ đặc với viền nhẹ
//   8. neonGlow()          → Bóng đổ nhẹ cho thẻ
//   9. shake()             → Hiệu ứng rung lắc khi trả lời sai
//
// HIỆU ỨNG PARTICLE:
//   10. MatrixConfetti      → Pháo giấy rơi (confetti) khi hoàn thành bài
// ============================================================================


/**
 * Nút bo tròn dùng chung, vùng bấm tối thiểu 52dp.
 * Giữ phản hồi rung và âm thanh khi bấm; không gọi callback khi disabled.
 *
 * @param containerColor Màu nền nút (mặc định: CyberSurface)
 * @param accentColor Màu viền (mặc định: CyberPrimary)
 */
@Composable
fun FriendlyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CyberSurface,
    accentColor: Color = CyberPrimary,
    enabled: Boolean = true,
    testTag: String = "",
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val contentColor = when (containerColor) {
        NavyHeroBg, StatusSuccess, StatusError, CyberSecondary, CyberAccent -> Color.White
        CyberPrimary -> if (IsDarkTheme) CyberBlack else Color.White
        CyberYellow -> CyberBlack
        else -> CyberText
    }
    val preserveColorOnDisable = containerColor == StatusSuccessBg || containerColor == StatusErrorBg
    Button(
        onClick = {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
            SoundPlayer.playClick()
            onClick()
        },
        modifier = modifier.heightIn(min = 52.dp).testTag(testTag),
        enabled = enabled,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            if (preserveColorOnDisable) 1.5.dp else 1.dp,
            if (preserveColorOnDisable) accentColor else accentColor.copy(alpha = if (enabled) 0.3f else 0.12f)
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor, contentColor = contentColor,
            disabledContainerColor = if (preserveColorOnDisable) containerColor else CyberSurfaceLight,
            disabledContentColor = if (preserveColorOnDisable) CyberText else CyberMuted
        ),
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * [LingoHeader] - Thanh header chính hiển thị trên mọi màn hình.
 *
 * Hàng đầu chứa tên ứng dụng, ngôn ngữ và Cài đặt.
 * Bốn chỉ số nằm trong một thẻ; chuyển thành hai cột khi chữ hoặc số lớn.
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to CyberBlack.copy(alpha = 0.88f),
                    0.58f to CyberBlack.copy(alpha = 0.42f),
                    1.0f to Color.Transparent
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val fontScale = LocalDensity.current.fontScale
        // Hàng 1: Tiêu đề gọn + Chọn ngôn ngữ + Cài đặt (chiều cao ~34dp thay vì 48dp)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (fontScale <= 1.15f) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(CyberSecondary, CircleShape)
                    )
                }
                Text(
                    "CodeLingo",
                    fontSize = 18.sp,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberText,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(IceBlueContainer.copy(alpha = 0.94f))
                    .clickable(onClick = onLangClick)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageLogo(language = currentLanguage, size = 16.dp)
                Spacer(Modifier.width(5.dp))
                Text(
                    currentLanguage,
                    fontSize = 12.sp,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberPrimary,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    Icons.Default.ExpandMore,
                    contentDescription = "Đổi ngôn ngữ",
                    tint = CyberPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(CyberSurface.copy(alpha = 0.94f))
                    .border(1.dp, CyberSurfaceLight, CircleShape)
                    .clickable(onClick = onSettingsClick)
                    .semantics { contentDescription = "Cài đặt" },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = CyberText, modifier = Modifier.size(16.dp))
            }
        }

        // Hàng 2: Thanh chỉ số mỏng gọn trên 1 dải (Slim Inline Stat Bar ~32dp)
        Surface(
            color = CyberSurface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CyberSurfaceLight),
            shadowElevation = 2.dp
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)) {
                val useTwoColumns = maxWidth < 290.dp || fontScale > 1.2f || maxOf(gems, xp, streak) >= 100000
                if (useTwoColumns) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HeaderStatChip("$hearts/10", Icons.Default.Favorite, CyberAccent, "Tim: $hearts/10", Modifier.weight(1f), onHeartClick)
                            HeaderStatDivider()
                            HeaderStatChip("$streak", Icons.Default.LocalFireDepartment, CyberYellow, "$streak ngày", Modifier.weight(1f)) { showStreakDialog = true }
                        }
                        HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HeaderStatChip("$gems", Icons.Default.Diamond, CyberSecondary, "$gems Gems", Modifier.weight(1f)) { showGemsDialog = true }
                            HeaderStatDivider()
                            HeaderStatChip("$xp", Icons.Default.Bolt, CyberPrimary, "$xp XP", Modifier.weight(1f)) { showXpDialog = true }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HeaderStatChip("$hearts/10", Icons.Default.Favorite, CyberAccent, "Tim: $hearts/10", Modifier.weight(1f), onHeartClick)
                        HeaderStatDivider()
                        HeaderStatChip("$streak", Icons.Default.LocalFireDepartment, CyberYellow, "$streak ngày", Modifier.weight(1f)) { showStreakDialog = true }
                        HeaderStatDivider()
                        HeaderStatChip("$gems", Icons.Default.Diamond, CyberSecondary, "$gems Gems", Modifier.weight(1f)) { showGemsDialog = true }
                        HeaderStatDivider()
                        HeaderStatChip("$xp", Icons.Default.Bolt, CyberPrimary, "$xp XP", Modifier.weight(1f)) { showXpDialog = true }
                    }
                }
            }
        }
    }

    if (showStreakDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showStreakDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceLight),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SoftIconBox(
                        icon = Icons.Default.LocalFireDepartment,
                        iconTint = CyberYellow,
                        containerColor = IceBlueContainer,
                        size = 56.dp,
                        cornerRadius = 18.dp
                    )
                    Text(
                        text = "Chuỗi học tập (Streak)",
                        color = CyberText,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = IceBlueContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Bạn đang duy trì $streak ngày học liên tiếp. Hoàn thành ít nhất 1 bài mỗi ngày để giữ vững chuỗi Streak!",
                            color = CyberText,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    FriendlyButton(
                        onClick = { showStreakDialog = false },
                        containerColor = NavyHeroBg,
                        accentColor = NavyHeroBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Đã hiểu", color = NavyHeroText, fontFamily = AppFont, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }
    }

    if (showXpDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showXpDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceLight),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SoftIconBox(
                        icon = Icons.Default.Bolt,
                        iconTint = CyberPrimary,
                        containerColor = IceBlueContainer,
                        size = 56.dp,
                        cornerRadius = 18.dp
                    )
                    Text(
                        text = "Điểm kinh nghiệm (XP)",
                        color = CyberText,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = IceBlueContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Bạn đang có $xp XP. Nhận thêm XP khi hoàn thành bài học hoặc sửa câu sai trong Sổ lỗi để thăng hạng trên Bảng xếp hạng.",
                            color = CyberText,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    FriendlyButton(
                        onClick = { showXpDialog = false },
                        containerColor = NavyHeroBg,
                        accentColor = NavyHeroBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Đóng", color = NavyHeroText, fontFamily = AppFont, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                }
            }
        }
    }

    if (showGemsDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showGemsDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceLight),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SoftIconBox(
                        icon = Icons.Default.Diamond,
                        iconTint = CyberSecondary,
                        containerColor = IceBlueContainer,
                        size = 56.dp,
                        cornerRadius = 18.dp
                    )
                    Text(
                        text = "Ví Kim cương (Gems)",
                        color = CyberText,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = IceBlueContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Bạn đang sở hữu $gems Gems. Dùng Gems để hồi tim, mua Đóng băng Streak hoặc mở Rương may mắn trong Cửa hàng.",
                            color = CyberText,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showGemsDialog = false },
                            modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, CyberSurfaceLight)
                        ) {
                            Text("Đóng", color = CyberText, fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        FriendlyButton(
                            onClick = {
                                showGemsDialog = false
                                onShopClick()
                            },
                            containerColor = NavyHeroBg,
                            accentColor = NavyHeroBg,
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text("VÀO SHOP 🛒", color = NavyHeroText, fontFamily = AppFont, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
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
            fontSize = 12.sp,
            fontFamily = AppFont,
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
    val darkTheme = IsDarkTheme
    val highlightedText = remember(code, language, darkTheme) {
        CodeHighlighter.highlightCode(code, language, darkTheme)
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
    val ideAccent = CyberPrimary
    val ideSuccess = CyberPrimary
    val ideError = CyberAccent
    val ideMuted = CodeMuted

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CodeBackground),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            1.dp, 
            if (isEditable) ideAccent.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
        ) 
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // ── TOP HEADER BAR (Window controls + Lang badge + Run Button) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CodeToolbar)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Nhóm nút macOS và tên file
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {



                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (language.lowercase() == "c") "main.c" else "main.py",
                        color = if (isEditable) ideAccent else ideMuted,
                        fontSize = 12.sp,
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

                    if (onRunCode != null) {
                        Button(
                            onClick = onRunCode,
                            enabled = runButtonEnabled && !isRunningCode,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (runButtonEnabled) NavyHeroBg else CyberSurface,
                                contentColor = if (runButtonEnabled) NavyHeroText else ideMuted,
                                disabledContainerColor = CyberSurface.copy(alpha = 0.6f),
                                disabledContentColor = ideMuted
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            if (isRunningCode) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    color = NavyHeroText,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Đang chạy...",
                                    fontSize = 12.sp,
                                    color = NavyHeroText,
                                    fontFamily = JetBrainsMonoFont,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            } else {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = "Run code",
                                    tint = if (runButtonEnabled) NavyHeroText else ideMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Chạy code",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (runButtonEnabled) NavyHeroText else ideMuted,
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
                            fontSize = 14.sp,
                            color = CodeForeground,
                            lineHeight = 20.sp
                        ),
                        cursorBrush = SolidColor(ideAccent),
                        decorationBox = { innerTextField ->
                            Box {
                                if (code.isEmpty()) {
                                    Text(
                                        text = if (language.lowercase() == "c") "// Gõ mã lệnh C của bạn tại đây (ví dụ: printf(\"Hello\");)..." else "# Gõ mã lệnh Python của bạn tại đây...",
                                        color = ideMuted.copy(alpha = 0.6f),
                                        fontSize = 14.sp,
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
                            color = CodeForeground,
                            fontSize = 14.sp,
                            fontFamily = JetBrainsMonoFont,
                            lineHeight = 20.sp,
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
                HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CodeBackground)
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
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont,
                                color = when (isSuccess) {
                                    true -> ideSuccess
                                    false -> CyberAccent
                                    else -> ideAccent
                                },
                                maxLines = 1,
                                softWrap = false
                            )
                            if (executionTimeMs != null && executionTimeMs > 0) {
                                Text(
                                    text = "⚡ ${executionTimeMs}ms",
                                    fontSize = 12.sp,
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
                            fontSize = 12.sp,
                            color = if (isSuccess == false) CyberAccent else CodeForeground,
                            lineHeight = 20.sp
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
    onShopClick: () -> Unit,
    onCheckRecover: () -> Unit = {}
) {
    var timeLeftString by remember { mutableStateOf("10:00") }

    // Ticker chạy mỗi giây để cập nhật thời gian đếm ngược (1 tim / 10 phút)
    LaunchedEffect(hearts, lastHeartLostTimeMillis) {
        if (hearts >= UserProgressRepository.MAX_HEARTS) return@LaunchedEffect
        onCheckRecover()
        while (true) {
            val now = System.currentTimeMillis()
            timeLeftString = UserProgressRepository.formatHeartRecoveryCountdown(
                hearts = hearts,
                lastHeartLostTimeMillis = lastHeartLostTimeMillis,
                nowMillis = now
            )
            if (lastHeartLostTimeMillis > 0L && now - lastHeartLostTimeMillis >= UserProgressRepository.HEART_RECOVERY_INTERVAL_MS) {
                onCheckRecover()
            }
            delay(1000)
        }
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SoftIconBox(
                    icon = Icons.Default.Favorite,
                    iconTint = StatusError,
                    containerColor = StatusErrorBg,
                    size = 56.dp,
                    cornerRadius = 18.dp
                )
                Text(
                    text = "Trạng thái Tim ($hearts/10)",
                    fontFamily = AppFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = CyberText
                )

                // Hiển thị 10 trái tim bằng Vector Icon sắc nét
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = IceBlueContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(10) { index ->
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = if (index < hearts) StatusError else CyberMuted.copy(alpha = 0.28f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (hearts < 10) {
                    Surface(
                        color = StatusErrorBg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, StatusError.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "HỒI TIM TIẾP THEO SAU",
                                color = StatusErrorText,
                                fontSize = 12.sp,
                                fontFamily = AppFont,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = timeLeftString.ifEmpty { "10:00" },
                                color = StatusError,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = AppFont
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tự động hồi +1 tim mỗi 10 phút (tối đa 10)",
                                color = CyberMuted,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Bạn đang có đủ 10/10 tim. Sẵn sàng chinh phục bài học tiếp theo!",
                        color = CyberMuted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CyberSurfaceLight)
                    ) {
                        Text("Đóng", color = CyberText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    FriendlyButton(
                        onClick = {
                            onShopClick()
                            onDismiss()
                        },
                        containerColor = NavyHeroBg,
                        accentColor = NavyHeroBg,
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(
                            text = "Vào cửa hàng",
                            color = NavyHeroText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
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
 * Thẻ nền đặc, bo tròn và viền nhẹ. Giữ tên API để tương thích màn hình cũ.
 */
fun Modifier.glassmorphism(
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    borderAlpha: Float = 0.2f,
    backgroundAlpha: Float = 0.15f
): Modifier = composed {
    // Giữ API cho các màn hình cũ, dùng thẻ đặc để nội dung dễ đọc.
    this
        .clip(shape)
        .background(CyberSurface)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
}

/**
 * Bóng đổ nhẹ thay cho quầng neon. Giữ tên API để tương thích màn hình cũ.
 */
fun Modifier.neonGlow(
    color: Color,
    radius: androidx.compose.ui.unit.Dp = 16.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp)
): Modifier = composed {
    if (color == Color.Transparent || color.alpha == 0f) {
        return@composed this
    }
    
    this.shadow(
        elevation = 2.dp, shape = shape, clip = false,
        ambientColor = KeycapShadow, spotColor = KeycapShadow
    )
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
    val gridColor = if (isLightMode) Color(0xFF64748B) else CyberSurfaceLight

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
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }

        val scorePaint = android.graphics.Paint().apply {
            color = primaryColor.toArgb()
            textSize = 9.5.sp.toPx()
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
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
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = AppFont,
                color = CyberText,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "${score.toInt()}%",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AppFont,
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
                .background(CyberSurfaceLight)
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
// RUNNING MASCOT LOADER (Hoạt ảnh linh vật chạy từ 5 khung hình Frame-by-Frame)
// ============================================================================

@Composable
private fun HeaderStatChip(
    value: String,
    icon: ImageVector,
    color: Color,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 5.dp)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = value,
            color = CyberText,
            fontSize = 12.sp,
            fontFamily = AppFont,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun HeaderStatDivider() {
    VerticalDivider(modifier = Modifier.height(16.dp), color = CyberSurfaceLight)
}

val MASCOT_RUN_FRAMES = listOf(
    R.drawable.mascot_run_01,
    R.drawable.mascot_run_02,
    R.drawable.mascot_run_03,
    R.drawable.mascot_run_04,
    R.drawable.mascot_run_05,
)

/**
 * Hoạt ảnh linh vật chạy mượt mà từ chuỗi 5 Frame liên tiếp
 */
@Composable
fun RunningMascotAnimation(
    modifier: Modifier = Modifier,
    frameDurationMs: Long = 95L,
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
            color = CyberPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AppFont,
            textAlign = TextAlign.Center
        )
        if (subText != null) {
            Text(
                text = subText,
                color = CyberMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}
