package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Chapter
import com.example.data.ChapterTheory
import com.example.data.ChapterTheoryData
import com.example.data.TheorySection
import com.example.ui.theme.*
import com.example.utils.CodeHighlighter
import com.example.utils.SoundPlayer

/**
 * [ChapterTheoryBottomSheet] - Cẩm nang lý thuyết toàn diện của từng chương.
 *
 * Cho phép người học:
 * 1. Đọc trước kiến thức cốt lõi trước khi vào làm bài tập / quiz.
 * 2. Xem code mẫu minh họa trực quan kèm kết quả thực thi (Output).
 * 3. Ghi nhớ các mẹo thực chiến và cạm bẫy dễ mất mạng (❤️) cần tránh.
 * 4. Nút bấm sẵn sàng làm bài học ngay.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterTheoryBottomSheet(
    chapter: Chapter,
    onDismiss: () -> Unit,
    onStartFirstLesson: (() -> Unit)? = null
) {
    val theory = remember(chapter.id) {
        ChapterTheoryData.getTheory(chapter.id) ?: ChapterTheory(
            chapterId = chapter.id,
            chapterNumber = chapter.id.filter { it.isDigit() }.toIntOrNull() ?: 1,
            chapterTitle = chapter.title,
            subtitle = chapter.subtitle,
            language = if (chapter.id.contains("c_")) "C" else "Python",
            summary = chapter.subtitle,
            sections = emptyList()
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CyberSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = CyberPrimary.copy(alpha = 0.6f))
        },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 20.dp)
        ) {
            // ── HEADER CẨM NANG ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Biểu tượng sách phát sáng
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberPrimary.copy(alpha = 0.15f))
                        .border(1.dp, CyberPrimary, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Tài liệu chương",
                        tint = CyberPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CyberSecondary.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "CHƯƠNG ${theory.chapterNumber} • ${theory.language.uppercase()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AppFont,
                                color = CyberSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = theory.chapterTitle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberText,
                        maxLines = 1
                    )
                }

                // Nút đóng
                IconButton(
                    onClick = {
                        SoundPlayer.playClick()
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CyberSurfaceLight.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Đóng",
                        tint = CyberText.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(color = CyberSurfaceLight.copy(alpha = 0.5f), thickness = 1.dp)

            // ── THÂN NỘI DUNG CUỘN ĐƯỢC ──
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Thẻ tóm tắt mở đầu
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CyberSurfaceLight.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Mục tiêu",
                            tint = CyberPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = theory.summary,
                            fontSize = 14.sp,
                            color = CyberText.copy(alpha = 0.9f),
                            lineHeight = 20.sp
                        )
                    }
                }

                // Danh sách từng mục kiến thức trọng tâm
                theory.sections.forEachIndexed { index, section ->
                    TheorySectionCard(section = section, language = theory.language)
                }

                // Bẫy lỗi thường gặp (Common Mistakes)
                if (theory.commonMistakes.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = CyberPink.copy(alpha = 0.08f),
                        border = BorderStroke(1.2.dp, CyberPink.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = "Cảnh báo lỗi",
                                    tint = CyberPink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "CẠM BẪY DỄ MẤT TIM (❤️) CẦN TRÁNH",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFont,
                                    color = CyberPink
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            theory.commonMistakes.forEach { mistake ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "• ",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberPink
                                    )
                                    Text(
                                        text = mistake,
                                        fontSize = 14.sp,
                                        color = CyberText.copy(alpha = 0.85f),
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // ── FOOTER: NÚT SẴN SÀNG LÀM BÀI ──
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .clickable {
                        SoundPlayer.playClick()
                        onDismiss()
                        onStartFirstLesson?.invoke()
                    },
                shape = RoundedCornerShape(24.dp),
                color = NavyHeroBg
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RocketLaunch,
                            contentDescription = "Học ngay",
                            tint = NavyHeroText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "SẴN SÀNG THỬ THÁCH 🚀",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont,
                            color = NavyHeroText,
                            letterSpacing = 0.5.sp
                        )
                    }
                    CircleArrowBadge(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0B2240),
                        size = 32.dp
                    )
                }
            }
        }
    }
}

/**
 * Thẻ hiển thị một mục kiến thức kèm code và mẹo
 */
@Composable
private fun TheorySectionCard(
    section: TheorySection,
    language: String
) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            kotlinx.coroutines.delay(2000)
            copied = false
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CyberSurfaceLight.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, CyberSurfaceLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Tiêu đề mục
            Text(
                text = section.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = CyberAccent
            )

            // Nội dung giải thích
            Text(
                text = section.content,
                fontSize = 16.sp,
                color = CyberText.copy(alpha = 0.85f),
                lineHeight = 24.sp
            )

            // Khối Code mẫu minh họa (nếu có)
            if (!section.codeExample.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CodeBackground)
                        .border(1.dp, CyberSurfaceLight.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    Column {
                        // Thanh tiêu đề macOS style của Terminal
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CodeToolbar)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 3 chấm tròn macOS
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {



                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "main.${if (language.equals("c", true)) "c" else "py"}",
                                fontSize = 12.sp,
                                fontFamily = JetBrainsMonoFont,
                                color = CyberMuted
                            )
                            Spacer(modifier = Modifier.weight(1f))

                            // Nút sao chép code
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(section.codeExample))
                                    copied = true
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Sao chép code",
                                    tint = if (copied) CyberPrimary else CyberMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // Phần thân hiển thị code
                        val darkTheme = IsDarkTheme
                        val highlighted = remember(section.codeExample, language, darkTheme) {
                            CodeHighlighter.highlightCode(section.codeExample, language, darkTheme)
                        }
                        Text(
                            text = highlighted,
                            color = CodeForeground,
                            fontSize = 14.sp,
                            fontFamily = JetBrainsMonoFont,
                            lineHeight = 20.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        )

                        // Kết quả Output (nếu có)
                        if (!section.output.isNullOrBlank()) {
                            HorizontalDivider(color = CyberSurfaceLight.copy(alpha = 0.3f), thickness = 1.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CodeBackground)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "OUTPUT KẾT QUẢ:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMonoFont,
                                    color = CyberMuted
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = section.output,
                                    fontSize = 12.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    color = CyberPrimary,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }

            // Mẹo hay (Tip)
            if (!section.tip.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSecondary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Mẹo",
                            tint = CyberSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = section.tip,
                            fontSize = 12.sp,
                            color = CyberSecondary,
                            lineHeight = 20.sp,
                            fontFamily = AppFont
                        )
                    }
                }
            }
        }
    }
}
