package com.example.viewmodel

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.data.api.*
import com.example.data.repository.ProgressSyncRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.lang.reflect.Proxy

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LessonHeartsTest {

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
        try {
            val repo = ProgressSyncRepository(context, db, { fakeApi() }, {})
            var currentProgress = UserProgress(userId = "u1", hearts = 0, gems = 50)
            var started = false
            var noHeartsCalled = false

            val vm = LessonViewModel(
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

            val (chapter, lesson) = sampleChapterAndLesson()
            vm.startLesson(chapter, lesson)

            assertFalse(started)
            assertTrue(noHeartsCalled)
            assertTrue(vm.isOutOfHearts)
            assertNull(vm.activeLesson)
        } finally {
            db.close()
        }
    }

    @Test
    fun `tra loi sai mat tim cuoi giua bai thi chan nextQuestion va checkAnswer cho toi khi hoi tim`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            val repo = ProgressSyncRepository(context, db, { fakeApi() }, {})
            repo.selectAccount("u1")
            var currentProgress = UserProgress(userId = "u1", hearts = 1, gems = 50)

            val vm = LessonViewModel(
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

            val (chapter, lesson) = sampleChapterAndLesson()
            vm.startLesson(chapter, lesson)
            assertFalse(vm.isOutOfHearts)

            // Chọn sai câu đầu tiên khi chỉ còn 1 tim
            val firstQuestion = vm.activeLesson!!.questions[0]
            val wrongIdx = firstQuestion.options.indexOf("Sai")
            vm.selectLessonOption(wrongIdx)
            vm.checkAnswer()

            // Giả lập trạng thái tim đã tụt về 0
            currentProgress = currentProgress.copy(hearts = 0)

            assertTrue(vm.isAnswerChecked)
            assertFalse(vm.isCorrectAnswer)
            assertTrue(vm.isOutOfHearts)

            // Cố bấm tiếp tục khi hết tim phải bị chặn (không qua câu 2)
            vm.nextQuestion()
            assertEquals(0, vm.currentQuestionIdx)
            assertFalse(vm.showLessonFinishedScreen)

            // Giả lập hồi 1 tim thành công
            currentProgress = currentProgress.copy(hearts = 1, gems = 35)
            vm.clearOutOfHearts()
            assertFalse(vm.isOutOfHearts)

            // Bây giờ bấm tiếp tục qua được câu 2
            vm.nextQuestion()
            assertEquals(1, vm.currentQuestionIdx)
            assertFalse(vm.isAnswerChecked)

            // Trả lời đúng câu 2 và hoàn thành bài học
            val secondQuestion = vm.activeLesson!!.questions[1]
            val rightIdx = secondQuestion.options.indexOf("Đúng")
            vm.selectLessonOption(rightIdx)
            vm.checkAnswer()
            vm.nextQuestion()
            assertTrue(vm.showLessonFinishedScreen)
        } finally {
            db.close()
        }
    }
}
