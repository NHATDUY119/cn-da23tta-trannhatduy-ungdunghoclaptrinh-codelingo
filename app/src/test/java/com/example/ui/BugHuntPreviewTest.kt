package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.BugHuntEndReason
import com.example.data.BugHuntHistoryItem
import com.example.data.BugHuntMistake
import com.example.data.BugHuntQuestionBank
import com.example.data.BugHuntResult
import com.example.data.BugHuntTier
import com.example.ui.screens.BugHuntPlayContent
import com.example.ui.screens.BugHuntReadyContent
import com.example.ui.screens.BugHuntResultContent
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// ============================================================================
// FILE: BugHuntPreviewTest.kt
// MÔ TẢ: Dựng các trạng thái của Bug Hunt (không cần ViewModel) và xuất ảnh để kiểm tra giao diện.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalRoborazziApi::class)
class BugHuntPreviewTest {
    @get:Rule val compose = createComposeRule()

    private val directory = File("../work/design/android-preview/bug-hunt").apply { mkdirs() }
    private val python = BugHuntQuestionBank.ALL.first { it.id == "bh_py_01" }
    private val clang = BugHuntQuestionBank.ALL.first { it.id == "bh_c_01" }

    private fun render(name: String, dark: Boolean = false, content: @Composable () -> Unit) {
        compose.setContent {
            MyApplicationTheme(dark) {
                Box(Modifier.fillMaxSize().background(CyberBlack).statusBarsPadding().navigationBarsPadding()) { content() }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage(File(directory, "$name-${if (dark) "dark" else "light"}.png").absolutePath)
    }

    @Test fun `man chuan bi`() {
        render("ready") { BugHuntReadyContent("Python", 160, setOf(1), {}, {}, {}) }
        compose.onNodeWithText("Bắt đầu săn Bug").assertIsDisplayed()
        compose.onNodeWithText("Mốc Vàng").assertExists()
    }

    @Test fun `man chuan bi toi`() = render("ready", dark = true) { BugHuntReadyContent("C", 0, emptySet(), {}, {}, {}) }

    @Test fun `dang choi chua chon dong`() {
        render("play-start") {
            BugHuntPlayContent("Python", python, null, 65_000, 3, 30, 3, {}, {})
        }
        compose.onNodeWithText("Chạm vào dòng code gây lỗi", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Combo 3 · x2").assertIsDisplayed()
    }

    @Test fun `chon dung dong loi`() = render("play-correct") {
        BugHuntPlayContent("Python", python, python.buggyLine, 58_000, 3, 50, 4, {}, {})
    }

    @Test fun `chon sai dong hien dong dung va giai thich`() {
        render("play-wrong") {
            val wrongLine = if (python.buggyLine == 1) 2 else 1
            BugHuntPlayContent("Python", python, wrongLine, 42_000, 2, 20, 0, {}, {})
        }
        compose.onNodeWithText(python.bugName, substring = true).assertIsDisplayed()
    }

    @Test fun `ngon ngu C dang choi`() = render("play-clang") {
        BugHuntPlayContent("C", clang, null, 25_000, 2, 80, 6, {}, {})
    }

    @Test fun `ket qua dat moc vang`() {
        render("result-gold") {
            BugHuntResultContent(
                "Python",
                BugHuntResult(340, 14, 2, 10, BugHuntEndReason.TIME_UP, BugHuntTier.GOLD, false, true),
                340, {}, {}
            )
        }
        compose.onNodeWithText("Đạt mốc Vàng").assertIsDisplayed()
    }

    @Test fun `ket qua het mang`() {
        val history = listOf(
            BugHuntHistoryItem(python, python.buggyLine, true),
            BugHuntHistoryItem(BugHuntQuestionBank.ALL.first { it.id == "bh_py_02" }, 1, false),
            BugHuntHistoryItem(BugHuntQuestionBank.ALL.first { it.id == "bh_py_03" }, 2, false)
        )
        render("result-out-of-lives") {
            BugHuntResultContent(
                "Python",
                BugHuntResult(60, 1, 2, 1, BugHuntEndReason.OUT_OF_LIVES, null, false, false, history),
                200, {}, {}
            )
        }
        compose.onNodeWithText("Hết mạng", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Chi tiết ván chơi (3)").assertExists()
        compose.onNodeWithText("Tất cả (3)", substring = true).assertExists()
        compose.onNodeWithText("Đúng (1)", substring = true).assertExists()
        compose.onNodeWithText("Sai (2)", substring = true).assertExists()
        compose.onNodeWithText("Xem tất cả (3)", substring = true).assertExists()
    }

    @Test fun `ket qua mo xem tat ca cau va loc cau dung`() {
        val history = listOf(
            BugHuntHistoryItem(python, python.buggyLine, true),
            BugHuntHistoryItem(BugHuntQuestionBank.ALL.first { it.id == "bh_py_02" }, 1, false),
            BugHuntHistoryItem(BugHuntQuestionBank.ALL.first { it.id == "bh_py_03" }, 2, false)
        )
        render("result-history-expanded") {
            BugHuntResultContent(
                "Python",
                BugHuntResult(60, 1, 2, 1, BugHuntEndReason.OUT_OF_LIVES, null, false, false, history),
                200, {}, {}
            )
        }
        compose.onNodeWithText("Xem tất cả (3)", substring = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Thu gọn ▲").assertExists()
        compose.onNodeWithText("Đúng (1)", substring = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Chính xác", substring = true).assertExists()
    }
}

