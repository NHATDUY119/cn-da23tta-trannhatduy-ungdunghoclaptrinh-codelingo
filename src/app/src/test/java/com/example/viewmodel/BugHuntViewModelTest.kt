package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.example.data.BugHuntEndReason
import com.example.data.BugHuntPhase
import com.example.data.BugHuntRules
import com.example.data.BugHuntTier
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
// FILE: BugHuntViewModelTest.kt
// MÔ TẢ: Kiểm thử luồng một ván Bug Hunt: điểm, combo, mạng, hết giờ, chọn dòng và tạm dừng.
// ============================================================================
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BugHuntViewModelTest {

    private val scheduler = TestCoroutineScheduler()
    private lateinit var viewModel: BugHuntViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
        viewModel = BugHuntViewModel(ApplicationProvider.getApplicationContext<Application>())
    }

    @After
    fun tearDown() {
        ViewModelStore().apply { put("bughunt", viewModel); clear() }
        Dispatchers.resetMain()
    }

    private fun advance(ms: Long) {
        scheduler.advanceTimeBy(ms)
        scheduler.runCurrent()
    }

    private fun selectCorrect() {
        val q = viewModel.question!!
        viewModel.selectLine(q.buggyLine)
        advance(600)
    }

    private fun selectWrong() {
        val q = viewModel.question!!
        val wrongLine = if (q.buggyLine == 1) 2 else 1
        viewModel.selectLine(wrongLine)
        advance(1_800)
    }

    @Test
    fun batDauVan_datLaiTrangThai() {
        viewModel.startRound()

        assertEquals(BugHuntPhase.PLAYING, viewModel.phase)
        assertEquals(BugHuntRules.MAX_LIVES, viewModel.lives)
        assertEquals(0, viewModel.score)
        assertNotNull(viewModel.question)
        assertEquals(BugHuntRules.ROUND_SECONDS * 1000L, viewModel.remainingMs)
        assertNull(viewModel.chosenLine)
    }

    @Test
    fun chonDungLienTiep_nhanDiemTheoCombo() {
        viewModel.startRound()

        repeat(3) { selectCorrect() }

        assertEquals(3, viewModel.correctCount)
        assertEquals(3, viewModel.streak)
        assertEquals(10 + 10 + 20, viewModel.score)
        assertEquals(BugHuntRules.MAX_LIVES, viewModel.lives)
        assertEquals(4, viewModel.currentIndex)
    }

    @Test
    fun chonSai_matMangVaResetCombo() {
        viewModel.startRound()
        repeat(2) { selectCorrect() }

        selectWrong()

        assertEquals(BugHuntRules.MAX_LIVES - 1, viewModel.lives)
        assertEquals(0, viewModel.streak)
        assertEquals(1, viewModel.wrongCount)
        assertEquals(2, viewModel.bestStreak)
    }

    @Test
    fun hetMang_ketThucVanNgayLapTuc() {
        viewModel.startRound()

        repeat(BugHuntRules.MAX_LIVES) { selectWrong() }

        assertEquals(BugHuntPhase.FINISHED, viewModel.phase)
        assertEquals(0, viewModel.lives)
        val result = viewModel.result
        assertNotNull(result)
        assertEquals(BugHuntEndReason.OUT_OF_LIVES, result!!.reason)
        assertEquals(0, result.correct)
        assertEquals(BugHuntRules.MAX_LIVES, result.wrong)
        assertNull(result.tier)
        assertEquals(BugHuntRules.MAX_LIVES, result.mistakes.size)
        assertTrue(result.mistakes.all { it.selectedLine != it.question.buggyLine })
    }

    @Test
    fun hetGio_chuyenSangManKetQua() {
        viewModel.startRound()
        repeat(4) { selectCorrect() }

        advance(BugHuntRules.ROUND_SECONDS * 1000L)

        assertEquals(BugHuntPhase.FINISHED, viewModel.phase)
        val result = viewModel.result
        assertNotNull(result)
        assertEquals(BugHuntEndReason.TIME_UP, result!!.reason)
        assertEquals(4, result.correct)
        assertEquals(BugHuntTier.BRONZE, result.tier)
    }

    @Test
    fun tamDung_dongHoDungChayVaKhongNhanChon() {
        viewModel.startRound()
        advance(5_000)
        val remainingBefore = viewModel.remainingMs

        viewModel.setPaused(true)
        assertTrue(viewModel.isPaused)

        advance(10_000)
        assertEquals(remainingBefore, viewModel.remainingMs)

        val q = viewModel.question!!
        viewModel.selectLine(q.buggyLine)
        advance(600)
        assertEquals(0, viewModel.correctCount)

        viewModel.setPaused(false)
        assertFalse(viewModel.isPaused)
        advance(1_000)
        assertTrue(viewModel.remainingMs < remainingBefore)
    }

    @Test
    fun thoatVeManChuanBi_resetPhase() {
        viewModel.startRound()
        viewModel.quitRound()

        assertEquals(BugHuntPhase.READY, viewModel.phase)
        assertFalse(viewModel.isPaused)
    }

    @Test
    fun nhanThuongMoc_ghiNhanVaChuyenCallback() {
        var rewardedTier: BugHuntTier? = null
        var rewardedLanguage: String? = null
        var rewardedCommands: JSONArray? = null

        viewModel.bindRewardHandler { tier, lang, cmds ->
            rewardedTier = tier
            rewardedLanguage = lang
            rewardedCommands = cmds
            true
        }

        viewModel.startRound()
        repeat(12) { selectCorrect() }
        advance(BugHuntRules.ROUND_SECONDS * 1000L)

        val result = viewModel.result
        assertNotNull(result)
        assertEquals(BugHuntTier.GOLD, result!!.tier)
        assertFalse(result.tierAlreadyClaimed)
        // Chưa bấm nhận thì chưa tự động nhận thưởng
        assertNull(rewardedTier)
        assertTrue(viewModel.claimedRanks.isEmpty())

        // Người dùng bấm nhận phần thưởng
        assertTrue(viewModel.claimAllPendingRewards())
        assertEquals(BugHuntTier.GOLD, rewardedTier)
        assertEquals("Python", rewardedLanguage)
        assertNotNull(rewardedCommands)
        assertEquals(12, rewardedCommands!!.length())

        assertTrue(viewModel.claimedRanks.contains(BugHuntTier.GOLD.rank))
    }

    @Test
    fun claimReward_khiDatSoBug_nhanThanhCongVaCapNhatClaimedRanks() {
        var claimedTier: BugHuntTier? = null
        viewModel.bindRewardHandlerWithMeta { tier, _, _, _, _, _, _, _ ->
            claimedTier = tier
            true
        }

        viewModel.startRound()
        repeat(BugHuntTier.SILVER.minCorrect) { selectCorrect() }
        advance(BugHuntRules.ROUND_SECONDS * 1000L + 500)

        assertEquals(BugHuntTier.SILVER.minCorrect, viewModel.maxCorrectToday)
        // Khi ván kết thúc, mốc chưa tự động nhận
        assertFalse(viewModel.claimedRanks.contains(BugHuntTier.BRONZE.rank))
        assertFalse(viewModel.claimedRanks.contains(BugHuntTier.SILVER.rank))

        // Người dùng ấn nhận mốc Bronze thủ công
        val claimBronzeSuccess = viewModel.claimReward(BugHuntTier.BRONZE)
        assertTrue(claimBronzeSuccess)
        assertTrue(viewModel.claimedRanks.contains(BugHuntTier.BRONZE.rank))

        // Người dùng ấn nhận mốc Silver thủ công
        val claimSilverSuccess = viewModel.claimReward(BugHuntTier.SILVER)
        assertTrue(claimSilverSuccess)
        assertTrue(viewModel.claimedRanks.contains(BugHuntTier.SILVER.rank))

        // Mốc Gold chưa đạt (cần 10 bug), claim thủ công sẽ thất bại
        val claimGoldSuccess = viewModel.claimReward(BugHuntTier.GOLD)
        assertFalse(claimGoldSuccess)
        assertFalse(viewModel.claimedRanks.contains(BugHuntTier.GOLD.rank))

        // Claim lại mốc Silver đã nhận sẽ trả về false
        val claimSilverAgain = viewModel.claimReward(BugHuntTier.SILVER)
        assertFalse(claimSilverAgain)
    }

    @Test
    fun chuyenNgonNguQuaLai_giuNguyenTrangThaiDaNhan() {
        viewModel.setLanguage("C")
        viewModel.startRound()
        repeat(BugHuntTier.BRONZE.minCorrect) { selectCorrect() }
        advance(BugHuntRules.ROUND_SECONDS * 1000L + 500)

        // Nhận mốc Bronze ở C
        assertTrue(viewModel.claimReward(BugHuntTier.BRONZE))
        assertTrue(viewModel.claimedRanks.contains(BugHuntTier.BRONZE.rank))

        // Chuyển sang Python
        viewModel.setLanguage("Python")
        assertEquals("Python", viewModel.language)
        assertFalse(viewModel.claimedRanks.contains(BugHuntTier.BRONZE.rank))

        // Chuyển lại C -> mốc Bronze vẫn PHẢI LÀ ĐÃ NHẬN
        viewModel.setLanguage("C")
        assertEquals("C", viewModel.language)
        assertTrue("Mốc Bronze ở C phải giữ trạng thái đã nhận sau khi đổi tab qua lại", viewModel.claimedRanks.contains(BugHuntTier.BRONZE.rank))
        assertFalse("Không được phép nhận lại mốc đã nhận", viewModel.claimReward(BugHuntTier.BRONZE))
    }

    @Test
    fun doiNgonNguSangC_startRoundNgayLapTucDungCauHoiC() {
        viewModel.setLanguage("C")
        viewModel.startRound()

        assertEquals("c", viewModel.question?.language)
    }
}

