package com.example.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.repository.ProgressSyncRepository
import com.example.utils.SoundPlayer
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel

/** Lưu lại từng câu đã trả lời trong phiên học để thống kê đúng/sai khi kết thúc bài. */
data class LessonAnswerReview(
    val question: Question,
    val userAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean
)

/** Một luồng Quiz; dữ liệu và hàng đợi đi qua Repository. */
class LessonViewModel(
    private val progressSyncRepo: ProgressSyncRepository,
    private val ownerId: () -> String?,
    private val progress: () -> UserProgress?,
    private val completedLessons: () -> List<LessonProgress>,
    private val revision: () -> Int,
    private val onStart: () -> Unit,
    private val onNoHearts: () -> Unit,
    private val onError: (String) -> Unit,
    private val updateQuestProgress: (Int,Int) -> Unit,
    private val backupCurrentGuestSnapshot: () -> Unit,
    private val clearCodeRunOutput: () -> Unit
) : ViewModel() {
    private var lessonAttemptId = java.util.UUID.randomUUID().toString()
    private var lessonOwner = "guest_local"
    private var lessonRevision = 1
    private var lessonLanguage = "python"
    private val lessonAnswers = linkedMapOf<String,String>()
    private val reviewEntries = mutableStateListOf<LessonAnswerReview>()
    val answerReviews: List<LessonAnswerReview>
        get() = reviewEntries.toList()

    var activeChapter by mutableStateOf<Chapter?>(null)
        internal set
    var activeLesson by mutableStateOf<Lesson?>(null)
        internal set
    var currentQuestionIdx by mutableStateOf<Int>(0)
        internal set
    var selectedOptionIdx by mutableStateOf<Int?>(null)
        internal set
    var inputTextAnswer by mutableStateOf<String>("")
        internal set
    var isAnswerChecked by mutableStateOf<Boolean>(false)
        internal set
    var isCorrectAnswer by mutableStateOf<Boolean>(false)
        internal set
    var showLessonFinishedScreen by mutableStateOf<Boolean>(false)
        internal set
    var lessonXPEarned by mutableStateOf<Int>(0)
        internal set
    var lessonGemsEarned by mutableStateOf<Int>(0)
        internal set
    var lessonCorrectCount by mutableStateOf<Int>(0)
        internal set
    var lessonTotalTimeSec by mutableStateOf<Int>(0)
        internal set
    var isOutOfHearts by mutableStateOf(false)
        internal set
    private var lessonStartTimeMillis=0L

    fun startLesson(chapter: Chapter, lesson: Lesson) {
        // Kiểm tra còn mạng không
        val currentProgress = progress() ?: UserProgress()
        if (currentProgress.hearts <= 0) {
            SoundPlayer.playIncorrect()
            isOutOfHearts = true
            onNoHearts()
            return
        }
        isOutOfHearts = false

        // Xáo trộn thứ tự câu hỏi + đáp án
        val shuffledQuestions = lesson.questions.shuffled().map { q ->
            if (q.isTextInput()) {
                q // Câu điền text → giữ nguyên
            } else {
                // Câu trắc nghiệm → shuffle options
                val correctOptionStr = q.options.getOrNull(q.correctAnswerIdx) ?: ""
                val shuffledOptions = q.options.shuffled()
                val newCorrectIdx = shuffledOptions.indexOf(correctOptionStr)
                q.copy(
                    options = shuffledOptions,
                    correctAnswerIdx = if (newCorrectIdx >= 0) newCorrectIdx else q.correctAnswerIdx
                )
            }
        }
        val shuffledLesson = lesson.copy(questions = shuffledQuestions)

        // Reset toàn bộ trạng thái quiz
        SoundPlayer.playClick()
        activeChapter = chapter
        activeLesson = shuffledLesson
        currentQuestionIdx = 0
        selectedOptionIdx = null
        inputTextAnswer = ""
        isAnswerChecked = false
        isCorrectAnswer = false
        showLessonFinishedScreen = false
        lessonXPEarned = 0
        lessonGemsEarned = 0
        lessonCorrectCount = 0
        lessonAttemptId = java.util.UUID.randomUUID().toString()
        lessonOwner = ownerId() ?: "guest_local"
        lessonRevision = revision()
        lessonLanguage = (progress()?.currentLanguage ?: "Python").lowercase()
        lessonAnswers.clear()
        reviewEntries.clear()
        lessonStartTimeMillis = System.currentTimeMillis() // Bắt đầu đồng hồ đo thời gian
        onStart()
    }

    /** Chọn đáp án trắc nghiệm (chỉ cho phép khi chưa bấm kiểm tra) */
    fun selectLessonOption(idx: Int) {
        if (!isAnswerChecked) {
            SoundPlayer.playClick()
            selectedOptionIdx = idx
        }
    }

    /**
     * Kiểm tra đáp án của câu hỏi hiện tại.
     *
     * Logic xử lý:
     * - Câu hỏi điền text → so sánh chuỗi (trim + ignoreCase).
     * - Câu trắc nghiệm → so sánh index đã chọn với correctAnswerIdx.
     *
     * Nếu ĐÚNG: Phát âm thanh + đếm correctCount + cập nhật quest.
     * Nếu SAI:
     *   1. Tự động lưu câu hỏi vào Sổ lỗi (MistakeEntity) để ôn tập sau.
     *   2. Trừ 1 mạng sống (hearts).
     *   3. Nếu đây là lần đầu mất mạng từ 10/10 → bắt đầu đồng hồ hồi mạng.
     */
    fun checkAnswer() {
        val currentOwner = ownerId() ?: "guest_local"
        if (isAnswerChecked || currentOwner != lessonOwner) return
        val currentProgress = progress() ?: UserProgress()
        if (currentProgress.hearts <= 0) {
            SoundPlayer.playIncorrect()
            isOutOfHearts = true
            return
        }
        val lesson=activeLesson ?: return
        val q=lesson.questions.getOrNull(currentQuestionIdx) ?: return
        val answer=if(q.isTextInput()) inputTextAnswer else q.options.getOrNull(selectedOptionIdx ?: -1) ?: return
        isAnswerChecked=true
        isCorrectAnswer=if(q.isTextInput()) com.example.domain.AnswerEvaluator.text(answer,q.getCorrectTextAnswer(),codeSnippet=q.codeSnippet)
            else com.example.domain.AnswerEvaluator.choice(selectedOptionIdx,q.correctAnswerIdx,q.options.size)
        lessonAnswers[q.id]=answer
        val expectedAnswer = if (q.isTextInput()) q.getCorrectTextAnswer() else q.options.getOrNull(q.correctAnswerIdx).orEmpty()
        reviewEntries.removeAll { it.question.id == q.id }
        reviewEntries.add(LessonAnswerReview(q, answer, expectedAnswer, isCorrectAnswer))
        if(isCorrectAnswer){SoundPlayer.playCorrect();lessonCorrectCount++;updateQuestProgress(2,1)}else SoundPlayer.playIncorrect()
        val remainingHearts = if (isCorrectAnswer) currentProgress.hearts else maxOf(0, currentProgress.hearts - 1)
        if (remainingHearts <= 0) {
            isOutOfHearts = true
        }
        val owner=lessonOwner
        val payload=org.json.JSONObject().put("attemptId",lessonAttemptId).put("questionId",q.id).put("answer",answer)
            .put("language",lessonLanguage).put("revision",lessonRevision)
        val mistake=if(isCorrectAnswer)null else MistakeEntity(q.id,activeChapter?.id ?: "",lesson.id,lesson.title,q.questionText,q.codeSnippet,q.options.joinToString("||"),q.correctAnswerIdx,q.explanation,userId=owner)
        val correct=isCorrectAnswer
        viewModelScope.launch {
            try {
                progressSyncRepo.record("answer",payload,owner,mistake=mistake) { p ->
                    if(correct)p else p.withLostHeart(System.currentTimeMillis())
                }
                backupCurrentGuestSnapshot()
            }catch(e: kotlinx.coroutines.CancellationException){throw e}catch(e: Exception){onError(e.localizedMessage ?: "Không lưu được tiến độ.")}
        }
    }

    /**
     * Chuyển sang câu hỏi tiếp theo hoặc kết thúc bài học.
     *
     * Nếu chưa hết câu: Reset state → hiển thị câu tiếp theo.
     * Nếu đã hết câu (câu cuối cùng):
     *   1. Tính tổng thời gian làm bài.
     *   2. Tính XP dựa trên hiệu suất:
     *      - Lần đầu:    5 XP/câu đúng + 10 XP bonus nếu perfect.
     *      - Luyện lại:   2 XP/câu đúng + 4 XP bonus nếu perfect.
     *   3. Cập nhật Streak (chuỗi ngày học liên tiếp).
     *   4. Lưu tiến độ bài học vào DB (điểm best score, trạng thái completed).
     *   5. Cập nhật quest "Chăm chỉ" (id=1): +1 bài hoàn thành.
     */
    fun nextQuestion() {
        if (!isAnswerChecked || showLessonFinishedScreen) return
        val currentProgress = progress() ?: UserProgress()
        if (isOutOfHearts || currentProgress.hearts <= 0) {
            SoundPlayer.playIncorrect()
            isOutOfHearts = true
            return
        }
        SoundPlayer.playClick()
        val lesson = activeLesson ?: return

        if (currentQuestionIdx < lesson.questions.size - 1) {
            // ── Chưa hết câu → chuyển sang câu tiếp ──
            currentQuestionIdx++
            selectedOptionIdx = null
            inputTextAnswer = ""
            isAnswerChecked = false
            isCorrectAnswer = false
            clearCodeRunOutput()
        } else {
            // ══════════════════════════════════════════
            // ĐÃ HOÀN THÀNH BÀI HỌC (câu cuối cùng)
            // ══════════════════════════════════════════

            // [1] Tính tổng thời gian làm bài
            lessonTotalTimeSec = ((System.currentTimeMillis() - lessonStartTimeMillis) / 1000).toInt()

            // [2] Tính XP thưởng dựa trên hiệu suất và lịch sử
            val hasCompletedBefore = completedLessons().any { it.lessonId == lesson.id && it.completed }
            val isPerfect = lessonCorrectCount == lesson.questions.size && lesson.questions.isNotEmpty()

            if (hasCompletedBefore) {
                // Luyện lại: 2 XP/câu đúng + 4 XP bonus nếu hoàn hảo; thưởng 2 Gems
                lessonXPEarned = lessonCorrectCount * 2 + (if (isPerfect) 4 else 0)
                lessonGemsEarned = 2
            } else {
                // Lần đầu: 5 XP/câu đúng + 10 XP bonus nếu hoàn hảo; thưởng 5 Gems (+5 nếu perfect)
                lessonXPEarned = lessonCorrectCount * 5 + (if (isPerfect) 10 else 0)
                lessonGemsEarned = if (isPerfect) 10 else 5
            }

            val finishOwner=lessonOwner
            val finishPayload=org.json.JSONObject().put("lessonId",lesson.id).put("language",lessonLanguage).put("revision",lessonRevision)
                .put("answers",org.json.JSONObject(lessonAnswers.toMap()))
            val finishEventId=lessonAttemptId
            val finishCorrectCount=lessonCorrectCount
            val oldScore = completedLessons().find { it.lessonId==lesson.id }?.lastScorePercent ?: 0
            // [3] Ghi tiến độ và thao tác chờ trong cùng Room transaction.
            viewModelScope.launch {
                val now=System.currentTimeMillis()
                val currentScore=finishCorrectCount*100/lesson.questions.size
                try {
                    progressSyncRepo.record("lesson",finishPayload,finishOwner,
                        lesson=LessonProgress(lesson.id,true,maxOf(oldScore,currentScore),userId=finishOwner,unlockTime=now),eventId=finishEventId) { current ->
                        val updated=com.example.domain.LessonCompletionUseCase().complete(current,finishCorrectCount,lesson.questions.size,hasCompletedBefore,now)
                        if(lessonAttemptId==finishEventId)lessonXPEarned=updated.xp-current.xp
                        updated
                    }
                }catch(e: kotlinx.coroutines.CancellationException){throw e}catch(e: Exception){onError(e.localizedMessage ?: "Không lưu được tiến độ.")}
                backupCurrentGuestSnapshot()
            }

            // [4] Cập nhật quest "Chăm chỉ" (id=1): hoàn thành +1 bài
            updateQuestProgress(1, 1)
            // Cập nhật quest "Thợ săn kho báu" (id=4): nếu đạt 100% điểm hoàn hảo
            if (isPerfect) {
                updateQuestProgress(4, 1)
            }
            showLessonFinishedScreen = true
        }
    }


    fun clearOutOfHearts() {
        isOutOfHearts = false
    }

    fun abandonLesson() {
        activeChapter = null
        activeLesson = null
        currentQuestionIdx = 0
        selectedOptionIdx = null
        inputTextAnswer = ""
        isAnswerChecked = false
        isCorrectAnswer = false
        showLessonFinishedScreen = false
        isOutOfHearts = false
        lessonAnswers.clear()
        reviewEntries.clear()
        clearCodeRunOutput()
    }

    fun close() { viewModelScope.cancel() }
}