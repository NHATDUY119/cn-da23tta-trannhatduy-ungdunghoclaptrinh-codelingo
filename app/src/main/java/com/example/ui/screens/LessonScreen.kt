package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import com.example.data.*
import com.example.ui.theme.*
import com.example.utils.SoundPlayer
import com.example.utils.CodeHighlighter
import com.example.utils.AiTtsManager
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.*

// ╔══════════════════════════════════════════════════════════════════════╗
// ║                 MÀN HÌNH BÀI HỌC (LessonScreen)                     ║
// ║                                                                      ║
// ║  File này chứa 2 Composable chính:                                   ║
// ║  1. LessonScreen      → Màn hình câu hỏi (đang làm bài)            ║
// ║  2. LessonCompleteView→ Màn hình kết quả (sau khi hoàn thành)       ║
// ║                                                                      ║
// ║  Luồng hoạt động của LessonScreen:                                   ║
// ║  ┌─────────────────────────────────────────────────────────┐        ║
// ║  │ Header: [Nút Back] [Tiêu đề bài] [Tim ❤️]              │        ║
// ║  │ Progress Bar: tiến độ câu hỏi hiện tại / tổng số       │        ║
// ║  │ ─────────────────────────────────────────────────────── │        ║
// ║  │ SCROLLABLE CONTENT:                                      │        ║
// ║  │   [Thẻ câu hỏi]                                         │        ║
// ║  │   [Khối code (nếu có)]                                  │        ║
// ║  │   [Các đáp án trắc nghiệm HOẶC ô nhập text]            │        ║
// ║  │   [Banner kết quả + giải thích (sau khi check)]         │        ║
// ║  │ ─────────────────────────────────────────────────────── │        ║
// ║  │ Nút sticky: [BIÊN DỊCH CODE (CHECK)] hoặc [TIẾP TỤC]  │        ║
// ║  └─────────────────────────────────────────────────────────┘        ║
// ╚══════════════════════════════════════════════════════════════════════╝

// ╔══════════════════════════════════════════════════════════════════════╗
// ║  1. LessonScreen                                                     ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun LessonScreen(
    viewModel: AppViewModel,
    progress: UserProgress
) {
    // ── GUARD CLAUSES (bảo vệ null safety) ──
    // Nếu activeLesson hoặc currentQuestion là null → thoát ngay, không render gì
    val activeLesson = viewModel.activeLesson ?: return
    val totalQuestions = activeLesson.questions.size
    val currentIdx = viewModel.currentQuestionIdx
    val currentQuestion = activeLesson.questions.getOrNull(currentIdx) ?: return
    val focusManager = LocalFocusManager.current
    
    // Tự động nạp mã mẫu (template code) vào Editor khi câu hỏi là dạng gõ/sửa code
    LaunchedEffect(currentQuestion.id) {
        if (currentQuestion.isTextInput() && viewModel.inputTextAnswer.isEmpty()) {
            if (currentQuestion.codeSnippet.isNotBlank()) {
                viewModel.updateInputTextAnswer(currentQuestion.codeSnippet)
            }
        }
    }

    // State điều khiển Dialog cảnh báo thoát giữa chừng
    var showExitDialog by remember { mutableStateOf(false) }

    // BackHandler: bắt sự kiện nhấn nút Back của hệ thống Android
    // Nếu đang ở câu > 0 → mở dialog xác nhận (không thoát thẳng để tránh mất tiến độ)
    androidx.activity.compose.BackHandler {
        if (currentIdx > 0 && !viewModel.showLessonFinishedScreen) {
            showExitDialog = true
        } else {
            viewModel.navigateTo(AppScreen.HOME)
        }
    }

    // ── TÍNH TOÁN TIẾN ĐỘ ──
    val totalProgress = (currentIdx.toFloat() / totalQuestions.toFloat())

    // ── HIỆU ỨNG TIM ĐẬP (Heartbeat Animation) ──
    val hearts = progress.hearts
    val infiniteTransition = rememberInfiniteTransition(label = "heartbeat")
    // Khi tim < 3 → animate scale từ 0.95f → 1.15f lặp lại liên tục (nhắc nhở nguy hiểm)
    // Khi tim >= 3 → scale cố định = 1f (không animate)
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

    // ── CHUYỂN SANG MÀN HÌNH KẾT QUẢ ──
    // Nếu ViewModel báo đã xong bài → render LessonCompleteView thay vì LessonScreen
    if (viewModel.showLessonFinishedScreen) {
        LessonCompleteView(viewModel)
        return
    }

    // ── BỐ CỤC CHÍNH ──
    // Column ngoài chia thành 2 phần: Header cố định + ScrollableContent + Nút sticky
    Column(
        modifier = Modifier
            .fillMaxSize()
            // Bấm bất kỳ đâu → ẩn bàn phím ảo (quan trọng cho câu hỏi text input)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
    ) {
        // ── PHẦN HEADER ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, start = 16.dp, end = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Hàng ngang: [Nút Back] [Tiêu đề bài học] [Đếm Tim]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Nút thoát bài học (back button)
                IconButton(
                    onClick = {
                        if (currentIdx > 0 && !viewModel.showLessonFinishedScreen) {
                            showExitDialog = true  // Mở dialog xác nhận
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

                // Tiêu đề bài học ở giữa (truncate nếu quá dài)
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

                // ── HIỂN THỊ SỐ TIM ──
                // Box bao tim: khi < 3 tim → scale pulse lên xuống để báo nguy hiểm
                Box(
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Row(
                        modifier = Modifier
                            .scale(heartbeatScale)   // Animation scale tim đập
                            .clip(RoundedCornerShape(50.dp))
                            .border(BorderStroke(1.dp, CyberText.copy(alpha = 0.1f)), RoundedCornerShape(50.dp))
                            .background(CyberText.copy(alpha = 0.05f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "❤️", fontSize = 11.sp)
                        Text(
                            // Hiển thị "MAX" khi đầy tim, ngược lại hiện "x/10"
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

            // ── THANH TIẾN ĐỘ IDE ──
            // Composable tùy chỉnh mô phỏng thanh loading của IDE
            // progress = (câu hiện tại / tổng số câu), từ 0f đến 1f
            IDELoadingProgressBar(progress = totalProgress)
        }

        // ── PHẦN NỘI DUNG CUỘN ĐƯỢC ──
        Column(
            modifier = Modifier
                .weight(1f)   // Chiếm toàn bộ không gian còn lại (giữa Header và Nút Sticky)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── THẺ CÂU HỎI ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Số thứ tự câu hỏi (1-indexed)
                    Text(
                        text = "LƯỢT HỎI ${currentIdx + 1}/$totalQuestions",
                        color = CyberSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = JetBrainsMonoFont
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    // TypewriterText: text xuất hiện từng ký tự một (hiệu ứng terminal)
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

            // ── KHU VỰC BÀI TẬP & TRẢ LỜI (INLINE CODE EDITOR HOẶC TRẮC NGHIỆM) ──
            if (currentQuestion.isTextInput()) {
                // ══ DẠNG 1: GÕ VÀ SỬA CODE TRỰC TIẾP TRONG TERMINAL IDE ══
                // Không dùng ô TextField rời rạc bên dưới nữa! Người dùng tương tác trực tiếp trên TerminalCodeBlock
                val canRunCode = viewModel.inputTextAnswer.isNotBlank() && 
                                 !viewModel.inputTextAnswer.contains("____") && 
                                 !viewModel.inputTextAnswer.contains("...")

                TerminalCodeBlock(
                    code = viewModel.inputTextAnswer,
                    language = progress.currentLanguage,
                    isEditable = !viewModel.isAnswerChecked,
                    onCodeChange = { if (!viewModel.isAnswerChecked) viewModel.updateInputTextAnswer(it) },
                    onRunCode = if (canRunCode) {
                        { viewModel.runCodeOnline(viewModel.inputTextAnswer, progress.currentLanguage) }
                    } else null,
                    isRunningCode = viewModel.isRunningCode,
                    output = viewModel.codeRunOutput,
                    onCloseOutput = { viewModel.clearCodeRunOutput() },
                    executionTimeMs = viewModel.codeRunExecutionTime,
                    isSuccess = viewModel.codeRunSuccess,
                    runButtonEnabled = canRunCode,
                    runButtonTooltip = if (!canRunCode) "Hoàn thiện code để chạy" else "Chạy thử"
                )
            } else {
                // ══ DẠNG 2: TRẮC NGHIỆM VỚI KHỐI MÃ NGUỒN MINH HỌA (NẾU CÓ) ══
                if (currentQuestion.codeSnippet.isNotEmpty()) {
                    val isBlankFilling = currentQuestion.codeSnippet.contains("____") || currentQuestion.codeSnippet.contains("___")
                    val chosenOption = if (viewModel.selectedOptionIdx != null) currentQuestion.options.getOrNull(viewModel.selectedOptionIdx!!) else null

                    // Nếu câu hỏi có ô khuyết ____ và đã chọn đáp án -> Tự động điền vào khối code
                    val displayCode = if (isBlankFilling && chosenOption != null) {
                        currentQuestion.codeSnippet.replace("____", chosenOption).replace("___", chosenOption)
                    } else {
                        currentQuestion.codeSnippet
                    }

                    val canRunCode = displayCode.isNotBlank() && !displayCode.contains("____") && !displayCode.contains("___")

                    TerminalCodeBlock(
                        code = displayCode,
                        language = progress.currentLanguage,
                        isEditable = false,
                        onRunCode = if (canRunCode) {
                            { viewModel.runCodeOnline(displayCode, progress.currentLanguage) }
                        } else null,
                        isRunningCode = viewModel.isRunningCode,
                        output = viewModel.codeRunOutput,
                        onCloseOutput = { viewModel.clearCodeRunOutput() },
                        executionTimeMs = viewModel.codeRunExecutionTime,
                        isSuccess = viewModel.codeRunSuccess,
                        runButtonEnabled = canRunCode,
                        runButtonTooltip = if (!canRunCode && isBlankFilling) "Chọn từ để chạy" else "Chạy thử"
                    )
                }

                // DẠNG TRẮC NGHIỆM: hiển thị các lựa chọn dạng KeycapButton
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    currentQuestion.options.forEachIndexed { idx, option ->
                        val isSelected = (viewModel.selectedOptionIdx == idx)
                        val isChecked = viewModel.isAnswerChecked
                        val isCorrect = currentQuestion.correctAnswerIdx == idx

                        // ── MÀU NỀN NÚT theo trạng thái ──
                        val btnBgColor = when {
                            isChecked && isCorrect            -> CyberPrimary.copy(alpha = 0.2f)   // Đúng → xanh mờ
                            isChecked && isSelected && !isCorrect -> CyberAccent.copy(alpha = 0.2f)// Sai  → đỏ mờ
                            isSelected                        -> CyberSurfaceLight                  // Đang chọn → sáng
                            else                              -> CyberSurface                       // Bình thường → tối
                        }

                        // ── MÀU VIỀN NÚT theo trạng thái ──
                        val btnBorderColor = when {
                            isChecked && isCorrect            -> CyberPrimary
                            isChecked && isSelected && !isCorrect -> CyberAccent
                            isSelected                        -> CyberSecondary
                            else                              -> CyberSurfaceLight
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
                                    isChecked && isCorrect            -> CyberPrimary
                                    isChecked && isSelected && !isCorrect -> CyberAccent
                                    isSelected                        -> CyberSecondary
                                    else                              -> CyberText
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

            // ── BANNER KẾT QUẢ VÀ GIẢI THÍCH ──
            // Xuất hiện sau khi người dùng bấm CHECK (isAnswerChecked = true)
            if (viewModel.isAnswerChecked) {
                val glowColor = if (viewModel.isCorrectAnswer) CyberPrimary else CyberAccent
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        // shake modifier: rung nhẹ khi sai (hiệu ứng từ Components.kt)
                        .shake(isShaking = !viewModel.isCorrectAnswer)
                        .neonGlow(color = glowColor.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                        .glassmorphism(
                            shape = RoundedCornerShape(24.dp),
                            borderAlpha = 0.6f,
                            backgroundAlpha = 0.2f
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Hình ảnh Linh vật thể hiện trạng thái Đúng (vui mừng) hoặc Sai (mếu máo)
                            val mascotRes = if (viewModel.isCorrectAnswer) R.drawable.mascot_correct else R.drawable.mascot_wrong
                            Image(
                                painter = painterResource(id = mascotRes),
                                contentDescription = if (viewModel.isCorrectAnswer) "Mascot Correct" else "Mascot Wrong",
                                modifier = Modifier.size(68.dp),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (viewModel.isCorrectAnswer) "CHÍNH XÁC! TING-TING! 🎉" else "CÚ PHÁP SAI! BÍP! ❌",
                                    color = if (viewModel.isCorrectAnswer) CyberPrimary else CyberAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMonoFont
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                // Giải thích lý do đúng/sai (lấy từ dữ liệu bài học)
                                Text(
                                    text = currentQuestion.explanation,
                                    color = CyberText,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // NÚT HỎI GIA SƯ AI (GEMINI EXPLAINER)
                        OutlinedButton(
                            onClick = {
                                val userAns = if (currentQuestion.isTextInput()) viewModel.inputTextAnswer else currentQuestion.options.getOrNull(viewModel.selectedOptionIdx ?: -1) ?: ""
                                viewModel.askAiTutor(currentQuestion, userAns, progress.currentLanguage)
                            },
                            border = BorderStroke(1.dp, CyberYellow),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = CyberYellow.copy(alpha = 0.1f)),
                            modifier = Modifier.fillMaxWidth().height(38.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("🤖", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hỏi Gia sư AI (Gemini Explainer)",
                                color = CyberYellow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont
                            )
                        }
                    }
                }
            }
        }

        // ── NÚT STICKY (dính ở đáy màn hình) ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (!viewModel.isAnswerChecked) {
                // Nút CHECK: enabled khi đã chọn/nhập đáp án
                val checkButtonText = if (currentQuestion.isTextInput()) "KIỂM TRA CÂU TRẢ LỜI" else "KIỂM TRA ĐÁP ÁN"
                KeycapButton(
                    onClick = { viewModel.checkAnswer() },
                    containerColor = CyberPrimary,
                    accentColor = CyberPrimary,
                    enabled = if (currentQuestion.isTextInput()) viewModel.inputTextAnswer.isNotBlank() else viewModel.selectedOptionIdx != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = checkButtonText,
                        color = if ((currentQuestion.isTextInput() && viewModel.inputTextAnswer.isNotBlank()) || (!currentQuestion.isTextInput() && viewModel.selectedOptionIdx != null)) CyberSurface else CyberMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                // Nút TIẾP TỤC (sau khi đã check)
                val nextButtonText = if (currentIdx < totalQuestions - 1) "TIẾP TỤC HỌC ➔" else "HOÀN THÀNH BÀI HỌC 🎉"
                KeycapButton(
                    onClick = { viewModel.nextQuestion() },
                    containerColor = if (viewModel.isCorrectAnswer) CyberPrimary else CyberSecondary,
                    accentColor = if (viewModel.isCorrectAnswer) CyberPrimary else CyberSecondary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = nextButtonText,
                        color = CyberSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }

    // ── DIALOG CẢNH BÁO THOÁT ──
    // Hiển thị khi người dùng bấm Back đang giữa chừng bài học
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
                        // Nút THOÁT: xác nhận thoát bài học, mất tiến độ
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
                        // Nút HỌC TIẾP: đóng dialog, tiếp tục làm bài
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

    // ── DIALOG GIA SƯ AI (GEMINI EXPLAINER TOÀN DIỆN - CHUỖI HỘI THOẠI) ──
    if (viewModel.isAskingAi || viewModel.aiChatHistory.isNotEmpty() || viewModel.aiExplanation != null) {
        val context = LocalContext.current
        var followUpInputText by remember { mutableStateOf("") }
        var copiedToClipboard by remember { mutableStateOf(false) }
        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
        val chatScrollState = rememberScrollState()

        val isTtsSpeaking by AiTtsManager.isSpeaking.collectAsState()
        val currentUtteranceId by AiTtsManager.currentUtteranceId.collectAsState()

        // Khởi tạo an toàn TTS Engine khi hộp thoại AI mở ra
        LaunchedEffect(Unit) {
            AiTtsManager.init(context)
        }

        // Tự động dừng phát âm khi người học đóng hộp thoại hoặc chuyển màn hình
        DisposableEffect(Unit) {
            onDispose {
                AiTtsManager.stop()
            }
        }

        // Tự động cuộn xuống tin nhắn mới nhất khi có câu hỏi/câu trả lời mới
        LaunchedEffect(viewModel.aiChatHistory.size, viewModel.isAskingFollowUp) {
            chatScrollState.animateScrollTo(chatScrollState.maxValue)
        }

        androidx.compose.ui.window.Dialog(
            onDismissRequest = {
                AiTtsManager.stop()
                viewModel.clearAiExplanation()
            },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .fillMaxHeight(0.92f)
                    .neonGlow(color = CyberYellow.copy(alpha = 0.35f), radius = 18.dp, shape = RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                color = CyberSurface,
                border = BorderStroke(1.5.dp, CyberYellow.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header Dialog
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🤖", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "GIA SƯ AI CODELINGO",
                                    color = CyberYellow,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    fontFamily = JetBrainsMonoFont
                                )
                                Text(
                                    text = "Hội thoại giải đáp & đào sâu tư duy 24/7",
                                    color = CyberMuted,
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                AiTtsManager.stop()
                                viewModel.clearAiExplanation()
                            },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = CyberMuted, modifier = Modifier.size(18.dp))
                        }
                    }

                    HorizontalDivider(color = CyberSurfaceLight.copy(alpha = 0.6f), thickness = 1.dp)

                    if (viewModel.isAskingAi && viewModel.aiChatHistory.isEmpty()) {
                        // Lần đầu tiên truy vấn AI
                        RunningMascotLoader(
                            text = "LingoBot đang tăng tốc truy vấn Gia sư AI...",
                            subText = "Google Gemini AI đang suy luận và phân tích sâu cú pháp bài tập cho bạn..."
                        )
                    } else {
                        val isDark = CyberBlack == Color(0xFF0A0B0D)
                        val boldColor = if (isDark) CyberYellow else Color(0xFF4338CA)
                        val codeColor = if (isDark) CyberPrimary else Color(0xFF0284C7)
                        val codeBgColor = if (isDark) CyberSurfaceLight else Color(0xFFE2E8F0)

                        // ── VÙNG HIỂN THỊ CHUỖI HỘI THOẠI (NỞ RỘNG TOÀN DIỆN, BẢO TOÀN LỊCH SỬ) ──
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(chatScrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // ── THẺ NGỮ CẢNH CÂU HỎI BÀI TẬP GỐC ──
                            val lastQ = viewModel.lastAiQuestion
                            val lastAns = viewModel.lastAiUserAnswer
                            if (lastQ != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CyberSurfaceLight.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = CyberPrimary.copy(alpha = 0.15f),
                                                border = BorderStroke(0.6.dp, CyberPrimary)
                                            ) {
                                                Text(
                                                    text = "📌 ĐỀ BÀI CẦN GIẢI ĐÁP",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontFamily = JetBrainsMonoFont,
                                                    color = CyberPrimary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = lastQ.questionText,
                                            color = CyberText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 17.sp
                                        )

                                        if (lastQ.codeSnippet.isNotBlank()) {
                                            TerminalCodeBlock(code = lastQ.codeSnippet, language = progress.currentLanguage)
                                        }

                                        val correctAns = if (lastQ.isTextInput()) lastQ.getCorrectTextAnswer() else lastQ.options.getOrNull(lastQ.correctAnswerIdx) ?: ""
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (lastAns.isNotBlank()) CyberRed.copy(alpha = 0.15f) else CyberMuted.copy(alpha = 0.12f),
                                                border = BorderStroke(0.6.dp, if (lastAns.isNotBlank()) CyberRed.copy(alpha = 0.6f) else CyberMuted.copy(alpha = 0.4f)),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = if (lastAns.isNotBlank()) "❌ Bạn chọn: $lastAns" else "⚠️ Bạn chưa nhập đáp án",
                                                    color = if (lastAns.isNotBlank()) CyberRed else CyberMuted,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }

                                            if (correctAns.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = CyberGreen.copy(alpha = 0.15f),
                                                    border = BorderStroke(0.6.dp, CyberGreen.copy(alpha = 0.7f)),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = "✓ Đúng là: $correctAns",
                                                        color = CyberGreen,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            viewModel.aiChatHistory.forEachIndexed { index, msg ->
                                if (msg.sender == "USER") {
                                    // Bong bóng câu hỏi của người học (Căn phải)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 4.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                                            color = CyberPrimary.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, CyberPrimary),
                                            modifier = Modifier.fillMaxWidth(0.9f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("💬", fontSize = 12.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = msg.content,
                                                    color = CyberPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    lineHeight = 17.sp
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = CyberSurfaceLight.copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, CyberSurfaceLight),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.mascot_thinking),
                                                    contentDescription = "Mascot Tutor",
                                                    modifier = Modifier.size(20.dp),
                                                    contentScale = ContentScale.Fit
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (index == 0) "LỜI KHUYÊN & PHÂN TÍCH TƯ DUY" else "GIẢI ĐÁP TIẾP NỐI CỦA GIA SƯ AI",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = JetBrainsMonoFont,
                                                    color = boldColor,
                                                    modifier = Modifier.weight(1f)
                                                )

                                                // Nút Phát Giọng Nói Tiếng Việt (Text-to-Speech)
                                                val ttsId = "ai_tutor_msg_$index"
                                                val isSpeakingThis = isTtsSpeaking && currentUtteranceId == ttsId

                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSpeakingThis) CyberYellow.copy(alpha = 0.25f) else CyberSurfaceLight.copy(alpha = 0.45f),
                                                    border = BorderStroke(1.dp, if (isSpeakingThis) CyberYellow else CyberSurfaceLight),
                                                    modifier = Modifier.clickable {
                                                        AiTtsManager.speak(ttsId, msg.content, context)
                                                    }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isSpeakingThis) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                                            contentDescription = "Phát giọng nói",
                                                            tint = if (isSpeakingThis) CyberYellow else CyberPrimary,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = if (isSpeakingThis) "Dừng đọc" else "Nghe giảng",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            fontFamily = JetBrainsMonoFont,
                                                            color = if (isSpeakingThis) CyberYellow else CyberPrimary
                                                        )
                                                    }
                                                }
                                            }

                                            // Hiển thị Markdown chuyên nghiệp với các khối Code Block kiểu Terminal riêng biệt
                                            AiMarkdownView(
                                                rawText = msg.content,
                                                defaultLanguage = progress.currentLanguage,
                                                boldColor = boldColor,
                                                codeColor = codeColor,
                                                codeBgColor = codeBgColor
                                            )

                                            // Nút Thử lại trực tiếp nếu gặp Timeout hoặc Lỗi kết nối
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
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberYellow),
                                                    border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.8f)),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.height(30.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                                ) {
                                                    Icon(Icons.Default.Refresh, contentDescription = "Retry", modifier = Modifier.size(13.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "Thử kết nối lại với AI 🔄",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = JetBrainsMonoFont
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Đang chờ Gia sư AI trả lời câu hỏi tiếp theo
                            if (viewModel.isAskingFollowUp) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CyberYellow.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = CyberYellow
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Gia sư AI đang viết câu trả lời cho bạn...",
                                            color = CyberYellow,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = JetBrainsMonoFont
                                        )
                                    }
                                }
                            }
                        }

                        // ── ACTION BAR TINH GỌN: SAO CHÉP & LƯU BÍ KÍP (+2 XP) ──
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val fullCopyText = viewModel.aiChatHistory.joinToString("\n\n---\n\n") { msg ->
                                        if (msg.sender == "USER") "💬 Học viên hỏi: ${msg.content}" else msg.content
                                    }.ifBlank { viewModel.aiExplanation ?: "" }
                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(fullCopyText))
                                    copiedToClipboard = true
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (copiedToClipboard) CyberGreen else CyberMuted.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (copiedToClipboard) CyberGreen else CyberText
                                ),
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    imageVector = if (copiedToClipboard) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (copiedToClipboard) "Đã chép" else "Sao chép",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }

                            val isSaved = viewModel.aiNoteSavedMessage != null && viewModel.aiNoteSavedMessage!!.contains("Đã lưu")
                            OutlinedButton(
                                onClick = {
                                    if (!isSaved) {
                                        viewModel.saveCurrentAiNote()
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isSaved) CyberGreen else CyberYellow.copy(alpha = 0.8f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (isSaved) CyberGreen else CyberYellow
                                ),
                                modifier = Modifier.weight(1.3f).height(32.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Default.Check else Icons.Default.Star,
                                    contentDescription = "Save Note",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isSaved) "✓ Đã lưu (+2 XP)" else "⭐ Lưu bí kíp (+2 XP)",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Thông báo khi lưu bí kíp
                        viewModel.aiNoteSavedMessage?.let { msg ->
                            Text(
                                text = msg,
                                color = if (msg.contains("Lỗi")) CyberRed else CyberGreen,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        HorizontalDivider(color = CyberSurfaceLight.copy(alpha = 0.4f), thickness = 1.dp)

                        // ── CONTEXTUAL MULTI-TURN FOLLOW-UP TINH GỌN ──
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // 3 Quick Chips gợi ý nhỏ gọn kiểu Cyber Badge
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val chips = listOf(
                                    "💡 Ví dụ khác" to "Cho mình xin thêm một ví dụ thực tế khác dễ hiểu hơn về phần này nhé!",
                                    "🔍 Dễ hiểu hơn" to "Hãy giải thích lại thật đơn giản, ngắn gọn cho người mới bắt đầu lập trình!",
                                    "⚠️ Bẫy lỗi thường gặp" to "Những bẫy lỗi sai phổ biến nhất khi viết dạng code này là gì?"
                                )
                                chips.forEach { (label, prompt) ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = CyberSurfaceLight.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, CyberSurfaceLight),
                                        modifier = Modifier.clickable { viewModel.askAiFollowUp(prompt) }
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 10.sp,
                                            color = CyberText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            // Ô nhập câu hỏi tinh gọn với BasicTextField
                            BasicTextField(
                                value = followUpInputText,
                                onValueChange = { followUpInputText = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = CyberText,
                                    fontSize = 11.5.sp,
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
                                    .height(36.dp),
                                decorationBox = { innerTextField ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(CyberSurfaceLight.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                            .border(
                                                1.dp,
                                                if (followUpInputText.isNotBlank()) CyberYellow else CyberSurfaceLight,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (followUpInputText.isEmpty()) {
                                                Text(
                                                    text = "Bạn chưa rõ điểm nào? Gõ vào đây...",
                                                    color = CyberMuted,
                                                    fontSize = 10.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            innerTextField()
                                        }
                                        IconButton(
                                            onClick = {
                                                if (followUpInputText.isNotBlank()) {
                                                    viewModel.askAiFollowUp(followUpInputText.trim())
                                                    followUpInputText = ""
                                                }
                                            },
                                            enabled = followUpInputText.isNotBlank(),
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Send,
                                                contentDescription = "Send",
                                                tint = if (followUpInputText.isNotBlank()) CyberYellow else CyberMuted.copy(alpha = 0.4f),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            )
                        }

                        // Nút tiếp tục học nhỏ gọn, thanh thoát
                        Button(
                            onClick = {
                                AiTtsManager.stop()
                                viewModel.clearAiExplanation()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberYellow),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "ĐÃ HIỂU, TIẾP TỤC HỌC! 🚀",
                                color = CyberBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║  2. LessonCompleteView                                               ║
// ║                                                                      ║
// ║  Màn hình kết quả sau khi hoàn thành bài học.                        ║
// ║  Hiển thị:                                                           ║
// ║    - Hiệu ứng confetti nếu đạt điểm tuyệt đối (100%)                ║
// ║    - Animation đếm số XP nhận được (từ 0 → giá trị thực)           ║
// ║    - Animation đếm % độ chính xác (từ 0% → % thực)                 ║
// ║    - Thời gian hoàn thành bài (định dạng tự động: giờ/phút/giây)   ║
// ║    - Nút TRỞ LẠI LỘ TRÌNH CHÍNH                                     ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun LessonCompleteView(viewModel: AppViewModel) {
    // isPerfect: true khi trả lời đúng tất cả câu hỏi
    val isPerfect = viewModel.lessonCorrectCount == (viewModel.activeLesson?.questions?.size ?: -1) &&
                    (viewModel.activeLesson?.questions?.size ?: 0) > 0

    // triggerAnimation: cờ để kích hoạt animation đếm số sau khi Composable được mount
    var triggerAnimation by remember { mutableStateOf(false) }
    
    // LaunchedEffect(Unit): chạy 1 lần khi Composable được tạo lần đầu
    // → bật triggerAnimation = true → kích hoạt animation đếm số
    // → phát âm thanh chiến thắng
    androidx.compose.runtime.LaunchedEffect(Unit) {
        triggerAnimation = true
        com.example.utils.SoundPlayer.playVictory()
    }

    // ── ANIMATION ĐẾM SỐ XP ──
    // animateIntAsState: từ 0 → xpEarned trong 1500ms với easing FastOutSlowIn
    val animatedXP by androidx.compose.animation.core.animateIntAsState(
        targetValue = if (triggerAnimation) viewModel.lessonXPEarned else 0,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1500, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "xpAnim"
    )

    // ── ANIMATION ĐẾM SỐ KIM CƯƠNG (GEMS) ──
    val animatedGems by androidx.compose.animation.core.animateIntAsState(
        targetValue = if (triggerAnimation) viewModel.lessonGemsEarned else 0,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1500, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "gemsAnim"
    )

    // ── ANIMATION ĐẾM % CHÍNH XÁC ──
    val targetPercent = ((viewModel.lessonCorrectCount.toFloat() / (viewModel.activeLesson?.questions?.size ?: 1).coerceAtLeast(1).toFloat()) * 100).toInt()
    val animatedPercent by androidx.compose.animation.core.animateIntAsState(
        targetValue = if (triggerAnimation) targetPercent else 0,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1500, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "percentAnim"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // ── CONFETTI (chỉ hiện khi đạt 100%) ──
        // MatrixConfetti là Composable tùy chỉnh tạo hiệu ứng ký tự rơi kiểu ma trận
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
            // ── LINH VẬT CHÚC MỪNG HOÀN THÀNH BÀI HỌC ──
            val infiniteTransition = rememberInfiniteTransition(label = "mascot_bounce")
            val offsetY by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -10f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "mascot_y"
            )

            // Linh vật vương miện chiến thắng 100%
            Image(
                painter = painterResource(id = R.drawable.mascot_victory),
                contentDescription = "CodeLingo Mascot Victory 100%",
                modifier = Modifier
                    .offset(y = offsetY.dp)
                    .size(180.dp),
                contentScale = ContentScale.Fit
            )
            
            Spacer(modifier = Modifier.height(18.dp))

            // Badge HOÀN HẢO! chỉ hiện khi perfect score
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

            // ── DASHBOARD THỐNG KÊ ──
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hàng 1: XP nhận được | Kim Cương nhận được (Gems)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        StatGridItem(
                            label = "XP TÍCH LŨY",
                            value = "+$animatedXP",
                            valueColor = CyberYellow,
                            icon = Icons.Default.WorkspacePremium
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        StatGridItem(
                            label = "KIM CƯƠNG",
                            value = "+$animatedGems 💎",
                            valueColor = CyberPrimary,
                            icon = Icons.Default.Diamond
                        )
                    }
                }

                // Hàng 2: Độ chính xác | Thời gian hoàn thành
                val totalSec = viewModel.lessonTotalTimeSec
                val timeString = if (totalSec >= 3600) {
                    "${totalSec / 3600}h ${(totalSec % 3600) / 60}m"
                } else if (totalSec >= 60) {
                    "${totalSec / 60}m ${totalSec % 60}s"
                } else {
                    "${totalSec}s"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        StatGridItem(
                            label = "CHÍNH XÁC",
                            value = "$animatedPercent%",
                            valueColor = CyberSecondary,
                            icon = Icons.Default.Percent
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        StatGridItem(
                            label = "THỜI GIAN",
                            value = timeString,
                            valueColor = CyberText,
                            icon = Icons.Default.Timer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Nút quay về lộ trình chính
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
