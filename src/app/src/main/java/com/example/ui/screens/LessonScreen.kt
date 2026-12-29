package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import com.example.utils.AiTtsManager
import com.example.utils.SoundPlayer
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.LessonAnswerReview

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

    LaunchedEffect(currentQuestion.id) {
        if (currentQuestion.isTextInput() && viewModel.inputTextAnswer.isEmpty()) {
            if (currentQuestion.codeSnippet.isNotBlank() && currentQuestion.codeSnippet.trim() != "...") {
                viewModel.updateInputTextAnswer(currentQuestion.codeSnippet)
            }
        }
    }

    var showExitDialog by remember { mutableStateOf(false) }
    val showOutOfHeartsModal = (viewModel.isOutOfHearts || progress.hearts <= 0) && !viewModel.showLessonFinishedScreen

    androidx.activity.compose.BackHandler {
        if (showOutOfHeartsModal) {
            viewModel.abandonLessonToHome()
        } else if (currentIdx > 0 && !viewModel.showLessonFinishedScreen) {
            showExitDialog = true
        } else {
            viewModel.navigateTo(AppScreen.HOME)
        }
    }

    val totalProgress = (currentIdx.toFloat() / totalQuestions.coerceAtLeast(1).toFloat())

    val hearts = progress.hearts
    val infiniteTransition = rememberInfiniteTransition(label = "heartbeat")
    val heartbeatScale by if (hearts < 3) {
        infiniteTransition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.12f,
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
            .background(CyberBlack)
            .statusBarsPadding()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
    ) {
        // ── PHẦN HEADER BÀI HỌC GỌN GÀNG CHUẨN BENTO ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Nút thoát bài học
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CyberSurface)
                        .border(1.dp, CyberSurfaceLight, CircleShape)
                        .clickable {
                            if (currentIdx > 0 && !viewModel.showLessonFinishedScreen) {
                                showExitDialog = true
                            } else {
                                viewModel.navigateTo(AppScreen.HOME)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Thoát bài học",
                        tint = CyberText,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Tiêu đề bài học ở giữa
                Text(
                    text = activeLesson.title,
                    color = CyberText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = AppFont,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                )

                // Huy hiệu Tim bằng Vector Icon sắc nét
                Surface(
                    modifier = Modifier.scale(heartbeatScale),
                    shape = RoundedCornerShape(50),
                    color = if (hearts > 0) StatusErrorBg else CyberSurfaceLight,
                    border = BorderStroke(1.dp, if (hearts > 0) StatusError.copy(alpha = 0.35f) else CyberSurfaceLight)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = if (hearts > 0) StatusError else CyberMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (hearts >= 10) "10/10" else "$hearts/10",
                            color = if (hearts > 0) StatusErrorText else CyberMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont,
                            maxLines = 1
                        )
                    }
                }
            }

            IDELoadingProgressBar(progress = totalProgress)
        }

        // ── PHẦN NỘI DUNG CUỘN ĐƯỢC ──
        Column(
            modifier = Modifier
                .weight(1f)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── THẺ CÂU HỎI (DEEP NAVY HERO HOẶC ICE BLUE CARD) ──
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = IceBlueContainer,
                border = BorderStroke(1.dp, CyberSurfaceLight)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = NavyHeroBg
                        ) {
                            Text(
                                text = "CÂU HỎI ${currentIdx + 1}/$totalQuestions",
                                color = NavyHeroText,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                fontFamily = AppFont,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = progress.currentLanguage,
                            color = CyberPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AppFont
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = currentQuestion.questionText,
                        color = CyberText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 24.sp
                    )
                }
            }

            // ── KHU VỰC BÀI TẬP & TRẢ LỜI ──
            if (currentQuestion.isTextInput()) {
                TerminalCodeBlock(
                    code = viewModel.inputTextAnswer,
                    language = progress.currentLanguage,
                    isEditable = !viewModel.isAnswerChecked,
                    onCodeChange = { if (!viewModel.isAnswerChecked) viewModel.updateInputTextAnswer(it) }
                )
            } else {
                if (currentQuestion.codeSnippet.isNotEmpty()) {
                    val isBlankFilling = currentQuestion.codeSnippet.contains("____") || currentQuestion.codeSnippet.contains("___")
                    val chosenOption = if (viewModel.selectedOptionIdx != null) currentQuestion.options.getOrNull(viewModel.selectedOptionIdx!!) else null

                    val displayCode = if (isBlankFilling && chosenOption != null) {
                        currentQuestion.codeSnippet.replace("____", chosenOption).replace("___", chosenOption)
                    } else {
                        currentQuestion.codeSnippet
                    }

                    TerminalCodeBlock(
                        code = displayCode,
                        language = progress.currentLanguage,
                        isEditable = false
                    )
                }

                // ── DANH SÁCH LỰA CHỌN TRẮC NGHIỆM (ĐÚNG = XANH LÁ, SAI = ĐỎ RÕ RÀNG) ──
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    currentQuestion.options.forEachIndexed { idx, option ->
                        val isSelected = (viewModel.selectedOptionIdx == idx)
                        val isChecked = viewModel.isAnswerChecked
                        val isCorrect = currentQuestion.correctAnswerIdx == idx
                        val optionLetter = ('A' + idx).toString()

                        val cardBgColor = when {
                            isChecked && isCorrect -> StatusSuccessBg
                            isChecked && isSelected && !isCorrect -> StatusErrorBg
                            isSelected -> NavyHeroBg
                            else -> CyberSurface
                        }

                        val cardBorderColor = when {
                            isChecked && isCorrect -> StatusSuccess
                            isChecked && isSelected && !isCorrect -> StatusError
                            isSelected -> NavyHeroBg
                            else -> CyberSurfaceLight
                        }

                        val optionTextColor = when {
                            isChecked && isCorrect -> StatusSuccessText
                            isChecked && isSelected && !isCorrect -> StatusErrorText
                            isSelected -> NavyHeroText
                            isChecked -> CyberMuted
                            else -> CyberText
                        }

                        val badgeBgColor = when {
                            isChecked && isCorrect -> StatusSuccess
                            isChecked && isSelected && !isCorrect -> StatusError
                            isSelected -> NavyHeroSurface
                            else -> IceBlueContainer
                        }

                        val badgeTextColor = when {
                            isChecked && (isCorrect || isSelected) -> Color.White
                            isSelected -> NavyHeroAccent
                            else -> CyberPrimary
                        }

                        Surface(
                            onClick = { if (!isChecked) viewModel.selectLessonOption(idx) },
                            shape = RoundedCornerShape(20.dp),
                            color = cardBgColor,
                            border = BorderStroke(
                                if (isSelected || (isChecked && isCorrect)) 2.dp else 1.dp,
                                cardBorderColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = badgeBgColor,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = optionLetter,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = AppFont,
                                            color = badgeTextColor
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = option,
                                    color = optionTextColor,
                                    fontSize = 14.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = if (isSelected || (isChecked && isCorrect)) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.weight(1f)
                                )

                                if (isChecked && isCorrect) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Đáp án đúng",
                                        tint = StatusSuccess,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else if (isChecked && isSelected && !isCorrect) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.Cancel,
                                        contentDescription = "Đáp án sai",
                                        tint = StatusError,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── BANNER KẾT QUẢ & GIẢI THÍCH (XANH LÁ KHI ĐÚNG / ĐỎ KHI SAI) ──
            if (viewModel.isAnswerChecked) {
                val isCorrectAns = viewModel.isCorrectAnswer
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shake(isShaking = !isCorrectAns),
                    shape = RoundedCornerShape(24.dp),
                    color = if (isCorrectAns) StatusSuccessBg else StatusErrorBg,
                    border = BorderStroke(1.5.dp, if (isCorrectAns) StatusSuccess else StatusError)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val mascotRes = if (isCorrectAns) R.drawable.mascot_correct else R.drawable.mascot_wrong
                            Image(
                                painter = painterResource(id = mascotRes),
                                contentDescription = if (isCorrectAns) "Mascot Correct" else "Mascot Wrong",
                                modifier = Modifier.size(58.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isCorrectAns) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = if (isCorrectAns) StatusSuccess else StatusError,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isCorrectAns) "Chính xác! Làm tốt lắm" else "Chưa đúng, cùng xem lại nhé",
                                        color = if (isCorrectAns) StatusSuccessText else StatusErrorText,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = AppFont
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = currentQuestion.explanation,
                                    color = CyberText,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                )
                            }
                        }

                        // Nút mở Gia sư AI theo phong cách Deep Navy Bento
                        Surface(
                            onClick = {
                                val userAns = if (currentQuestion.isTextInput()) viewModel.inputTextAnswer else currentQuestion.options.getOrNull(viewModel.selectedOptionIdx ?: -1) ?: ""
                                viewModel.askAiTutor(currentQuestion, userAns, progress.currentLanguage)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = NavyHeroBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SoftIconBox(
                                        icon = Icons.Default.AutoAwesome,
                                        iconTint = NavyHeroAccent,
                                        containerColor = NavyHeroSurface,
                                        size = 32.dp,
                                        cornerRadius = 10.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Hỏi Gia sư AI",
                                            color = NavyHeroText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = AppFont
                                        )
                                        Text(
                                            text = "Giải thích chi tiết & gợi ý tư duy",
                                            color = NavyHeroMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                CircleArrowBadge(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0B2240),
                                    size = 28.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── NÚT STICKY DƯỚI ĐÁY MÀN HÌNH ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (!viewModel.isAnswerChecked) {
                val canCheck = !showOutOfHeartsModal && if (currentQuestion.isTextInput()) viewModel.inputTextAnswer.isNotBlank() else viewModel.selectedOptionIdx != null
                val checkButtonText = if (currentQuestion.isTextInput()) "Kiểm tra câu trả lời" else "Kiểm tra đáp án"
                FriendlyButton(
                    onClick = { viewModel.checkAnswer() },
                    containerColor = NavyHeroBg,
                    accentColor = NavyHeroBg,
                    enabled = canCheck,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = checkButtonText,
                        color = if (canCheck) NavyHeroText else CyberMuted,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                val isCorrectAns = viewModel.isCorrectAnswer
                val nextButtonText = if (currentIdx < totalQuestions - 1) "Tiếp tục học" else "Hoàn thành bài học"
                FriendlyButton(
                    onClick = { viewModel.nextQuestion() },
                    containerColor = if (isCorrectAns) StatusSuccess else StatusError,
                    accentColor = if (isCorrectAns) StatusSuccess else StatusError,
                    enabled = !showOutOfHeartsModal,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = nextButtonText,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }

    // ── DIALOG CẢNH BÁO THOÁT BÀI HỌC CHUẨN BENTO ──
    if (showExitDialog) {
        Dialog(onDismissRequest = { showExitDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceLight),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SoftIconBox(
                        icon = Icons.Default.WarningAmber,
                        iconTint = StatusError,
                        containerColor = StatusErrorBg,
                        size = 56.dp,
                        cornerRadius = 18.dp
                    )
                    Text(
                        text = "Dừng bài học hiện tại?",
                        color = CyberText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        fontFamily = AppFont
                    )
                    Text(
                        text = "Tiến độ câu hỏi trong bài này sẽ không được lưu nếu bạn thoát ngay lúc này.",
                        color = CyberMuted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showExitDialog = false
                                viewModel.navigateTo(AppScreen.HOME)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.5f))
                        ) {
                            Text("Thoát", color = StatusError, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        }
                        FriendlyButton(
                            onClick = { showExitDialog = false },
                            containerColor = NavyHeroBg,
                            accentColor = NavyHeroBg,
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text("Học tiếp", color = NavyHeroText, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }

    // ── DIALOG HẾT TIM GIỮA BÀI HỌC (CHẶN HỌC TIẾP CHO TỚI KHI HỒI TIM) ──
    if (showOutOfHeartsModal) {
        Dialog(onDismissRequest = {}) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, StatusError.copy(alpha = 0.45f)),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SoftIconBox(
                        icon = Icons.Default.FavoriteBorder,
                        iconTint = StatusError,
                        containerColor = StatusErrorBg,
                        size = 58.dp,
                        cornerRadius = 18.dp
                    )
                    Text(
                        text = "Bạn đã hết tim!",
                        color = CyberText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        fontFamily = AppFont
                    )
                    Text(
                        text = "Không thể trả lời tiếp khi hết tim. Hồi tim ngay bằng Kim cương (${progress.gems} 💎) để học tiếp hoặc chờ 10 phút hồi 1 tim.",
                        color = CyberMuted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )
                    if (!viewModel.shopMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusErrorBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = viewModel.shopMessage!!,
                                color = StatusErrorText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    FriendlyButton(
                        onClick = {
                            viewModel.clearShopMessage()
                            viewModel.buyOneHeart()
                        },
                        enabled = progress.gems >= 15 && !viewModel.isPurchasingShop,
                        containerColor = NavyHeroBg,
                        accentColor = NavyHeroBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (viewModel.isPurchasingShop) "Đang xử lý..." else "Hồi 1 tim ngay (15 💎)",
                            color = if (progress.gems >= 15) NavyHeroText else CyberMuted,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.clearShopMessage()
                            viewModel.refillAllHearts()
                        },
                        enabled = progress.gems >= 100 && !viewModel.isPurchasingShop,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                    ) {
                        Text(
                            text = "Nạp đầy 10 tim (100 💎)",
                            color = if (progress.gems >= 100) CyberPrimary else CyberMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.goToShopFromOutOfHearts() },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CyberSurfaceLight),
                            modifier = Modifier.weight(1f).heightIn(min = 46.dp)
                        ) {
                            Text("Cửa hàng", color = CyberText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.abandonLessonToHome() },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.45f)),
                            modifier = Modifier.weight(1f).heightIn(min = 46.dp)
                        ) {
                            Text("Thoát bài", color = StatusError, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    // ── DIALOG GIA SƯ AI (BENTO MODERN MODAL) ──
    if (viewModel.isAskingAi || viewModel.aiChatHistory.isNotEmpty() || viewModel.aiExplanation != null) {
        val context = LocalContext.current
        var followUpInputText by remember { mutableStateOf("") }
        var copiedToClipboard by remember { mutableStateOf(false) }
        val clipboardManager = LocalClipboardManager.current
        val chatScrollState = rememberScrollState()

        val isTtsSpeaking by AiTtsManager.isSpeaking.collectAsState()
        val currentUtteranceId by AiTtsManager.currentUtteranceId.collectAsState()

        LaunchedEffect(Unit) {
            AiTtsManager.init(context)
        }

        DisposableEffect(Unit) {
            onDispose {
                AiTtsManager.stop()
            }
        }

        LaunchedEffect(viewModel.aiChatHistory.size, viewModel.isAskingFollowUp) {
            chatScrollState.animateScrollTo(chatScrollState.maxValue)
        }

        Dialog(
            onDismissRequest = {
                AiTtsManager.stop()
                viewModel.clearAiExplanation()
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.88f)
                    .imePadding(),
                shape = RoundedCornerShape(28.dp),
                color = CyberBlack,
                border = BorderStroke(1.dp, CyberSurfaceLight),
                shadowElevation = 10.dp
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // ── 1. HEADER GIA SƯ AI (DEEP NAVY HERO BANNER) ──
                    Surface(
                        color = NavyHeroBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                SoftIconBox(
                                    icon = Icons.Default.AutoAwesome,
                                    iconTint = NavyHeroAccent,
                                    containerColor = NavyHeroSurface,
                                    size = 38.dp,
                                    cornerRadius = 12.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                    Text(
                                        text = "Gia sư AI",
                                        color = NavyHeroText,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        fontFamily = AppFont,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Hỗ trợ cú pháp 24/7",
                                        color = NavyHeroMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Cụm nút công cụ gọn trên Header: Lưu ghi chú (+2 XP), Sao chép, Đóng
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val isSaved = viewModel.aiNoteSavedMessage != null && viewModel.aiNoteSavedMessage!!.contains("Đã lưu")
                                if (!viewModel.isAskingAi) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSaved) StatusSuccess else NavyHeroSurface,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                if (!isSaved) viewModel.saveCurrentAiNote()
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Default.Check else Icons.Default.BookmarkBorder,
                                                contentDescription = "Lưu ghi chú",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isSaved) "Đã lưu" else "Lưu +2 XP",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontFamily = AppFont,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(NavyHeroSurface)
                                            .clickable {
                                                val fullCopyText = viewModel.aiChatHistory.joinToString("\n\n---\n\n") { msg ->
                                                    if (msg.sender == "USER") "Học viên: ${msg.content}" else msg.content
                                                }.ifBlank { viewModel.aiExplanation ?: "" }
                                                clipboardManager.setText(AnnotatedString(fullCopyText))
                                                copiedToClipboard = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (copiedToClipboard) Icons.Default.Check else Icons.Default.ContentCopy,
                                            contentDescription = "Sao chép",
                                            tint = if (copiedToClipboard) StatusSuccess else NavyHeroText,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(NavyHeroSurface)
                                        .clickable {
                                            AiTtsManager.stop()
                                            viewModel.clearAiExplanation()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Đóng",
                                        tint = NavyHeroText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // ── 2. THÂN HỘI THOẠI GIA SƯ AI ──
                    if (viewModel.isAskingAi && viewModel.aiChatHistory.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            RunningMascotLoader(
                                text = "Gia sư AI đang phân tích bài tập...",
                                subText = "Đang kiểm tra cú pháp và chuẩn bị lời giải thích dễ hiểu nhất cho bạn."
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Vùng cuộn lịch sử hội thoại
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(chatScrollState),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Thẻ tóm tắt ngữ cảnh câu hỏi gọn gàng
                                val lastQ = viewModel.lastAiQuestion
                                val lastAns = viewModel.lastAiUserAnswer
                                if (lastQ != null) {
                                    val correctAns = if (lastQ.isTextInput()) lastQ.getCorrectTextAnswer() else lastQ.options.getOrNull(lastQ.correctAnswerIdx) ?: ""
                                    val isUserRight = lastAns.isNotBlank() && if (lastQ.isTextInput()) {
                                        com.example.domain.AnswerEvaluator.text(lastAns, correctAns, codeSnippet = lastQ.codeSnippet)
                                    } else {
                                        lastAns.trim() == correctAns.trim()
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = IceBlueContainer,
                                        border = BorderStroke(1.dp, CyberSurfaceLight),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = lastQ.questionText,
                                                color = CyberText,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                lineHeight = 19.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                // Pill câu trả lời của bạn
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (isUserRight) StatusSuccessBg else StatusErrorBg,
                                                    border = BorderStroke(1.dp, if (isUserRight) StatusSuccess.copy(alpha = 0.4f) else StatusError.copy(alpha = 0.4f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isUserRight) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                            contentDescription = null,
                                                            tint = if (isUserRight) StatusSuccess else StatusError,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = if (lastAns.isNotBlank()) "Bạn chọn: $lastAns" else "Chưa chọn",
                                                            color = if (isUserRight) StatusSuccessText else StatusErrorText,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }

                                                // Pill đáp án đúng
                                                if (correctAns.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = StatusSuccessBg,
                                                        border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.4f)),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.CheckCircle,
                                                                contentDescription = null,
                                                                tint = StatusSuccess,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = "Đúng: $correctAns",
                                                                color = StatusSuccessText,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Danh sách tin nhắn hội thoại
                                viewModel.aiChatHistory.forEachIndexed { index, msg ->
                                    if (msg.sender == "USER") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(
                                                    topStart = 18.dp,
                                                    topEnd = 4.dp,
                                                    bottomStart = 18.dp,
                                                    bottomEnd = 18.dp
                                                ),
                                                color = NavyHeroBg,
                                                modifier = Modifier.widthIn(max = 280.dp)
                                            ) {
                                                Text(
                                                    text = msg.content,
                                                    color = NavyHeroText,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    lineHeight = 19.sp,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = CyberSurface,
                                            border = BorderStroke(1.dp, CyberSurfaceLight),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 8.dp)
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.mascot_thinking),
                                                        contentDescription = "Mascot Tutor",
                                                        modifier = Modifier.size(24.dp),
                                                        contentScale = ContentScale.Fit
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = if (index == 0) "Phân tích từ Gia sư AI" else "Giải đáp tiếp nối",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontFamily = AppFont,
                                                        color = CyberPrimary,
                                                        modifier = Modifier.weight(1f)
                                                    )

                                                    val ttsId = "ai_tutor_msg_$index"
                                                    val isSpeakingThis = isTtsSpeaking && currentUtteranceId == ttsId

                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = if (isSpeakingThis) NavyHeroBg else IceBlueContainer,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(50))
                                                            .clickable {
                                                                AiTtsManager.speak(ttsId, msg.content, context)
                                                            }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(
                                                                imageVector = if (isSpeakingThis) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                                                contentDescription = "Phát giọng nói",
                                                                tint = if (isSpeakingThis) NavyHeroText else CyberPrimary,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(
                                                                text = if (isSpeakingThis) "Dừng" else "Nghe giảng",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                fontFamily = AppFont,
                                                                color = if (isSpeakingThis) NavyHeroText else CyberPrimary
                                                            )
                                                        }
                                                    }
                                                }

                                                AiMarkdownView(
                                                    rawText = msg.content,
                                                    defaultLanguage = progress.currentLanguage,
                                                    boldColor = CyberPrimary,
                                                    codeColor = CyberSecondary,
                                                    codeBgColor = IceBlueContainer
                                                )

                                                if (msg.sources.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    AiSourcesStrip(sources = msg.sources)
                                                }

                                                if (msg.content.contains("Timeout") || msg.content.contains("Quá hạn") || msg.content.contains("Mất kết nối") || msg.content.contains("Chưa nhận được câu trả lời")) {
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    OutlinedButton(
                                                        onClick = {
                                                            if (index == 0) {
                                                                viewModel.retryAiTutor()
                                                            } else {
                                                                val prevUserMsg = viewModel.aiChatHistory.getOrNull(index - 1)?.takeIf { it.sender == "USER" }
                                                                if (prevUserMsg != null) {
                                                                    viewModel.askAiFollowUp(prevUserMsg.content)
                                                                } else {
                                                                    viewModel.retryAiTutor()
                                                                }
                                                            }
                                                        },
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberPrimary),
                                                        border = BorderStroke(1.dp, CyberPrimary),
                                                        shape = RoundedCornerShape(14.dp),
                                                        modifier = Modifier.heightIn(min = 42.dp)
                                                    ) {
                                                        Icon(Icons.Default.Refresh, contentDescription = "Retry", modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Thử kết nối lại với AI",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            fontFamily = AppFont
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (viewModel.isAskingFollowUp) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = IceBlueContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = CyberPrimary
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Gia sư AI đang soạn câu trả lời...",
                                                color = CyberPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = AppFont
                                            )
                                        }
                                    }
                                }
                            }

                            // ── 3. GỢI Ý HỎI NHANH & Ô NHẬP CÂU HỎI ──
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val chips = listOf(
                                        Triple("Ví dụ khác", Icons.Default.Lightbulb, "Cho mình xin thêm một ví dụ thực tế khác dễ hiểu hơn về phần này nhé!"),
                                        Triple("Giải thích dễ hơn", Icons.Default.AutoAwesome, "Hãy giải thích lại thật đơn giản, ngắn gọn cho người mới bắt đầu lập trình!"),
                                        Triple("Bẫy lỗi thường gặp", Icons.Default.BugReport, "Những bẫy lỗi sai phổ biến nhất khi viết dạng code này là gì?")
                                    )
                                    chips.forEach { (label, chipIcon, prompt) ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = IceBlueContainer,
                                            border = BorderStroke(1.dp, CyberSurfaceLight),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable { viewModel.askAiFollowUp(prompt) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = chipIcon,
                                                    contentDescription = null,
                                                    tint = CyberPrimary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = label,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = CyberPrimary
                                                )
                                            }
                                        }
                                    }
                                }

                                BasicTextField(
                                    value = followUpInputText,
                                    onValueChange = { followUpInputText = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = CyberText,
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Default
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = {
                                        if (followUpInputText.isNotBlank()) {
                                            viewModel.askAiFollowUp(followUpInputText.trim())
                                            followUpInputText = ""
                                        }
                                    }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp),
                                    decorationBox = { innerTextField ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(CyberSurface, RoundedCornerShape(24.dp))
                                                .border(
                                                    1.dp,
                                                    if (followUpInputText.isNotBlank()) CyberPrimary else CyberSurfaceLight,
                                                    RoundedCornerShape(24.dp)
                                                )
                                                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                if (followUpInputText.isEmpty()) {
                                                    Text(
                                                        text = "Hỏi thêm Gia sư AI tại đây...",
                                                        color = CyberMuted,
                                                        fontSize = 13.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                innerTextField()
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(if (followUpInputText.isNotBlank()) NavyHeroBg else IceBlueContainer)
                                                    .clickable(enabled = followUpInputText.isNotBlank()) {
                                                        viewModel.askAiFollowUp(followUpInputText.trim())
                                                        followUpInputText = ""
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                                    contentDescription = "Gửi câu hỏi",
                                                    tint = if (followUpInputText.isNotBlank()) NavyHeroText else CyberMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                )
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
    val isPerfect = viewModel.lessonCorrectCount == (viewModel.activeLesson?.questions?.size ?: -1) &&
        (viewModel.activeLesson?.questions?.size ?: 0) > 0

    var triggerAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        triggerAnimation = true
        SoundPlayer.playVictory()
    }

    val animatedXP by animateIntAsState(
        targetValue = if (triggerAnimation) viewModel.lessonXPEarned else 0,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "xpAnim"
    )

    val animatedGems by animateIntAsState(
        targetValue = if (triggerAnimation) viewModel.lessonGemsEarned else 0,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "gemsAnim"
    )

    val targetPercent = ((viewModel.lessonCorrectCount.toFloat() / (viewModel.activeLesson?.questions?.size ?: 1).coerceAtLeast(1).toFloat()) * 100).toInt()
    val animatedPercent by animateIntAsState(
        targetValue = if (triggerAnimation) targetPercent else 0,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "percentAnim"
    )

    val reviews = viewModel.lessonAnswerReviews
    val indexedReviews = remember(reviews) {
        reviews.mapIndexed { idx, item -> (idx + 1) to item }
    }
    val wrongReviews = remember(indexedReviews) { indexedReviews.filter { !it.second.isCorrect } }
    val correctReviews = remember(indexedReviews) { indexedReviews.filter { it.second.isCorrect } }
    var isBreakdownExpanded by remember { mutableStateOf(false) }
    var reviewFilter by remember { mutableIntStateOf(0) } // 0: Tất cả, 1: Câu sai, 2: Câu đúng

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        if (isPerfect) {
            MatrixConfetti()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = if (!isBreakdownExpanded || reviews.isEmpty()) Arrangement.Center else Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "mascot_bounce")
            val offsetY by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -8f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "mascot_y"
            )

            Image(
                painter = painterResource(id = R.drawable.mascot_victory),
                contentDescription = "CodeLingo Mascot Victory 100%",
                modifier = Modifier
                    .offset(y = offsetY.dp)
                    .size(136.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (isPerfect) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StatusSuccessBg,
                    border = BorderStroke(1.dp, StatusSuccess),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "HOÀN HẢO 100%",
                        color = StatusSuccessText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        fontFamily = AppFont,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = "Bạn đã hoàn thành bài học!",
                color = CyberText,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
                fontFamily = AppFont
            )

            Text(
                text = viewModel.activeLesson?.title ?: "Thêm một bước tiến trên lộ trình học code của bạn.",
                color = CyberMuted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 6.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── DASHBOARD THỐNG KÊ BENTO 2x2 ──
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        StatGridItem(
                            label = "XP TÍCH LŨY",
                            value = "+$animatedXP",
                            valueColor = CyberPrimary,
                            icon = Icons.Default.Bolt
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        StatGridItem(
                            label = "KIM CƯƠNG",
                            value = "+$animatedGems",
                            valueColor = CyberSecondary,
                            icon = Icons.Default.Diamond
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
                val totalQ = viewModel.activeLesson?.questions?.size ?: reviews.size

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        StatGridItem(
                            label = "CHÍNH XÁC ($animatedPercent%)",
                            value = "${viewModel.lessonCorrectCount}/${totalQ.coerceAtLeast(1)} câu",
                            valueColor = StatusSuccess,
                            icon = Icons.Default.CheckCircle
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        StatGridItem(
                            label = "THỜI GIAN",
                            value = timeString,
                            valueColor = CyberPrimary,
                            icon = Icons.Default.Timer
                        )
                    }
                }
            }

            if (indexedReviews.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                LessonResultBreakdownSection(
                    totalCount = indexedReviews.size,
                    correctReviews = correctReviews,
                    wrongReviews = wrongReviews,
                    isExpanded = isBreakdownExpanded,
                    onToggleExpand = { isBreakdownExpanded = !isBreakdownExpanded },
                    selectedFilter = reviewFilter,
                    onSelectFilter = { reviewFilter = it }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (wrongReviews.isNotEmpty()) {
                OutlinedButton(
                    onClick = { viewModel.navigateTo(AppScreen.MISTAKE_BOOK) },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, StatusError),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusErrorText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BugReport,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ôn ngay ${wrongReviews.size} câu sai trong Sổ lỗi",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        fontFamily = AppFont
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            FriendlyButton(
                onClick = { viewModel.navigateTo(AppScreen.HOME) },
                containerColor = NavyHeroBg,
                accentColor = NavyHeroBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Trở lại lộ trình chính",
                    color = NavyHeroText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun LessonResultBreakdownSection(
    totalCount: Int,
    correctReviews: List<Pair<Int, LessonAnswerReview>>,
    wrongReviews: List<Pair<Int, LessonAnswerReview>>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    selectedFilter: Int,
    onSelectFilter: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceLight),
        shadowElevation = 2.dp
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
                Text(
                    text = "Tổng kết câu đã làm",
                    color = CyberText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    fontFamily = AppFont
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = CircleShape, color = StatusSuccessBg) {
                        Text(
                            text = "${correctReviews.size} đúng",
                            color = StatusSuccessText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Surface(shape = CircleShape, color = StatusErrorBg) {
                        Text(
                            text = "${wrongReviews.size} sai",
                            color = StatusErrorText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Thanh tỷ lệ Đúng / Sai trực quan
            val correctRatio = (correctReviews.size.toFloat() / totalCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(StatusError)
            ) {
                if (correctRatio > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(correctRatio)
                            .background(StatusSuccess)
                    )
                }
            }

            OutlinedButton(
                onClick = onToggleExpand,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyberSurfaceLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = IceBlueContainer,
                    contentColor = NavyHeroBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (isExpanded) "Thu gọn chi tiết" else "Xem chi tiết $totalCount câu đã làm",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = AppFont
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Bộ lọc Tất cả / Câu sai / Câu đúng
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(IceBlueContainer)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf(
                            "Tất cả ($totalCount)",
                            "Câu sai (${wrongReviews.size})",
                            "Câu đúng (${correctReviews.size})"
                        )
                        tabs.forEachIndexed { idx, label ->
                            val selected = selectedFilter == idx
                            Surface(
                                onClick = { onSelectFilter(idx) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) NavyHeroBg else Color.Transparent,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) NavyHeroText else CyberMuted,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    fontFamily = AppFont,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    when (selectedFilter) {
                        1 -> {
                            if (wrongReviews.isEmpty()) {
                                Text(
                                    text = "Tuyệt vời! Bạn không làm sai câu nào trong bài này.",
                                    color = StatusSuccessText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            } else {
                                wrongReviews.forEach { (num, item) ->
                                    LessonAnswerReviewCard(questionNumber = num, item = item)
                                }
                            }
                        }
                        2 -> {
                            if (correctReviews.isEmpty()) {
                                Text(
                                    text = "Chưa có câu trả lời đúng nào trong lượt này.",
                                    color = CyberMuted,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            } else {
                                correctReviews.forEach { (num, item) ->
                                    LessonAnswerReviewCard(questionNumber = num, item = item)
                                }
                            }
                        }
                        else -> {
                            if (wrongReviews.isNotEmpty()) {
                                Text(
                                    text = "Cần chú ý · Câu sai (${wrongReviews.size})",
                                    color = StatusErrorText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = AppFont
                                )
                                wrongReviews.forEach { (num, item) ->
                                    LessonAnswerReviewCard(questionNumber = num, item = item)
                                }
                            }
                            if (correctReviews.isNotEmpty()) {
                                Text(
                                    text = "Đã nắm vững · Câu đúng (${correctReviews.size})",
                                    color = StatusSuccessText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = AppFont
                                )
                                correctReviews.forEach { (num, item) ->
                                    LessonAnswerReviewCard(questionNumber = num, item = item)
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = onToggleExpand,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = null,
                            tint = CyberPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Thu gọn danh sách",
                            color = CyberPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonAnswerReviewCard(
    questionNumber: Int,
    item: LessonAnswerReview
) {
    var showExplanation by remember(item.question.id) { mutableStateOf(!item.isCorrect) }
    val statusColor = if (item.isCorrect) StatusSuccess else StatusError
    val statusBg = if (item.isCorrect) StatusSuccessBg else StatusErrorBg
    val statusText = if (item.isCorrect) StatusSuccessText else StatusErrorText

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CyberBlack,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(shape = CircleShape, color = IceBlueContainer) {
                        Text(
                            text = "Câu $questionNumber",
                            color = NavyHeroBg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = if (item.question.isTextInput()) "Điền code" else "Trắc nghiệm",
                        color = CyberMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Surface(shape = CircleShape, color = statusBg) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (item.isCorrect) "Đúng" else "Sai",
                            color = statusText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Text(
                text = item.question.questionText,
                color = CyberText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )

            if (item.question.codeSnippet.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CodeBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.question.codeSnippet.trim(),
                        color = CodeForeground,
                        fontSize = 12.sp,
                        fontFamily = JetBrainsMonoFont,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (!item.isCorrect) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusErrorBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Bạn chọn: ${item.userAnswer}",
                        color = StatusErrorText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = JetBrainsMonoFont,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusSuccessBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Đáp án đúng: ${item.correctAnswer}",
                        color = StatusSuccessText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusSuccessBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Đáp án: ${item.userAnswer}",
                        color = StatusSuccessText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = JetBrainsMonoFont,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            if (item.question.explanation.isNotBlank()) {
                if (showExplanation) {
                    Text(
                        text = item.question.explanation,
                        color = CyberMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
                Text(
                    text = if (showExplanation) "Ẩn giải thích" else "Xem giải thích",
                    color = CyberPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clickable { showExplanation = !showExplanation }
                        .padding(vertical = 2.dp)
                )
            }
        }
    }
}
