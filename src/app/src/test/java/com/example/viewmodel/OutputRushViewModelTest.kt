package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.example.data.RushEndReason
import com.example.data.RushPhase
import com.example.data.RushRules
import com.example.data.RushTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.json.JSONArray
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// ============================================================================
// FILE: OutputRushViewModelTest.kt
// MÔ TẢ: Kiểm thử luồng một ván Output Rush: điểm, combo, mạng, hết giờ, thưởng và tạm dừng.
// ============================================================================
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OutputRushViewModelTest {

    private val scheduler = TestCoroutineScheduler()
    private lateinit var viewModel: OutputRushViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
        viewModel = OutputRushViewModel(ApplicationProvider.getApplicationContext<Application>())
    }

    @After
    fun tearDown() {
        ViewModelStore().apply { put("rush", viewModel); clear() }
        Dispatchers.resetMain()
    }

    private fun advance(ms: Long) {
        scheduler.advanceTimeBy(ms)
        scheduler.runCurrent()
    }

    private fun answerCorrect() {
        viewModel.answer(viewModel.question!!.answer)
        advance(600)
    }

    private fun answerWrong() {
        viewModel.answer(viewModel.question!!.wrongAnswers.first())
        advance(1_800)
    }

    @Test
    fun batDauVan_datLaiTrangThai() {
        viewModel.startRound()

        assertEquals(RushPhase.PLAYING, viewModel.phase)
        assertEquals(RushRules.MAX_LIVES, viewModel.lives)
        assertEquals(0, viewModel.score)
        assertEquals(4, viewModel.options.size)
        assertEquals(RushRules.ROUND_SECONDS * 1000L, viewModel.remainingMs)
        assertNull(viewModel.chosenAnswer)
    }

    @Test
    fun traLoiDungLienTiep_nhanDiemTheoCombo() {
        viewModel.startRound()

        repeat(3) { answerCorrect() }

        assertEquals(3, viewModel.correctCount)
        assertEquals(3, viewModel.streak)
        assertEquals(10 + 10 + 20, viewModel.score)
        assertEquals(RushRules.MAX_LIVES, viewModel.lives)
        assertEquals(4, viewModel.currentIndex)
    }

    @Test
    fun traLoiSai_matMangVaResetCombo() {
        viewModel.startRound()
        repeat(2) { answerCorrect() }

        answerWrong()

        assertEquals(RushRules.MAX_LIVES - 1, viewModel.lives)
        assertEquals(0, viewModel.streak)
        assertEquals(1, viewModel.wrongCount)
        assertEquals(2, viewModel.bestStreak)
        assertEquals(20, viewModel.score)
        assertEquals(RushPhase.PLAYING, viewModel.phase)
    }

    @Test
    fun hetBaMang_ketThucVan() {
        viewModel.startRound()

        repeat(RushRules.MAX_LIVES) { answerWrong() }

        assertEquals(RushPhase.FINISHED, viewModel.phase)
        val result = viewModel.result
        assertNotNull(result)
        assertEquals(RushEndReason.OUT_OF_LIVES, result!!.reason)
        assertEquals(0, result.correct)
        assertEquals(RushRules.MAX_LIVES, result.wrong)
        assertNull(result.tier)
        assertEquals(RushRules.MAX_LIVES, result.mistakes.size)
        assertTrue(result.mistakes.all { it.selectedAnswer != it.question.answer })
    }

    @Test
    fun hetGio_ketThucVan() {
        viewModel.startRound()

        advance(RushRules.ROUND_SECONDS * 1000L + 500)

        assertEquals(RushPhase.FINISHED, viewModel.phase)
        assertEquals(RushEndReason.TIME_UP, viewModel.result!!.reason)
        assertEquals(0L, viewModel.remainingMs)
    }

    @Test
    fun tamDung_dungDongHoVaChanTraLoi() {
        viewModel.startRound()
        advance(2_000)
        val before = viewModel.remainingMs

        viewModel.setPaused(true)
        advance(10_000)
        viewModel.answer(viewModel.question!!.answer)

        assertEquals(before, viewModel.remainingMs)
        assertNull(viewModel.chosenAnswer)

        viewModel.setPaused(false)
        advance(1_000)
        assertTrue(viewModel.remainingMs < before)
    }

    @Test
    fun dapAnNgoaiDanhSach_biBoQua() {
        viewModel.startRound()

        viewModel.answer("không có trong 4 lựa chọn")

        assertNull(viewModel.chosenAnswer)
        assertEquals(0, viewModel.wrongCount)
    }

    @Test
    fun thoatGiuaVan_khongTinhThuongVaVeManHinhChuanBi() {
        var rewarded = false
        viewModel.bindRewardHandler { _, _, _ -> rewarded = true; true }
        viewModel.startRound()
        repeat(5) { answerCorrect() }

        viewModel.quitRound()
        advance(RushRules.ROUND_SECONDS * 1000L + 500)

        assertEquals(RushPhase.READY, viewModel.phase)
        assertNull(viewModel.result)
        assertFalse(rewarded)
    }

    @Test
    fun datMocDong_nhanThuongDungMotLanMoiNgay() {
        val rewards = mutableListOf<Triple<RushTier, String, JSONArray>>()
        viewModel.bindRewardHandler { tier, language, commands ->
            rewards += Triple(tier, language, commands)
            true
        }

        viewModel.startRound()
        repeat(RushTier.BRONZE.minCorrect) { answerCorrect() }
        advance(RushRules.ROUND_SECONDS * 1000L + 500)

        assertEquals(RushPhase.FINISHED, viewModel.phase)
        assertEquals(RushTier.BRONZE, viewModel.result!!.tier)
        assertFalse(viewModel.result!!.tierAlreadyClaimed)
        // Chưa bấm nhận thì chưa tự động nhận thưởng
        assertEquals(0, rewards.size)
        assertTrue(viewModel.claimedRanks.isEmpty())

        // Người dùng bấm nhận phần thưởng
        assertTrue(viewModel.claimAllPendingRewards())
        assertEquals(1, rewards.size)
        assertEquals("Python", rewards[0].second)
        val commands = rewards[0].third
        assertEquals(RushTier.BRONZE.minCorrect, commands.length())
        assertTrue(commands.getJSONObject(0).has("id") && commands.getJSONObject(0).has("answer"))
        assertEquals(setOf(RushTier.BRONZE.rank), viewModel.claimedRanks)

        viewModel.startRound()
        repeat(RushTier.BRONZE.minCorrect) { answerCorrect() }
        advance(RushRules.ROUND_SECONDS * 1000L + 500)

        assertEquals(RushTier.BRONZE, viewModel.result!!.tier)
        assertTrue(viewModel.result!!.tierAlreadyClaimed)
        assertFalse(viewModel.claimAllPendingRewards())
        assertEquals("Mốc đã nhận hôm nay thì không gửi lại", 1, rewards.size)
    }

    @Test
    fun luuKyLucTheoNgonNgu() {
        viewModel.startRound()
        repeat(3) { answerCorrect() }
        advance(RushRules.ROUND_SECONDS * 1000L + 500)

        assertEquals(40, viewModel.bestScore)
        assertTrue(viewModel.result!!.isNewBest)

        viewModel.setLanguage("C")
        assertEquals(0, viewModel.bestScore)
        viewModel.setLanguage("Python")
        assertEquals(40, viewModel.bestScore)
    }

    @Test
    fun claimReward_khiDatSoCauDung_nhanThanhCongVaCapNhatClaimedRanks() {
        var claimedTier: RushTier? = null
        viewModel.bindRewardHandlerWithMeta { tier, _, _, _, _, _, _, _ ->
            claimedTier = tier
            true
        }

        viewModel.startRound()
        repeat(RushTier.SILVER.minCorrect) { answerCorrect() }
        advance(RushRules.ROUND_SECONDS * 1000L + 500)

        assertEquals(RushTier.SILVER.minCorrect, viewModel.maxCorrectToday)
        // Mốc Bronze và Silver chưa tự động claim, đang chờ người dùng claim
        assertFalse(viewModel.claimedRanks.contains(RushTier.BRONZE.rank))
        assertFalse(viewModel.claimedRanks.contains(RushTier.SILVER.rank))

        // Người dùng ấn nhận mốc Bronze thủ công
        val claimBronzeSuccess = viewModel.claimReward(RushTier.BRONZE)
        assertTrue(claimBronzeSuccess)
        assertTrue(viewModel.claimedRanks.contains(RushTier.BRONZE.rank))

        // Người dùng ấn nhận mốc Silver thủ công
        val claimSilverSuccess = viewModel.claimReward(RushTier.SILVER)
        assertTrue(claimSilverSuccess)
        assertTrue(viewModel.claimedRanks.contains(RushTier.SILVER.rank))

        // Mốc Gold chưa đạt (cần 9 câu), claim thủ công sẽ thất bại
        val claimGoldSuccess = viewModel.claimReward(RushTier.GOLD)
        assertFalse(claimGoldSuccess)
        assertFalse(viewModel.claimedRanks.contains(RushTier.GOLD.rank))

        // Claim lại mốc Silver đã nhận sẽ trả về false
        val claimSilverAgain = viewModel.claimReward(RushTier.SILVER)
        assertFalse(claimSilverAgain)
    }

    @Test
    fun chuyenNgonNguQuaLai_giuNguyenTrangThaiDaNhan() {
        viewModel.setLanguage("C")
        viewModel.startRound()
        repeat(RushTier.BRONZE.minCorrect) { answerCorrect() }
        advance(RushRules.ROUND_SECONDS * 1000L + 500)

        // Người dùng nhận mốc Bronze ở C
        assertTrue(viewModel.claimReward(RushTier.BRONZE))
        assertTrue(viewModel.claimedRanks.contains(RushTier.BRONZE.rank))

        // Chuyển sang Python
        viewModel.setLanguage("Python")
        assertEquals("Python", viewModel.language)
        assertFalse(viewModel.claimedRanks.contains(RushTier.BRONZE.rank))

        // Chuyển lại C -> mốc Bronze vẫn PHẢI LÀ ĐÃ NHẬN
        viewModel.setLanguage("C")
        assertEquals("C", viewModel.language)
        assertTrue("Mốc Bronze ở C phải giữ trạng thái đã nhận sau khi đổi tab qua lại", viewModel.claimedRanks.contains(RushTier.BRONZE.rank))
        assertFalse("Không được phép nhận lại mốc đã nhận", viewModel.claimReward(RushTier.BRONZE))
    }

    @Test
    fun doiNgonNguSangC_startRoundNgayLapTucDungCauHoiC() {
        viewModel.setLanguage("C")
        viewModel.startRound()

        assertEquals("c", viewModel.question?.language)
    }
}
