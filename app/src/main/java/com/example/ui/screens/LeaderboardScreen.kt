package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeaderboardUser
import com.example.ui.glassmorphism
import com.example.ui.neonGlow
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel

// ============================================================================
// FILE: LeaderboardScreen.kt
// MÔ TẢ: Màn hình Bảng Xếp Hạng Toàn Cầu (Cloud Real-time Leaderboard)
//        theo phong cách Cyberpunk Glassmorphism hiện đại.
// ============================================================================
@Composable
fun LeaderboardScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val leaderboardUsers by viewModel.leaderboardUsers.collectAsState()
    val isSyncing = viewModel.isSyncingCloud
    val syncMsg = viewModel.syncMessage

    // Hiệu ứng xoay icon khi đang đồng bộ
    val infiniteTransition = rememberInfiniteTransition(label = "sync_rotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .statusBarsPadding()
    ) {
        // ── TOP APP BAR ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(CyberSurface)
                    .border(1.dp, CyberSurfaceLight, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = CyberText
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "BẢNG XẾP HẠNG",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = JetBrainsMonoFont,
                    color = CyberYellow,
                    letterSpacing = 1.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E676))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Live Realtime Cloud",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont,
                        color = Color(0xFF00E676)
                    )
                }
            }

            IconButton(
                onClick = { viewModel.syncWithCloud() },
                enabled = !isSyncing,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(CyberSurface)
                    .border(1.dp, CyberSurfaceLight, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Đồng bộ",
                    tint = if (isSyncing) CyberPrimary else CyberText,
                    modifier = if (isSyncing) Modifier.rotate(rotationAngle) else Modifier
                )
            }
        }

        // ── THÔNG BÁO TRẠNG THÁI ĐỒNG BỘ ──
        AnimatedVisibility(visible = syncMsg != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                color = CyberPrimary.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, CyberPrimary)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = CyberPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = syncMsg ?: "",
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }

        // ── THÔNG BÁO DÀNH CHO TÀI KHOẢN KHÁCH (GUEST) ──
        if (viewModel.isGuestUser) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CyberYellow.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Guest",
                            tint = CyberYellow,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tài khoản Khách",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberYellow
                        )
                        Text(
                            text = "Tài khoản khách không được xếp hạng. Đăng ký để ghi danh!",
                            fontSize = 11.sp,
                            color = CyberMuted,
                            lineHeight = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.LOGIN) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberYellow),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = "ĐĂNG KÝ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberBlack
                        )
                    }
                }
            }
        }

        // ── DANH SÁCH BẢNG XẾP HẠNG ──
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(leaderboardUsers, key = { it.userId }) { user ->
                LeaderboardUserItem(user = user)
            }
        }
    }
}

@Composable
fun LeaderboardUserItem(user: LeaderboardUser) {
    val rank = user.rank
    val isTop1 = rank == 1
    val isTop2 = rank == 2
    val isTop3 = rank == 3
    val isCurrent = user.isCurrentUser

    val borderColor = when {
        isTop1 -> CyberYellow
        isTop2 -> Color(0xFFE0E0E0) // Silver
        isTop3 -> Color(0xFFCD7F32) // Bronze
        isCurrent -> CyberPrimary
        else -> CyberSurfaceLight
    }

    val rankIcon = when {
        isTop1 -> "🥇"
        isTop2 -> "🥈"
        isTop3 -> "🥉"
        else -> "#$rank"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isCurrent) Modifier.neonGlow(CyberPrimary.copy(alpha = 0.3f), radius = 8.dp, shape = RoundedCornerShape(16.dp))
                else if (isTop1) Modifier.neonGlow(CyberYellow.copy(alpha = 0.25f), radius = 8.dp, shape = RoundedCornerShape(16.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrent) CyberSurface.copy(alpha = 0.9f) else CyberSurface.copy(alpha = 0.6f),
        border = BorderStroke(if (isCurrent || isTop1) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── THỨ HẠNG ──
            Box(
                modifier = Modifier.width(36.dp),
                contentAlignment = Alignment.Center
            ) {
                if (rank <= 3) {
                    Text(text = rankIcon, fontSize = 22.sp)
                } else {
                    Text(
                        text = rankIcon,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont,
                        color = CyberMuted
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // ── AVATAR ──
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrent) Brush.linearGradient(listOf(CyberPrimary, CyberSecondary))
                        else Brush.linearGradient(listOf(CyberSurfaceLight, CyberSurface))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCurrent) Icons.Default.Person else Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = if (isCurrent) CyberBlack else CyberPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // ── TÊN & STREAK ──
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.displayName,
                        fontSize = 15.sp,
                        fontWeight = if (isCurrent || rank <= 3) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCurrent) CyberPrimary else CyberText,
                        maxLines = 1
                    )
                    if (isCurrent) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = CyberPrimary.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "BẠN",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberPrimary,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (user.streak > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🔥 ${user.streak} ngày streak",
                            fontSize = 11.sp,
                            color = Color(0xFFFF9800)
                        )
                    }
                }
            }

            // ── ĐIỂM XP ──
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CyberYellow.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "XP",
                        tint = CyberYellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${user.xp} XP",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont,
                        color = CyberYellow
                    )
                }
            }
        }
    }
}
