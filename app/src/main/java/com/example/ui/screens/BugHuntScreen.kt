package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.LanguageLogo
import com.example.data.BugHuntEndReason
import com.example.data.BugHuntHistoryItem
import com.example.data.BugHuntMistake
import com.example.data.BugHuntPhase
import com.example.data.BugHuntQuestion
import com.example.data.BugHuntResult
import com.example.data.BugHuntRules
import com.example.data.BugHuntTier
import com.example.ui.NavyHeroCard
import com.example.ui.PageIntro
import com.example.ui.SoftIconBox
import com.example.ui.theme.*
import com.example.utils.SoundPlayer
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.BugHuntViewModel

// ============================================================================
// FILE: BugHuntScreen.kt
// MÔ TẢ: Màn hình mini-game "Bug Hunt" (Truy tìm dòng code gây lỗi).
// ============================================================================
@Composable
fun BugHuntScreen(
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    bugHuntViewModel: BugHuntViewModel = viewModel()
) {
    val progress by appViewModel.userProgress.collectAsState()
    val appLanguage = progress?.currentLanguage ?: "Python"
    val account by appViewModel.currentUser.collectAsState()
    val accountId = account?.uid ?: "guest_local"

    LaunchedEffect(accountId) { bugHuntViewModel.setAccount(accountId) }
    LaunchedEffect(appLanguage) {
        bugHuntViewModel.setLanguage(appLanguage)
        bugHuntViewModel.syncCatalogOta()
    }

    DisposableEffect(accountId, appViewModel) {
        bugHuntViewModel.bindRewardHandlerWithMeta { tier, language, commands, score, bestStreak, endReason, earnedXp, earnedGems ->
            appViewModel.awardBugHuntReward(tier, language, commands, score, bestStreak, endReason, earnedXp, earnedGems)
            true
        }
        onDispose {
            bugHuntViewModel.bindRewardHandlerWithMeta(null)
            bugHuntViewModel.quitRound()
        }
    }

    var showQuitDialog by remember { mutableStateOf(false) }
    LaunchedEffect(showQuitDialog) { bugHuntViewModel.setPaused(showQuitDialog) }

    BackHandler {
        when (bugHuntViewModel.phase) {
            BugHuntPhase.PLAYING -> showQuitDialog = true
            BugHuntPhase.FINISHED -> bugHuntViewModel.backToReady()
            BugHuntPhase.READY -> onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (bugHuntViewModel.phase) {
            BugHuntPhase.READY -> BugHuntReadyContent(
                language = bugHuntViewModel.language,
                bestScore = bugHuntViewModel.bestScore,
                claimedRanks = bugHuntViewModel.claimedRanks,
                onSelectLanguage = { lang ->
                    bugHuntViewModel.setLanguage(lang)
                    bugHuntViewModel.syncCatalogOta()
                },
                onStart = bugHuntViewModel::startRound,
                onBack = onBack,
                maxCorrectToday = bugHuntViewModel.maxCorrectToday,
                onClaimTier = bugHuntViewModel::claimReward
            )
            BugHuntPhase.PLAYING -> {
                val currentQuestion = bugHuntViewModel.question
                if (currentQuestion != null) {
                    BugHuntPlayContent(
                        language = bugHuntViewModel.language,
                        question = currentQuestion,
                        chosenLine = bugHuntViewModel.chosenLine,
                        remainingMs = bugHuntViewModel.remainingMs,
                        lives = bugHuntViewModel.lives,
                        score = bugHuntViewModel.score,
                        streak = bugHuntViewModel.streak,
                        onSelectLine = bugHuntViewModel::selectLine,
                        onQuit = { showQuitDialog = true }
                    )
                }
            }
            BugHuntPhase.FINISHED -> bugHuntViewModel.result?.let { result ->
                BugHuntResultContent(
                    language = bugHuntViewModel.language,
                    result = result,
                    bestScore = bugHuntViewModel.bestScore,
                    onReplay = bugHuntViewModel::startRound,
                    onBackToMenu = bugHuntViewModel::backToReady,
                    onClaimReward = { bugHuntViewModel.claimAllPendingRewards() }
                )
            }
        }

        if (showQuitDialog) {
            AlertDialog(
                onDismissRequest = { showQuitDialog = false },
                shape = RoundedCornerShape(24.dp),
                containerColor = CyberSurface,
                title = {
                    Text("Thoát ván này?", fontWeight = FontWeight.ExtraBold, color = CyberText)
                },
                text = {
                    Text(
                        "Thoát giữa chừng sẽ không tính điểm và không nhận thưởng.",
                        color = CyberMuted
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showQuitDialog = false }) {
                        Text("Chơi tiếp", fontWeight = FontWeight.ExtraBold, color = CyberPrimary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showQuitDialog = false
                        bugHuntViewModel.quitRound()
                    }) {
                        Text("Thoát", fontWeight = FontWeight.Bold, color = StatusError)
                    }
                }
            )
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║ 1. MÀN HÌNH CHUẨN BỊ                                                 ║
// ╚══════════════════════════════════════════════════════════════════════╝
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BugHuntReadyContent(
    language: String,
    bestScore: Int,
    claimedRanks: Set<Int>,
    onSelectLanguage: (String) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit,
    maxCorrectToday: Int = 0,
    onClaimTier: (BugHuntTier) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                description = "Quay lại",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            PageIntro(
                title = "Săn lỗi Code",
                description = "Chạm vào dòng mã gây lỗi trước khi hết giờ."
            )
        }

        LanguageTabs(selected = language, onSelect = onSelectLanguage)

        NavyHeroCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kỷ lục $language",
                        color = NavyHeroMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$bestScore điểm",
                        color = NavyHeroText,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = AppFont
                    )
                }
                SoftIconBox(
                    icon = Icons.Default.BugReport,
                    iconTint = NavyHeroAccent,
                    containerColor = NavyHeroSurface,
                    size = 52.dp,
                    cornerRadius = 16.dp
                )
            }
            Spacer(Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroChip(Icons.Default.Timer, "${BugHuntRules.ROUND_SECONDS} giây")
                HeroChip(Icons.Default.Favorite, "${BugHuntRules.MAX_LIVES} mạng")
                HeroChip(Icons.Default.TouchApp, "Chạm dòng lỗi")
            }
            Spacer(Modifier.height(16.dp))
            Surface(
                onClick = {
                    SoundPlayer.playClick()
                    onStart()
                },
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFF0B2240),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Bắt đầu săn lỗi",
                        color = Color(0xFF0B2240),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        BentoSection(title = "Cách chơi") {
            HowToRow(Icons.Default.Code, "Đọc đoạn mã", "Mỗi thử thách là một đoạn mã có đúng 1 lỗi cú pháp hoặc logic.")
            HowToRow(Icons.Default.TouchApp, "Chạm dòng gây lỗi", "Chạm trực tiếp vào dòng mã bạn nghi ngờ có lỗi.")
            HowToRow(
                Icons.Default.Bolt,
                "Giữ chuỗi đúng",
                "Tìm đúng liên tiếp để nhân điểm số. Chọn nhầm ${BugHuntRules.MAX_LIVES} lần là kết thúc."
            )
        }

        BentoSection(title = "Mốc thưởng hôm nay") {
            BugHuntTier.entries.forEach { tier ->
                val isClaimed = tier.rank in claimedRanks
                val canClaim = !isClaimed && maxCorrectToday >= tier.minCorrect
                TierRow(
                    tier = tier,
                    claimed = isClaimed,
                    canClaim = canClaim,
                    maxCorrectToday = maxCorrectToday,
                    onClaim = { onClaimTier(tier) }
                )
            }
            Text(
                text = "Mỗi mốc nhận 1 lần mỗi ngày cho mỗi ngôn ngữ. Tìm đúng đủ số lỗi hôm nay để mở khóa nút Nhận.",
                color = CyberMuted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun LanguageTabs(selected: String, onSelect: (String) -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = IceBlueContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Python", "C").forEach { lang ->
                val active = lang == selected
                Surface(
                    onClick = { if (!active) onSelect(lang) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (active) NavyHeroBg else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LanguageLogo(language = lang, size = 18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = lang,
                            color = if (active) NavyHeroText else CyberMuted,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroChip(icon: ImageVector, text: String) {
    Surface(shape = RoundedCornerShape(50), color = NavyHeroSurface) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = NavyHeroAccent, modifier = Modifier.size(14.dp))
            Text(text, color = NavyHeroText, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun BentoSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, color = CyberText, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            content()
        }
    }
}

@Composable
private fun HowToRow(icon: ImageVector, title: String, description: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SoftIconBox(icon = icon, size = 40.dp, cornerRadius = 12.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = CyberText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(description, color = CyberMuted, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

private data class TierStyle(val accent: Color, val background: Color)

private fun tierStyle(tier: BugHuntTier) = when (tier) {
    BugHuntTier.BRONZE -> TierStyle(Color(0xFFC2410C), Color(0xFFFFEDD5))
    BugHuntTier.SILVER -> TierStyle(Color(0xFF334155), Color(0xFFE2E8F0))
    BugHuntTier.GOLD -> TierStyle(Color(0xFFB45309), Color(0xFFFEF3C7))
}

@Composable
private fun TierRow(
    tier: BugHuntTier,
    claimed: Boolean,
    canClaim: Boolean = false,
    maxCorrectToday: Int = 0,
    onClaim: () -> Unit = {}
) {
    val style = tierStyle(tier)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        SoftIconBox(
            icon = Icons.Default.EmojiEvents,
            iconTint = style.accent,
            containerColor = style.background,
            size = 40.dp,
            cornerRadius = 12.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Mốc ${tier.label}", color = CyberText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                "+${tier.rewardXp} XP · +${tier.rewardGems} Kim cương",
                color = CyberPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.width(8.dp))
        when {
            claimed -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusSuccessBg,
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = StatusSuccess,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Đã nhận",
                            color = StatusSuccessText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
            canClaim -> {
                Surface(
                    onClick = onClaim,
                    shape = RoundedCornerShape(12.dp),
                    color = NavyHeroBg,
                    border = BorderStroke(1.dp, NavyHeroAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🎁 Nhận",
                            color = NavyHeroText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
            else -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IceBlueContainer,
                    border = BorderStroke(1.dp, CyberSurfaceLight)
                ) {
                    Text(
                        text = "$maxCorrectToday/${tier.minCorrect} bug",
                        color = CyberMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║ 2. MÀN HÌNH ĐANG CHƠI (Tương tác chạm dòng lỗi)                      ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun BugHuntPlayContent(
    language: String,
    question: BugHuntQuestion,
    chosenLine: Int?,
    remainingMs: Long,
    lives: Int,
    score: Int,
    streak: Int,
    onSelectLine: (Int) -> Unit,
    onQuit: () -> Unit
) {
    val totalMs = BugHuntRules.ROUND_SECONDS * 1000L
    val seconds = ((remainingMs + 999) / 1000).toInt()
    val lowTime = seconds <= 10
    val answered = chosenLine != null
    val wasWrong = answered && chosenLine != question.buggyLine
    val lines = remember(question.code) { question.lines() }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundIconButton(icon = Icons.Default.Close, description = "Thoát ván", onClick = onQuit, size = 38.dp)
                Spacer(Modifier.width(10.dp))
                StatPill(
                    icon = Icons.Default.Timer,
                    text = "%d:%02d".format(seconds / 60, seconds % 60),
                    container = if (lowTime) StatusErrorBg else IceBlueContainer,
                    content = if (lowTime) StatusErrorText else CyberText,
                    tint = if (lowTime) StatusError else CyberPrimary
                )
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(BugHuntRules.MAX_LIVES) { index ->
                        val alive = index < lives
                        Icon(
                            imageVector = if (alive) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (alive) StatusError else CyberMuted.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            TimeBar(fraction = (remainingMs.toFloat() / totalMs).coerceIn(0f, 1f), urgent = lowTime)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatPill(
                    icon = Icons.Default.Star,
                    text = "$score điểm",
                    container = IceBlueContainer,
                    content = CyberText,
                    tint = CyberPrimary
                )
                Spacer(Modifier.weight(1f))
                if (streak >= 2) {
                    val multiplier = BugHuntRules.multiplierFor(streak)
                    StatPill(
                        icon = Icons.Default.LocalFireDepartment,
                        text = "Chuỗi $streak" + if (multiplier > 1) " · x$multiplier" else "",
                        container = NavyHeroBg,
                        content = NavyHeroText,
                        tint = NavyHeroAccent
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header ngữ cảnh thử thách
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = IceBlueContainer,
                border = BorderStroke(1.dp, CyberSurfaceLight)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.BugReport, contentDescription = null, tint = StatusError, modifier = Modifier.size(20.dp))
                        Text(
                            text = question.title,
                            color = CyberText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = language,
                        color = CyberPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Khung Code tương tác - Chạm trực tiếp vào dòng
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceLight)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Chạm vào dòng code gây lỗi:",
                        color = CyberMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 6.dp, top = 4.dp, bottom = 4.dp)
                    )

                    lines.forEachIndexed { index, lineText ->
                        val lineNumber = index + 1
                        val isBuggyLine = lineNumber == question.buggyLine
                        val isUserChosen = lineNumber == chosenLine

                        val isCorrectTarget = answered && isBuggyLine
                        val isWrongTarget = answered && isUserChosen && !isBuggyLine

                        val bgColor = when {
                            isCorrectTarget -> StatusSuccessBg
                            isWrongTarget -> StatusErrorBg
                            else -> if (answered) CyberSurfaceLight.copy(alpha = 0.35f) else CyberSurfaceLight.copy(alpha = 0.65f)
                        }

                        val borderColor = when {
                            isCorrectTarget -> StatusSuccess
                            isWrongTarget -> StatusError
                            else -> Color.Transparent
                        }

                        Surface(
                            onClick = { if (!answered) onSelectLine(lineNumber) },
                            enabled = !answered,
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            border = BorderStroke(if (isCorrectTarget || isWrongTarget) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Số dòng
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when {
                                        isCorrectTarget -> StatusSuccess
                                        isWrongTarget -> StatusError
                                        else -> IceBlueContainer
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$lineNumber",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = JetBrainsMonoFont,
                                            color = if (isCorrectTarget || isWrongTarget) Color.White else CyberPrimary
                                        )
                                    }
                                }

                                Spacer(Modifier.width(10.dp))

                                // Nội dung dòng code
                                Text(
                                    text = if (lineText.isEmpty()) " " else lineText,
                                    color = when {
                                        isCorrectTarget -> StatusSuccessText
                                        isWrongTarget -> StatusErrorText
                                        answered -> CyberMuted
                                        else -> CyberText
                                    },
                                    fontSize = 13.5.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = if (isCorrectTarget || isWrongTarget) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )

                                if (isCorrectTarget) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Dòng lỗi",
                                        tint = StatusSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else if (isWrongTarget) {
                                    Icon(
                                        imageVector = Icons.Default.Cancel,
                                        contentDescription = "Chọn sai",
                                        tint = StatusError,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Giải thích khi chọn sai
            if (wasWrong) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StatusErrorBg,
                    border = BorderStroke(1.5.dp, StatusError),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Dòng ${question.buggyLine} bị lỗi: ${question.bugName}",
                            color = StatusErrorText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = question.explanation,
                            color = CyberText,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TimeBar(fraction: Float, urgent: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(IceBlueContainer)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(if (urgent) StatusError else CyberPrimary)
        )
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    text: String,
    container: Color,
    content: Color,
    tint: Color
) {
    Surface(shape = RoundedCornerShape(50), color = container) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(text, color = content, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp = 44.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(CyberSurface)
            .border(1.dp, CyberSurfaceLight, CircleShape)
            .clickable {
                SoundPlayer.playClick()
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = CyberText, modifier = Modifier.size(size * 0.45f))
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║ 3. MÀN HÌNH KẾT QUẢ                                                  ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun BugHuntResultContent(
    language: String,
    result: BugHuntResult,
    bestScore: Int,
    onReplay: () -> Unit,
    onBackToMenu: () -> Unit,
    onClaimReward: () -> Unit = {}
) {
    val reasonText = when (result.reason) {
        BugHuntEndReason.TIME_UP -> "Hết giờ"
        BugHuntEndReason.OUT_OF_LIVES -> "Hết mạng"
        BugHuntEndReason.COMPLETED -> "Đã bắt hết Bug"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NavyHeroCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(
                            id = if (result.tier != null) R.drawable.mascot_correct else R.drawable.mascot_wrong
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$reasonText · $language",
                            color = NavyHeroMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${result.score} điểm",
                            color = NavyHeroText,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (result.isNewBest) "Kỷ lục mới" else "Kỷ lục: $bestScore điểm",
                            color = if (result.isNewBest) Color(0xFFFBBF24) else NavyHeroAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ResultStat(Modifier.weight(1f), "Đã tìm", "${result.correct} lỗi")
                    ResultStat(Modifier.weight(1f), "Chọn nhầm", result.wrong.toString())
                    ResultStat(Modifier.weight(1f), "Chuỗi cao nhất", result.bestStreak.toString())
                }
            }

            RewardCard(result = result, onClaimReward = onClaimReward)

            val reviewItems = remember(result) {
                if (result.history.isNotEmpty()) result.history
                else result.mistakes.map { BugHuntHistoryItem(it.question, it.selectedLine, false) }
            }
            if (reviewItems.isNotEmpty()) {
                BugHuntReviewCard(history = reviewItems)
            }

            Spacer(Modifier.height(6.dp))
        }

        // Thanh thao tác cố định phía dưới màn hình
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBackToMenu,
                    shape = RoundedCornerShape(18.dp),
                    color = CyberSurfaceLight.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, CyberSurfaceLight),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Quay lại", color = CyberText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Surface(
                    onClick = onReplay,
                    shape = RoundedCornerShape(18.dp),
                    color = NavyHeroBg,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Replay, null, tint = NavyHeroText, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Chơi lại", color = NavyHeroText, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStat(modifier: Modifier, label: String, value: String) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = NavyHeroSurface) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = NavyHeroText, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                label,
                color = NavyHeroMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RewardCard(result: BugHuntResult, onClaimReward: () -> Unit = {}) {
    val tier = result.tier
    val nextTier = BugHuntTier.entries.firstOrNull { result.correct < it.minCorrect }
    val hasNewRewards = result.newlyClaimedTiers.isNotEmpty() || (tier != null && !result.tierAlreadyClaimed)
    val earnedXp = if (result.earnedXp > 0) result.earnedXp else tier?.rewardXp ?: 0
    val earnedGems = if (result.earnedGems > 0) result.earnedGems else tier?.rewardGems ?: 0

    val container = if (hasNewRewards || (tier != null && result.tierAlreadyClaimed)) StatusSuccessBg else IceBlueContainer
    val borderColor = if (hasNewRewards || (tier != null && result.tierAlreadyClaimed)) StatusSuccess else CyberSurfaceLight

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = container,
        border = BorderStroke(if (hasNewRewards || (tier != null && result.tierAlreadyClaimed)) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when {
                hasNewRewards -> {
                    val title = if (result.newlyClaimedTiers.size > 1) {
                        "Đạt mốc ${tier?.label ?: ""} (Mở khóa ${result.newlyClaimedTiers.size} mốc thưởng!)"
                    } else {
                        "Đạt mốc ${tier?.label ?: ""}"
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, null, tint = CyberYellow, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            title,
                            color = StatusSuccessText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        "+$earnedXp XP · +$earnedGems Kim cương",
                        color = CyberText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onClaimReward,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyHeroBg,
                            contentColor = NavyHeroText
                        )
                    ) {
                        Icon(Icons.Default.CardGiftcard, null, tint = NavyHeroAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("🎁 Nhận phần thưởng ngay", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
                tier != null && result.tierAlreadyClaimed -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "✓ Đã nhận phần thưởng mốc ${tier.label}",
                            color = StatusSuccessText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                tier != null -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Mốc ${tier.label} hôm nay đã nhận trước đó",
                            color = StatusSuccessText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                else -> {
                    Text(
                        "Chưa đạt mốc thưởng nào",
                        color = CyberText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            if (nextTier != null) {
                Text(
                    "Cần thêm ${nextTier.minCorrect - result.correct} lỗi để lên mốc ${nextTier.label}.",
                    color = CyberMuted,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun BugHuntReviewCard(history: List<BugHuntHistoryItem>) {
    var filterIndex by remember { mutableIntStateOf(0) } // 0: Tất cả, 1: Đúng, 2: Sai
    var showAll by remember { mutableStateOf(false) }

    val correctCount = remember(history) { history.count { it.isCorrect } }
    val wrongCount = remember(history) { history.count { !it.isCorrect } }

    val filteredList = remember(history, filterIndex) {
        when (filterIndex) {
            1 -> history.filter { it.isCorrect }
            2 -> history.filter { !it.isCorrect }
            else -> history
        }
    }

    val displayList = if (showAll || filteredList.size <= 2) filteredList else filteredList.take(2)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = null,
                        tint = CyberPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "Chi tiết ván chơi (${history.size})",
                        color = CyberText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                if (filteredList.size > 2) {
                    Text(
                        text = if (showAll) "Thu gọn ▲" else "Xem tất cả (${filteredList.size}) ▼",
                        color = CyberPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showAll = !showAll }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            // Tabs bộ lọc: Tất cả | Đúng | Sai
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Tất cả (${history.size})" to 0,
                    "Đúng ($correctCount)" to 1,
                    "Sai ($wrongCount)" to 2
                ).forEach { (label, index) ->
                    val selected = filterIndex == index
                    Surface(
                        onClick = { filterIndex = index; showAll = false },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) NavyHeroBg else IceBlueContainer,
                        border = BorderStroke(1.dp, if (selected) NavyHeroBg else Color.Transparent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (selected) NavyHeroText else CyberText,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (filterIndex == 1) "Không có câu đúng nào." else "Không có câu nào bị sai!",
                        color = CyberMuted,
                        fontSize = 13.sp
                    )
                }
            } else {
                displayList.forEachIndexed { index, item ->
                    BugHuntReviewItemCard(index = index + 1, item = item)
                }

                if (filteredList.size > 2 && !showAll) {
                    Surface(
                        onClick = { showAll = true },
                        shape = RoundedCornerShape(12.dp),
                        color = IceBlueContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Xem tất cả ${filteredList.size} câu",
                                color = CyberPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = CyberPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BugHuntReviewItemCard(index: Int, item: BugHuntHistoryItem) {
    val q = item.question
    val lines = remember(q.code) { q.lines() }
    var codeExpanded by remember { mutableStateOf(false) }
    var explanationExpanded by remember { mutableStateOf(false) }

    val isCodeLong = lines.size > 4
    val displayLines = if (!isCodeLong || codeExpanded) lines else lines.take(3)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CyberSurfaceLight.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, if (item.isCorrect) StatusSuccess.copy(alpha = 0.3f) else StatusError.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Tiêu đề câu hỏi & Badge kết quả (Đúng/Sai)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Câu $index: ${q.title}",
                    color = CyberText,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (item.isCorrect) StatusSuccessBg else StatusErrorBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (item.isCorrect) StatusSuccess else StatusError,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (item.isCorrect) "Chính xác" else "Chưa đúng",
                            color = if (item.isCorrect) StatusSuccessText else StatusErrorText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Đoạn Code hiển thị trực quan các dòng
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    displayLines.forEachIndexed { i, lineText ->
                        val lineNum = i + 1
                        val isUserLine = lineNum == item.selectedLine
                        val isBugLine = lineNum == q.buggyLine

                        val bgColor = when {
                            item.isCorrect && isBugLine -> StatusSuccessBg
                            !item.isCorrect && isBugLine -> StatusSuccessBg
                            !item.isCorrect && isUserLine -> StatusErrorBg
                            else -> Color.Transparent
                        }
                        val textColor = when {
                            item.isCorrect && isBugLine -> StatusSuccessText
                            !item.isCorrect && isBugLine -> StatusSuccessText
                            !item.isCorrect && isUserLine -> StatusErrorText
                            else -> CyberText
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(bgColor)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$lineNum",
                                color = if (isBugLine) StatusSuccess else if (isUserLine) StatusError else CyberMuted,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(22.dp)
                            )
                            Text(
                                text = if (lineText.isEmpty()) " " else lineText,
                                color = textColor,
                                fontSize = 12.sp,
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = if (isBugLine || isUserLine) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isBugLine) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Dòng lỗi đúng",
                                    tint = StatusSuccess,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else if (isUserLine) {
                                Icon(
                                    Icons.Default.Cancel,
                                    contentDescription = "Bạn chọn dòng này",
                                    tint = StatusError,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    if (isCodeLong) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { codeExpanded = !codeExpanded }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (codeExpanded) "Thu gọn code ▲" else "Xem đầy đủ code (${lines.size} dòng) ▼",
                                color = CyberPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Chip đối chiếu đáp án
            if (item.isCorrect) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StatusSuccessBg,
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(15.dp))
                        Text(
                            "Bạn đã bắt đúng: Dòng ${q.buggyLine} (${q.bugName})",
                            color = StatusSuccessText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StatusErrorBg,
                        border = BorderStroke(1.dp, StatusError.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Cancel, null, tint = StatusError, modifier = Modifier.size(14.dp))
                            Text(
                                "Bạn chọn: Dòng ${item.selectedLine}",
                                color = StatusErrorText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StatusSuccessBg,
                        border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = StatusSuccess, modifier = Modifier.size(14.dp))
                            Text(
                                "Dòng đúng: Dòng ${q.buggyLine}",
                                color = StatusSuccessText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Giải thích lỗi
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (item.isCorrect) IceBlueContainer else StatusErrorBg.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Lỗi: ${q.bugName}",
                        color = if (item.isCorrect) CyberText else StatusErrorText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = q.explanation,
                        color = CyberText,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        maxLines = if (explanationExpanded || q.explanation.length <= 120) Int.MAX_VALUE else 2
                    )
                    if (q.explanation.length > 120) {
                        Text(
                            text = if (explanationExpanded) "Rút gọn ▲" else "Xem thêm ▼",
                            color = CyberPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { explanationExpanded = !explanationExpanded }
                                .padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
