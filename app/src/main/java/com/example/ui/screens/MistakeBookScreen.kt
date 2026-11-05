package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import com.example.utils.CodeHighlighter
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ╔══════════════════════════════════════════════════════════════════════╗
// ║          Sổ lỗi AI (MistakeBookScreen)            ║
// ║                                                                      ║
// ║  Bao gồm 2 Không gian Học tập Độc lập:                               ║
// ║    1. Tab "Câu hỏi sai": Luyện tập sửa bug các câu hỏi làm sai       ║
// ║       để gỡ điểm, nhận +2 XP và xóa khỏi sổ lỗi.                    ║
// ║    2. Tab "Ghi chú AI": Cẩm nang lưu trữ tri thức sâu sắc từ   ║
// ║       Gia sư AI, hỗ trợ xem ngoại tuyến, sao chép và nạp trực tiếp   ║
// ║       sang Sân chơi Lập trình (Playground).                          ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun MistakeBookScreen(
    viewModel: AppViewModel,
    mistakes: List<MistakeEntity>
) {
    val aiNotes by viewModel.aiNotesList.collectAsState()
    var selectedTab by remember { mutableIntStateOf(viewModel.mistakeBookActiveTab) }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // ── TOP BAR: TIÊU ĐỀ & NÚT TRỞ VỀ ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(AppScreen.HOME) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Trở về",
                    tint = CyberPrimary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sổ lỗi",
                    color = CyberPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = AppFont,
                    letterSpacing = 0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Ôn câu trả lời sai và đọc ghi chú AI",
                    color = CyberMuted,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ── CYBER TAB SWITCHER (2 TAB ĐỘC LẬP) ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.3f, backgroundAlpha = 0.15f)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Tab 1: Câu hỏi sai
            val tab0Active = selectedTab == 0
            Surface(
                onClick = {
                    selectedTab = 0
                    viewModel.mistakeBookActiveTab = 0
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (tab0Active) CyberAccent.copy(alpha = 0.2f) else Color.Transparent,
                border = BorderStroke(1.dp, if (tab0Active) CyberAccent else Color.Transparent)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("⚠️", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Lỗi sai (${mistakes.size})",
                        color = if (tab0Active) CyberAccent else CyberMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AppFont
                    )
                }
            }

            // Tab 2: Bí kíp AI
            val tab1Active = selectedTab == 1
            Surface(
                onClick = {
                    selectedTab = 1
                    viewModel.mistakeBookActiveTab = 1
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (tab1Active) CyberYellow.copy(alpha = 0.2f) else Color.Transparent,
                border = BorderStroke(1.dp, if (tab1Active) CyberYellow else Color.Transparent)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("⭐", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ghi chú (${aiNotes.size})",
                        color = if (tab1Active) CyberYellow else CyberMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AppFont
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ── NỘI DUNG TAB ──
        Crossfade(targetState = selectedTab, label = "TabContentAnimation") { currentTab ->
            if (currentTab == 0) {
                // ==========================================
                // TAB 0: LUYỆN TẬP GỠ LỖI Câu hỏi sai
                // ==========================================
                if (mistakes.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.mascot_victory),
                            contentDescription = "Zero Mistakes Mascot Victory",
                            modifier = Modifier.size(170.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Chưa có câu trả lời sai",
                            color = CyberPrimary,
                            fontFamily = AppFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Các câu trả lời sai sẽ xuất hiện ở đây để bạn ôn lại. Tiếp tục học nhé!",
                            color = CyberText,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                } else {
                    // Hiển thị bài tập sửa lỗi
                    val safeIndex = viewModel.activeMistakeIndex.coerceIn(0, mistakes.size - 1)
                    val mistake = mistakes[safeIndex]
                    val optionsList = remember(mistake) { mistake.optionsJson.split("||") }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header Sổ lỗi
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.mascot_wrong),
                                    contentDescription = "Mascot Sad Over Bugs",
                                    modifier = Modifier.size(52.dp),
                                    contentScale = ContentScale.Fit
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "SỔ TAY ÔN TẬP CÂU SAI",
                                        color = CyberAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        fontFamily = AppFont
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Còn ${mistakes.size} lỗi cần fix! Gỡ bug chuẩn xác để nhận +2 XP nào! 🐛",
                                        color = CyberText,
                                        fontSize = 12.sp,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }

                        // Thẻ câu hỏi
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neonGlow(color = CyberSecondary.copy(alpha = 0.15f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.3f, backgroundAlpha = 0.1f)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "LỖI SAI ${safeIndex + 1}/${mistakes.size} • ${mistake.lessonTitle}",
                                    color = CyberSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    fontFamily = AppFont
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = mistake.questionText,
                                    color = CyberText,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        // Code snippet (nếu có)
                        if (mistake.codeSnippet.isNotEmpty()) {
                            TerminalCodeBlock(code = mistake.codeSnippet)
                        }

                        // Phần trả lời
                        if (mistake.isTextInput()) {
                            OutlinedTextField(
                                value = viewModel.inputTextAnswer,
                                onValueChange = { if (!viewModel.isMistakeAnswerChecked) viewModel.updateInputTextAnswer(it) },
                                label = { Text("Gõ đoạn code sửa lỗi chính xác", color = CyberMuted, fontSize = 12.sp) },
                                singleLine = true,
                                enabled = !viewModel.isMistakeAnswerChecked,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberPrimary,
                                    unfocusedBorderColor = CyberSurfaceLight,
                                    focusedTextColor = CyberText,
                                    unfocusedTextColor = CyberText
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                optionsList.forEachIndexed { idx, option ->
                                    val isSelected = (viewModel.selectedMistakeOptionIdx == idx)
                                    val isChecked = viewModel.isMistakeAnswerChecked
                                    val isCorrect = mistake.correctAnswerIdx == idx

                                    val btnColor = when {
                                        isChecked && isCorrect -> CyberPrimary.copy(alpha = 0.2f)
                                        isChecked && isSelected && !isCorrect -> CyberAccent.copy(alpha = 0.2f)
                                        isSelected -> CyberSurfaceLight
                                        else -> CyberSurface
                                    }

                                    FriendlyButton(
                                        onClick = { viewModel.selectMistakeOption(idx) },
                                        containerColor = btnColor,
                                        accentColor = if (isSelected) CyberSecondary else CyberSurfaceLight,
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
                                            fontSize = 14.sp,
                                            fontFamily = AppFont,
                                            textAlign = TextAlign.Start,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        // Phản hồi đáp án sau khi kiểm tra
                        if (viewModel.isMistakeAnswerChecked) {
                            val glowColor = if (viewModel.isMistakeCorrect) CyberPrimary else CyberAccent
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .neonGlow(color = glowColor.copy(alpha = 0.3f), radius = 20.dp, shape = RoundedCornerShape(24.dp))
                                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.5f, backgroundAlpha = 0.2f)
                            ) {
                                Row(modifier = Modifier.padding(16.dp)) {
                                    Icon(
                                        imageVector = if (viewModel.isMistakeCorrect) Icons.Default.OfflinePin else Icons.Default.Dangerous,
                                        contentDescription = "Validation status",
                                        tint = if (viewModel.isMistakeCorrect) CyberPrimary else CyberAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (viewModel.isMistakeCorrect) "ĐÃ KHẮC PHỤC THÀNH CÔNG! +2 XP 🌟" else "VẪN CHƯA ĐÚNG! ❌",
                                            color = if (viewModel.isMistakeCorrect) CyberPrimary else CyberAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            fontFamily = AppFont
                                        )
                                        if (mistake.explanation.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = mistake.explanation,
                                                color = CyberText,
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Nút hành động Submit / Tiếp theo
                        if (!viewModel.isMistakeAnswerChecked) {
                            FriendlyButton(
                                onClick = { viewModel.checkMistakeAnswer(mistake) },
                                containerColor = CyberPrimary,
                                accentColor = CyberPrimary,
                                enabled = if (mistake.isTextInput()) viewModel.inputTextAnswer.isNotBlank() else viewModel.selectedMistakeOptionIdx != null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "KIỂM TRA BẢN VÁ (SUBMIT)",
                                    color = if ((mistake.isTextInput() && viewModel.inputTextAnswer.isNotBlank()) || (!mistake.isTextInput() && viewModel.selectedMistakeOptionIdx != null)) CyberSurface else CyberMuted,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        } else {
                            FriendlyButton(
                                onClick = { viewModel.nextMistakePage(mistake, mistakes.size) },
                                containerColor = CyberSecondary,
                                accentColor = CyberSecondary,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Tiếp theo",
                                    color = CyberSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            } else {
                // ==========================================
                // TAB 1: Ghi chú AI (ROOM DATABASE)
                // ==========================================
                if (aiNotes.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.mascot_thinking),
                            contentDescription = "Empty Notes Mascot",
                            modifier = Modifier.size(150.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Chưa có ghi chú AI",
                            color = CyberYellow,
                            fontFamily = AppFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Khi làm bài tập và hỏi Gia sư AI, hãy chạm vào nút \"⭐ Lưu bí kíp (+2 XP)\" để lưu lại những phân tích tư duy lập trình đắt giá tại đây nhé! 📖",
                            color = CyberText,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        items(aiNotes, key = { it.id }) { note ->
                            AiNoteCard(
                                note = note,
                                onDelete = { viewModel.deleteAiNote(note) },
                                onCopy = {
                                    clipboardManager.setText(AnnotatedString(note.explanation))
                                    Toast.makeText(context, "Đã sao chép bí kíp vào bộ nhớ tạm! 📋", Toast.LENGTH_SHORT).show()
                                },
                                onRunPlayground = { code, lang ->
                                    viewModel.launchPlaygroundWithCode(code, lang)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Thẻ hiển thị một Bí kíp AI đã lưu trong Room Database.
 */
@Composable
fun AiNoteCard(
    note: AiNoteEntity,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onRunPlayground: (code: String, lang: String) -> Unit
) {
    val isDark = IsDarkTheme
    val boldColor = CyberPrimary
    val codeColor = CyberSecondary
    val codeBgColor = CyberSurfaceLight


    val formattedTime = remember(note.timestamp) {
        try {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))
        } catch (_: Exception) {
            ""
        }
    }

    // Trích xuất code block nếu có trong bài giải thích hoặc trong snippet ban đầu
    val extractedCode = remember(note.explanation, note.codeSnippet) {
        CodeHighlighter.extractFirstCodeBlock(note.explanation)
            ?: note.codeSnippet.takeIf { it.isNotBlank() }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CyberSurface,
        border = BorderStroke(1.2.dp, CyberYellow.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .neonGlow(color = CyberYellow.copy(alpha = 0.12f), radius = 12.dp, shape = RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Thẻ Bí kíp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyberPrimary.copy(alpha = 0.15f),
                        border = BorderStroke(0.8.dp, CyberPrimary)
                    ) {
                        Text(
                            text = note.language.uppercase(),
                            color = CyberPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            fontFamily = AppFont,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formattedTime,
                        color = CyberMuted,
                        fontSize = 12.sp,
                        fontFamily = AppFont
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Note",
                        tint = CyberAccent.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Câu hỏi gốc
            if (note.questionText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceLight.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📌", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = note.questionText,
                            color = CyberText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Đoạn code gốc đính kèm (nếu có)
            if (note.codeSnippet.isNotBlank()) {
                TerminalCodeBlock(code = note.codeSnippet, language = note.language)
            }

            // Nội dung giải thích từ Gia sư AI (Hỗ trợ hiển thị Code Block chuyên nghiệp)
            AiMarkdownView(
                rawText = note.explanation,
                defaultLanguage = note.language,
                boldColor = boldColor,
                codeColor = codeColor,
                codeBgColor = codeBgColor
            )

            HorizontalDivider(color = CyberSurfaceLight.copy(alpha = 0.5f), thickness = 0.8.dp)

            // Hàng Action Buttons: Sao chép & Chạy thử Playground
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberMuted.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberText),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Sao chép", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                if (!extractedCode.isNullOrBlank()) {
                    Button(
                        onClick = { onRunPlayground(extractedCode, note.language) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, CyberPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f).heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Run",
                            tint = CyberPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "▶ Sân chơi Code",
                            color = CyberPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = AppFont
                        )
                    }
                }
            }
        }
    }
}
