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

import com.example.ui.theme.*
import com.example.ui.*

@Composable
fun LessonScreen(
    viewModel: AppViewModel,
    progress: UserProgress
) {
    val activeLesson = viewModel.activeLesson ?: return
    val totalQuestions = activeLesson.questions.size
    val currentIdx = viewModel.currentQuestionIdx
    val currentQuestion = activeLesson.questions.getOrNull(currentIdx) ?: return
    val focusManager = LocalFocusManager.current
    
    var showExitDialog by remember { mutableStateOf(false) }

    androidx.activity.compose.BackHandler {
        if (currentIdx > 0 && !viewModel.showLessonFinishedScreen) {
            showExitDialog = true
        } else {
            viewModel.navigateTo(AppScreen.HOME)
        }
    }

    val totalProgress = (currentIdx.toFloat() / totalQuestions.toFloat())

    val hearts = progress.hearts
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

    if (viewModel.showLessonFinishedScreen) {
        LessonCompleteView(viewModel)
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, start = 16.dp, end = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp) // Thu gọn khoảng cách giữa Header và Progress Bar
        ) {
            // Exit breadcrumb header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { 
                        if (currentIdx > 0 && !viewModel.showLessonFinishedScreen) {
                            showExitDialog = true
                        } else {
                            viewModel.navigateTo(AppScreen.HOME) 
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Thoát bài học",
                        tint = CyberText
                    )
                }
                Text(
                    text = "${activeLesson.title}",
                    color = CyberMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    fontFamily = JetBrainsMonoFont,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                // Heart Count Capsule
                Box(
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Row(
                        modifier = Modifier
                            .scale(heartbeatScale)
                            .clip(RoundedCornerShape(50.dp))
                            .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)), RoundedCornerShape(50.dp))
                            .background(CyberText.copy(alpha = 0.05f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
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
                            fontFamily = JetBrainsMonoFont,
                            maxLines = 1
                        )
                    }
                }
            }

            // Custom IDE Loading Progress Bar
            IDELoadingProgressBar(progress = totalProgress)
        }

        // --- SCROLLABLE CONTENT ---
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Question Details Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "LƯỢT HỎI ${currentIdx + 1}/$totalQuestions",
                    color = CyberSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMonoFont
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier.defaultMinSize(minHeight = 50.dp)) {
                    TypewriterText(
                        text = currentQuestion.questionText,
                        color = CyberText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // Syntax highlighted programming panel representation
        if (currentQuestion.codeSnippet.isNotEmpty()) {
            TerminalCodeBlock(code = currentQuestion.codeSnippet, language = progress.currentLanguage)
        }

        // Code Options Multi Choice Selectors mapped as tactile physical Keycaps
        if (currentQuestion.isTextInput()) {
            OutlinedTextField(
                value = viewModel.inputTextAnswer,
                onValueChange = { if (!viewModel.isAnswerChecked) viewModel.updateInputTextAnswer(it) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                enabled = !viewModel.isAnswerChecked,
                textStyle = LocalTextStyle.current.copy(
                    color = CyberPrimary,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 14.sp
                ),
                placeholder = { Text("Nhập đoạn mã vào đây...", color = CyberMuted, fontFamily = JetBrainsMonoFont, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = CyberSecondary,
                    disabledBorderColor = CyberSurfaceLight,
                    focusedContainerColor = CyberSurfaceLight.copy(alpha = 0.5f),
                    unfocusedContainerColor = CyberSurface
                ),
                shape = RoundedCornerShape(4.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            currentQuestion.options.forEachIndexed { idx, option ->
                val isSelected = (viewModel.selectedOptionIdx == idx)
                val isChecked = viewModel.isAnswerChecked
                val isCorrect = currentQuestion.correctAnswerIdx == idx

                val btnBgColor = when {
                    isChecked && isCorrect -> CyberPrimary.copy(alpha = 0.2f)
                    isChecked && isSelected && !isCorrect -> CyberAccent.copy(alpha = 0.2f)
                    isSelected -> CyberSurfaceLight
                    else -> CyberSurface
                }

                val btnBorderColor = when {
                    isChecked && isCorrect -> CyberPrimary
                    isChecked && isSelected && !isCorrect -> CyberAccent
                    isSelected -> CyberSecondary
                    else -> CyberSurfaceLight
                }

                KeycapButton(
                    onClick = { viewModel.selectLessonOption(idx) },
                    containerColor = btnBgColor,
                    accentColor = btnBorderColor,
                    enabled = !isChecked
                ) {
                    Text(
                        text = option,
                        color = when {
                            isChecked && isCorrect -> CyberPrimary
                            isChecked && isSelected && !isCorrect -> CyberAccent
                            isSelected -> CyberSecondary
                            else -> CyberText
                        },
                        fontSize = 13.sp,
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        }

        // Check Answer & Explanations Block panel
        if (viewModel.isAnswerChecked) {
            val glowColor = if (viewModel.isCorrectAnswer) CyberPrimary else CyberAccent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shake(isShaking = !viewModel.isCorrectAnswer)
                    .neonGlow(color = glowColor.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(
                        shape = RoundedCornerShape(24.dp), 
                        borderAlpha = 0.6f, 
                        backgroundAlpha = 0.2f
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (viewModel.isCorrectAnswer) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = "Status icon",
                        tint = if (viewModel.isCorrectAnswer) CyberPrimary else CyberAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (viewModel.isCorrectAnswer) "CHÍNH XÁC! TING-TING! 🎉" else "CÚ PHÁP SAI! BÍP! ❌",
                            color = if (viewModel.isCorrectAnswer) CyberPrimary else CyberAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentQuestion.explanation,
                            color = CyberText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        }

        // Playmaker Bottom Controller keycaps (Sticky Bottom)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (!viewModel.isAnswerChecked) {
                KeycapButton(
                    onClick = { viewModel.checkAnswer() },
                    containerColor = CyberPrimary,
                    accentColor = CyberPrimary,
                    enabled = if (currentQuestion.isTextInput()) viewModel.inputTextAnswer.isNotBlank() else viewModel.selectedOptionIdx != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "BIÊN DỊCH CODE (CHECK)",
                        color = if ((currentQuestion.isTextInput() && viewModel.inputTextAnswer.isNotBlank()) || (!currentQuestion.isTextInput() && viewModel.selectedOptionIdx != null)) CyberSurface else CyberMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            } else {
                KeycapButton(
                    onClick = { viewModel.nextQuestion() },
                    containerColor = if (viewModel.isCorrectAnswer) CyberPrimary else CyberSecondary,
                    accentColor = if (viewModel.isCorrectAnswer) CyberPrimary else CyberSecondary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (currentIdx < totalQuestions - 1) "TIẾP TỤC CHẠY CHƯƠNG TRÌNH" else "XUẤT BÁO CÁO TỔNG KẾT",
                        color = CyberSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    if (showExitDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showExitDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = CyberAccent.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.6f, backgroundAlpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "CẢNH BÁO THOÁT [!]",
                        color = CyberAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        fontFamily = JetBrainsMonoFont
                    )
                    Text(
                        text = "Bạn đang làm dở bài học. Toàn bộ tiến trình sẽ không được lưu nếu bạn thoát lúc này. Bạn có chắc chắn muốn thoát?",
                        color = CyberText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            KeycapButton(
                                onClick = { 
                                    showExitDialog = false
                                    viewModel.navigateTo(AppScreen.HOME) 
                                },
                                containerColor = CyberSurfaceLight,
                                accentColor = CyberSurfaceLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("THOÁT", color = CyberAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            KeycapButton(
                                onClick = { showExitDialog = false },
                                containerColor = CyberPrimary,
                                accentColor = CyberPrimary,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("HỌC TIẾP", color = CyberBlack, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonCompleteView(viewModel: AppViewModel) {
    val isPerfect = viewModel.lessonCorrectCount == (viewModel.activeLesson?.questions?.size ?: -1) && (viewModel.activeLesson?.questions?.size ?: 0) > 0

    var triggerAnimation by remember { mutableStateOf(false) }
    
    androidx.compose.runtime.LaunchedEffect(Unit) {
        triggerAnimation = true
        com.example.utils.SoundPlayer.playVictory()
    }

    val animatedXP by androidx.compose.animation.core.animateIntAsState(
        targetValue = if (triggerAnimation) viewModel.lessonXPEarned else 0,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1500, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "xpAnim"
    )

    val targetPercent = ((viewModel.lessonCorrectCount.toFloat() / (viewModel.activeLesson?.questions?.size ?: 1).coerceAtLeast(1).toFloat()) * 100).toInt()
    val animatedPercent by androidx.compose.animation.core.animateIntAsState(
        targetValue = if (triggerAnimation) targetPercent else 0,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1500, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "percentAnim"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (isPerfect) {
            MatrixConfetti()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Icon(
            imageVector = Icons.Default.OfflineBolt,
            contentDescription = "Complete bolt",
            tint = CyberPrimary,
            modifier = Modifier.size(72.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        if (isPerfect) {
            Text(
                text = "✨ HOÀN HẢO! ✨",
                color = CyberYellow,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                fontFamily = JetBrainsMonoFont,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Text(
            text = "CHƯƠNG TRÌNH BIÊN DỊCH THÀNH CÔNG!",
            color = CyberPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            fontFamily = JetBrainsMonoFont
        )

        Text(
            text = "Chúc mừng bạn đã xuất sắc vượt qua các bài kiểm lỗi micro (Micro-unit testing)!",
            color = CyberMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Performance Statistics Score Cards (Dashboard Grid)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    StatGridItem(
                        label = "XP",
                        value = "+$animatedXP",
                        valueColor = CyberYellow,
                        icon = Icons.Default.WorkspacePremium
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    StatGridItem(
                        label = "CHÍNH XÁC",
                        value = "$animatedPercent%",
                        valueColor = CyberPrimary,
                        icon = Icons.Default.Percent
                    )
                }
            }

            val totalSec = viewModel.lessonTotalTimeSec
            val timeString = if (totalSec >= 3600) {
                "${totalSec / 3600}h ${(totalSec % 3600) / 60}m"
            } else if (totalSec >= 60) {
                "${totalSec / 60}m ${totalSec % 60}s"
            } else {
                "${totalSec}s"
            }
            
            StatGridItem(
                label = "THỜI GIAN",
                value = timeString,
                valueColor = CyberSecondary,
                icon = Icons.Default.Timer,
                isHorizontal = true
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        KeycapButton(
            onClick = { viewModel.navigateTo(AppScreen.HOME) },
            containerColor = CyberPrimary,
            accentColor = CyberPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "TRỞ LẠI LỘ TRÌNH CHÍNH",
                color = CyberBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
    }
}

