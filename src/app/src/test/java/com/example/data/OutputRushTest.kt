package com.example.data

import kotlin.random.Random
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

// ============================================================================
// FILE: OutputRushTest.kt
// MÔ TẢ: Kiểm thử luật chơi, ngân hàng câu hỏi và độ khớp với catalog của server.
// Dùng Robolectric chỉ để có org.json thật khi đọc catalog.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OutputRushTest {

    private val bank = OutputRushQuestionBank.ALL

    @Test
    fun combo_nhanDiemTheoChuoiDungLienTiep() {
        assertEquals(listOf(1, 1, 2, 2, 2, 3, 3, 3, 4, 4), (1..10).map(RushRules::multiplierFor))
        assertEquals(10, RushRules.pointsFor(1))
        assertEquals(20, RushRules.pointsFor(3))
        assertEquals(40, RushRules.pointsFor(12))
    }

    @Test
    fun moc_thuong_theoSoCauDung() {
        assertNull(RushRules.tierFor(3))
        assertEquals(RushTier.BRONZE, RushRules.tierFor(4))
        assertEquals(RushTier.BRONZE, RushRules.tierFor(7))
        assertEquals(RushTier.SILVER, RushRules.tierFor(8))
        assertEquals(RushTier.GOLD, RushRules.tierFor(12))
        assertEquals(RushTier.GOLD, RushRules.tierFor(30))
    }

    @Test
    fun cauDungConThieuDeLenMocKeTiep() {
        assertEquals(4, RushRules.correctToNextTier(0))
        assertEquals(1, RushRules.correctToNextTier(7))
        assertEquals(4, RushRules.correctToNextTier(8))
        assertNull(RushRules.correctToNextTier(12))
    }

    @Test
    fun nganHangCauHoi_hopLe() {
        assertEquals("id phải duy nhất", bank.size, bank.map { it.id }.toSet().size)
        listOf("python", "c").forEach { language ->
            val questions = bank.filter { it.language == language }
            assertTrue("$language cần ít nhất 48 câu", questions.size >= 48)
            (1..3).forEach { level ->
                assertTrue("$language mức $level cần ít nhất 16 câu", questions.count { it.level == level } >= 16)
            }
        }
        bank.forEach { q ->
            val options = q.wrongAnswers + q.answer
            assertEquals("${q.id}: cần đúng 4 lựa chọn khác nhau", 4, options.toSet().size)
            assertTrue("${q.id}: thiếu giải thích", q.explanation.isNotBlank())
            assertTrue("${q.id}: thiếu code", q.code.isNotBlank())
        }
    }

    @Test
    fun xaoDapAn_giuDu4LuaChonVaDapAnDungKhongCoDinhViTri() {
        val question = bank.first()
        val positions = (0 until 200).map { seed ->
            val options = question.shuffledOptions(Random(seed))
            assertEquals(4, options.size)
            assertEquals(question.wrongAnswers.toSet() + question.answer, options.toSet())
            options.indexOf(question.answer)
        }.toSet()
        assertEquals(setOf(0, 1, 2, 3), positions)
    }

    @Test
    fun dungVan_deTruocKhoSau_khongTrungCau() {
        listOf("python", "c").forEach { language ->
            val round = RushRules.buildRound(RushRules.questionsFor(language), Random(7))
            assertEquals(24, round.size)
            assertEquals(round.size, round.map { it.id }.toSet().size)
            assertEquals(round.map { it.level }, round.map { it.level }.sorted())
            assertTrue(round.all { it.language == language })
            assertTrue(round.size <= RushRules.MAX_ANSWERS)
        }
    }

    @Test
    fun catalogServer_khopNganHangAndroid() {
        val catalog = JSONObject(File("../server/data/output_rush_catalog.json").readText(Charsets.UTF_8))

        assertEquals(RushRules.MAX_LIVES, catalog.getInt("maxLives"))
        assertEquals(RushRules.MAX_ANSWERS, catalog.getInt("maxAnswers"))
        assertEquals(RushRules.ROUND_SECONDS, catalog.getInt("roundSeconds"))

        val tiers = catalog.getJSONArray("tiers")
        assertEquals(RushTier.entries.size, tiers.length())
        RushTier.entries.forEachIndexed { index, tier ->
            val json = tiers.getJSONObject(index)
            assertEquals(tier.rank, json.getInt("rank"))
            assertEquals(tier.label, json.getString("label"))
            assertEquals(tier.minCorrect, json.getInt("minCorrect"))
            assertEquals(tier.rewardXp, json.getInt("xp"))
            assertEquals(tier.rewardGems, json.getInt("gems"))
        }

        val questions = catalog.getJSONArray("questions")
        assertEquals(bank.size, questions.length())
        val byId = bank.associateBy { it.id }
        for (i in 0 until questions.length()) {
            val json = questions.getJSONObject(i)
            val local = byId.getValue(json.getString("id"))
            assertEquals(local.language, json.getString("language"))
            assertEquals("${local.id}: đáp án lệch giữa Android và server", local.answer, json.getString("answer"))
        }
    }
}

