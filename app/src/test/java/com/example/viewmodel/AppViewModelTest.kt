package com.example.viewmodel

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.Chapter
import com.example.data.Lesson
import com.example.data.Question
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.After
import androidx.lifecycle.ViewModelStore
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// ============================================================================
// FILE: AppViewModelTest.kt
// MÔ TẢ: Unit Tests cho AppViewModel kiểm thử Navigation state, Settings toggle và Lesson Flow.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppViewModelTest {

    private lateinit var app: Application
    private lateinit var viewModel: AppViewModel

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        viewModel = AppViewModel(app,enableBackgroundWork=false)
    }

    @After
    fun tearDown() { ViewModelStore().apply { put("test",viewModel);clear() } }

    @Test
    fun navigateTo_changesCurrentScreen() {
        assertEquals(AppScreen.HOME, viewModel.currentScreen)

        viewModel.navigateTo(AppScreen.SHOP)
        assertEquals(AppScreen.SHOP, viewModel.currentScreen)

        viewModel.navigateTo(AppScreen.QUEST)
        assertEquals(AppScreen.QUEST, viewModel.currentScreen)

        viewModel.navigateTo(AppScreen.HOME)
        assertEquals(AppScreen.HOME, viewModel.currentScreen)
    }

    @Test
    fun toggleTheme_togglesDarkModeState() {
        val initialMode = viewModel.isDarkMode
        viewModel.toggleTheme()
        assertEquals(!initialMode, viewModel.isDarkMode)
    }

    @Test
    fun toggleSound_togglesSoundState() {
        val initialState = viewModel.isSoundEnabled
        viewModel.toggleSound()
        assertEquals(!initialState, viewModel.isSoundEnabled)
    }

    @Test
    fun startLesson_initializesLessonStateCorrectly() {
        val sampleQuestion = Question(
            id = "q1",
            questionText = "Test Question?",
            codeSnippet = "print(1)",
            options = listOf("1", "2"),
            correctAnswerIdx = 0,
            explanation = "Sample explanation"
        )
        val sampleLesson = Lesson(
            id = "l1",
            title = "Test Lesson",
            description = "Description",
            questions = listOf(sampleQuestion)
        )
        val sampleChapter = Chapter(
            id = "c1",
            title = "Test Chapter",
            subtitle = "Subtitle",
            lessons = listOf(sampleLesson)
        )

        viewModel.startLesson(sampleChapter, sampleLesson)

        assertEquals(AppScreen.LESSON, viewModel.currentScreen)
        assertNotNull(viewModel.activeLesson)
        assertEquals(0, viewModel.currentQuestionIdx)
        assertFalse(viewModel.isAnswerChecked)
    }
}
