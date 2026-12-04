package com.example.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.repository.*
import com.example.utils.SoundPlayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Quản lý vòng lặp ôn tập Sổ lỗi gắn chặt theo `questionId` để tránh tự nhảy câu hoặc rò rỉ trạng thái khi đồng bộ nền. */
class MistakeReviewViewModel(
    private val repository: MistakeRepository,
    private val sync: ProgressSyncRepository,
    private val ownerId: () -> String?,
    private val updateQuest: (Int, Int) -> Unit,
    private val onError: (String) -> Unit
) : ViewModel() {

    var activeMistakeIndex by mutableStateOf(0)
        internal set
    var activeMistakeId by mutableStateOf<String?>(null)
        internal set
    var selectedMistakeOptionIdx by mutableStateOf<Int?>(null)
        internal set
    var inputTextAnswer by mutableStateOf("")
        internal set
    var isMistakeAnswerChecked by mutableStateOf(false)
        internal set
    var isMistakeCorrect by mutableStateOf(false)
        internal set
    var lastAwardedXp by mutableStateOf(0)
        internal set

    private var checkedMistakeSnapshot by mutableStateOf<MistakeEntity?>(null)
    private var stateQuestionId by mutableStateOf<String?>(null)
    private var answeredOwner: String? = null
    private val dailyRewardedKeys = mutableSetOf<String>()
    internal var lastSyncJob: Job? = null
        private set

    /** Xác định câu hỏi đang hiển thị: giữ nguyên thẻ vừa kiểm tra cho tới khi người dùng chủ động chuyển câu. */
    fun resolveDisplayedMistake(mistakes: List<MistakeEntity>): MistakeEntity? {
        val owner = ownerId()
        val locked = checkedMistakeSnapshot
        if (isMistakeAnswerChecked && locked != null && locked.userId == owner) {
            return locked
        }
        if (mistakes.isEmpty()) return null
        val preferred = activeMistakeId?.let { id -> mistakes.firstOrNull { it.questionId == id } }
        return preferred ?: mistakes.firstOrNull()
    }

    /** Trả về đáp án đang chọn đúng cho `questionId` đang hiển thị, tránh rò rỉ sang câu mới trong khung hình chuyển tiếp. */
    fun selectedOptionFor(questionId: String): Int? =
        if (stateQuestionId == questionId) selectedMistakeOptionIdx else null

    fun inputTextFor(questionId: String): String =
        if (stateQuestionId == questionId) inputTextAnswer else ""

    fun isCheckedFor(questionId: String): Boolean =
        isMistakeAnswerChecked && stateQuestionId == questionId

    fun isCorrectFor(questionId: String): Boolean =
        isMistakeCorrect && stateQuestionId == questionId

    /** Đồng bộ con trỏ câu đang xem theo `questionId` và dọn sạch nháp cũ khi câu hiển thị thay đổi. */
    fun bindMistake(mistake: MistakeEntity?, mistakes: List<MistakeEntity>) {
        if (mistake == null) {
            if (!isMistakeAnswerChecked) resetDraftState(null)
            activeMistakeIndex = 0
            return
        }
        val foundIdx = mistakes.indexOfFirst { it.questionId == mistake.questionId }
        if (foundIdx >= 0) activeMistakeIndex = foundIdx
        if (!isMistakeAnswerChecked && stateQuestionId != mistake.questionId) {
            resetDraftState(mistake.questionId)
        }
        if (activeMistakeId != mistake.questionId) {
            activeMistakeId = mistake.questionId
        }
    }

    fun selectMistake(mistake: MistakeEntity, mistakes: List<MistakeEntity>) {
        val currentChecked = checkedMistakeSnapshot
        if (isMistakeAnswerChecked && isMistakeCorrect && currentChecked != null && currentChecked.questionId != mistake.questionId) {
            deleteResolvedMistake(currentChecked)
        }
        SoundPlayer.playClick()
        resetDraftState(mistake.questionId)
        activeMistakeId = mistake.questionId
        val idx = mistakes.indexOfFirst { it.questionId == mistake.questionId }
        activeMistakeIndex = if (idx >= 0) idx else 0
    }

    fun stepMistake(step: Int, currentMistake: MistakeEntity?, mistakes: List<MistakeEntity>) {
        if (mistakes.isEmpty()) return
        val currentIdx = currentMistake?.let { cur ->
            mistakes.indexOfFirst { it.questionId == cur.questionId }
        }?.takeIf { it >= 0 } ?: 0
        val targetIdx = ((currentIdx + step) % mistakes.size + mistakes.size) % mistakes.size
        selectMistake(mistakes[targetIdx], mistakes)
    }

    fun selectOption(idx: Int, questionId: String? = stateQuestionId ?: activeMistakeId) {
        val targetId = questionId ?: return
        if (isCheckedFor(targetId)) return
        if (stateQuestionId != targetId) {
            resetDraftState(targetId)
        }
        SoundPlayer.playClick()
        selectedMistakeOptionIdx = idx
    }

    fun updateInputText(text: String, questionId: String? = stateQuestionId ?: activeMistakeId) {
        val targetId = questionId ?: return
        if (isCheckedFor(targetId)) return
        if (stateQuestionId != targetId) {
            resetDraftState(targetId)
        }
        inputTextAnswer = text
    }

    fun check(mistake: MistakeEntity) {
        val owner = ownerId() ?: return
        if (mistake.userId != owner) return
        if (isCheckedFor(mistake.questionId)) return
        if (stateQuestionId != mistake.questionId) {
            resetDraftState(mistake.questionId)
        }

        val options = mistake.optionsJson.split("||")
        val answer = if (mistake.isTextInput()) {
            inputTextFor(mistake.questionId)
        } else {
            options.getOrNull(selectedOptionFor(mistake.questionId) ?: -1) ?: return
        }
        val correct = if (mistake.isTextInput()) {
            com.example.domain.AnswerEvaluator.text(
                answer = answer,
                expected = mistake.getCorrectTextAnswer(),
                codeSnippet = mistake.codeSnippet
            )
        } else {
            com.example.domain.AnswerEvaluator.choice(
                selected = selectedOptionFor(mistake.questionId),
                correct = mistake.correctAnswerIdx,
                optionCount = options.size
            )
        }

        val dayKey = currentBangkokDay()
        val rewardKey = "$owner:$dayKey:${mistake.questionId}"
        val xpGain = if (correct && dailyRewardedKeys.add(rewardKey)) 2 else 0

        stateQuestionId = mistake.questionId
        activeMistakeId = mistake.questionId
        checkedMistakeSnapshot = mistake
        answeredOwner = owner
        isMistakeAnswerChecked = true
        isMistakeCorrect = correct
        lastAwardedXp = xpGain

        if (correct) {
            SoundPlayer.playCorrect()
            if (xpGain > 0) updateQuest(3, 1)
        } else {
            SoundPlayer.playIncorrect()
        }

        lastSyncJob = viewModelScope.launch {
            try {
                // Ôn Sổ lỗi không trừ tim khi sai; chỉ cộng XP khi hợp lệ và tối đa 1 lần/câu/ngày
                sync.record(
                    kind = "mistakeResolve",
                    payload = JSONObject()
                        .put("questionId", mistake.questionId)
                        .put("answer", answer),
                    owner = owner,
                    resolvedQuestionId = if (correct) mistake.questionId else null
                ) { p ->
                    if (xpGain > 0) p.copy(xp = p.xp + xpGain) else p
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Không lưu được kết quả ôn tập.")
            }
        }
    }

    /** Cho phép thử lại ngay trên câu hiện tại khi trả lời sai. */
    fun retry(mistake: MistakeEntity) {
        if (!isCheckedFor(mistake.questionId) || isMistakeCorrect) return
        SoundPlayer.playClick()
        isMistakeAnswerChecked = false
        isMistakeCorrect = false
        checkedMistakeSnapshot = null
        lastAwardedXp = 0
        answeredOwner = null
        if (!mistake.isTextInput()) {
            selectedMistakeOptionIdx = null
        }
    }

    fun next(mistake: MistakeEntity?, mistakes: List<MistakeEntity>) {
        val currentIdx = mistake?.let { cur ->
            mistakes.indexOfFirst { it.questionId == cur.questionId }
        }?.takeIf { it >= 0 } ?: 0

        val remaining = if (isMistakeAnswerChecked && isMistakeCorrect && mistake != null) {
            deleteResolvedMistake(mistake)
            mistakes.filterNot { it.questionId == mistake.questionId }
        } else {
            mistakes
        }

        val nextTarget = if (remaining.isNotEmpty()) {
            val nextIdx = if (isMistakeAnswerChecked && isMistakeCorrect) {
                currentIdx.coerceAtMost(remaining.size - 1)
            } else {
                (currentIdx + 1) % remaining.size
            }
            remaining[nextIdx]
        } else null

        resetDraftState(nextTarget?.questionId)
        activeMistakeId = nextTarget?.questionId
        activeMistakeIndex = nextTarget?.let { t -> remaining.indexOfFirst { it.questionId == t.questionId }.coerceAtLeast(0) } ?: 0
    }

    private fun deleteResolvedMistake(mistake: MistakeEntity) {
        val owner = answeredOwner
        if (owner != null && owner == ownerId()) {
            lastSyncJob = viewModelScope.launch { repository.deleteMistake(mistake.questionId, owner) }
        }
    }

    private fun resetDraftState(targetQuestionId: String?) {
        stateQuestionId = targetQuestionId
        checkedMistakeSnapshot = null
        selectedMistakeOptionIdx = null
        inputTextAnswer = ""
        isMistakeAnswerChecked = false
        isMistakeCorrect = false
        lastAwardedXp = 0
        answeredOwner = null
    }

    private fun currentBangkokDay(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Bangkok")
        }.format(Date())

    fun reset() {
        activeMistakeIndex = 0
        activeMistakeId = null
        resetDraftState(null)
    }

    fun close() { viewModelScope.cancel() }
}
