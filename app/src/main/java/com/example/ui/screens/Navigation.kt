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

