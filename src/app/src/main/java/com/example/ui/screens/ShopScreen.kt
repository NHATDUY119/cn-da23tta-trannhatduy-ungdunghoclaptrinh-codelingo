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
import androidx.compose.ui.graphics.graphicsLayer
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
// ║                  CỬA HÀNG XP (ShopScreen)                           ║
// ║                                                                      ║
// ║  Màn hình cửa hàng — nơi người dùng dùng XP để mua vật phẩm:       ║
// ║    1. Mua +1 mạng sống         → 15 XP                              ║
// ║    2. Nạp đầy 10 mạng sống     → 100 XP                             ║
// ║    3. Rương quà may mắn        → 30 XP (random XP hoặc Hearts)      ║
// ║                                                                      ║
// ║  Cơ chế thông báo nổi (Floating Notification):                       ║
// ║    - Khi mua thành công/thất bại → viewModel.shopMessage cập nhật   ║
// ║    - LaunchedEffect tự động ẩn thông báo sau 3 giây                 ║
// ╚══════════════════════════════════════════════════════════════════════╝
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopScreen(
    viewModel: AppViewModel,
    progress: UserProgress
) {
    // Lấy thông báo hiện tại từ ViewModel (null = không có thông báo)
    val shopMessage = viewModel.shopMessage

    // ── TỰ ĐỘNG ẨN THÔNG BÁO SAU 4 GIÂY ──
    // LaunchedEffect(key): mỗi khi shopMessage thay đổi → coroutine này restart
    // Nếu shopMessage != null → đợi 4 giây → gọi clearShopMessage() để ẩn
    androidx.compose.runtime.LaunchedEffect(shopMessage) {
        if (shopMessage != null) {
            kotlinx.coroutines.delay(4000)
            viewModel.clearShopMessage()
        }
    }

    val barsPadding = LocalScaffoldBarsPadding.current

    // Box ngoài cho phép xếp chồng thông báo nổi lên trên danh sách sản phẩm
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp + barsPadding.calculateTopPadding(),
                    bottom = 24.dp + barsPadding.calculateBottomPadding()
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val now = System.currentTimeMillis()
            val isBoosterActive = progress.doubleXpEndTimeMillis > now
            val boosterMinutes = if (isBoosterActive) ((progress.doubleXpEndTimeMillis - now) / 60000L + 1) else 0L

            PageIntro("Cửa hàng", "Dùng Kim cương để hồi tim và hỗ trợ việc học.")
            NavyHeroCard(shape = RoundedCornerShape(26.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ví Kim cương hiện có",
                                style = MaterialTheme.typography.labelMedium,
                                color = NavyHeroMuted
                            )
                            Text(
                                text = "${progress.gems} Kim cương",
                                style = MaterialTheme.typography.headlineMedium,
                                color = NavyHeroText,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        SoftIconBox(
                            icon = Icons.Default.Diamond,
                            iconTint = NavyHeroAccent,
                            containerColor = NavyHeroSurface,
                            size = 48.dp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NavyHeroSurface
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Tim: ${progress.hearts}/10",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NavyHeroText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "Đóng băng chuỗi: ${progress.streakFreezeCount}/2",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NavyHeroText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    if (isBoosterActive) {
                        Text("Nhân đôi XP còn $boosterMinutes phút", style = MaterialTheme.typography.bodyMedium, color = NavyHeroAccent)
                    }
                    if (progress.hearts <= 1) {
                        Text("Bạn sắp hết tim. Hồi tim để tiếp tục bài học nhé.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFCA5A5))
                    }
                }
            }

            // ── DANH SÁCH SẢN PHẨM ──
            // Mỗi ShopProductItem là một Composable tái sử dụng (xem phía dưới)
            // costMet kiểm tra xem người dùng có đủ Kim Cương không → đổi màu nút

            // Sản phẩm 1: Mua 1 mạng sống (Hearts +1)
            ShopProductItem(
                title = "Hồi một tim",
                description = "Nạp nhanh 1 tim khẩn cấp giúp bạn tiếp tục trả lời câu hỏi.",
                cost = "15 Kim cương",
                costMet = progress.gems >= 15 && progress.hearts < 10,
                isLoading = viewModel.purchasingShopProduct == "heart",
                enabled = !viewModel.isPurchasingShop,
                icon = Icons.Default.Favorite,
                iconTint = StatusError,
                onPurchase = { viewModel.buyOneHeart() }
            )

            // Sản phẩm 2: Nạp đầy toàn bộ mạng sống (tối đa 10 Hearts)
            ShopProductItem(
                title = "Hồi đầy tim",
                description = "Hồi phục toàn bộ tim tối đa lập tức (giới hạn 10 tim).",
                cost = "100 Kim cương",
                costMet = progress.gems >= 100 && progress.hearts < 10,
                isLoading = viewModel.purchasingShopProduct == "refill",
                enabled = !viewModel.isPurchasingShop,
                icon = Icons.Default.VolunteerActivism,
                iconTint = StatusError,
                onPurchase = { viewModel.refillAllHearts() }
            )

            // Sản phẩm 3: Rương may mắn — kết quả ngẫu nhiên
            ShopProductItem(
                title = "Rương may mắn",
                description = "Mở hộp rương ngẫu nhiên, cơ hội nhận từ +15 đến +60 XP, tới +50 Kim cương, hoặc 1 - 3 tim!",
                cost = "30 Kim cương",
                costMet = progress.gems >= 30,
                isLoading = viewModel.purchasingShopProduct == "chest",
                enabled = !viewModel.isPurchasingShop,
                icon = Icons.Default.CardGiftcard,
                iconTint = CyberSecondary,
                onPurchase = { viewModel.openLuckyChest() }
            )

            // Sản phẩm 4: Đóng băng chuỗi
            ShopProductItem(
                title = "Đóng băng chuỗi",
                description = "Tự động kích hoạt khi bạn lỡ quên học 1 ngày, giúp giữ nguyên chuỗi ngày học liên tiếp (tối đa 2 lượt).",
                cost = "50 Kim cương",
                costMet = progress.gems >= 50 && progress.streakFreezeCount < 2,
                isLoading = viewModel.purchasingShopProduct == "freeze",
                enabled = !viewModel.isPurchasingShop,
                icon = Icons.Default.AcUnit,
                iconTint = CyberPrimary,
                onPurchase = { viewModel.buyStreakFreeze() }
            )

            // Sản phẩm 5: Nhân đôi XP 15 phút
            ShopProductItem(
                title = "Nhân đôi XP",
                description = "Nhân đôi toàn bộ điểm XP kiếm được từ mọi bài học hoàn thành trong vòng 15 phút!",
                cost = "45 Kim cương",
                costMet = progress.gems >= 45,
                isLoading = viewModel.purchasingShopProduct == "booster",
                enabled = !viewModel.isPurchasingShop,
                icon = Icons.Default.Bolt,
                iconTint = CyberYellow,
                onPurchase = { viewModel.buyDoubleXpBooster() }
            )

            // Khoảng trống cuối trang để nội dung không bị che bởi BottomNavigationBar
            Spacer(modifier = Modifier.height(8.dp))
        }

        // ── THÔNG BÁO NỔI (Floating Notification) ──
        // AnimatedVisibility: tạo hiệu ứng trượt từ trên xuống (slideIn) và mờ dần (fade)
        // khi thông báo xuất hiện hoặc biến mất
        androidx.compose.animation.AnimatedVisibility(
            visible = shopMessage != null,
            enter = androidx.compose.animation.slideInVertically(initialOffsetY = { -it }) + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { -it }) + androidx.compose.animation.fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp + barsPadding.calculateTopPadding(), start = 16.dp, end = 16.dp)
        ) {
            if (shopMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neonGlow(color = CyberSecondary.copy(alpha = 0.3f), radius = 12.dp, shape = RoundedCornerShape(24.dp))
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.6f, backgroundAlpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Icon thông tin bên trái
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Alert",
                            tint = CyberSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        // Nội dung thông báo (ví dụ: "Mua thành công! +1 ❤️")
                        Text(
                            text = shopMessage,
                            color = CyberText,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        // Nút X để đóng thông báo thủ công (không cần đợi 3 giây)
                        IconButton(
                            onClick = { viewModel.clearShopMessage() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Đóng", tint = CyberMuted)
                        }
                    }
                }
            }
        }

        // Hộp thoại quay ngẫu nhiên và chúc mừng khi mở Rương May Mắn
        val isOpeningChest = viewModel.isOpeningChest
        val openedChest = viewModel.openedChestReward
        if (isOpeningChest || openedChest != null) {
            val previewRewards = listOf(
                Triple(Icons.Default.Bolt, CyberYellow, "+15 ~ +60 XP ⚡"),
                Triple(Icons.Default.Diamond, CyberPrimary, "+20 ~ +50 Kim cương 💎"),
                Triple(Icons.Default.Favorite, StatusError, "+1 ~ +3 Tim ❤️")
            )
            var spinIndex by remember { mutableIntStateOf(0) }
            LaunchedEffect(isOpeningChest) {
                if (isOpeningChest) {
                    while (true) {
                        kotlinx.coroutines.delay(85L)
                        spinIndex = (spinIndex + 1) % previewRewards.size
                    }
                }
            }

            val infiniteTransition = rememberInfiniteTransition(label = "chest_spin")
            val shakeAngle by infiniteTransition.animateFloat(
                initialValue = -10f,
                targetValue = 10f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "chest_shake"
            )
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 0.94f,
                targetValue = 1.10f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "chest_pulse"
            )

            val revealScale = remember(openedChest) { Animatable(if (openedChest != null) 0.78f else 1f) }
            LaunchedEffect(openedChest) {
                if (openedChest != null) {
                    revealScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }

            AlertDialog(
                onDismissRequest = { if (!isOpeningChest) viewModel.clearChestReward() },
                shape = RoundedCornerShape(26.dp),
                containerColor = CyberSurface,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = CyberYellow,
                            modifier = Modifier
                                .size(28.dp)
                                .graphicsLayer {
                                    if (isOpeningChest) {
                                        rotationZ = shakeAngle
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                    }
                                }
                        )
                        Text(
                            text = if (isOpeningChest) "Đang mở Rương..." else "Rương May Mắn!",
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberText,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (isOpeningChest) {
                            Text(
                                text = "Đang quay ngẫu nhiên phần thưởng cho bạn...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberMuted,
                                textAlign = TextAlign.Center
                            )

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = IceBlueContainer,
                                border = BorderStroke(1.5.dp, CyberYellow.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AnimatedContent(
                                        targetState = spinIndex,
                                        transitionSpec = {
                                            (slideInVertically { it } + fadeIn(tween(60))) togetherWith
                                                (slideOutVertically { -it } + fadeOut(tween(60)))
                                        },
                                        label = "chest_slot"
                                    ) { idx ->
                                        val (slotIcon, slotTint, slotLabel) = previewRewards[idx]
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = slotIcon,
                                                contentDescription = null,
                                                tint = slotTint,
                                                modifier = Modifier.size(30.dp)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = slotLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CyberText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                color = CyberYellow,
                                trackColor = CyberSurfaceLight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(99.dp))
                            )
                        } else if (openedChest != null) {
                            val (icon, tint) = when (openedChest.type) {
                                "xp" -> Icons.Default.Bolt to CyberYellow
                                "gems" -> Icons.Default.Diamond to CyberPrimary
                                "hearts" -> Icons.Default.Favorite to StatusError
                                else -> Icons.Default.CardGiftcard to CyberYellow
                            }

                            Text(
                                text = "Chúc mừng bạn đã mở rương và nhận được phần thưởng:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberMuted,
                                textAlign = TextAlign.Center
                            )

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = IceBlueContainer,
                                border = BorderStroke(1.5.dp, tint.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = revealScale.value
                                        scaleY = revealScale.value
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = openedChest.description,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CyberText
                                    )
                                }
                            }

                            Text(
                                text = "Phần thưởng đã được cộng ngay vào tài khoản của bạn!",
                                style = MaterialTheme.typography.labelMedium,
                                color = NavyHeroMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.clearChestReward() },
                        enabled = !isOpeningChest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyHeroBg,
                            contentColor = NavyHeroText,
                            disabledContainerColor = IceBlueContainer,
                            disabledContentColor = CyberMuted
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isOpeningChest) "Đang quay thưởng..." else "Tuyệt vời 🎉",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            )
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║              COMPOSABLE SẢN PHẨM (ShopProductItem)                  ║
// ║                                                                      ║
// ║  Composable tái sử dụng để hiển thị từng món hàng trong cửa hàng.   ║
// ║  Bố cục (Layout): [Icon | Tên + Mô tả | Nút Mua (hiện giá)]        ║
// ║  Logic đổi màu nút:                                                  ║
// ║    costMet = true  → Nút vàng sáng (đủ XP để mua)                  ║
// ║    costMet = false → Nút xám mờ (không đủ XP, vẫn click được        ║
// ║                       nhưng ViewModel sẽ từ chối và thông báo)      ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun ShopProductItem(
    title: String,
    description: String,
    cost: String,
    costMet: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    onPurchase: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceLight)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SoftIconBox(
                    icon = icon,
                    iconTint = iconTint,
                    containerColor = IceBlueContainer,
                    size = 48.dp
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberText,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(description, style = MaterialTheme.typography.bodyMedium, color = CyberMuted)
            Button(
                onClick = onPurchase,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (costMet) NavyHeroBg else IceBlueContainer,
                    contentColor = if (costMet) NavyHeroText else CyberMuted,
                    disabledContainerColor = if (costMet) NavyHeroBg.copy(alpha = 0.72f) else IceBlueContainer.copy(alpha = 0.7f),
                    disabledContentColor = if (costMet) NavyHeroText.copy(alpha = 0.85f) else CyberMuted
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = if (costMet) NavyHeroText else CyberPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Đang xử lý...",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = null,
                        tint = if (costMet) NavyHeroAccent else CyberMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Mua · $cost",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
