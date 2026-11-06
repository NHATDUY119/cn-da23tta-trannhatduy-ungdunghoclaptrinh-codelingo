package com.example.ui

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.BugHuntViewModel
import com.example.viewmodel.OutputRushViewModel
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import java.io.File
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
class FullAppAppearanceTest {
    @get:Rule val compose = createComposeRule()

    @Test fun `tat ca man hinh render o ca hai giao dien`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val model = AppViewModel(app, enableBackgroundWork = false)
        val rush = OutputRushViewModel(app)
        val bugHunt = BugHuntViewModel(app)
        model.loadDailyQuests()
        val screen = mutableStateOf(AppScreen.HOME)
        val dark = mutableStateOf(false)
        val progress = UserProgress(xp = 120, gems = 120, hearts = 5, streak = 3)
        val question = Question("preview", "Giá trị được in ra là bao nhiêu?", "total = 1 + 2\nprint(total)", listOf("1", "2", "3", "4"), 2, "1 + 2 bằng 3, nên print(total) in ra 3.")
        val lesson = Lesson("preview_lesson", "Biến và kiểu dữ liệu", "Làm quen với Python", questions = listOf(question))
        val chapter = Chapter("preview_chapter", "Bắt đầu với Python", "Từng bước học code", listOf(lesson))
        val directory = File("../work/design/android-preview/full-app").apply { mkdirs() }
        try {
            compose.setContent {
                key(screen.value, dark.value) {
                MyApplicationTheme(dark.value) {
                    val bars = screen.value !in setOf(AppScreen.LESSON, AppScreen.LOGIN, AppScreen.PLAYGROUND, AppScreen.OUTPUT_RUSH, AppScreen.BUG_HUNT)
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        topBar = { if (bars) LingoHeader(120, 5, 3, "Python", {}, {}, gems = 120) },
                        bottomBar = { if (bars) BottomNavigationBar(screen.value, {}, false) }
                    ) { padding ->
                        Box(Modifier.fillMaxSize().padding(padding)) {
                            when (screen.value) {
                                AppScreen.HOME -> HomeScreen(model, progress, emptyList())
                                AppScreen.LESSON -> LessonScreen(model, progress)
                                AppScreen.MISTAKE_BOOK -> MistakeBookScreen(model, emptyList())
                                AppScreen.SHOP -> ShopScreen(model, progress)
                                AppScreen.QUEST -> QuestScreen(model)
                                AppScreen.LOGIN -> LoginScreen(model)
                                AppScreen.LEADERBOARD -> LeaderboardScreen(model, {})
                                AppScreen.SETTINGS -> SettingsScreen(model)
                                AppScreen.PLAYGROUND -> PlaygroundScreen(model, {})
                                AppScreen.OUTPUT_RUSH -> OutputRushScreen(model, {}, rush)
                                AppScreen.BUG_HUNT -> BugHuntScreen(model, {}, bugHunt)
                            }
                        }
                    }
                }
                }
            }
            for (isDark in listOf(false, true)) {
                for (destination in AppScreen.entries) {
                    compose.runOnIdle {
                        if (model.isDarkMode != isDark) model.toggleTheme()
                        if (destination == AppScreen.LESSON) model.startLesson(chapter, lesson)
                        dark.value = isDark
                        screen.value = destination
                    }
                    compose.mainClock.advanceTimeBy(200)
                    compose.waitForIdle()
                    if (destination in setOf(AppScreen.HOME, AppScreen.MISTAKE_BOOK, AppScreen.SHOP, AppScreen.QUEST, AppScreen.LEADERBOARD, AppScreen.SETTINGS)) {
                        compose.onNodeWithText("CodeLingo").assertIsDisplayed()
                    }
                    if (destination == AppScreen.MISTAKE_BOOK) {
                        compose.onNodeWithText("Chưa có câu trả lời sai").assertIsDisplayed()
                    }
                    captureScreenRoboImage(
                        File(directory, "${destination.name.lowercase()}-${if (isDark) "dark" else "light"}.png").absolutePath
                    )
                }
            }
            compose.runOnIdle {
                if (model.isDarkMode) model.toggleTheme()
                dark.value = false
                model.startLesson(chapter, lesson)
                screen.value = AppScreen.LESSON
                val correctIdx = model.activeLesson?.questions?.firstOrNull()?.correctAnswerIdx ?: 0
                model.selectLessonOption(correctIdx)
                model.checkAnswer()
            }
            compose.mainClock.advanceTimeBy(200)
            compose.waitForIdle()
            captureScreenRoboImage(
                File(directory, "lesson-correct-light.png").absolutePath
            )

            compose.runOnIdle {
                model.startLesson(chapter, lesson)
                val correctIdx = model.activeLesson?.questions?.firstOrNull()?.correctAnswerIdx ?: 0
                val wrongIdx = (correctIdx + 1) % 4
                model.selectLessonOption(wrongIdx)
                model.checkAnswer()
            }
            compose.mainClock.advanceTimeBy(200)
            compose.waitForIdle()
            captureScreenRoboImage(
                File(directory, "lesson-wrong-light.png").absolutePath
            )
        } finally {
            ViewModelStore().apply { put("app", model); put("rush", rush); clear() }
        }
    }
}
