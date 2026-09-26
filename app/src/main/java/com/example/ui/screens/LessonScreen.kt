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

            // ── KHỐI CODE MÔ TẢ (nếu có) ──
            // Chỉ hiển thị khi câu hỏi có đoạn code đính kèm
            if (currentQuestion.codeSnippet.isNotEmpty()) {
                // TerminalCodeBlock: hiển thị code với syntax highlighting theo ngôn ngữ
                TerminalCodeBlock(code = currentQuestion.codeSnippet, language = progress.currentLanguage)

                // Nút Chạy thử Code trực tuyến (Interactive Sandbox Runner)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { viewModel.runCodeOnline(currentQuestion.codeSnippet, progress.currentLanguage) },
                        enabled = !viewModel.isRunningCode,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary.copy(alpha = 0.15f)),
                        border = BorderStroke(1.dp, CyberPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (viewModel.isRunningCode) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = CyberPrimary, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Đang biên dịch...", fontSize = 11.sp, color = CyberPrimary, fontFamily = JetBrainsMonoFont)
                        } else {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = CyberPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chạy thử Code (Sandbox)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberPrimary, fontFamily = JetBrainsMonoFont)
                        }
                    }
                }

                // Hiển thị Terminal Output nếu có kết quả
                if (viewModel.codeRunOutput != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0D1117),
                        border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF00E676)))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("TERMINAL OUTPUT", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFont, color = CyberPrimary)
                                }
                                IconButton(
                                    onClick = { viewModel.clearCodeRunOutput() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CyberMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = viewModel.codeRunOutput ?: "",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 12.sp,
                                color = Color(0xFFE6EDF3),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // ── PHẦN TRẢ LỜI ──
            if (currentQuestion.isTextInput()) {
                // DẠNG TEXT INPUT: người dùng gõ đoạn code vào ô TextField
                // enabled = false sau khi đã kiểm tra → khóa ô nhập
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
                            // Sau khi check → khóa tất cả nút (không cho chọn lại)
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
                        Row(verticalAlignment = Alignment.Top) {
                            // Icon check ✓ (đúng) hoặc X (sai)
                            Icon(
                                imageVector = if (viewModel.isCorrectAnswer) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = "Status icon",
                                tint = if (viewModel.isCorrectAnswer) CyberPrimary else CyberAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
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
                // Nút TIẾP TỤC (sau khi đã check)
                // Label thay đổi: "TIẾP TỤC CHẠY..." (còn câu) hoặc "XUẤT BÁO CÁO..." (câu cuối)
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

    // ── DIALOG GIA SƯ AI (GEMINI EXPLAINER) ──
    if (viewModel.isAskingAi || viewModel.aiExplanation != null) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { viewModel.clearAiExplanation() }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = CyberYellow.copy(alpha = 0.35f), radius = 18.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.6f, backgroundAlpha = 0.95f)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🤖", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "GIA SƯ AI CODELINGO",
                                color = CyberYellow,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                fontFamily = JetBrainsMonoFont
                            )
                        }
                        IconButton(
                            onClick = { viewModel.clearAiExplanation() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = CyberMuted)
                        }
                    }

                    HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

                    if (viewModel.isAskingAi) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = CyberYellow, modifier = Modifier.size(36.dp))
                            Text(
                                text = "Google Gemini AI đang suy luận và phân tích câu trả lời...",
                                color = CyberMuted,
                                fontSize = 12.sp,
                                fontFamily = JetBrainsMonoFont,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (viewModel.aiExplanation != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 350.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = viewModel.aiExplanation ?: "",
                                color = Color.White,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                fontFamily = JetBrainsMonoFont
                            )
                        }

                        Button(
                            onClick = { viewModel.clearAiExplanation() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberYellow),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(42.dp)
                        ) {
                            Text(
                                text = "ĐÃ HIỂU, TIẾP TỤC HỌC! 🚀",
                                color = CyberBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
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
            // Icon sét (bolt) màu xanh cyber
            Icon(
                imageVector = Icons.Default.OfflineBolt,
                contentDescription = "Complete bolt",
                tint = CyberPrimary,
                modifier = Modifier.size(72.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))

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
