package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
    val barsPadding = LocalScaffoldBarsPadding.current
    val displayedMistake = if (selectedTab == 0) viewModel.resolveActiveMistake(mistakes) else null

    LaunchedEffect(selectedTab, displayedMistake?.questionId, mistakes.size) {
        if (selectedTab == 0) {
            viewModel.bindMistakeState(displayedMistake, mistakes)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .imePadding()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            },
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp + barsPadding.calculateTopPadding(),
            bottom = 24.dp + barsPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "intro") {
            PageIntro(
                title = "Sổ lỗi",
                description = "Ôn lại các câu trả lời sai và xem ghi chú từ Gia sư AI."
            )
        }

        item(key = "tabs") {
            MistakeTabSwitcher(
                selectedTab = selectedTab,
                mistakeCount = mistakes.size,
                noteCount = aiNotes.size,
                onSelect = { tab ->
                    selectedTab = tab
                    viewModel.mistakeBookActiveTab = tab
                }
            )
        }

        if (selectedTab == 0) {
            val mistake = displayedMistake

            if (mistake == null) {
                item(key = "empty_mistakes") {
                    MistakeEmptyStateCard(
                        imageRes = R.drawable.mascot_victory,
                        imageDesc = "Zero Mistakes Mascot Victory",
                        badgeText = "SỔ LỖI SẠCH BÓNG",
                        badgeBg = StatusSuccessBg,
                        badgeColor = StatusSuccessText,
                        title = "Chưa có câu trả lời sai",
                        description = "Câu làm sai sẽ được lưu tại đây để bạn ôn lại an toàn (không mất tim) và nhận +2 XP cho mỗi câu khắc phục đúng trong ngày.",
                        actionLabel = "Quay lại lộ trình học",
                        onAction = { viewModel.navigateTo(AppScreen.HOME) }
                    )
                }
            } else {
                val qId = mistake.questionId
                val displayIdx = mistakes.indexOfFirst { it.questionId == qId }.takeIf { it >= 0 }
                    ?: viewModel.activeMistakeIndex.coerceIn(0, (mistakes.size - 1).coerceAtLeast(0))
                val totalCount = maxOf(mistakes.size, displayIdx + 1)
                val inferredLanguage = inferLanguageFromChapter(mistake.chapterId)
                val isChecked = viewModel.isMistakeCheckedFor(qId)
                val isOk = viewModel.isMistakeCorrectFor(qId)
                val selectedOption = viewModel.mistakeSelectedOptionFor(qId)
                val typedAnswer = viewModel.mistakeInputTextFor(qId)

                if (mistakes.size > 1) {
                    item(key = "mistake_selector") {
                        MistakeQueueSelector(
                            mistakes = mistakes,
                            activeQuestionId = qId,
                            onSelectMistake = { target ->
                                focusManager.clearFocus()
                                viewModel.selectMistakeItem(target, mistakes)
                            }
                        )
                    }
                }

                item(key = "review_hero_$qId") {
                    NavyHeroCard(shape = RoundedCornerShape(26.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = NavyHeroSurface
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            LanguageLogo(language = inferredLanguage, size = 15.dp)
                                            Text(
                                                text = "Câu ${displayIdx + 1}/$totalCount",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyHeroAccent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    if (mistakes.size > 1) {
                                        Surface(
                                            onClick = {
                                                focusManager.clearFocus()
                                                viewModel.stepMistake(-1, mistake, mistakes)
                                            },
                                            shape = CircleShape,
                                            color = NavyHeroSurface,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                                    contentDescription = "Câu trước",
                                                    tint = NavyHeroText,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                focusManager.clearFocus()
                                                viewModel.stepMistake(1, mistake, mistakes)
                                            },
                                            shape = CircleShape,
                                            color = NavyHeroSurface,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = "Câu tiếp",
                                                    tint = NavyHeroText,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = mistake.lessonTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NavyHeroMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 10.dp)
                                )
                            }

                            LinearProgressIndicator(
                                progress = { (displayIdx + 1).toFloat() / totalCount.coerceAtLeast(1).toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = NavyHeroAccent,
                                trackColor = NavyHeroSurface
                            )

                            Text(
                                text = mistake.questionText,
                                color = NavyHeroText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }

                if (mistake.codeSnippet.isNotBlank()) {
                    item(key = "review_code_$qId") {
                        TerminalCodeBlock(
                            code = mistake.codeSnippet,
                            language = inferredLanguage
                        )
                    }
                }

                item(key = "review_answer_$qId") {
                    if (mistake.isTextInput()) {
                        OutlinedTextField(
                            value = typedAnswer,
                            onValueChange = { if (!isChecked) viewModel.updateMistakeInputText(it, qId) },
                            label = { Text("Nhập phần điền vào '...' hoặc đoạn code đúng", color = CyberMuted, fontSize = 12.sp) },
                            textStyle = LocalTextStyle.current.copy(
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 14.sp
                            ),
                            minLines = 1,
                            maxLines = 4,
                            enabled = !isChecked,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberPrimary,
                                unfocusedBorderColor = CyberSurfaceLight,
                                focusedTextColor = CyberText,
                                unfocusedTextColor = CyberText,
                                focusedContainerColor = CyberSurface,
                                unfocusedContainerColor = CyberSurface
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        val optionsList = remember(qId, mistake.optionsJson) { mistake.optionsJson.split("||") }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            optionsList.forEachIndexed { idx, option ->
                                MistakeOptionRow(
                                    prefix = ('A' + idx).toString(),
                                    option = option,
                                    isSelected = selectedOption == idx,
                                    isChecked = isChecked,
                                    isCorrect = mistake.correctAnswerIdx == idx,
                                    onSelect = { viewModel.selectMistakeOption(idx, qId) }
                                )
                            }
                        }
                    }
                }

                if (isChecked) {
                    item(key = "review_feedback_$qId") {
                        val xpEarned = viewModel.mistakeLastAwardedXp
                        val feedbackTitle = when {
                            isOk && xpEarned > 0 -> "Đã khắc phục thành công (+$xpEarned XP)"
                            isOk -> "Đã khắc phục (câu này đã nhận +2 XP hôm nay)"
                            else -> "Chưa chính xác · Ôn Sổ lỗi không mất tim"
                        }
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
                                        text = feedbackTitle,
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
                }

                item(key = "review_action_$qId") {
                    if (!isChecked) {
                        val canSubmit = if (mistake.isTextInput()) {
                            typedAnswer.isNotBlank()
                        } else {
                            selectedOption != null
                        }
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.checkMistakeAnswer(mistake)
                            },
                            enabled = canSubmit,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyHeroBg,
                                contentColor = NavyHeroText,
                                disabledContainerColor = IceBlueContainer,
                                disabledContentColor = CyberMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            Text(
                                text = "Kiểm tra đáp án",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                fontFamily = AppFont
                            )
                        }
                    } else if (isOk) {
                        Button(
                            onClick = { viewModel.nextMistakePage(mistake, mistakes) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusSuccess,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            Text(
                                text = if (mistakes.count { it.questionId != qId } == 0) "Hoàn tất ôn tập" else "Câu tiếp theo",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                fontFamily = AppFont
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.retryMistake(mistake) },
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.5.dp, NavyHeroBg),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyHeroBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                            ) {
                                Text(
                                    text = "Thử lại",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    fontFamily = AppFont
                                )
                            }
                            Button(
                                onClick = { viewModel.nextMistakePage(mistake, mistakes) },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StatusError,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                            ) {
                                Text(
                                    text = "Câu tiếp theo",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    fontFamily = AppFont
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (aiNotes.isEmpty()) {
                item(key = "empty_notes") {
                    MistakeEmptyStateCard(
                        imageRes = R.drawable.mascot_thinking,
                        imageDesc = "Empty Notes Mascot",
                        badgeText = "CẨM NANG GIA SƯ AI",
                        badgeBg = IceBlueContainer,
                        badgeColor = CyberPrimary,
                        title = "Chưa có ghi chú AI",
                        description = "Khi hỏi Gia sư AI trong lúc làm bài, hãy bấm \"Lưu ghi chú (+2 XP)\" để lưu lại kiến thức quan trọng tại đây."
                    )
                }
            } else {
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

private fun inferLanguageFromChapter(chapterId: String): String {
    val normalized = chapterId.lowercase(Locale.ROOT)
    return if (normalized.startsWith("c_") || normalized.contains("_c")) "C" else "Python"
}

@Composable
private fun MistakeQueueSelector(
    mistakes: List<MistakeEntity>,
    activeQuestionId: String,
    onSelectMistake: (MistakeEntity) -> Unit
) {
    val listState = rememberLazyListState()
    val activeIdx = remember(mistakes, activeQuestionId) {
        mistakes.indexOfFirst { it.questionId == activeQuestionId }.coerceAtLeast(0)
    }
    LaunchedEffect(activeIdx) {
        if (mistakes.isNotEmpty()) {
            listState.animateScrollToItem(activeIdx)
        }
    }

    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(mistakes, key = { _, item -> item.questionId }) { idx, item ->
            val selected = item.questionId == activeQuestionId
            Surface(
                onClick = { onSelectMistake(item) },
                shape = CircleShape,
                color = if (selected) NavyHeroBg else CyberSurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) NavyHeroBg else CyberSurfaceLight
                )
            ) {
                Text(
                    text = "Câu ${idx + 1}",
                    color = if (selected) NavyHeroText else CyberText,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontFamily = AppFont,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun MistakeTabSwitcher(
    selectedTab: Int,
    mistakeCount: Int,
    noteCount: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = IceBlueContainer,
        border = BorderStroke(1.dp, CyberSurfaceLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MistakeTabButton(
                label = "Lỗi sai ($mistakeCount)",
                icon = Icons.Default.BugReport,
                selected = selectedTab == 0,
                onClick = { onSelect(0) },
                modifier = Modifier.weight(1f)
            )
            MistakeTabButton(
                label = "Ghi chú ($noteCount)",
                icon = Icons.Default.Bookmark,
                selected = selectedTab == 1,
                onClick = { onSelect(1) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MistakeTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        shape = RoundedCornerShape(17.dp),
        color = if (selected) NavyHeroBg else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) NavyHeroAccent else CyberMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (selected) NavyHeroText else CyberMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = AppFont,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun MistakeEmptyStateCard(
    imageRes: Int,
    imageDesc: String,
    badgeText: String,
    badgeBg: Color,
    badgeColor: Color,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceLight),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .background(IceBlueContainer)
                    .border(1.5.dp, CyberSurfaceLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = imageDesc,
                    modifier = Modifier.size(96.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = badgeBg
            ) {
                Text(
                    text = badgeText,
                    color = badgeColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = AppFont,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }

            Text(
                text = title,
                color = CyberText,
                fontFamily = AppFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = description,
                color = CyberMuted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 21.sp
            )

            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    onClick = onAction,
                    shape = RoundedCornerShape(20.dp),
                    color = NavyHeroBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = actionLabel,
                            color = NavyHeroText,
                            fontFamily = AppFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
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
}

@Composable
private fun MistakeOptionRow(
    prefix: String,
    option: String,
    isSelected: Boolean,
    isChecked: Boolean,
    isCorrect: Boolean,
    onSelect: () -> Unit
) {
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
        onClick = { if (!isChecked) onSelect() },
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

    var isExpanded by remember(note.id) { mutableStateOf(false) }
    val hasLongExplanation = note.explanation.length > 260

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceLight),
        shadowElevation = 2.dp,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = IceBlueContainer,
                        border = BorderStroke(1.dp, CyberSurfaceLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            LanguageLogo(language = note.language, size = 14.dp)
                            Text(
                                text = note.language.uppercase(Locale.ROOT),
                                color = CyberPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                fontFamily = AppFont
                            )
                        }
                    }
                    if (formattedTime.isNotBlank()) {
                        Text(
                            text = formattedTime,
                            color = CyberMuted,
                            fontSize = 12.sp,
                            fontFamily = AppFont
                        )
                    }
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

            val displayedExplanation = remember(note.explanation, isExpanded, hasLongExplanation) {
                if (!hasLongExplanation || isExpanded) {
                    note.explanation
                } else {
                    note.explanation.take(260).trimEnd() + "…"
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = IceBlueContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AiMarkdownView(
                        rawText = displayedExplanation,
                        defaultLanguage = note.language,
                        boldColor = CyberPrimary,
                        codeColor = CyberSecondary,
                        codeBgColor = CyberSurfaceLight
                    )
                    if (hasLongExplanation) {
                        Text(
                            text = if (isExpanded) "Thu gọn" else "Xem đầy đủ",
                            color = CyberPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont,
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable { isExpanded = !isExpanded }
                                .padding(vertical = 2.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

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
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sao chép",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (!extractedCode.isNullOrBlank()) {
                    Button(
                        onClick = { onRunPlayground(extractedCode, note.language) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyHeroBg,
                            contentColor = NavyHeroText
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 44.dp),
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
                            text = "Mở Terminal",
                            color = NavyHeroText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            fontFamily = AppFont,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
