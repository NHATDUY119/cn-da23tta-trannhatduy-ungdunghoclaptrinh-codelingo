package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    progress: UserProgress,
    completedLessons: List<LessonProgress>
) {
    val language = progress.currentLanguage
    val dynamicChapters by viewModel.currentChapters.collectAsState()
    val fallbackChapters = remember(language) { LessonData.getChapters(language) }
    val chapters = dynamicChapters.ifEmpty { fallbackChapters }
    var selectedTheoryChapter by remember { mutableStateOf<Chapter?>(null) }
    val completedIds = remember(completedLessons) {
        completedLessons.filter { it.completed }.map { it.lessonId }.toSet()
    }
    // Giữ quy tắc mở khóa tuần tự theo tiến độ đã lưu.
    val unlockedLessonIds = remember(chapters, completedIds) {
        buildSet {
            var previousCompleted = true
            for (chapter in chapters) {
                for (lesson in chapter.lessons) {
                    if (previousCompleted) add(lesson.id)
                    previousCompleted = lesson.id in completedIds
                }
            }
        }
    }
    val nextLesson = chapters.flatMap { chapter -> chapter.lessons.map { chapter to it } }
        .firstOrNull { (_, lesson) -> lesson.id in unlockedLessonIds && lesson.id !in completedIds }
    val totalLessons = chapters.sumOf { it.lessons.size }
    val finishedLessons = chapters.sumOf { chapter -> chapter.lessons.count { it.id in completedIds } }
    val barsPadding = LocalScaffoldBarsPadding.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 6.dp + barsPadding.calculateTopPadding(),
            bottom = 24.dp + barsPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Greeting Row gọn nhẹ (giống "Good Morning, Sara Wilson" trong ảnh mẫu 1)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = IceBlueContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Image(
                        painter = painterResource(if (progress.hearts <= 1) R.drawable.mascot_exhausted else R.drawable.mascot_cyber_cat),
                        contentDescription = "Linh vật LingoBot",
                        modifier = Modifier.padding(4.dp).clip(CircleShape),
                        contentScale = ContentScale.Fit
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Mỗi ngày một chút",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberText,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (progress.hearts <= 1) "Nghỉ một chút hoặc ghé cửa hàng để hồi tim nhé."
                        else "Cùng LingoBot học $language hôm nay!",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberMuted
                    )
                }
            }
        }

        // 2. Deep Navy Hero Card ("Bài học tiếp theo" — giống "Your Next Appointment" & "Mobile App" trong mẫu)
        item {
            NavyHeroCard(shape = RoundedCornerShape(26.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = NavyHeroSurface
                        ) {
                            Text(
                                text = if (nextLesson == null) "Hoàn thành" else "Bài học tiếp theo",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyHeroAccent,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "$finishedLessons/$totalLessons bài",
                            style = MaterialTheme.typography.labelMedium,
                            color = NavyHeroMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Text(
                        text = nextLesson?.second?.title ?: "Ôn lại để nhớ lâu hơn",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NavyHeroText,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = nextLesson?.second?.description ?: "Chọn một bài đã hoàn thành bên dưới để luyện lại.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NavyHeroMuted
                    )

                    LinearProgressIndicator(
                        progress = { if (totalLessons == 0) 0f else finishedLessons.toFloat() / totalLessons },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                        color = NavyHeroAccent,
                        trackColor = NavyHeroSurface
                    )

                    nextLesson?.let { (chapter, lesson) ->
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            onClick = { viewModel.startLesson(chapter, lesson) },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFF0B2240)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Tiếp tục học",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF0B2240),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                CircleArrowBadge(
                                    containerColor = Color(0xFF0B2240),
                                    contentColor = Color.White,
                                    size = 32.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Bento 2-Column Quick Tools ("Thử thêm một chút" — giống "Ongoing Projects" trong mẫu 2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Thử thêm một chút",
                        style = MaterialTheme.typography.titleLarge,
                        color = CyberText,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Thực hành nhanh",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberSecondary
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LearningToolBentoCard(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            title = "Đoán nhanh Output",
                            description = "Đoán kết quả chạy mã, giữ chuỗi đúng.",
                            icon = Icons.Default.SportsEsports,
                            isPrimaryNavy = true,
                            onClick = { viewModel.navigateTo(AppScreen.OUTPUT_RUSH) }
                        )
                        LearningToolBentoCard(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            title = "Săn lỗi Code",
                            description = "Chạm dòng mã gây lỗi trước khi hết giờ.",
                            icon = Icons.Default.BugReport,
                            isPrimaryNavy = false,
                            onClick = { viewModel.navigateTo(AppScreen.BUG_HUNT) }
                        )
                    }
                    LearningToolWideCard(
                        title = "Terminal",
                        description = "Trình chạy mã trực tuyến Python và C.",
                        icon = Icons.Default.Terminal,
                        onClick = { viewModel.navigateTo(AppScreen.PLAYGROUND) }
                    )
                }
            }
        }

        // 4. Lộ trình học theo chương
        item {
            Text(
                text = "Lộ trình của bạn",
                style = MaterialTheme.typography.headlineSmall,
                color = CyberText,
                fontWeight = FontWeight.ExtraBold
            )
        }
        items(chapters, key = { it.id }) { chapter ->
            ChapterSkillNode(
                chapter, completedLessons, unlockedLessonIds,
                onLessonSelect = { viewModel.startLesson(chapter, it) },
                onOpenTheory = { selectedTheoryChapter = it }
            )
        }
    }

    selectedTheoryChapter?.let { chapter ->
        ChapterTheoryBottomSheet(
            chapter = chapter,
            onDismiss = { selectedTheoryChapter = null },
            onStartFirstLesson = {
                chapter.lessons.firstOrNull()?.takeIf { it.id in unlockedLessonIds }
                    ?.let { viewModel.startLesson(chapter, it) }
            }
        )
    }
}

@Composable
private fun LearningToolBentoCard(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPrimaryNavy: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isPrimaryNavy) NavyHeroBg else IceBlueContainer
    val titleColor = if (isPrimaryNavy) NavyHeroText else CyberText
    val descColor = if (isPrimaryNavy) NavyHeroMuted else CyberMuted
    val iconBoxBg = if (isPrimaryNavy) NavyHeroSurface else Color.White
    val iconTint = if (isPrimaryNavy) NavyHeroAccent else CyberPrimary
    val arrowBg = if (isPrimaryNavy) Color.White else NavyHeroBg
    val arrowTint = if (isPrimaryNavy) Color(0xFF0B2240) else NavyHeroText

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SoftIconBox(
                    icon = icon,
                    iconTint = iconTint,
                    containerColor = iconBoxBg,
                    size = 42.dp
                )
                CircleArrowBadge(
                    containerColor = arrowBg,
                    contentColor = arrowTint,
                    size = 30.dp
                )
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = descColor
                )
            }
        }
    }
}

@Composable
private fun LearningToolWideCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = IceBlueContainer
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                SoftIconBox(
                    icon = icon,
                    iconTint = CyberPrimary,
                    containerColor = Color.White,
                    size = 40.dp,
                    cornerRadius = 12.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberText
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberMuted,
                        maxLines = 1
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            CircleArrowBadge(
                containerColor = NavyHeroBg,
                contentColor = NavyHeroText,
                size = 30.dp
            )
        }
    }
}

@Composable
fun ChapterSkillNode(
    chapter: Chapter,
    completedLessons: List<LessonProgress>,
    unlockedLessonIds: Set<String>,
    onLessonSelect: (Lesson) -> Unit,
    onOpenTheory: (Chapter) -> Unit = {}
) {
    val completedMap = remember(completedLessons) { completedLessons.associateBy { it.lessonId } }
    val finished = chapter.lessons.count { completedMap[it.id]?.completed == true }
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceLight)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header chương dạng Soft Ice Blue Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = IceBlueContainer
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = CyberText,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = chapter.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberMuted
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CyberSurface
                        ) {
                            Text(
                                text = "$finished/${chapter.lessons.size} bài",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberPrimary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            onClick = { onOpenTheory(chapter) },
                            shape = CircleShape,
                            color = NavyHeroBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = NavyHeroText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Cẩm nang",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyHeroText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Danh sách bài học trong chương
            chapter.lessons.forEachIndexed { index, lesson ->
                val result = completedMap[lesson.id]
                val completed = result?.completed == true
                val unlocked = lesson.id in unlockedLessonIds
                val isCurrentActive = unlocked && !completed
                val badgeBg = when {
                    isCurrentActive -> NavyHeroBg
                    completed -> IceBlueBadge
                    else -> CyberBlack
                }
                val badgeFg = when {
                    isCurrentActive -> NavyHeroText
                    completed -> CyberPrimary
                    else -> CyberMuted
                }
                val stateText = when {
                    completed -> "Đã hoàn thành · ${result?.lastScorePercent ?: 0}% · Luyện lại"
                    unlocked -> "Sẵn sàng · Học ngay"
                    else -> "Hoàn thành bài trước để mở khóa"
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(44.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = badgeBg,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when {
                                    completed -> Icon(Icons.Default.Check, contentDescription = "Đã hoàn thành", tint = badgeFg)
                                    !unlocked -> Icon(Icons.Default.Lock, contentDescription = "Chưa mở khóa", tint = badgeFg, modifier = Modifier.size(18.dp))
                                    else -> Text("${index + 1}", style = MaterialTheme.typography.titleMedium, color = badgeFg, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        if (index < chapter.lessons.lastIndex) {
                            Box(Modifier.width(2.dp).heightIn(min = 42.dp).background(CyberSurfaceLight, CircleShape))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        onClick = { onLessonSelect(lesson) },
                        enabled = unlocked,
                        shape = RoundedCornerShape(20.dp),
                        color = if (isCurrentActive) IceBlueContainer else CyberBlack,
                        modifier = Modifier.weight(1f),
                        border = if (isCurrentActive) BorderStroke(1.5.dp, CyberPrimary.copy(alpha = 0.25f)) else null
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = lesson.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CyberMuted
                                )
                                Text(
                                    text = stateText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (completed || unlocked) CyberPrimary else CyberMuted
                                )
                            }
                            if (unlocked) {
                                Spacer(Modifier.width(8.dp))
                                CircleArrowBadge(
                                    containerColor = if (isCurrentActive) NavyHeroBg else IceBlueBadge,
                                    contentColor = if (isCurrentActive) NavyHeroText else CyberPrimary,
                                    size = 32.dp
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
fun StatGridItem(
    label: String,
    value: String,
    valueColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isHorizontal: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Viền phát sáng màu của giá trị (XP=vàng, accuracy=xanh, time=tím)
            .neonGlow(color = valueColor.copy(alpha = 0.2f), radius = 12.dp, shape = RoundedCornerShape(24.dp))
            .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
    ) {
        if (isHorizontal) {
            // Layout ngang: [Icon + Label] ←—————————————————→ [Giá trị]
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = label, tint = valueColor, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = label, color = CyberMuted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = value,
                    color = valueColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    fontFamily = AppFont
                )
            }
        } else {
            // Layout dọc: Icon + Label ở trên, giá trị lớn ở dưới
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = label, tint = valueColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = label, color = CyberMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = value,
                    color = valueColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    fontFamily = AppFont
                )
            }
        }
    }
}
