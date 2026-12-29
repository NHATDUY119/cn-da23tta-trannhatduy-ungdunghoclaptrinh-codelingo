package com.example.viewmodel

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.data.api.*
import com.example.data.repository.MistakeRepository
import com.example.data.repository.ProgressSyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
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
class MistakeReviewViewModelTest {

    @Before fun setUp() { Dispatchers.setMain(Dispatchers.Unconfined) }
    @After fun tearDown() { Dispatchers.resetMain() }

    private fun testDb(context: Context): AppDatabase =
        Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

    private fun fakeApi(): ApiService = Proxy.newProxyInstance(
        ApiService::class.java.classLoader,
        arrayOf(ApiService::class.java)
    ) { _, method, _ ->
        error("Không gọi API mạng trong test cục bộ: ${method.name}")
    } as ApiService

    private fun mistake(id: String, correctIdx: Int = 1, ts: Long = 1000L) = MistakeEntity(
        questionId = id,
        chapterId = "c_ch1",
        lessonId = "c_ch1_l1",
        lessonTitle = "Bài 1",
        questionText = "Câu hỏi $id",
        codeSnippet = if (correctIdx == -1) "int main() {\n    ...\n    return 0;\n}" else "",
        optionsJson = if (correctIdx == -1) "printf(\"CodeLingo\");" else "A||B||C||D",
        correctAnswerIdx = correctIdx,
        explanation = "Giải thích $id",
        userId = "u1",
        timestampAdded = ts
    )

    @Test
    fun syncReorderOrDeletion_keepsDisplayedQuestionLocked_andNeverLeaksState() = runBlocking {
        withTimeout(10_000) {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db = testDb(context)
            val syncRepo = ProgressSyncRepository(context, db, { fakeApi() }, {}, Mutex())
            val vm = MistakeReviewViewModel(
                repository = MistakeRepository(db.mistakeDao(), context),
                sync = syncRepo,
                ownerId = { "u1" },
                updateQuest = { _, _ -> },
                onError = { fail(it) }
            )
            try {
                syncRepo.selectAccount("u1")
                db.userProgressDao().saveUserProgress(UserProgress(userId = "u1", hearts = 5, xp = 10))
                val m1 = mistake("q1", correctIdx = 1, ts = 3000L)
                val m2 = mistake("q2", correctIdx = -1, ts = 2000L)
                val m3 = mistake("q3", correctIdx = 0, ts = 1000L)

                // Người dùng chủ động chọn q2 để ôn
                vm.selectMistake(m2, listOf(m1, m2, m3))
                vm.bindMistake(vm.resolveDisplayedMistake(listOf(m1, m2, m3)), listOf(m1, m2, m3))
                assertEquals("q2", vm.resolveDisplayedMistake(listOf(m1, m2, m3))?.questionId)

                // Đồng bộ nền đảo thứ tự q3 lên đầu danh sách: vẫn phải giữ nguyên q2, không tự chuyển câu
                val reordered = listOf(m3, m2, m1)
                assertEquals("q2", vm.resolveDisplayedMistake(reordered)?.questionId)

                // Quay lại kiểm tra q1 đúng -> khóa thẻ q1 trong lúc đang xem kết quả
                vm.selectMistake(m1, reordered)
                vm.selectOption(1, "q1")
                assertNull(vm.selectedOptionFor("q2"))
                vm.check(m1)
                vm.lastSyncJob?.join()

                assertTrue(vm.isCheckedFor("q1"))
                assertTrue(vm.isCorrectFor("q1"))
                assertFalse(vm.isCheckedFor("q2"))
                assertEquals("", vm.inputTextFor("q2"))

                // Kể cả khi Room sync ngầm xóa m1 trước khi bấm "Câu tiếp theo", thẻ hiển thị vẫn phải khóa ở q1,
                // tuyệt đối không để q2 đội lốt thẻ xanh Đã khắc phục
                val afterSyncDeletedM1 = listOf(m2, m3)
                assertEquals("q1", vm.resolveDisplayedMistake(afterSyncDeletedM1)?.questionId)
                assertFalse(vm.isCheckedFor("q2"))
                assertNull(vm.selectedOptionFor("q2"))

                // Chỉ khi bấm "Câu tiếp theo" mới mở sang q2 với state trắng tinh
                vm.next(m1, afterSyncDeletedM1)
                vm.lastSyncJob?.join()
                assertEquals("q2", vm.resolveDisplayedMistake(afterSyncDeletedM1)?.questionId)
                assertFalse(vm.isMistakeAnswerChecked)
                assertFalse(vm.isCheckedFor("q2"))
                assertEquals("", vm.inputTextFor("q2"))
            } finally {
                vm.close()
                db.close()
            }
        }
    }

    @Test
    fun wrongAnswer_preservesHearts_supportsRetry_andCapsDailyXpPerQuestion() = runBlocking {
        withTimeout(10_000) {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db = testDb(context)
            val syncRepo = ProgressSyncRepository(context, db, { fakeApi() }, {}, Mutex())
            var questFixes = 0
            val vm = MistakeReviewViewModel(
                repository = MistakeRepository(db.mistakeDao(), context),
                sync = syncRepo,
                ownerId = { "u1" },
                updateQuest = { id, amt -> if (id == 3) questFixes += amt },
                onError = { fail(it) }
            )
            try {
                syncRepo.selectAccount("u1")
                db.userProgressDao().saveUserProgress(UserProgress(userId = "u1", hearts = 4, xp = 20))
                val m1 = mistake("q_daily", correctIdx = 2, ts = 5000L)
                vm.bindMistake(m1, listOf(m1))

                // Trả lời sai -> không bị trừ tim và được phép Thử lại
                vm.selectOption(0, m1.questionId)
                vm.check(m1)
                vm.lastSyncJob?.join()

                assertTrue(vm.isCheckedFor(m1.questionId))
                assertFalse(vm.isCorrectFor(m1.questionId))
                assertEquals(4, db.userProgressDao().getUserProgressDirect()!!.hearts)
                assertEquals(20, db.userProgressDao().getUserProgressDirect()!!.xp)

                // Bấm Thử lại rồi chọn đáp án đúng -> +2 XP lần đầu trong ngày
                vm.retry(m1)
                assertFalse(vm.isCheckedFor(m1.questionId))
                vm.selectOption(2, m1.questionId)
                vm.check(m1)
                vm.lastSyncJob?.join()

                assertTrue(vm.isCorrectFor(m1.questionId))
                assertEquals(2, vm.lastAwardedXp)
                assertEquals(22, db.userProgressDao().getUserProgressDirect()!!.xp)
                assertEquals(1, questFixes)

                // Nếu câu này lại rơi vào Sổ lỗi lần nữa trong cùng ngày -> không cộng trùng +2 XP
                vm.next(m1, emptyList())
                vm.lastSyncJob?.join()
                vm.bindMistake(m1, listOf(m1))
                vm.selectOption(2, m1.questionId)
                vm.check(m1)
                vm.lastSyncJob?.join()

                assertTrue(vm.isCorrectFor(m1.questionId))
                assertEquals(0, vm.lastAwardedXp)
                assertEquals(22, db.userProgressDao().getUserProgressDirect()!!.xp)
            } finally {
                vm.close()
                db.close()
            }
        }
    }

    @Test
    fun mistakeDto_preservesCreatedAtAndDescendingFallbackTimestamps() {
        val newest = MistakeDto(
            questionId = "q_new",
            chapterId = "c_ch1",
            lessonId = "c_ch1_l1",
            lessonTitle = "Bài 1",
            prompt = "P1",
            options = listOf("A", "B"),
            correctAnswer = 0,
            questionType = "MULTIPLE_CHOICE",
            createdAt = "2026-12-04T10:00:00.000Z"
        ).toEntity("u1")
        val older = MistakeDto(
            questionId = "q_old",
            chapterId = "c_ch1",
            lessonId = "c_ch1_l1",
            lessonTitle = "Bài 1",
            prompt = "P2",
            options = listOf("A", "B"),
            correctAnswer = 0,
            questionType = "MULTIPLE_CHOICE",
            createdAt = "2026-12-04T09:00:00.000Z"
        ).toEntity("u1")
        assertTrue(newest.timestampAdded > older.timestampAdded)

        val fallback0 = MistakeDto("a", "c1", "l1", "T", "P", options = listOf("1"), correctAnswer = 0, questionType = "MULTIPLE_CHOICE")
            .toEntity("u1", fallbackTimestamp = 10_000L)
        val fallback1 = MistakeDto("b", "c1", "l1", "T", "P", options = listOf("1"), correctAnswer = 0, questionType = "MULTIPLE_CHOICE")
            .toEntity("u1", fallbackTimestamp = 9_000L)
        assertTrue(fallback0.timestampAdded > fallback1.timestampAdded)
    }
}
