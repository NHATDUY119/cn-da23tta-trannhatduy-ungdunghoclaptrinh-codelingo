package com.example.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.GameRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

// ============================================================================
// FILE: GameRepositoryTest.kt
// MÔ TẢ: Kiểm thử GameRepository với Room in-memory database và các luồng:
//        - Ngân hàng câu hỏi Offline-First (Output Rush & Bug Hunt)
//        - Lưu trữ và truy vấn GameSessionEntity
//        - Lưu catalog OTA vào Room
// ============================================================================

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GameRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: GameRepository
    private val userId = "test_user_game_repo"

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = GameRepository(context, database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun getOutputRushQuestions_traVeDuCauHoiChoCaPythonVaC() = runBlocking {
        val pyQuestions = repository.getOutputRushQuestions("python")
        assertTrue("Python questions không được rỗng", pyQuestions.isNotEmpty())
        assertTrue("Số câu Python tối thiểu 10", pyQuestions.size >= 10)
        pyQuestions.forEach { q ->
            assertEquals("python", q.language)
            assertTrue("Answer không được rỗng", q.answer.isNotBlank())
            assertTrue("Phải có wrongAnswers", q.wrongAnswers.isNotEmpty())
        }

        val cQuestions = repository.getOutputRushQuestions("c")
        assertTrue("C questions không được rỗng", cQuestions.isNotEmpty())
        assertTrue("Số câu C tối thiểu 10", cQuestions.size >= 10)
        cQuestions.forEach { q ->
            assertEquals("c", q.language)
        }
    }

    @Test
    fun getBugHuntQuestions_traVeDuCauHoiVaDongLoiHopLe() = runBlocking {
        val pyQuestions = repository.getBugHuntQuestions("python")
        assertTrue("Bug hunt Python questions không rỗng", pyQuestions.isNotEmpty())
        pyQuestions.forEach { q ->
            assertEquals("python", q.language)
            val lines = q.lines()
            assertTrue("buggyLine phải nằm trong phạm vi dòng", q.buggyLine in 1..lines.size)
        }

        val cQuestions = repository.getBugHuntQuestions("c")
        assertTrue("Bug hunt C questions không rỗng", cQuestions.isNotEmpty())
        cQuestions.forEach { q ->
            assertEquals("c", q.language)
            val lines = q.lines()
            assertTrue("buggyLine phải nằm trong phạm vi dòng", q.buggyLine in 1..lines.size)
        }
    }

    @Test
    fun saveSession_luuVaTruyVanLichSuVanDauChinhXac() = runBlocking {
        val sessionId = UUID.randomUUID().toString()
        val session = GameSessionEntity(
            id = sessionId,
            userId = userId,
            gameType = "rush",
            language = "python",
            score = 120,
            correctCount = 8,
            wrongCount = 1,
            bestStreak = 6,
            endReason = "COMPLETED",
            tierRank = 2,
            commandsJson = """[{"id":"py_01","answer":"14"}]""",
            createdAt = System.currentTimeMillis()
        )

        repository.saveSession(session)

        val recent = repository.getRecentSessionsByGame(userId, "rush").first()
        assertEquals(1, recent.size)
        val saved = recent[0]
        assertEquals(sessionId, saved.id)
        assertEquals(userId, saved.userId)
        assertEquals("rush", saved.gameType)
        assertEquals("python", saved.language)
        assertEquals(120, saved.score)
        assertEquals(8, saved.correctCount)
        assertEquals(6, saved.bestStreak)
        assertEquals(2, saved.tierRank)

        val best = repository.getBestScore(userId, "rush", "python")
        assertEquals(120, best)

        // Lưu thêm ván có điểm cao hơn
        val secondSession = session.copy(
            id = UUID.randomUUID().toString(),
            score = 250,
            createdAt = System.currentTimeMillis() + 1000
        )
        repository.saveSession(secondSession)

        val newBest = repository.getBestScore(userId, "rush", "python")
        assertEquals(250, newBest)
        assertEquals(2, repository.getRecentSessions(userId).first().size)
    }

    @Test
    fun catalogOta_luuVaoRoomVaLayCauHoiTuCatalogMoi() = runBlocking {
        val otaJson = """
            {
                "revision": 2,
                "questions": [
                    {
                        "id": "py_ota_01",
                        "language": "python",
                        "level": 1,
                        "code": "print(10 + 20)",
                        "answer": "30",
                        "wrongAnswers": ["20", "10", "40"],
                        "explanation": "10 + 20 = 30"
                    }
                ]
            }
        """.trimIndent()

        database.gameDao().saveCatalog(
            GameCatalogEntity(
                gameType = "rush",
                language = "python",
                revision = 2,
                payloadJson = otaJson
            )
        )

        val questions = repository.getOutputRushQuestions("python")
        assertEquals(1, questions.size)
        assertEquals("py_ota_01", questions[0].id)
        assertEquals("30", questions[0].answer)
        assertEquals("print(10 + 20)", questions[0].code)
    }

    @Test
    fun catalogCuTrongRoom_uuTienNganHangTinhMoiHon() = runBlocking {
        val staleRushJson = """{"revision":1,"questions":[{"id":"py_01","language":"python","answer":"14"}]}"""
        val staleBugJson = """{"revision":1,"questions":[{"id":"bh_py_01","language":"python","buggyLine":1,"bugName":"Thiếu dấu hai chấm ':'"}]}"""
        database.gameDao().saveCatalog(GameCatalogEntity("rush", "python", 1, staleRushJson))
        database.gameDao().saveCatalog(GameCatalogEntity("bughunt", "python", 1, staleBugJson))

        val rushQuestions = repository.getOutputRushQuestions("python")
        val bugQuestions = repository.getBugHuntQuestions("python")

        assertEquals(48, rushQuestions.size)
        assertEquals(48, bugQuestions.size)
    }
}

