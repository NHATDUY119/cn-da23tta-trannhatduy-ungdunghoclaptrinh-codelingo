package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
            "output_rush" -> AppScreen.OUTPUT_RUSH
            "bughunt" -> AppScreen.BUG_HUNT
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
            AppScreen.OUTPUT_RUSH -> "output_rush"
            AppScreen.BUG_HUNT -> "bughunt"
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
                   currentRoute != "output_rush" &&
                   currentRoute != "bughunt"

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
                    onHeartClick = {
                        viewModel.refreshHeartsIfNeeded()
                        showHeartDialog = true
                    },
                    onShopClick = { viewModel.navigateTo(AppScreen.SHOP) },
                    onSettingsClick = { viewModel.navigateTo(AppScreen.SETTINGS) }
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
        containerColor = CyberBlack,
        contentWindowInsets = if (showBars) WindowInsets(0, 0, 0, 0) else WindowInsets.navigationBars
    ) { innerPadding ->
        CompositionLocalProvider(
            com.example.ui.LocalScaffoldBarsPadding provides if (showBars) innerPadding else PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (showBars) Modifier else Modifier.padding(innerPadding))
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
                composable("output_rush") {
                    OutputRushScreen(
                        appViewModel = viewModel,
                        onBack = { viewModel.navigateTo(AppScreen.HOME) }
                    )
                }
                composable("bughunt") {
                    BugHuntScreen(
                        appViewModel = viewModel,
                        onBack = { viewModel.navigateTo(AppScreen.HOME) }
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
                    onShopClick = { viewModel.navigateTo(AppScreen.SHOP) },
                    onCheckRecover = { viewModel.refreshHeartsIfNeeded() }
                )
            }
        }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║              2. BottomNavigationBar                                  ║
// ║                                                                      ║
// ║  Thanh điều hướng nằm ở phía dưới màn hình.                         ║
// ║  Năm icon: Học | Sổ lỗi | Cửa hàng | Xếp hạng | Khác              ║
// ║  Menu Khác mở các màn hình phụ và Cài đặt.                          ║
// ║  - currentScreen: tab nào đang được chọn (để tô màu active)         ║
// ║  - hasMistakes: nếu true → hiện chấm đỏ cảnh báo trên tab Sổ lỗi  ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun BottomNavigationBar(
    currentScreen: AppScreen,
    onScreenSelected: (AppScreen) -> Unit,
    hasMistakes: Boolean
) {
    var showMore by remember { mutableStateOf(false) }
    val moreScreens = setOf(AppScreen.PLAYGROUND, AppScreen.QUEST, AppScreen.SETTINGS, AppScreen.OUTPUT_RUSH, AppScreen.BUG_HUNT)
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = CyberSurface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, CyberSurfaceLight),
            shadowElevation = 10.dp
        ) {
            Row(
                Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavigationTabItem("Học", Icons.Default.School, currentScreen == AppScreen.HOME, { onScreenSelected(AppScreen.HOME) }, Modifier.weight(1f))
                NavigationTabItem("Sổ lỗi", Icons.Default.MenuBook, currentScreen == AppScreen.MISTAKE_BOOK, { onScreenSelected(AppScreen.MISTAKE_BOOK) }, Modifier.weight(1f), hasMistakes)
                NavigationTabItem("Cửa hàng", Icons.Default.Storefront, currentScreen == AppScreen.SHOP, { onScreenSelected(AppScreen.SHOP) }, Modifier.weight(1f))
                NavigationTabItem("Xếp hạng", Icons.Default.Leaderboard, currentScreen == AppScreen.LEADERBOARD, { onScreenSelected(AppScreen.LEADERBOARD) }, Modifier.weight(1f))
                NavigationTabItem("Khác", Icons.Default.GridView, showMore || currentScreen in moreScreens, { showMore = true }, Modifier.weight(1f))
            }
        }
    }
    if (showMore) {
        ModalBottomSheet(
            onDismissRequest = { showMore = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CyberSurface,
            contentColor = CyberText,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Khám phá thêm", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = CyberText)
                Text("Các công cụ và hoạt động của bạn", style = MaterialTheme.typography.bodyMedium, color = CyberMuted)
                Spacer(Modifier.height(4.dp))
                listOf(
                    MoreDestination(AppScreen.QUEST, "Nhiệm vụ", "Xem tiến độ và nhận thưởng", Icons.Default.EmojiEvents),
                    MoreDestination(AppScreen.PLAYGROUND, "Terminal", "Viết và chạy Python hoặc C", Icons.Default.Terminal),
                    MoreDestination(AppScreen.OUTPUT_RUSH, "Đoán nhanh Output", "Đoán kết quả chạy mã, giữ chuỗi đúng", Icons.Default.SportsEsports),
                    MoreDestination(AppScreen.BUG_HUNT, "Săn lỗi Code", "Chạm dòng mã gây lỗi trước khi hết giờ", Icons.Default.BugReport),
                    MoreDestination(AppScreen.SETTINGS, "Cài đặt", "Tài khoản, giao diện và âm thanh", Icons.Default.Settings)
                ).forEach { (screen, label, description, icon) ->
                    val selected = currentScreen == screen
                    Surface(
                        onClick = { showMore = false; onScreenSelected(screen) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) NavyHeroBg else IceBlueContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .background(
                                        if (selected) NavyHeroSurface else CyberSurface,
                                        RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = if (selected) NavyHeroText else CyberPrimary)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) NavyHeroText else CyberText
                                )
                                Text(
                                    description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) NavyHeroMuted else CyberMuted
                                )
                            }
                            CircleArrowBadge(
                                containerColor = if (selected) Color.White else CyberSurface,
                                contentColor = Color(0xFF0B2240),
                                size = 34.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class MoreDestination(val screen: AppScreen, val label: String, val description: String, val icon: ImageVector)

@Composable
private fun NavigationTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasBadge: Boolean = false
) {
    Box(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .semantics { contentDescription = label }
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(width = if (selected) 58.dp else 48.dp, height = 40.dp)
                .background(if (selected) NavyHeroBg else Color.Transparent, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            BadgedBox(badge = { if (hasBadge) Badge(containerColor = CyberAccent) }) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (selected) NavyHeroText else CyberMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
