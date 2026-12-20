package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.Modifier
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.example.data.Chapter
import com.example.data.Lesson
import com.example.ui.screens.BottomNavigationBar
import com.example.ui.screens.ChapterSkillNode
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalRoborazziApi::class)
class FriendlyUiTest {
    @get:Rule val compose = createComposeRule()

    private val first = Lesson("first", "Biến và kiểu dữ liệu", "Làm quen với các giá trị trong Python.", questions = emptyList())
    private val locked = Lesson("locked", "Phép toán", "Thực hành cộng, trừ và nhân.", questions = emptyList())
    private val chapter = Chapter("chapter", "Bắt đầu với Python", "Từng bước làm quen với lập trình", listOf(first, locked))

    @Test fun `bai khoa khong the mo nhung bai san sang va cam nang van hoat dong`() {
        val selected = mutableListOf<String>()
        var theoryOpened = false
        compose.setContent {
            MyApplicationTheme {
                ChapterSkillNode(chapter, emptyList(), setOf(first.id), { selected.add(it.id) }, { theoryOpened = true })
            }
        }
        compose.onNodeWithText(locked.title).performClick()
        compose.runOnIdle { assertEquals(emptyList<String>(), selected) }
        compose.onNodeWithText(first.title).performClick()
        compose.onNodeWithText("Cẩm nang").performClick()
        compose.runOnIdle {
            assertEquals(listOf(first.id), selected)
            assertEquals(true, theoryOpened)
        }
    }

    @Test fun `menu khac mo duoc tat ca man hinh phu`() {
        val selected = mutableListOf<AppScreen>()
        val destination = mutableStateOf(AppScreen.HOME)
        compose.setContent {
            MyApplicationTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.BottomCenter) {
                        BottomNavigationBar(destination.value, { selected.add(it); destination.value = it }, true)
                    }
                }
            }
        }
        compose.onNodeWithContentDescription("Học").assertIsSelected()
        listOf("Sổ lỗi" to AppScreen.MISTAKE_BOOK, "Cửa hàng" to AppScreen.SHOP, "Xếp hạng" to AppScreen.LEADERBOARD).forEach { (label, screen) ->
            compose.onNodeWithContentDescription(label).performClick()
            compose.onNodeWithContentDescription(label).assertIsSelected()
            compose.runOnIdle { assertEquals(screen, selected.last()) }
        }
        listOf(
            "Nhiệm vụ" to AppScreen.QUEST, "Terminal" to AppScreen.PLAYGROUND,
            "Đoán nhanh Output" to AppScreen.OUTPUT_RUSH, "Săn lỗi Code" to AppScreen.BUG_HUNT,
            "Cài đặt" to AppScreen.SETTINGS
        ).forEach { (label, screen) ->
            compose.onNodeWithContentDescription("Khác").performClick()
            compose.onNodeWithText("Khám phá thêm").assertIsDisplayed()
            if (screen == AppScreen.QUEST) {
                compose.mainClock.advanceTimeBy(500)
                compose.waitForIdle()
                val previewDir = File("build/outputs/roborazzi").apply { mkdirs() }
                captureScreenRoboImage(File(previewDir, "more-menu-light.png").path)
            }
            compose.onNodeWithText(label).performClick()
            compose.onNodeWithContentDescription("Khác").assertIsSelected()
            compose.runOnIdle { assertEquals(screen, selected.last()) }
        }
        compose.runOnIdle { assertEquals(AppScreen.MISTAKE_BOOK, selected.first()) }
    }

    @Test fun `xuat anh giao dien sang`() = renderPreview(false, "friendly-light.png")
    @Test fun `xuat anh giao dien toi`() = renderPreview(true, "friendly-dark.png")

    @Test
    @Config(qualifiers = "w320dp-h740dp-xhdpi")
    fun `thong ke van hien du khi man hinh nho va chu lon`() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                MyApplicationTheme {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        LingoHeader(123456789, 5, 300, "Python", {}, {}, gems = 123456789)
                    }
                }
            }
        }
        compose.onNodeWithContentDescription("123456789 XP").assertIsDisplayed()
        compose.onNodeWithContentDescription("123456789 Kim cương").assertIsDisplayed()
        compose.onNodeWithContentDescription("300 ngày").assertIsDisplayed()
        compose.onNodeWithContentDescription("Tim: 5/10").assertIsDisplayed()
        val previewDir = File("build/outputs/roborazzi").apply { mkdirs() }
        compose.onRoot().captureRoboImage(File(previewDir, "header-large-text.png").path)
    }

    @Test fun `thanh tren giu cac thao tac ngon ngu tim va cua hang`() {
        var languageClicks = 0
        var heartClicks = 0
        var shopClicks = 0
        var settingsClicks = 0
        compose.setContent {
            MyApplicationTheme {
                LingoHeader(848, 3, 5, "Python", { languageClicks++ }, { shopClicks++ }, gems = 8923,
                    onHeartClick = { heartClicks++ }, onSettingsClick = { settingsClicks++ })
            }
        }
        compose.onNodeWithText("Python").performClick()
        compose.onNodeWithContentDescription("Tim: 3/10").performClick()
        compose.onNodeWithContentDescription("Cài đặt").performClick()
        compose.onNodeWithContentDescription("8923 Kim cương").performClick()
        compose.onNodeWithText("VÀO CỬA HÀNG 🛒").performClick()
        compose.runOnIdle {
            assertEquals(1, languageClicks)
            assertEquals(1, heartClicks)
            assertEquals(1, shopClicks)
            assertEquals(1, settingsClicks)
        }
    }

    @Test fun `doi theme khong lam mat ma dang soan`() {
        val code = mutableStateOf("print(1)")
        val dark = mutableStateOf(false)
        var runs = 0
        compose.setContent {
            MyApplicationTheme(dark.value) {
                TerminalCodeBlock(code.value, isEditable = true, onCodeChange = { code.value = it }, onRunCode = { runs++ })
            }
        }
        compose.onNode(hasSetTextAction()).performTextReplacement("print(42)")
        compose.runOnIdle { dark.value = true }
        compose.onNode(hasSetTextAction()).assertTextContains("print(42)")
        compose.onNodeWithText("Chạy code").performClick()
        compose.runOnIdle { assertEquals(1, runs) }
    }

    private fun renderPreview(dark: Boolean, name: String) {
        compose.setContent { Preview(dark) }
        compose.onNodeWithText("Biến và kiểu dữ liệu").assertIsDisplayed()
        compose.onNodeWithContentDescription("Cửa hàng").assertIsDisplayed()
        compose.onNodeWithContentDescription("Xếp hạng").assertIsDisplayed()
        val directory = File("build/outputs/roborazzi").apply { mkdirs() }
        compose.onRoot().captureRoboImage(File(directory, name).absolutePath)
    }

    @Composable private fun Preview(dark: Boolean) {
        MyApplicationTheme(isDarkTheme = dark) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(Modifier.fillMaxWidth()) {
                    LingoHeader(848, 3, 5, "Python", {}, {}, gems = 8923)
                    Box(Modifier.padding(16.dp).weight(1f)) {
                        ChapterSkillNode(chapter, emptyList(), setOf(first.id), {})
                    }
                    BottomNavigationBar(AppScreen.HOME, {}, false)
                }
            }
        }
    }
}
