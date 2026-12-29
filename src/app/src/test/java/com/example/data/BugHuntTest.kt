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
// FILE: BugHuntTest.kt
// MÔ TẢ: Kiểm thử luật chơi, ngân hàng câu hỏi Bug Hunt và độ khớp với catalog của server.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BugHuntTest {

    private val bank = BugHuntQuestionBank.ALL

    @Test
    fun combo_nhanDiemTheoChuoiDungLienTiep() {
        assertEquals(listOf(1, 1, 2, 2, 2, 3, 3, 3, 4, 4), (1..10).map(BugHuntRules::multiplierFor))
        assertEquals(10, BugHuntRules.pointsFor(1))
        assertEquals(20, BugHuntRules.pointsFor(3))
        assertEquals(40, BugHuntRules.pointsFor(12))
    }

    @Test
    fun moc_thuong_theoSoCauDung() {
        assertNull(BugHuntRules.tierFor(3))
        assertEquals(BugHuntTier.BRONZE, BugHuntRules.tierFor(4))
        assertEquals(BugHuntTier.BRONZE, BugHuntRules.tierFor(7))
        assertEquals(BugHuntTier.SILVER, BugHuntRules.tierFor(8))
        assertEquals(BugHuntTier.GOLD, BugHuntRules.tierFor(12))
        assertEquals(BugHuntTier.GOLD, BugHuntRules.tierFor(30))
    }

    @Test
    fun cauDungConThieuDeLenMocKeTiep() {
        assertEquals(4, BugHuntRules.correctToNextTier(0))
        assertEquals(1, BugHuntRules.correctToNextTier(7))
        assertEquals(4, BugHuntRules.correctToNextTier(8))
        assertNull(BugHuntRules.correctToNextTier(12))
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
            assertTrue("${q.id}: thiếu giải thích", q.explanation.isNotBlank())
            assertTrue("${q.id}: thiếu tên lỗi", q.bugName.isNotBlank())
            assertTrue("${q.id}: thiếu code", q.code.isNotBlank())
            val lineCount = q.lines().size
            assertTrue("${q.id}: dòng lỗi ${q.buggyLine} vượt quá tổng số dòng $lineCount", q.buggyLine in 1..lineCount)
        }
    }

    @Test
    fun dungVan_deTruocKhoSau_khongTrungCau() {
        listOf("python", "c").forEach { language ->
            val round = BugHuntRules.buildRound(BugHuntRules.questionsFor(language), Random(7))
            assertEquals(24, round.size)
            assertEquals(round.size, round.map { it.id }.toSet().size)
            assertEquals(round.map { it.level }, round.map { it.level }.sorted())
            assertTrue(round.all { it.language == language })
            assertTrue(round.size <= BugHuntRules.MAX_ANSWERS)
        }
    }

    @Test
    fun catalogServer_khopNganHangAndroid() {
        val catalog = JSONObject(File("../server/data/bug_hunt_catalog.json").readText(Charsets.UTF_8))

        assertEquals(BugHuntRules.MAX_LIVES, catalog.getInt("maxLives"))
        assertEquals(BugHuntRules.MAX_ANSWERS, catalog.getInt("maxAnswers"))
        assertEquals(BugHuntRules.ROUND_SECONDS, catalog.getInt("roundSeconds"))

        val tiers = catalog.getJSONArray("tiers")
        assertEquals(BugHuntTier.entries.size, tiers.length())
        BugHuntTier.entries.forEachIndexed { index, tier ->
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
            assertEquals("${local.id}: dòng lỗi lệch giữa Android và server", local.buggyLine, json.getInt("buggyLine"))
            assertEquals("${local.id}: tên lỗi lệch giữa Android và server", local.bugName, json.getString("bugName"))
        }
    }
}

