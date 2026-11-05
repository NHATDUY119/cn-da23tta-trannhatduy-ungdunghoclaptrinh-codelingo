package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import com.example.utils.CodeHighlighter
import com.example.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        // ── HEADER CHUẨN BENTO (Không dùng nút Back dư thừa vì Sổ lỗi là tab chính) ──
        PageIntro(
            title = "Sổ lỗi",
            description = "Ôn lại các câu trả lời sai và xem ghi chú từ Gia sư AI."
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ── BENTO PILL TAB SWITCHER (2 TAB ĐỘC LẬP VỚI VECTOR ICON) ──
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = IceBlueContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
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
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = if (tab0Active) NavyHeroBg else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = null,
                            tint = if (tab0Active) NavyHeroAccent else CyberMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Lỗi sai (${mistakes.size})",
                            color = if (tab0Active) NavyHeroText else CyberMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont
                        )
                    }
                }

                // Tab 2: Ghi chú AI
                val tab1Active = selectedTab == 1
                Surface(
                    onClick = {
                        selectedTab = 1
                        viewModel.mistakeBookActiveTab = 1
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = if (tab1Active) NavyHeroBg else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = if (tab1Active) NavyHeroAccent else CyberMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ghi chú (${aiNotes.size})",
                            color = if (tab1Active) NavyHeroText else CyberMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ── NỘI DUNG TAB ──
        Crossfade(targetState = selectedTab, label = "TabContentAnimation") { currentTab ->
            if (currentTab == 0) {
                // ==========================================
                // TAB 0: LUYỆN TẬP GỠ LỖI CÂU HỎI SAI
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
                            modifier = Modifier.size(160.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Chưa có câu trả lời sai",
                            color = CyberText,
                            fontFamily = AppFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Các câu trả lời sai sẽ xuất hiện ở đây để bạn ôn lại. Tiếp tục học nhé!",
                            color = CyberMuted,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                } else {
                    val safeIndex = viewModel.activeMistakeIndex.coerceIn(0, mistakes.size - 1)
                    val mistake = mistakes[safeIndex]
                    val optionsList = remember(mistake) { mistake.optionsJson.split("||") }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Thẻ câu hỏi ôn tập
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = IceBlueContainer,
                            border = BorderStroke(1.dp, CyberSurfaceLight)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = CyberSurface
                                    ) {
                                        Text(
                                            text = "CÂU SAI ${safeIndex + 1}/${mistakes.size}",
                                            color = StatusError,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            fontFamily = AppFont,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = mistake.lessonTitle,
                                        color = CyberPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        fontFamily = AppFont
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = mistake.questionText,
                                    color = CyberText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 24.sp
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
                                    val prefix = ('A' + idx).toString()

                                    val cardBg = when {
                                        isChecked && isCorrect -> StatusSuccessBg
                                        isChecked && isSelected && !isCorrect -> StatusErrorBg
                                        isSelected -> NavyHeroBg
                                        else -> CyberSurface
                                    }
                                    val cardBorder = when {
                                        isChecked && isCorrect -> StatusSuccess
                                        isChecked && isSelected && !isCorrect -> StatusError
                                        isSelected -> NavyHeroBg
                                        else -> CyberSurfaceLight
                                    }
                                    val textColor = when {
                                        isChecked && isCorrect -> StatusSuccessText
                                        isChecked && isSelected && !isCorrect -> StatusErrorText
                                        isSelected -> NavyHeroText
                                        else -> CyberText
                                    }

                                    Surface(
                                        onClick = { if (!isChecked) viewModel.selectMistakeOption(idx) },
                                        shape = RoundedCornerShape(20.dp),
                                        color = cardBg,
                                        border = BorderStroke(
                                            if (isSelected || (isChecked && isCorrect)) 1.5.dp else 1.dp,
                                            cardBorder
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
                                                color = when {
                                                    isChecked && isCorrect -> StatusSuccess
                                                    isChecked && isSelected && !isCorrect -> StatusError
                                                    isSelected -> NavyHeroSurface
                                                    else -> IceBlueContainer
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = prefix,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontFamily = AppFont,
                                                        color = when {
                                                            isChecked && (isCorrect || isSelected) -> Color.White
                                                            isSelected -> NavyHeroAccent
                                                            else -> CyberPrimary
                                                        }
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = option,
                                                color = textColor,
                                                fontSize = 14.sp,
                                                fontFamily = JetBrainsMonoFont,
                                                fontWeight = if (isSelected || (isChecked && isCorrect)) FontWeight.Bold else FontWeight.Medium,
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

                        // Phản hồi đáp án sau khi kiểm tra (Xanh lá cho Đúng, Đỏ cho Sai)
                        if (viewModel.isMistakeAnswerChecked) {
                            val isOk = viewModel.isMistakeCorrect
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = if (isOk) StatusSuccessBg else StatusErrorBg,
                                border = BorderStroke(1.5.dp, if (isOk) StatusSuccess else StatusError)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = if (isOk) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = if (isOk) StatusSuccess else StatusError,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isOk) "Đã khắc phục thành công (+2 XP)" else "Chưa chính xác, hãy xem lại gợi ý",
                                            color = if (isOk) StatusSuccessText else StatusErrorText,
                                            fontWeight = FontWeight.ExtraBold,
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

                        Spacer(modifier = Modifier.height(4.dp))

                        // Nút hành động Submit / Tiếp theo
                        if (!viewModel.isMistakeAnswerChecked) {
                            val canSubmit = if (mistake.isTextInput()) viewModel.inputTextAnswer.isNotBlank() else viewModel.selectedMistakeOptionIdx != null
                            FriendlyButton(
                                onClick = { viewModel.checkMistakeAnswer(mistake) },
                                containerColor = NavyHeroBg,
                                accentColor = NavyHeroBg,
                                enabled = canSubmit,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Kiểm tra đáp án",
                                    color = if (canSubmit) NavyHeroText else CyberMuted,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }
                        } else {
                            val isOk = viewModel.isMistakeCorrect
                            FriendlyButton(
                                onClick = { viewModel.nextMistakePage(mistake, mistakes.size) },
                                containerColor = if (isOk) StatusSuccess else StatusError,
                                accentColor = if (isOk) StatusSuccess else StatusError,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Câu tiếp theo",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            } else {
                // ==========================================
                // TAB 1: GHI CHÚ AI (ROOM DATABASE)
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
                            color = CyberText,
                            fontFamily = AppFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Khi hỏi Gia sư AI trong bài học, hãy bấm nút \"Lưu ghi chú (+2 XP)\" để lưu lại kiến thức quan trọng tại đây.",
                            color = CyberMuted,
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
                                    Toast.makeText(context, "Đã sao chép ghi chú vào bộ nhớ tạm!", Toast.LENGTH_SHORT).show()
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

@Composable
fun AiNoteCard(
    note: AiNoteEntity,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onRunPlayground: (code: String, lang: String) -> Unit
) {
    val formattedTime = remember(note.timestamp) {
        try {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))
        } catch (_: Exception) {
            ""
        }
    }

    val extractedCode = remember(note.explanation, note.codeSnippet) {
        CodeHighlighter.extractFirstCodeBlock(note.explanation)
            ?: note.codeSnippet.takeIf { it.isNotBlank() }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Thẻ Ghi chú
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NavyHeroBg
                    ) {
                        Text(
                            text = note.language.uppercase(),
                            color = NavyHeroText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            fontFamily = AppFont,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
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

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(StatusErrorBg)
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Xóa ghi chú",
                        tint = StatusError,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Câu hỏi gốc
            if (note.questionText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IceBlueContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = null,
                            tint = CyberPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = note.questionText,
                            color = CyberText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            if (note.codeSnippet.isNotBlank()) {
                TerminalCodeBlock(code = note.codeSnippet, language = note.language)
            }

            AiMarkdownView(
                rawText = note.explanation,
                defaultLanguage = note.language,
                boldColor = CyberPrimary,
                codeColor = CyberSecondary,
                codeBgColor = CyberSurfaceLight
            )

            HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

            // Hàng Action Buttons: Sao chép & Mở trong Terminal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CyberSurfaceLight),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberText),
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Sao chép", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                if (!extractedCode.isNullOrBlank()) {
                    Button(
                        onClick = { onRunPlayground(extractedCode, note.language) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyHeroBg,
                            contentColor = NavyHeroText
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.3f).heightIn(min = 44.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terminal,
                            contentDescription = "Run",
                            tint = NavyHeroAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mở trong Terminal",
                            color = NavyHeroText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            fontFamily = AppFont
                        )
                    }
                }
            }
        }
    }
}
