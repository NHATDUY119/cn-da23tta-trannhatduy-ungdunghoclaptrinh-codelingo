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
                        fontFamily = JetBrainsMonoFont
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
            cost = "100 XP",
            costMet = progress.xp >= 100,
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = CyberSecondary.copy(alpha = 0.3f), radius = 12.dp, shape = RoundedCornerShape(16.dp))
                    .glassmorphism(shape = RoundedCornerShape(16.dp), borderAlpha = 0.6f, backgroundAlpha = 0.6f)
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

