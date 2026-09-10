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
@Composable
fun ShopScreen(
    viewModel: AppViewModel,
    progress: UserProgress
) {
    // Lấy thông báo hiện tại từ ViewModel (null = không có thông báo)
    val shopMessage = viewModel.shopMessage

    // ── TỰ ĐỘNG ẨN THÔNG BÁO SAU 3 GIÂY ──
    // LaunchedEffect(key): mỗi khi shopMessage thay đổi → coroutine này restart
    // Nếu shopMessage != null → đợi 3 giây → gọi clearShopMessage() để ẩn
    androidx.compose.runtime.LaunchedEffect(shopMessage) {
        if (shopMessage != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearShopMessage()
        }
    }

    // Box ngoài cùng cho phép xếp chồng thông báo nổi lên trên danh sách sản phẩm
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── HEADER CHÀO MỪNG & VÍ KIM CƯƠNG ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = CyberPrimary.copy(alpha = 0.2f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BƯU CỤC TIẾP TẾ & CỬA HÀNG GEMS",
                            color = CyberYellow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFont
                        )
                        // Ví hiển thị số dư Kim Cương hiện tại
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = CyberPrimary.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, CyberPrimary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("💎", fontSize = 12.sp)
                                Text(
                                    text = "${progress.gems} Gems",
                                    color = CyberPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    fontFamily = JetBrainsMonoFont
                                )
                            }
                        }
                    }
                    Text(
                        text = "Chào mừng tới trạm sạc ngoại tuyến! Bạn có thể tự do dùng Kim Cương (💎) để mua sinh mạng hoặc mở rương mà không sợ bị trừ điểm XP hay tụt hạng Leaderboard! 📡",
                        color = CyberText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // ── DANH SÁCH SẢN PHẨM ──
            // Mỗi ShopProductItem là một Composable tái sử dụng (xem phía dưới)
            // costMet kiểm tra xem người dùng có đủ Kim Cương không → đổi màu nút

            // Sản phẩm 1: Mua 1 mạng sống (Hearts +1)
            ShopProductItem(
                title = "Mua +1 Mạng Sống (Heart)",
                description = "Nạp nhanh 1 mạng khẩn cấp giúp bạn tiếp tục hành trình trả lời câu hỏi.",
                cost = "15 💎",
                costMet = progress.gems >= 15,
                icon = Icons.Default.Favorite,
                iconTint = CyberAccent,
                onPurchase = { viewModel.buyOneHeart() }
            )

            // Sản phẩm 2: Nạp đầy toàn bộ mạng sống (tối đa 10 Hearts)
            ShopProductItem(
                title = "Nạp Đầy Bình Sinh Lực (10 Hearts)",
                description = "Hồi phục toàn bộ bình mạng sống tối đa lập tức (Giới hạn tối đa 10 mạng).",
                cost = "100 💎",
                costMet = progress.gems >= 100,
                icon = Icons.Default.OfflineBolt,
                iconTint = CyberPrimary,
                onPurchase = { viewModel.refillAllHearts() }
            )

            // Sản phẩm 3: Rương may mắn — kết quả ngẫu nhiên
            ShopProductItem(
                title = "Rương Quà May Mắn",
                description = "Chi 30 💎 để mở hộp rương ngẫu nhiên, cơ hội may mắn trúng lớn từ +15 đến +60 XP, nhận tới +50 💎, hoặc 1 - 3 mạng!",
                cost = "30 💎",
                costMet = progress.gems >= 30,
                icon = Icons.Default.CardGiftcard,
                iconTint = CyberPink,
                onPurchase = { viewModel.openLuckyChest() }
            )

            // Khoảng trống cuối trang để nội dung không bị che bởi BottomNavigationBar
            Spacer(modifier = Modifier.height(80.dp))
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
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        // Nút X để đóng thông báo thủ công (không cần đợi 3 giây)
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
    onPurchase: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Viền phát sáng màu của icon sản phẩm (mờ nhẹ, tạo chiều sâu)
            .neonGlow(color = iconTint.copy(alpha = 0.1f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
            .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── HỘP ICON SẢN PHẨM ──
            // Box tròn nhỏ với nền kính mờ chứa icon đại diện cho sản phẩm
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

            // ── PHẦN MÔ TẢ SẢN PHẨM ──
            // weight(1f) giúp cột này chiếm phần còn lại của Row,
            // đẩy nút mua sang phải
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

            // ── NÚT MUA (hiển thị giá XP) ──
            // containerColor / accentColor thay đổi theo costMet:
            //   true  → CyberSurfaceLight / CyberYellow (nổi bật, có thể mua)
            //   false → CyberBlack / CyberMuted (mờ, thiếu XP)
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
