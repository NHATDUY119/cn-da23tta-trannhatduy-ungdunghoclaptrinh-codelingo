package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import com.example.ui.theme.*
import com.example.utils.CodeHighlighter
import com.example.utils.SoundPlayer
import kotlinx.coroutines.delay
import java.util.Locale


@Composable
fun KeycapButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CyberSurface,
    accentColor: Color = CyberPrimary,
    enabled: Boolean = true,
    testTag: String = "",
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
    
    Box(
        modifier = modifier
            .testTag(testTag)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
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
                .padding(horizontal = 16.dp, vertical = 12.dp)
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

@Composable
fun LingoHeader(
    xp: Int,
    hearts: Int,
    streak: Int,
    currentLanguage: String,
    onLangClick: () -> Unit,
    onShopClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit = {}
) {
    var showStreakDialog by remember { mutableStateOf(false) }
    var showXpDialog by remember { mutableStateOf(false) }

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
                    fontFamily = FontFamily.Monospace
                )
            }

            // Heart Count Capsule
                Row(
                    modifier = Modifier
                        .scale(heartbeatScale)
                        .clip(RoundedCornerShape(50.dp))
                        .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)), RoundedCornerShape(50.dp))
                        .background(CyberText.copy(alpha = 0.05f))
                        .clickable { onShopClick() }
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
                        fontFamily = FontFamily.Monospace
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
                        fontFamily = FontFamily.Monospace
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
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Settings Toggle Capsule
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)), RoundedCornerShape(50.dp))
                        .background(CyberText.copy(alpha = 0.05f))
                        .clickable { onSettingsClick() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "⚙️",
                        fontSize = 11.sp
                    )
                }
        }
    }

    if (showStreakDialog) {
        AlertDialog(
            onDismissRequest = { showStreakDialog = false },
            title = {
                Text(
                    text = "🔥 CHUỖI HỌC TẬP (STREAK)",
                    color = CyberYellow,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "Bạn đang có chuỗi $streak ngày liên tiếp vào học! Hãy tiếp tục duy trì mỗi ngày để không bị mất ngọn lửa nhiệt huyết này nhé.",
                    color = CyberText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showStreakDialog = false }) {
                    Text("ĐÃ RÕ", color = CyberPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CyberSurface,
            shape = RoundedCornerShape(12.dp)
        )
    }

    if (showXpDialog) {
        AlertDialog(
            onDismissRequest = { showXpDialog = false },
            title = {
                Text(
                    text = "✨ ĐIỂM KINH NGHIỆM (XP)",
                    color = CyberPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "Bạn đang có $xp XP. Điểm kinh nghiệm nhận được khi hoàn thành xuất sắc các bài học hoặc ôn tập sửa lỗi sai. Hãy dùng XP để đổi lấy mạng sống (Hearts) trong Cửa hàng nhé!",
                    color = CyberText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showXpDialog = false }) {
                    Text("TUYỆT VỜI", color = CyberPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CyberSurface,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun IDELoadingProgressBar(
    progress: Float, // 0.0f to 1.0f
    modifier: Modifier = Modifier
) {
    val percentage = (progress * 100).toInt()
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "System.Progress_02",
                color = CyberPrimary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$percentage%",
                color = CyberMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
        
        // Premium slim progress bar with horizontal gradient from cyan to blue
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
    }
}

@Composable
fun TerminalCodeBlock(
    code: String,
    language: String = "Python",
    modifier: Modifier = Modifier
) {
    val highlightedText = remember(code, language) {
        CodeHighlighter.highlightCode(code, language)
    }
    
    // Blinking pixel cursor at the end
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

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Cố định nền tối Dark IDE cho Terminal
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)) 
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Mini terminal header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFFF5F56).copy(alpha = 0.7f), RoundedCornerShape(50)))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFFFBD2E).copy(alpha = 0.7f), RoundedCornerShape(50)))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF27C93F).copy(alpha = 0.7f), RoundedCornerShape(50)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "main.py" + if (language.lowercase() == "c") " (C)" else " (Python)",
                        color = CyberMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Text(
                    text = if (language.lowercase() == "c") "GCC 11" else "Python 3.10",
                    color = CyberMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            
            // Console Terminal View Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Actual Highlighting Text using monospace styling
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = highlightedText,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 18.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    
                    // The flashing green/cyan block cursor
                    Box(
                        modifier = Modifier
                            .padding(start = 2.dp, top = 2.dp)
                            .size(7.dp, 13.dp)
                            .background(CyberPrimary.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "TRẠNG THÁI SINH LỰC",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = CyberPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                        border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.4f)),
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
                                  fontFamily = FontFamily.Monospace,
                                  fontWeight = FontWeight.Bold
                              )
                              Spacer(modifier = Modifier.height(4.dp))
                              Text(
                                  text = timeLeftString,
                                  color = CyberSecondary,
                                  fontSize = 24.sp,
                                  fontWeight = FontWeight.Bold,
                                  fontFamily = FontFamily.Monospace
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
              }
          },
          confirmButton = {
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
                      fontSize = 12.sp
                  )
              }
          },
          dismissButton = {
              TextButton(onClick = onDismiss) {
                  Text(text = "ĐÓNG", color = CyberMuted, fontFamily = FontFamily.Monospace)
              }
          },
          containerColor = CyberSurface,
          shape = RoundedCornerShape(12.dp)
      )
  }

// ==========================================
// TYPEWRITER EFFECT
// ==========================================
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

// ==========================================
// CUSTOM MODIFIERS
// ==========================================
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

fun Modifier.neonGlow(
    color: Color,
    radius: androidx.compose.ui.unit.Dp = 16.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp)
): Modifier = composed {
    if (color == Color.Transparent || color.alpha == 0f) {
        return@composed this
    }
    
    // Sử dụng nhiều lớp viền trong suốt chồng lên nhau để giả lập quầng sáng Neon (Fake shadow glow)
    // Cách này an toàn tuyệt đối và không sinh ra hình chữ nhật bóng đổ dư thừa trên Android
    this
        .border(width = 6.dp, color = color.copy(alpha = 0.05f), shape = shape)
        .border(width = 3.dp, color = color.copy(alpha = 0.15f), shape = shape)
        .border(width = 1.dp, color = color.copy(alpha = 0.4f), shape = shape)
}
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

// ==========================================
// PARTICLE EFFECTS
// ==========================================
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

    val particles = remember {
        List(50) { 
            object {
                val x = Math.random().toFloat()
                val speedY = (Math.random() * 3f + 1.5f).toFloat()
                val size = (Math.random() * 5f + 2f).toFloat()
                val offset = (Math.random() * 2000f).toFloat()
            }
        }
    }

    val primaryColor = CyberPrimary

    androidx.compose.foundation.Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        
        particles.forEach { p ->
            val curY = ((ticks * p.speedY + p.offset) % h)
            val curX = p.x * w
            drawCircle(
                color = primaryColor.copy(alpha = 0.7f),
                radius = p.size,
                center = androidx.compose.ui.geometry.Offset(curX, curY)
            )
            // Draw a trailing tail for Matrix effect
            drawLine(
                color = primaryColor.copy(alpha = 0.3f),
                start = androidx.compose.ui.geometry.Offset(curX, curY),
                end = androidx.compose.ui.geometry.Offset(curX, curY - p.size * 4),
                strokeWidth = p.size
            )
        }
    }
}
