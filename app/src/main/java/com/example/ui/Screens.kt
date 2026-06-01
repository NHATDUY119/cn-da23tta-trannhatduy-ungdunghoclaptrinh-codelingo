package com.example.ui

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

@Composable
fun CodeLingoSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.splash_screen),
            contentDescription = "CodeLingo Splash Screen",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun AppNavigationContainer(viewModel: AppViewModel) {
    val progress by viewModel.userProgress.collectAsState()
    val completedLessons by viewModel.lessonProgressList.collectAsState()
    val mistakes by viewModel.mistakesList.collectAsState()

    val safeProgress = progress ?: UserProgress()

    // Filter mistakes based on selected language
    val filteredMistakes = remember(mistakes, safeProgress.currentLanguage) {
        val languageChapters = LessonData.getChapters(safeProgress.currentLanguage).map { it.id }
        mistakes.filter { it.chapterId in languageChapters }
    }

    // Manage general Dialog popups
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showHeartDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack),
        topBar = {
            if (viewModel.currentScreen != AppScreen.LESSON) {
                LingoHeader(
                    xp = safeProgress.xp,
                    hearts = safeProgress.hearts,
                    streak = safeProgress.streak,
                    currentLanguage = safeProgress.currentLanguage,
                    onLangClick = { showLanguageDialog = true },
                    onShopClick = { showHeartDialog = true },
                    onSettingsClick = { showSettingsDialog = true }
                )
            }
        },
        bottomBar = {
            if (viewModel.currentScreen != AppScreen.LESSON) {
                BottomNavigationBar(
                    currentScreen = viewModel.currentScreen,
                    onScreenSelected = { viewModel.navigateTo(it) },
                    hasMistakes = filteredMistakes.isNotEmpty()
                )
            }
        },
        contentWindowInsets = WindowInsets.navigationBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CyberBlack)
        ) {
            when (viewModel.currentScreen) {
                AppScreen.HOME -> HomeScreen(viewModel, safeProgress, completedLessons)
                AppScreen.LESSON -> LessonScreen(viewModel, safeProgress)
                AppScreen.MISTAKE_BOOK -> MistakeBookScreen(viewModel, filteredMistakes)
                AppScreen.SHOP -> ShopScreen(viewModel, safeProgress)
                AppScreen.QUEST -> QuestScreen(viewModel)
            }

            // Language Selector Dialog
            if (showLanguageDialog) {
                LanguagePickerDialog(
                    currentLanguage = safeProgress.currentLanguage,
                    onDismiss = { showLanguageDialog = false },
                    onSelect = {
                        viewModel.switchLanguage(it)
                        showLanguageDialog = false
                    }
                )
            }

            // Heart Status Dialog with Countdown
            if (showHeartDialog) {
                HeartStatusDialog(
                    hearts = safeProgress.hearts,
                    lastHeartLostTimeMillis = safeProgress.lastHeartLostTimeMillis,
                    onDismiss = { showHeartDialog = false },
                    onShopClick = { viewModel.navigateTo(AppScreen.SHOP) }
                )
            }

            // Settings Dialog
            if (showSettingsDialog) {
                SettingsDialog(
                    isSoundEnabled = viewModel.isSoundEnabled,
                    onSoundToggle = { viewModel.toggleSound() },
                    isDarkMode = viewModel.isDarkMode,
                    onThemeToggle = { viewModel.toggleTheme() },
                    onDismiss = { showSettingsDialog = false }
                )
            }
        }
    }
}

@Composable
fun SettingsDialog(
    isSoundEnabled: Boolean,
    onSoundToggle: (Boolean) -> Unit,
    isDarkMode: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "CÀI ĐẶT HỆ THỐNG",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = CyberPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sound Toggle Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔊 Âm thanh", 
                        color = CyberText, 
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isSoundEnabled,
                        onCheckedChange = onSoundToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberSurface,
                            checkedTrackColor = CyberPrimary,
                            uncheckedThumbColor = CyberMuted,
                            uncheckedTrackColor = CyberSurfaceLight
                        )
                    )
                }

                // Dark Mode Toggle Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🌙 Chế độ Tối", 
                        color = CyberText, 
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onThemeToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberSurface,
                            checkedTrackColor = CyberPrimary,
                            uncheckedThumbColor = CyberMuted,
                            uncheckedTrackColor = CyberSurfaceLight
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ĐÓNG", color = CyberPrimary, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = CyberBlack,
        titleContentColor = CyberPrimary,
        textContentColor = CyberText
    )
}

@Composable
fun BottomNavigationBar(
    currentScreen: AppScreen,
    onScreenSelected: (AppScreen) -> Unit,
    hasMistakes: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .neonGlow(color = CyberPrimary.copy(alpha = 0.2f), radius = 16.dp, shape = RoundedCornerShape(32.dp))
            .glassmorphism(shape = RoundedCornerShape(32.dp), borderAlpha = 0.4f, backgroundAlpha = 0.2f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationTabItem(
                label = "Học tập",
                icon = Icons.Default.Code,
                selected = currentScreen == AppScreen.HOME,
                onClick = { onScreenSelected(AppScreen.HOME) }
            )
            NavigationTabItem(
                label = "Sổ lỗi",
                icon = Icons.Default.MenuBook,
                selected = currentScreen == AppScreen.MISTAKE_BOOK,
                hasDot = hasMistakes,
                onClick = { onScreenSelected(AppScreen.MISTAKE_BOOK) }
            )
            NavigationTabItem(
                label = "Cửa hàng",
                icon = Icons.Default.Storefront,
                selected = currentScreen == AppScreen.SHOP,
                onClick = { onScreenSelected(AppScreen.SHOP) }
            )
            NavigationTabItem(
                label = "Nhiệm vụ",
                icon = Icons.Default.EmojiEvents,
                selected = currentScreen == AppScreen.QUEST,
                onClick = { onScreenSelected(AppScreen.QUEST) }
            )
        }
    }
}

@Composable
fun NavigationTabItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    hasDot: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.widthIn(min = 48.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) CyberPrimary else CyberMuted,
                    modifier = Modifier.size(26.dp)
                )
                if (hasDot) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(CyberAccent, RoundedCornerShape(50))
                            .offset(x = 4.dp, y = (-2).dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    progress: UserProgress,
    completedLessons: List<LessonProgress>
) {
    val language = progress.currentLanguage
    val chapters = remember(language) { LessonData.getChapters(language) }

    val unlockedLessonIds = remember(chapters, completedLessons) {
        val unlocked = mutableSetOf<String>()
        var previousCompleted = true // Bài đầu tiên luôn được mở

        for (chapter in chapters) {
            for (lesson in chapter.lessons) {
                if (previousCompleted) {
                    unlocked.add(lesson.id)
                }
                
                // Xác định trạng thái của lesson này cho bài tiếp theo
                val isCompleted = completedLessons.any { it.lessonId == lesson.id && it.completed }
                previousCompleted = isCompleted
            }
        }
        unlocked
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Terminal Title Screen
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = KeycapShadow),
                border = BorderStroke(1.dp, CyberSurfaceLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "systemctl status codelingo.service",
                        color = CyberMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "● CODELINGO --- ACTIVE",
                        color = CyberPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        text = "Lộ trình học $language của bạn đã sẵn sàng ngoại tuyến. Chinh phục các bài học, tích lũy XP, và mài sắc tư duy thuật toán ngay hôm nay! 🔥",
                        color = CyberText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Chapters Skill Map Nodes
        items(chapters) { chapter ->
            ChapterSkillNode(
                chapter = chapter,
                completedLessons = completedLessons,
                unlockedLessonIds = unlockedLessonIds,
                onLessonSelect = { lesson ->
                    viewModel.startLesson(chapter, lesson)
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun ChapterSkillNode(
    chapter: Chapter,
    completedLessons: List<LessonProgress>,
    unlockedLessonIds: Set<String>,
    onLessonSelect: (Lesson) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val completedMap = remember(completedLessons) {
        completedLessons.associateBy { it.lessonId }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Chapter Banner Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(CyberSurface, CyberBlack)),
                    RoundedCornerShape(8.dp)
                )
                .border(BorderStroke(1.dp, CyberSurfaceLight), RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(CyberSurfaceLight, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = chapter.id.takeLast(1).uppercase(),
                    color = CyberSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = chapter.title,
                    color = CyberText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = chapter.subtitle,
                    color = CyberMuted,
                    fontSize = 11.sp
                )
            }
        }

        // List of child Lessons representing branching node links
        chapter.lessons.forEachIndexed { idx, lesson ->
            val progressState = completedMap[lesson.id]
            val isCompleted = progressState?.completed == true
            val lastScore = progressState?.lastScorePercent ?: 0
            val isUnlocked = unlockedLessonIds.contains(lesson.id)

            val alignment = when (idx % 2) {
                0 -> Alignment.CenterStart
                else -> Alignment.CenterEnd
            }

            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                contentAlignment = alignment
            ) {
                val baseModifier = Modifier
                    .fillMaxWidth(0.92f)
                    .clickable {
                        if (!isUnlocked) {
                            SoundPlayer.playIncorrect()
                            android.widget.Toast.makeText(context, "Hãy hoàn thành bài học trước đó để giải mã tín hiệu này!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            onLessonSelect(lesson)
                        }
                    }

                val finalModifier = if (isUnlocked && !isCompleted) {
                    baseModifier
                        .neonGlow(color = CyberPrimary.copy(alpha = 0.3f), radius = 16.dp)
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.6f, backgroundAlpha = 0.25f)
                } else if (isCompleted) {
                    baseModifier
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.3f, backgroundAlpha = 0.15f)
                } else {
                    baseModifier
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.1f, backgroundAlpha = 0.05f)
                }

                Box(
                    modifier = finalModifier
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.title,
                            color = if (isCompleted) CyberPrimary 
                                    else if (!isUnlocked) CyberMuted 
                                    else CyberText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.description,
                            color = CyberMuted.copy(alpha = if (!isUnlocked) 0.5f else 1f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                        if (isCompleted) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = lastScore / 100f,
                                    modifier = Modifier.size(16.dp),
                                    color = CyberPrimary,
                                    trackColor = CyberSurfaceLight,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Đã đạt: $lastScore%",
                                    color = CyberPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    KeycapButton(
                        onClick = { 
                            if (!isUnlocked) {
                                SoundPlayer.playIncorrect()
                                android.widget.Toast.makeText(context, "Hãy hoàn thành bài học trước đó để giải mã tín hiệu này!", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                onLessonSelect(lesson)
                            }
                        },
                        containerColor = if (isCompleted) CyberSurfaceLight else if (!isUnlocked) CyberBlack else CyberSurface,
                        accentColor = if (isCompleted) CyberSecondary else if (!isUnlocked) CyberMuted else CyberPrimary,
                        enabled = true,
                        modifier = Modifier.width(if (!isUnlocked) 110.dp else 100.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isUnlocked) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = CyberMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = if (isCompleted) "LUYỆN LẠI" else if (!isUnlocked) "BỊ KHÓA" else "HỌC NGAY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = if (isCompleted) CyberSecondary else if (!isUnlocked) CyberMuted else CyberPrimary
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                fontFamily = FontFamily.Monospace,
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
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }
            }
        }

        // Custom IDE Loading Progress Bar
        IDELoadingProgressBar(progress = totalProgress)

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
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))
                TypewriterText(
                    text = currentQuestion.questionText,
                    color = CyberText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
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
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                ),
                placeholder = { Text("Nhập đoạn mã vào đây...", color = CyberMuted, fontFamily = FontFamily.Monospace, fontSize = 12.sp) },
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
                        fontFamily = FontFamily.Monospace,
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
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TypewriterText(
                            text = currentQuestion.explanation,
                            color = CyberText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Playmaker Bottom Controller keycaps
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

    if (showExitDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(
                    text = "CẢNH BÁO THOÁT",
                    color = CyberPrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            },
            text = {
                Text(
                    text = "Bạn đang làm dở bài học. Toàn bộ tiến trình sẽ không được lưu nếu bạn thoát lúc này. Bạn có chắc chắn muốn thoát?",
                    color = CyberText,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { 
                    showExitDialog = false
                    viewModel.navigateTo(AppScreen.HOME) 
                }) {
                    Text("Thoát", color = CyberPrimary)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showExitDialog = false }) {
                    Text("Tiếp tục học", color = CyberMuted)
                }
            },
            containerColor = CyberBlack,
            titleContentColor = CyberPrimary,
            textContentColor = CyberText
        )
    }
}

@Composable
fun LessonCompleteView(viewModel: AppViewModel) {
    val isPerfect = viewModel.lessonCorrectCount == (viewModel.activeLesson?.questions?.size ?: -1) && (viewModel.activeLesson?.questions?.size ?: 0) > 0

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
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Text(
            text = "CHƯƠNG TRÌNH BIÊN DỊCH THÀNH CÔNG!",
            color = CyberPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Monospace
        )

        Text(
            text = "Chúc mừng bạn đã xuất sắc vượt qua các bài kiểm lỗi micro (Micro-unit testing)!",
            color = CyberMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Performance Statistics Score Cards
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatRowItem(
                label = "Tích lũy kinh nghiệm (XP)",
                value = "+${viewModel.lessonXPEarned} XP",
                valueColor = CyberYellow,
                icon = Icons.Default.WorkspacePremium
            )
            StatRowItem(
                label = "Tỷ lệ trả lời chính xác",
                value = "${((viewModel.lessonCorrectCount.toFloat() / (viewModel.activeLesson?.questions?.size ?: 3).toFloat()) * 100).toInt()}%",
                valueColor = CyberPrimary,
                icon = Icons.Default.Percent
            )
            val totalSec = viewModel.lessonTotalTimeSec
            val timeString = if (totalSec >= 3600) {
                "${totalSec / 3600} giờ ${(totalSec % 3600) / 60} phút"
            } else if (totalSec >= 60) {
                "${totalSec / 60} phút ${totalSec % 60} giây"
            } else {
                "$totalSec giây"
            }
            
            StatRowItem(
                label = "Thời gian luyện tập",
                value = timeString,
                valueColor = CyberSecondary,
                icon = Icons.Default.Timer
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

@Composable
fun StatRowItem(
    label: String,
    value: String,
    valueColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, CyberSurfaceLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = CyberMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    color = CyberText,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                color = valueColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun MistakeBookScreen(
    viewModel: AppViewModel,
    mistakes: List<MistakeEntity>
) {
    if (mistakes.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.FactCheck,
                contentDescription = "Zero Mistakes Icon",
                tint = CyberPrimary,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "[MISTAKE DATABASE EMPTY]",
                color = CyberPrimary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tuyệt vời! Bạn đang chạy hệ thống ổn định và không thu thập được lỗi sai nào. Hãy tiếp tục làm bài học để luyện tập nhé! 💻",
                color = CyberText,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
        return
    }

    val safeIndex = viewModel.activeMistakeIndex.coerceIn(0, mistakes.size - 1)
    val mistake = mistakes[safeIndex]
    val optionsList = remember(mistake) {
        mistake.optionsJson.split("||")
    }

    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mistake Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Mistake icon",
                    tint = CyberAccent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "SỔ TAY ÔN TẬP (MISTAKE BOOK)",
                        color = CyberAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Số câu sai hiện tại: ${mistakes.size}. Làm lại đúng sẽ nhận +2 XP và lọc xóa khỏi sổ lỗi!",
                        color = CyberText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Active Question Card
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
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = mistake.questionText,
                    color = CyberText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // Code block highlighting
        if (mistake.codeSnippet.isNotEmpty()) {
            TerminalCodeBlock(code = mistake.codeSnippet)
        }

        // Options
        if (mistake.isTextInput()) {
            OutlinedTextField(
                value = viewModel.inputTextAnswer,
                onValueChange = { if (!viewModel.isMistakeAnswerChecked) viewModel.updateInputTextAnswer(it) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                enabled = !viewModel.isMistakeAnswerChecked,
                textStyle = LocalTextStyle.current.copy(
                    color = CyberPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                ),
                placeholder = { Text("Sửa lại đoạn mã đúng...", color = CyberMuted, fontFamily = FontFamily.Monospace, fontSize = 12.sp) },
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

                KeycapButton(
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
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        }

        // Checked Explanation banner
        if (viewModel.isMistakeAnswerChecked) {
            val glowColor = if (viewModel.isMistakeCorrect) CyberPrimary else CyberAccent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = glowColor.copy(alpha = 0.3f), radius = 20.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(
                        shape = RoundedCornerShape(24.dp), 
                        borderAlpha = 0.6f, 
                        backgroundAlpha = 0.2f
                    )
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
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mistake.explanation,
                            color = CyberText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Actions Bottom keys
        if (!viewModel.isMistakeAnswerChecked) {
            KeycapButton(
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
                    fontSize = 14.sp
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                KeycapButton(
                    onClick = { viewModel.nextMistakePage(mistake, mistakes.size) },
                    containerColor = CyberSecondary,
                    accentColor = CyberSecondary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "TIẾP THEO ->",
                        color = CyberSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun ShopScreen(
    viewModel: AppViewModel,
    progress: UserProgress
) {
    val shopMessage = viewModel.shopMessage

    // Tự động ẩn thông báo nổi sau 3 giây
    androidx.compose.runtime.LaunchedEffect(shopMessage) {
        if (shopMessage != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearShopMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Board Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "BƯU CỤC TIẾP TẾ & CỬA HÀNG XP",
                        color = CyberYellow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Chào mừng tới trạm sạc ngoại tuyến. Quy đổi điểm kinh nghiệm tích lũy (XP) thành sinh mạng sạc pin hoặc quà tặng ngẫu nhiên nhé! 📡",
                        color = CyberText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

        // List of products styled as glowing chips or server modules
        ShopProductItem(
            title = "Mua +1 Mạng Sống (Heart)",
            description = "Nạp nhanh 1 mạng khẩn cấp giúp bạn tiếp tục hành trình trả lời câu hỏi.",
            cost = "15 XP",
            costMet = progress.xp >= 15,
            icon = Icons.Default.Favorite,
            iconTint = CyberAccent,
            onPurchase = { viewModel.buyOneHeart() }
        )

        ShopProductItem(
            title = "Nạp Đầy Bình Sinh Lực (10 Hearts)",
            description = "Hồi phục toàn bộ bình mạng sống tối đa lập tức (Giới hạn tối đa 10 mạng).",
            cost = "50 XP",
            costMet = progress.xp >= 50,
            icon = Icons.Default.OfflineBolt,
            iconTint = CyberPrimary,
            onPurchase = { viewModel.refillAllHearts() }
        )

        ShopProductItem(
            title = "Rương Quà May Mắn",
            description = "Chi 30 XP để mở hộp rương ngẫu nhiên, cơ hội may mắn trúng lớn từ +10 đến +60 XP hoặc nhận 1 - 3 mạng!",
            cost = "30 XP",
            costMet = progress.xp >= 30,
            icon = Icons.Default.CardGiftcard,
            iconTint = CyberPink,
            onPurchase = { viewModel.openLuckyChest() }
        )

        // Custom time auto recovery status notice log Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.2f, backgroundAlpha = 0.05f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "LƯU TRÌNH HỒI PHỤC NỀN (AUTOPILOT)",
                    color = CyberMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = ">>> Trạng thái: HỆ THỐNG HOẠT ĐỘNG KHÔNG DÂY (STABLE)\n>>> Hồi phục tự động: +1 Mạng cứ mỗi 5 phút trôi qua sau khi bị tổn hao, tối đa đạt 10 mạng, hoàn toàn tự động tính toán (ngay cả khi bạn tắt máy ngủ!).",
                    color = CyberPrimary.copy(alpha = 0.8f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    // Floating Notification Overlay
    androidx.compose.animation.AnimatedVisibility(
        visible = shopMessage != null,
        enter = androidx.compose.animation.slideInVertically(initialOffsetY = { -it }) + androidx.compose.animation.fadeIn(),
        exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { -it }) + androidx.compose.animation.fadeOut(),
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        if (shopMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSurfaceLight),
                border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Alert",
                        tint = CyberSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = shopMessage,
                        color = CyberText,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { viewModel.clearShopMessage() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Đóng", tint = CyberMuted)
                    }
                }
            }
        }
    }
}
}

@Composable
fun ShopProductItem(
    title: String,
    description: String,
    cost: String,
    costMet: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    onPurchase: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neonGlow(color = iconTint.copy(alpha = 0.1f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
            .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .glassmorphism(shape = RoundedCornerShape(50.dp), borderAlpha = 0.5f, backgroundAlpha = 0.2f),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = CyberText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = description,
                    color = CyberMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            KeycapButton(
                onClick = onPurchase,
                containerColor = if (costMet) CyberSurfaceLight else CyberBlack.copy(alpha = 0.5f),
                accentColor = if (costMet) CyberYellow else CyberMuted,
                modifier = Modifier.width(80.dp)
            ) {
                Text(
                    text = cost,
                    color = if (costMet) CyberYellow else CyberMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun LanguagePickerDialog(
    currentLanguage: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "HỌC NGÔN NGỮ NÀO?",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = CyberSecondary
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Python Selector
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect("Python") },
                    colors = CardDefaults.cardColors(
                        containerColor = if (currentLanguage == "Python") CyberSurfaceLight else CyberSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (currentLanguage == "Python") CyberPrimary else CyberSurfaceLight
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🐍", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Python 3 Core",
                                color = CyberText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Mô hình lập trình hướng kịch bản, cú pháp siêu vi mô.",
                                color = CyberMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // C Selector
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect("C") },
                    colors = CardDefaults.cardColors(
                        containerColor = if (currentLanguage == "C") CyberSurfaceLight else CyberSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (currentLanguage == "C") CyberSecondary else CyberSurfaceLight
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "💾", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "C Programming",
                                color = CyberText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Vua hệ thống, cấu trúc hàm chặt chẽ, con trỏ dữ liệu.",
                                color = CyberMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "ĐÓNG", color = CyberMuted, fontFamily = FontFamily.Monospace)
            }
        },
        containerColor = CyberSurface,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun QuestScreen(viewModel: AppViewModel) {
    val quests = viewModel.dailyQuests

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BẢNG NHIỆM VỤ HÀNG NGÀY",
                    color = CyberYellow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Hoàn thành các mục tiêu trong ngày để nhận thêm Kinh nghiệm (XP) hoặc Mạng sống (Hearts). Nhiệm vụ sẽ làm mới vào ngày hôm sau! 🚀",
                    color = CyberText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Quests List
        quests.forEach { quest ->
            val isCompleted = quest.progress >= quest.target
            val glowColor = if (isCompleted && !quest.isClaimed) CyberPrimary else Color.Transparent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = glowColor.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(
                        shape = RoundedCornerShape(24.dp), 
                        borderAlpha = if (isCompleted && !quest.isClaimed) 0.6f else 0.3f, 
                        backgroundAlpha = if (isCompleted && !quest.isClaimed) 0.2f else 0.1f
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                        Text(
                            text = quest.title,
                            color = if (isCompleted && !quest.isClaimed) CyberPrimary else CyberText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = quest.description,
                            color = CyberMuted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        // Progress Bar
                        LinearProgressIndicator(
                            progress = (quest.progress.toFloat() / quest.target.toFloat()).coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (quest.rewardType == "XP") CyberYellow else CyberAccent,
                            trackColor = CyberBlack,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${quest.progress} / ${quest.target}",
                            color = CyberMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    KeycapButton(
                        modifier = Modifier.width(110.dp),
                        onClick = { viewModel.claimQuestReward(quest.id) },
                        containerColor = if (quest.isClaimed) CyberSurfaceLight else if (isCompleted) CyberPrimary else CyberBlack,
                        accentColor = if (quest.isClaimed) CyberSurfaceLight else if (isCompleted) CyberPrimary else CyberMuted,
                        enabled = isCompleted && !quest.isClaimed
                    ) {
                        Text(
                            text = if (quest.isClaimed) "ĐÃ NHẬN" else if (isCompleted) "NHẬN ${quest.rewardAmount} ${if(quest.rewardType == "XP") "XP" else "❤️"}" else "CHƯA XONG",
                            color = if (quest.isClaimed) CyberMuted else if (isCompleted) CyberBlack else CyberMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
