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
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

// ╔══════════════════════════════════════════════════════════════════════╗
// ║              ĐIỀU HƯỚNG CHÍNH CỦA ỨNG DỤNG (Navigation)             ║
// ║                                                                      ║
// ║  File này chứa 3 Composable:                                         ║
// ║  1. AppNavigationContainer  → Bộ khung điều hướng chính của app     ║
// ║  2. BottomNavigationBar     → Thanh điều hướng dưới màn hình        ║
// ║  3. NavigationTabItem       → Từng nút tab trong thanh điều hướng   ║
// ║                                                                      ║
// ║  Luồng hoạt động:                                                    ║
// ║  MainActivity → AppNavigationContainer → [when currentScreen]       ║
// ║    → HomeScreen / LessonScreen / MistakeBookScreen / ShopScreen      ║
// ║    → QuestScreen                                                     ║
// ╚══════════════════════════════════════════════════════════════════════╝

// ╔══════════════════════════════════════════════════════════════════════╗
// ║              1. AppNavigationContainer                               ║
// ║                                                                      ║
// ║  Composable gốc (root) bao trọn toàn bộ UI của app.                 ║
// ║  Sử dụng Scaffold từ Material3 để tạo:                              ║
// ║    - topBar    → LingoHeader (thanh tiêu đề trên cùng)              ║
// ║    - bottomBar → BottomNavigationBar (thanh tab phía dưới)          ║
// ║    - content   → Vùng hiển thị màn hình dựa trên currentScreen      ║
// ║  Cả topBar và bottomBar bị ẩn khi đang trong LessonScreen           ║
// ║  (vì LessonScreen có UI header riêng không dùng thanh chung).       ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun AppNavigationContainer(viewModel: AppViewModel) {
    // Lắng nghe dữ liệu từ ViewModel thông qua StateFlow + collectAsState()
    // Mỗi khi dữ liệu Room thay đổi → Compose tự động recompose
    val progress by viewModel.userProgress.collectAsState()
    val completedLessons by viewModel.lessonProgressList.collectAsState()
    val mistakes by viewModel.mistakesList.collectAsState()

    // Bảo vệ null safety: nếu progress chưa load xong từ DB, dùng UserProgress() mặc định
    val safeProgress = progress ?: UserProgress()
    val currentChapters by viewModel.currentChapters.collectAsState()

    // ── LỌC LỖI SAI THEO NGÔN NGỮ ĐANG CHỌN ──
    // remember(key1, key2, key3): chỉ tính lại khi mistakes, currentChapters hoặc currentLanguage thay đổi
    // Lấy danh sách ID chương của ngôn ngữ hiện tại, rồi lọc mistakes theo chapterId
    val filteredMistakes = remember(mistakes, currentChapters, safeProgress.currentLanguage) {
        val chapterIds = if (currentChapters.isNotEmpty()) {
            currentChapters.map { it.id }
        } else {
            LessonData.getChapters(safeProgress.currentLanguage).map { it.id }
        }
        mistakes.filter { it.chapterId in chapterIds }
    }

    // ── TRẠNG THÁI HIỂN THỊ DIALOG ──
    // mutableStateOf(false): Dialog đang ẩn. Khi set = true → Dialog bật lên
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showHeartDialog by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    // Đồng bộ ngược: Khi NavController chuyển route (kể cả do phím Back hệ thống / vuốt cử chỉ), cập nhật viewModel.currentScreen
    LaunchedEffect(currentRoute) {
        val targetScreen = when (currentRoute) {
            "home" -> AppScreen.HOME
            "lesson" -> AppScreen.LESSON
            "mistake_book" -> AppScreen.MISTAKE_BOOK
            "shop" -> AppScreen.SHOP
            "quest" -> AppScreen.QUEST
            "login" -> AppScreen.LOGIN
            "leaderboard" -> AppScreen.LEADERBOARD
            "settings" -> AppScreen.SETTINGS
            "playground" -> AppScreen.PLAYGROUND
            "boss_battle" -> AppScreen.BOSS_BATTLE
            else -> null
        }
        if (targetScreen != null) {
            viewModel.syncCurrentScreen(targetScreen)
        }
    }

    // Đồng bộ xuôi: Khi ViewModel đổi currentScreen (do bấm nút trong app), điều hướng NavController
    LaunchedEffect(viewModel.currentScreen) {
        val targetRoute = when (viewModel.currentScreen) {
            AppScreen.HOME -> "home"
            AppScreen.LESSON -> "lesson"
            AppScreen.MISTAKE_BOOK -> "mistake_book"
            AppScreen.SHOP -> "shop"
            AppScreen.QUEST -> "quest"
            AppScreen.LOGIN -> "login"
            AppScreen.LEADERBOARD -> "leaderboard"
            AppScreen.SETTINGS -> "settings"
            AppScreen.PLAYGROUND -> "playground"
            AppScreen.BOSS_BATTLE -> "boss_battle"
        }
        if (navController.currentDestination?.route != targetRoute) {
            navController.navigate(targetRoute) {
                popUpTo("home") { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // Xác định hiển thị TopBar (vật phẩm, kim cương, tim, streak) và BottomBar (thanh điều hướng)
    // Dựa trực tiếp vào currentRoute thực tế đang hiển thị để tránh desync khi bấm nút Back của hệ thống
    val showBars = currentRoute != "lesson" && 
                   currentRoute != "login" && 
                   currentRoute != "playground" && 
                   currentRoute != "boss_battle"

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack),
        topBar = {
            if (showBars) {
                LingoHeader(
                    xp = safeProgress.xp,
                    hearts = safeProgress.hearts,
                    streak = safeProgress.streak,
                    currentLanguage = safeProgress.currentLanguage,
                    gems = safeProgress.gems,
                    onLangClick = { showLanguageDialog = true },
                    onHeartClick = { showHeartDialog = true },
                    onShopClick = { viewModel.navigateTo(AppScreen.SHOP) }
                )
            }
        },
        bottomBar = {
            if (showBars) {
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
            androidx.navigation.compose.NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.fillMaxSize()
            ) {
                composable("home") {
                    HomeScreen(viewModel, safeProgress, completedLessons)
                }
                composable("lesson") {
                    LessonScreen(viewModel, safeProgress)
                }
                composable("mistake_book") {
                    MistakeBookScreen(viewModel, filteredMistakes)
                }
                composable("shop") {
                    ShopScreen(viewModel, safeProgress)
                }
                composable("quest") {
                    QuestScreen(viewModel)
                }
                composable("login") {
                    LoginScreen(viewModel)
                }
                composable("leaderboard") {
                    LeaderboardScreen(viewModel, onBack = { viewModel.navigateTo(AppScreen.HOME) })
                }
                composable("settings") {
                    SettingsScreen(viewModel)
                }
                composable("playground") {
                    PlaygroundScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(viewModel.playgroundPreviousScreen) }
                    )
                }
                composable("boss_battle") {
                    BossBattleScreen(
                        appViewModel = viewModel,
                        onBackToHome = { viewModel.navigateTo(AppScreen.HOME) }
                    )
                }
            }

            // ── DIALOG CHỌN NGÔN NGỮ ──
            // Hiển thị chồng lên màn hình hiện tại khi showLanguageDialog = true
            if (showLanguageDialog) {
                LanguagePickerDialog(
                    currentLanguage = safeProgress.currentLanguage,
                    onDismiss = { showLanguageDialog = false },
                    onSelect = {
                        viewModel.switchLanguage(it)   // Gọi ViewModel đổi ngôn ngữ + reload data
                        showLanguageDialog = false
                    }
                )
            }

            // ── DIALOG XEM TRẠNG THÁI TIM (Hearts) ──
            // Hiển thị số tim còn lại và đếm ngược thời gian hồi tim
            if (showHeartDialog) {
                HeartStatusDialog(
                    hearts = safeProgress.hearts,
                    lastHeartLostTimeMillis = safeProgress.lastHeartLostTimeMillis,
                    onDismiss = { showHeartDialog = false },
                    onShopClick = { viewModel.navigateTo(AppScreen.SHOP) }
                )
            }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║              2. BottomNavigationBar                                  ║
// ║                                                                      ║
// ║  Thanh điều hướng nằm ở phía dưới màn hình.                         ║
// ║  Bao gồm 6 tab: Học tập | Sổ lỗi | Xếp hạng | Cửa hàng | Nhiệm vụ   ║
// ║                 | Cài đặt                                            ║
// ║  - currentScreen: tab nào đang được chọn (để tô màu active)         ║
// ║  - hasMistakes: nếu true → hiện chấm đỏ cảnh báo trên tab Sổ lỗi  ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun BottomNavigationBar(
    currentScreen: AppScreen,
    onScreenSelected: (AppScreen) -> Unit,
    hasMistakes: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            // Viền phát sáng màu xanh cyber xung quanh thanh nav
            .neonGlow(color = CyberPrimary.copy(alpha = 0.2f), radius = 16.dp, shape = RoundedCornerShape(32.dp))
            // Nền kính mờ kiểu glassmorphism
            .glassmorphism(shape = RoundedCornerShape(32.dp), borderAlpha = 0.4f, backgroundAlpha = 0.2f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: Màn hình học tập (HomeScreen)
            NavigationTabItem(
                label = "Học tập",
                icon = Icons.Default.Code,
                selected = currentScreen == AppScreen.HOME,
                onClick = { onScreenSelected(AppScreen.HOME) }
            )
            // Tab 2: Sổ lỗi (MistakeBookScreen) — hasDot = true khi có lỗi chưa ôn
            NavigationTabItem(
                label = "Sổ lỗi",
                icon = Icons.Default.MenuBook,
                selected = currentScreen == AppScreen.MISTAKE_BOOK,
                hasDot = hasMistakes,
                onClick = { onScreenSelected(AppScreen.MISTAKE_BOOK) }
            )
            // Tab 3: Bảng xếp hạng toàn cầu (LeaderboardScreen)
            NavigationTabItem(
                label = "Xếp hạng",
                icon = Icons.Default.Leaderboard,
                selected = currentScreen == AppScreen.LEADERBOARD,
                onClick = { onScreenSelected(AppScreen.LEADERBOARD) }
            )
            // Tab 4: Cửa hàng (ShopScreen) — mua/bán bằng XP
            NavigationTabItem(
                label = "Cửa hàng",
                icon = Icons.Default.Storefront,
                selected = currentScreen == AppScreen.SHOP,
                onClick = { onScreenSelected(AppScreen.SHOP) }
            )
            // Tab 5: Nhiệm vụ hàng ngày (QuestScreen)
            NavigationTabItem(
                label = "Nhiệm vụ",
                icon = Icons.Default.EmojiEvents,
                selected = currentScreen == AppScreen.QUEST,
                onClick = { onScreenSelected(AppScreen.QUEST) }
            )
            // Tab 6: Cài đặt hệ thống & Tài khoản (SettingsScreen)
            NavigationTabItem(
                label = "Cài đặt",
                icon = Icons.Default.Settings,
                selected = currentScreen == AppScreen.SETTINGS,
                onClick = { onScreenSelected(AppScreen.SETTINGS) }
            )
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║              3. NavigationTabItem                                    ║
// ║                                                                      ║
// ║  Từng nút tab trong BottomNavigationBar.                             ║
// ║  - selected  : nếu true → icon và label chuyển sang CyberPrimary   ║
// ║  - hasDot    : nếu true → hiện chấm đỏ nhỏ (CyberAccent) ở góc    ║
// ║                trên bên phải của icon (indicator có nội dung mới)   ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun NavigationTabItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    hasDot: Boolean = false   // Mặc định không có chấm đỏ
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.widthIn(min = 40.dp)
        ) {
            // Box dùng để xếp chồng Icon và chấm đỏ (dot indicator) lên nhau
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    // Tab đang chọn → màu CyberPrimary; tab không chọn → màu CyberMuted (mờ)
                    tint = if (selected) CyberPrimary else CyberMuted,
                    modifier = Modifier.size(24.dp)
                )
                // Chấm đỏ cảnh báo ở góc trên phải của icon
                // Chỉ hiển thị khi hasDot = true (ví dụ: có lỗi sai chưa ôn tập)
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
