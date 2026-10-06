package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.BossBattleRepository
import com.example.data.BossBattleState
import com.example.data.BossData
import com.example.data.BugQuiz
import com.example.ui.glassmorphism
import com.example.ui.neonGlow
import com.example.ui.theme.*
import com.example.utils.SoundPlayer
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.BossBattleViewModel

// ============================================================================
// FILE: BossBattleScreen.kt
// MÔ TẢ: Màn hình Cyber RPG "DIỆT TRÙM BUG MONSTER" (Turn-Based Boss Fight)
// ============================================================================

@Composable
fun BossBattleScreen(
    appViewModel: AppViewModel,
    onBackToHome: () -> Unit,
    battleViewModel: BossBattleViewModel = viewModel()
) {
    val progress by appViewModel.userProgress.collectAsState()
    val safeLang = progress?.currentLanguage ?: "Python"

    val account by appViewModel.currentUser.collectAsState()
    LaunchedEffect(safeLang,account?.uid) {
        battleViewModel.setAccount(account?.uid ?: "guest_local")
        battleViewModel.setLanguage(safeLang)
    }

    val battleState = battleViewModel.battleState

    // Bắt sự kiện phím Back / cử chỉ Back của hệ thống Android
    BackHandler {
        if (battleState == BossBattleState.SELECTING_BOSS) {
            onBackToHome()
        } else {
            // Đang trong trận chiến hoặc màn hình kết quả → rút lui về màn hình chọn trùm
            battleViewModel.exitBattle()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (battleState) {
            BossBattleState.SELECTING_BOSS -> {
                BossSelectionContent(
                    viewModel = battleViewModel,
                    onBack = onBackToHome
                )
            }
            BossBattleState.INTRO,
            BossBattleState.PLAYER_TURN,
            BossBattleState.RESOLVING -> {
                BattleArenaContent(
                    viewModel = battleViewModel,
                    appViewModel = appViewModel,
                    onSurrender = { battleViewModel.exitBattle() }
                )
            }
            BossBattleState.VICTORY -> {
                val boss = battleViewModel.currentBoss ?: BossBattleRepository.BOSS_SYNTAX_GOBLIN
                VictoryDialog(
                    boss = boss,
                    onContinue = { battleViewModel.exitBattle() }
                )
            }
            BossBattleState.DEFEAT -> {
                val boss = battleViewModel.currentBoss ?: BossBattleRepository.BOSS_SYNTAX_GOBLIN
                DefeatDialog(
                    boss = boss,
                    onRetry = { battleViewModel.startBattle(boss) },
                    onExit = { battleViewModel.exitBattle() }
                )
            }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║ 1. MÀN HÌNH CHỌN TRÙM (Boss Selection Menu)                          ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
private fun BossSelectionContent(
    viewModel: BossBattleViewModel,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        SoundPlayer.playClick()
                        onBack()
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(CyberSurface)
                        .border(1.dp, CyberPrimary.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = CyberPrimary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "DIỆT TRÙM BUG MONSTER",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = JetBrainsMonoFont,
                        color = CyberPrimary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Cyber RPG Battle Arena • Turn-Based",
                        fontSize = 11.sp,
                        color = CyberText.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Hero Profile Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(CyberSecondary.copy(alpha = 0.25f), radius = 12.dp, shape = RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CyberBlack)
                            .border(1.5.dp, CyberSecondary, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.hero_coder),
                            contentDescription = "Hero Cyber Coder",
                            modifier = Modifier.size(70.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "HERO CYBER FOX",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont,
                                color = CyberSecondary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CyberSecondary.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "READY",
                                    fontSize = 9.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberSecondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Trang bị: Refactor Slash • Try-Catch Shield • Kill -9",
                            fontSize = 11.sp,
                            color = CyberText.copy(alpha = 0.85f),
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val defeatedCount = viewModel.defeatedBossIds.size
                        Text(
                            text = "Tiến độ [${viewModel.battleLanguage.uppercase()}]: Đã hạ $defeatedCount / 4 Đại Trùm",
                            fontSize = 10.sp,
                            fontFamily = JetBrainsMonoFont,
                            color = CyberYellow,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // ── CHỌN ĐẤU TRƯỜNG NGÔN NGỮ: PYTHON HOẶC C ──
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(
                        if (viewModel.battleLanguage == "Python") CyberYellow.copy(alpha = 0.2f) else CyberPrimary.copy(alpha = 0.2f),
                        radius = 8.dp,
                        shape = RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.2.dp, if (viewModel.battleLanguage == "Python") CyberYellow.copy(alpha = 0.6f) else CyberPrimary.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isPython = viewModel.battleLanguage == "Python"
                    val isC = viewModel.battleLanguage == "C"

                    // Tab chọn Python
                    Button(
                        onClick = {
                            SoundPlayer.playClick()
                            viewModel.setLanguage("Python")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPython) CyberYellow else CyberSurfaceLight
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Text(
                            text = "🐍 PYTHON ARENA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMonoFont,
                            color = if (isPython) Color.Black else CyberYellow
                        )
                    }

                    // Tab chọn C
                    Button(
                        onClick = {
                            SoundPlayer.playClick()
                            viewModel.setLanguage("C")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isC) CyberPrimary else CyberSurfaceLight
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Text(
                            text = "⚡ C LANG ARENA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMonoFont,
                            color = if (isC) Color.Black else CyberPrimary
                        )
                    }
                }
            }
        }

        // Danh sách 4 Trùm Bug
        items(viewModel.bosses) { boss ->
            val isDefeated = viewModel.defeatedBossIds.contains(boss.id)
            val bossColor = Color(boss.themeColorHex)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.startBattle(boss) }
                    .neonGlow(bossColor.copy(alpha = 0.2f), radius = 10.dp, shape = RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = CyberSurface,
                border = BorderStroke(1.2.dp, if (isDefeated) CyberSecondary.copy(alpha = 0.8f) else bossColor.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Boss Avatar
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CyberBlack)
                                .border(1.5.dp, bossColor, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = boss.imageRes),
                                contentDescription = boss.name,
                                modifier = Modifier.size(74.dp),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = boss.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = JetBrainsMonoFont,
                                    color = bossColor
                                )

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = bossColor.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, bossColor.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "Lv.${boss.level}",
                                        fontSize = 10.sp,
                                        fontFamily = JetBrainsMonoFont,
                                        fontWeight = FontWeight.Bold,
                                        color = bossColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = boss.title,
                                fontSize = 11.sp,
                                color = CyberText.copy(alpha = 0.7f)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "HP: ${boss.maxHp}",
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberAccent
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "+${boss.rewardGems} 💎",
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberYellow
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "+${boss.rewardXp} XP",
                                    fontSize = 11.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    color = CyberPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = boss.description,
                        fontSize = 11.sp,
                        color = CyberText.copy(alpha = 0.8f),
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isDefeated) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CyberSecondary.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = CyberSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "ĐÃ TIÊU DIỆT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMonoFont,
                                        color = CyberSecondary
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Điểm yếu: ${boss.weakSpot}",
                                fontSize = 10.sp,
                                color = CyberYellow.copy(alpha = 0.8f),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { viewModel.startBattle(boss) },
                            colors = ButtonDefaults.buttonColors(containerColor = bossColor),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isDefeated) "TÁI ĐẤU ⚔️" else "KHIÊU CHIẾN ⚔️",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║ 2. MÀN HÌNH ĐẤU TRƯỜNG RPG (Battle Arena)                             ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
private fun BattleArenaContent(
    viewModel: BossBattleViewModel,
    appViewModel: AppViewModel,
    onSurrender: () -> Unit
) {
    val boss = viewModel.currentBoss ?: return
    val quiz = viewModel.currentQuiz
    val bossColor = Color(boss.themeColorHex)

    // Animation rung lắc khi trúng đòn
    val bossShakeOffset by animateFloatAsState(
        targetValue = if (viewModel.isBossShaking) 16f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        label = "bossShake"
    )

    val heroShakeOffset by animateFloatAsState(
        targetValue = if (viewModel.isHeroShaking) 16f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        label = "heroShake"
    )

    // Animation thanh máu mượt mà
    val animatedBossHpFraction by animateFloatAsState(
        targetValue = (viewModel.bossHp.toFloat() / boss.maxHp.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "bossHpAnim"
    )

    val animatedHeroHpFraction by animateFloatAsState(
        targetValue = (viewModel.heroHp.toFloat() / viewModel.maxHeroHp.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(400),
        label = "heroHpAnim"
    )

    val animatedEnergyFraction by animateFloatAsState(
        targetValue = (viewModel.heroEnergy.toFloat() / 100f).coerceIn(0f, 1f),
        animationSpec = tween(300),
        label = "energyAnim"
    )

    // Hiệu ứng nhấp nháy khi Ultimate đầy 100%
    val infiniteTransition = rememberInfiniteTransition(label = "ultimateGlow")
    val ultimateGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ── TOP BAR: Đầu hàng & Tên Boss ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onSurrender() },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CyberSurface)
                    .border(1.dp, CyberAccent.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Rút lui",
                    tint = CyberAccent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = boss.name.uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = JetBrainsMonoFont,
                    color = bossColor
                )
                Text(
                    text = "BATTLE STAGE • LEVEL ${boss.level}",
                    fontSize = 9.sp,
                    fontFamily = JetBrainsMonoFont,
                    color = CyberText.copy(alpha = 0.6f)
                )
            }

            // Đồng hồ đếm ngược 15s
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (viewModel.timeRemaining <= 5) CyberAccent.copy(alpha = 0.25f) else CyberPrimary.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, if (viewModel.timeRemaining <= 5) CyberAccent else CyberPrimary.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Timer",
                        tint = if (viewModel.timeRemaining <= 5) CyberAccent else CyberPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${viewModel.timeRemaining}s",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont,
                        color = if (viewModel.timeRemaining <= 5) CyberAccent else CyberPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // ── KHU VỰC BOSS: Avatar + Thanh Máu + Bong bóng thoại ──
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Thanh máu Boss
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BOSS HP: ${viewModel.bossHp}/${boss.maxHp}",
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Bold,
                    color = bossColor
                )
                Text(
                    text = "${(animatedBossHpFraction * 100).toInt()}%",
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMonoFont,
                    color = CyberText.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            // HP Bar Background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(CyberSurface)
                    .border(1.dp, bossColor.copy(alpha = 0.4f), RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedBossHpFraction)
                        .background(
                            Brush.horizontalGradient(
                                listOf(bossColor, CyberAccent)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Boss Avatar & Bong bóng thoại
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = bossShakeOffset.dp)
                        .size(100.dp)
                        .neonGlow(bossColor.copy(alpha = 0.35f), radius = 14.dp, shape = RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(CyberBlack)
                        .border(2.dp, bossColor, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = boss.imageRes),
                        contentDescription = boss.name,
                        modifier = Modifier.size(96.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Bong bóng thoại Boss
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .glassmorphism(shape = RoundedCornerShape(12.dp), borderAlpha = 0.4f, backgroundAlpha = 0.25f),
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, bossColor.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = boss.name,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont,
                            color = bossColor
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = viewModel.bossSpeech.ifEmpty { boss.introQuote },
                            fontSize = 11.sp,
                            color = CyberText,
                            lineHeight = 15.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Floating Damage / Combat Text
        viewModel.floatingText?.let { combatText ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.85f),
                    border = BorderStroke(1.5.dp, CyberYellow)
                ) {
                    Text(
                        text = combatText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = JetBrainsMonoFont,
                        color = CyberYellow,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // ── KHU VỰC THỬ THÁCH DEBUGGING: Code Snippet & 4 Lựa chọn ──
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            shape = RoundedCornerShape(14.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val lang = quiz?.language ?: "Python"
                    val langColor = if (lang == "Python") CyberYellow else CyberPrimary
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = langColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, langColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = if (lang == "Python") "PYTHON 🐍" else "C LANG ⚡",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont,
                            color = langColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "VÁ LỖI BUG [#${viewModel.currentQuizIndex + 1}]",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = JetBrainsMonoFont,
                        color = CyberPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = quiz?.question ?: "Giải mã đoạn code sau:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberText,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Terminal Code Snippet với thanh topbar IDE
                quiz?.codeSnippet?.let { snippet ->
                    val fileName = if (quiz.language == "Python") "debug_sample.py" else "debug_sample.c"
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = CyberBlack,
                        border = BorderStroke(1.dp, Color(0xFF333333))
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF1E1E1E))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF27C93F)))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = fileName,
                                    fontSize = 9.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    color = Color.LightGray
                                )
                            }
                            Text(
                                text = snippet,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFont,
                                color = CyberSecondary,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 4 Đáp án
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quiz?.options?.forEachIndexed { index, optionText ->
                        val optionPrefix = when (index) {
                            0 -> "A"
                            1 -> "B"
                            2 -> "C"
                            else -> "D"
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !viewModel.isActionInProgress) {
                                    viewModel.answerQuiz(index, appViewModel)
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = CyberSurfaceLight,
                            border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = CyberPrimary.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.6f)),
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = optionPrefix,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = JetBrainsMonoFont,
                                            color = CyberPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = optionText,
                                    fontSize = 11.sp,
                                    color = CyberText,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // ── KHU VỰC HERO: Avatar + HP/Energy + RPG Skills ──
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hero Avatar
                    Box(
                        modifier = Modifier
                            .offset(x = heroShakeOffset.dp)
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(CyberBlack)
                            .border(1.5.dp, CyberSecondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.hero_coder),
                            contentDescription = "Hero",
                            modifier = Modifier.size(46.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Bars
                    Column(modifier = Modifier.weight(1f)) {
                        // Hero HP Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "HERO HP: ${viewModel.heroHp}/${viewModel.maxHeroHp}",
                                fontSize = 10.sp,
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                color = CyberSecondary
                            )
                            if (viewModel.hasShield) {
                                Text(
                                    text = "🛡️ SHIELD ON",
                                    fontSize = 9.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberPrimary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberBlack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedHeroHpFraction)
                                    .background(CyberSecondary)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Energy Bar (Mana)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "MANA (KILL -9): ${viewModel.heroEnergy}%",
                                fontSize = 9.sp,
                                fontFamily = JetBrainsMonoFont,
                                color = CyberPink
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(CyberBlack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedEnergyFraction)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(CyberPrimary, CyberPink)
                                        )
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3 Phím kỹ năng RPG
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Skill 1: Try-Catch Shield
                    Button(
                        onClick = { viewModel.useShieldSkill() },
                        enabled = !viewModel.hasShield && !viewModel.isActionInProgress,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.hasShield) CyberPrimary else CyberSurfaceLight,
                            disabledContainerColor = CyberBlack
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = if (viewModel.hasShield) "🛡️ BẬT" else "🛡️ TRY-CATCH",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont,
                            color = if (viewModel.hasShield) Color.Black else CyberPrimary
                        )
                    }

                    // Skill 2: Hot-Reload Potion
                    Button(
                        onClick = { viewModel.useHealSkill() },
                        enabled = !viewModel.hasHealed && !viewModel.isActionInProgress && viewModel.heroHp < viewModel.maxHeroHp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberSurfaceLight,
                            disabledContainerColor = CyberBlack
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = if (viewModel.hasHealed) "🧪 ĐÃ DÙNG" else "🧪 HỒI MÁU",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont,
                            color = if (viewModel.hasHealed) CyberText.copy(alpha = 0.4f) else CyberSecondary
                        )
                    }

                    // Skill 3: Kill -9 Ultimate
                    val canUseUltimate = viewModel.heroEnergy >= 100 && !viewModel.isActionInProgress
                    Button(
                        onClick = { viewModel.useUltimateKill9(appViewModel) },
                        enabled = canUseUltimate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canUseUltimate) CyberAccent.copy(alpha = ultimateGlowAlpha) else CyberBlack,
                            disabledContainerColor = CyberBlack
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.2f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, if (canUseUltimate) CyberAccent else Color.Gray.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = if (canUseUltimate) "⚡ KILL -9!" else "⚡ KILL -9 (${viewModel.heroEnergy}%)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMonoFont,
                            color = if (canUseUltimate) Color.White else Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║ 3. DIALOG CHIẾN THẮNG (Victory Dialog)                               ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
private fun VictoryDialog(
    boss: BossData,
    onContinue: () -> Unit
) {
    Dialog(onDismissRequest = onContinue) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            border = BorderStroke(2.dp, CyberSecondary),
            modifier = Modifier
                .fillMaxWidth()
                .neonGlow(CyberSecondary.copy(alpha = 0.4f), radius = 16.dp, shape = RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(CyberBlack)
                        .border(2.dp, CyberSecondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Victory",
                        tint = CyberYellow,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "HẠ GỤC TRÙM THÀNH CÔNG!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = JetBrainsMonoFont,
                    color = CyberSecondary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${boss.name} đã bị khuất phục!",
                    fontSize = 12.sp,
                    color = CyberText.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Phần thưởng
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberBlack,
                    border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+${boss.rewardGems} 💎",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont,
                                color = CyberYellow
                            )
                            Text(
                                text = "Kim Cương",
                                fontSize = 10.sp,
                                color = CyberText.copy(alpha = 0.6f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(30.dp)
                                .background(Color.Gray.copy(alpha = 0.3f))
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+${boss.rewardXp} XP",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont,
                                color = CyberPrimary
                            )
                            Text(
                                text = "Kinh Nghiệm",
                                fontSize = 10.sp,
                                color = CyberText.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "TIẾP TỤC HÀNH TRÌNH 🚀",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║ 4. DIALOG THẤT BẠI (Defeat Dialog)                                   ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
private fun DefeatDialog(
    boss: BossData,
    onRetry: () -> Unit,
    onExit: () -> Unit
) {
    Dialog(onDismissRequest = onExit) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            border = BorderStroke(2.dp, CyberAccent),
            modifier = Modifier
                .fillMaxWidth()
                .neonGlow(CyberAccent.copy(alpha = 0.4f), radius = 16.dp, shape = RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(CyberBlack)
                        .border(2.dp, CyberAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Defeat",
                        tint = CyberAccent,
                        modifier = Modifier.size(42.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "CRASH: THẤT BẠI RỒI!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = JetBrainsMonoFont,
                    color = CyberAccent,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Hero đã bị ${boss.name} đánh bại bằng chiêu thức ${boss.specialAttackName}!",
                    fontSize = 11.sp,
                    color = CyberText.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onExit,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.Gray)
                    ) {
                        Text(
                            text = "RÚT LUI",
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFont,
                            color = CyberText
                        )
                    }

                    Button(
                        onClick = onRetry,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberAccent),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "TÁI ĐẤU ⚔️",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMonoFont,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
