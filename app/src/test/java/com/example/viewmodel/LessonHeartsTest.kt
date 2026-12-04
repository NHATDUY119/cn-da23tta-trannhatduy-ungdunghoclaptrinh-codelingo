package com.example.viewmodel

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.data.api.*
import com.example.data.repository.ProgressSyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.lang.reflect.Proxy

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LessonHeartsTest {
    @Before fun setUp() { Dispatchers.setMain(Dispatchers.Unconfined) }
    @After fun tearDown() { Dispatchers.resetMain() }

    private fun fakeApi(): ApiService = Proxy.newProxyInstance(
        ApiService::class.java.classLoader,
        arrayOf(ApiService::class.java)
    ) { _, method, _ -> error("Unexpected API call: ${method.name}") } as ApiService

    private fun sampleChapterAndLesson(): Pair<Chapter, Lesson> {
        val q1 = Question(
            id = "q_h1",
            questionText = "Câu 1",
            codeSnippet = "",
            options = listOf("Đúng", "Sai"),
            correctAnswerIdx = 0,
            explanation = "Giải thích 1"
        )
        val q2 = Question(
            id = "q_h2",
            questionText = "Câu 2",
            codeSnippet = "",
            options = listOf("Đúng", "Sai"),
            correctAnswerIdx = 0,
            explanation = "Giải thích 2"
        )
        val lesson = Lesson(id = "l_heart", title = "Bài kiểm tra tim", description = "", questions = listOf(q1, q2))
        val chapter = Chapter(id = "ch_heart", title = "Chương 1", subtitle = "", lessons = listOf(lesson))
        return chapter to lesson
    }

    @Test
    fun `het tim thi startLesson bi chan va goi onNoHearts`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        var vm: LessonViewModel? = null
        try {
            val repo = ProgressSyncRepository(context, db, { fakeApi() }, {}, Mutex())
            var currentProgress = UserProgress(userId = "u1", hearts = 0, gems = 50)
            var started = false
            var noHeartsCalled = false

            val created = LessonViewModel(
                progressSyncRepo = repo,
                ownerId = { "u1" },
                progress = { currentProgress },
                completedLessons = { emptyList() },
                revision = { 1 },
                onStart = { started = true },
                onNoHearts = { noHeartsCalled = true },
                onError = {},
                updateQuestProgress = { _, _ -> },
                backupCurrentGuestSnapshot = {},
                clearCodeRunOutput = {}
            )
            vm = created

            val (chapter, lesson) = sampleChapterAndLesson()
            created.startLesson(chapter, lesson)

            assertFalse(started)
            assertTrue(noHeartsCalled)
            assertTrue(created.isOutOfHearts)
            assertNull(created.activeLesson)
        } finally {
            vm?.close()
            db.close()
        }
    }

    @Test
    fun `tra loi sai mat tim cuoi giua bai thi chan nextQuestion va checkAnswer cho toi khi hoi tim`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        var vm: LessonViewModel? = null
        try {
            val repo = ProgressSyncRepository(context, db, { fakeApi() }, {}, Mutex())
            repo.selectAccount("u1")
            var currentProgress = UserProgress(userId = "u1", hearts = 1, gems = 50)

            val created = LessonViewModel(
                progressSyncRepo = repo,
                ownerId = { "u1" },
                progress = { currentProgress },
                completedLessons = { emptyList() },
                revision = { 1 },
                onStart = {},
                onNoHearts = {},
                onError = {},
                updateQuestProgress = { _, _ -> },
                backupCurrentGuestSnapshot = {},
                clearCodeRunOutput = {}
            )
            vm = created

            val (chapter, lesson) = sampleChapterAndLesson()
            created.startLesson(chapter, lesson)
            assertFalse(created.isOutOfHearts)

            // Chọn sai câu đầu tiên khi chỉ còn 1 tim
            val firstQuestion = created.activeLesson!!.questions[0]
            val wrongIdx = firstQuestion.options.indexOf("Sai")
            created.selectLessonOption(wrongIdx)
            created.checkAnswer()

            // Giả lập trạng thái tim đã tụt về 0
            currentProgress = currentProgress.copy(hearts = 0)

            assertTrue(created.isAnswerChecked)
            assertFalse(created.isCorrectAnswer)
            assertTrue(created.isOutOfHearts)

            // Cố bấm tiếp tục khi hết tim phải bị chặn (không qua câu 2)
            created.nextQuestion()
            assertEquals(0, created.currentQuestionIdx)
            assertFalse(created.showLessonFinishedScreen)

            // Giả lập hồi 1 tim thành công
            currentProgress = currentProgress.copy(hearts = 1, gems = 35)
            created.clearOutOfHearts()
            assertFalse(created.isOutOfHearts)

            // Bây giờ bấm tiếp tục qua được câu 2
            created.nextQuestion()
            assertEquals(1, created.currentQuestionIdx)
            assertFalse(created.isAnswerChecked)

            // Trả lời đúng câu 2 và hoàn thành bài học
            val secondQuestion = created.activeLesson!!.questions[1]
            val rightIdx = secondQuestion.options.indexOf("Đúng")
            created.selectLessonOption(rightIdx)
            created.checkAnswer()
            created.nextQuestion()
            assertTrue(created.showLessonFinishedScreen)
            assertEquals(2, created.answerReviews.size)
            assertEquals(1, created.answerReviews.count { it.isCorrect })
            assertEquals(1, created.answerReviews.count { !it.isCorrect })
            val wrongReview = created.answerReviews.first { !it.isCorrect }
            assertEquals("Sai", wrongReview.userAnswer)
            assertEquals("Đúng", wrongReview.correctAnswer)
            val rightReview = created.answerReviews.first { it.isCorrect }
            assertEquals("Đúng", rightReview.userAnswer)
            created.abandonLesson()
            assertTrue(created.answerReviews.isEmpty())
        } finally {
            vm?.close()
            db.close()
        }
    }
}
