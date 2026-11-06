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
import com.example.data.OutputRushQuestionBank
import com.example.data.RushEndReason
import com.example.data.RushHistoryItem
import com.example.data.RushMistake
import com.example.data.RushResult
import com.example.data.RushTier
import com.example.ui.screens.RushPlayContent
import com.example.ui.screens.RushReadyContent
import com.example.ui.screens.RushResultContent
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
// FILE: OutputRushPreviewTest.kt
// MÔ TẢ: Dựng các trạng thái của Output Rush (không cần ViewModel) và xuất ảnh để kiểm tra giao diện.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalRoborazziApi::class)
class OutputRushPreviewTest {
    @get:Rule val compose = createComposeRule()

    private val directory = File("../work/design/android-preview/output-rush").apply { mkdirs() }
    private val python = OutputRushQuestionBank.ALL.first { it.id == "py_14" }
    private val clang = OutputRushQuestionBank.ALL.first { it.id == "c_22" }
    private val pythonOptions = listOf("[1, 2]", python.answer, "[3]", "[1, 2, 3, 3]")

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
        render("ready") { RushReadyContent("Python", 140, setOf(1), {}, {}, {}) }
        compose.onNodeWithText("Bắt đầu chơi").assertIsDisplayed()
        compose.onNodeWithText("Mốc Vàng").assertExists()
    }

    @Test fun `man chuan bi toi`() = render("ready", dark = true) { RushReadyContent("C", 0, emptySet(), {}, {}, {}) }

    @Test fun `dang choi chua tra loi`() {
        render("play-start") {
            RushPlayContent("Python", python, pythonOptions, null, 62_000, 3, 40, 4, {}, {})
        }
        compose.onNodeWithText("Output là gì?").assertIsDisplayed()
        compose.onNodeWithText("Combo 4 · x2").assertIsDisplayed()
    }

    @Test fun `tra loi dung`() = render("play-correct") {
        RushPlayContent("Python", python, pythonOptions, python.answer, 55_000, 3, 50, 5, {}, {})
    }

    @Test fun `tra loi sai hien dap an va giai thich`() {
        render("play-wrong") {
            RushPlayContent("Python", python, pythonOptions, "[1, 2]", 40_000, 2, 30, 0, {}, {})
        }
        compose.onNodeWithText("Đáp án đúng: ${python.answer}").assertIsDisplayed()
    }

    @Test fun `sap het gio ngon ngu C`() = render("play-low-time-c") {
        RushPlayContent("C", clang, listOf("6", "10", clang.answer, "3").shuffled(kotlin.random.Random(1)), null, 7_000, 1, 120, 9, {}, {})
    }

    @Test fun `ket qua dat mon vang`() {
        render("result-gold") {
            RushResultContent(
                "Python",
                RushResult(310, 13, 3, 9, RushEndReason.OUT_OF_LIVES, RushTier.GOLD, false, true),
                310, {}, {}
            )
        }
        compose.onNodeWithText("Đạt mốc Vàng").assertIsDisplayed()
    }

    @Test fun `ket qua chua dat moc`() {
        val history = listOf(
            RushHistoryItem(clang, clang.answer, true),
            RushHistoryItem(OutputRushQuestionBank.ALL.first { it.id == "c_01" }, "sai_1", false),
            RushHistoryItem(OutputRushQuestionBank.ALL.first { it.id == "c_02" }, "sai_2", false)
        )
        render("result-none") {
            RushResultContent(
                "C",
                RushResult(60, 1, 2, 1, RushEndReason.OUT_OF_LIVES, null, false, false, history),
                140, {}, {}
            )
        }
        compose.onNodeWithText("Chưa đạt mốc thưởng nào").assertIsDisplayed()
        compose.onNodeWithText("Chi tiết ván chơi (3)").assertExists()
        compose.onNodeWithText("Tất cả (3)", substring = true).assertExists()
        compose.onNodeWithText("Đúng (1)", substring = true).assertExists()
        compose.onNodeWithText("Sai (2)", substring = true).assertExists()
    }

    @Test fun `ket qua moc da nhan truoc do`() = render("result-claimed", dark = true) {
        RushResultContent(
            "Python",
            RushResult(180, 8, 2, 5, RushEndReason.TIME_UP, RushTier.SILVER, true, false),
            200, {}, {}
        )
    }
}

