package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.api.ApiClient
import com.example.data.api.LessonProgressRequest
import com.example.utils.SoundPlayer
import kotlinx.coroutines.launch

// ============================================================================
// FILE: LessonViewModel.kt
// MÔ TẢ: ViewModel chuyên biệt xử lý tiến trình làm bài học tương tác (Quiz Engine)
//        Kiểm tra câu trả lời, trừ mạng sống, tính điểm và đồng bộ Server qua Retrofit
// ============================================================================
class LessonViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.getService(application)
    private val database = AppDatabase.getDatabase(application)
    private val lessonDao = database.lessonProgressDao()
    private val mistakeDao = database.mistakeDao()

    var currentLesson by mutableStateOf<Lesson?>(null)
        private set

    var currentQuestions by mutableStateOf<List<Question>>(emptyList())
        private set

    var currentQuestionIndex by mutableStateOf(0)
        private set

    var selectedAnswerIdx by mutableStateOf<Int?>(null)
        private set

    var textAnswer by mutableStateOf("")
        private set

    var isAnswerChecked by mutableStateOf(false)
        private set

    var isAnswerCorrect by mutableStateOf(false)
        private set

    var correctAnswersCount by mutableStateOf(0)
        private set

    var heartsLostInLesson by mutableStateOf(0)
        private set

    var isLessonCompleted by mutableStateOf(false)
        private set

    /** Bắt đầu một bài học mới */
    fun startLesson(lesson: Lesson) {
        currentLesson = lesson
        currentQuestions = lesson.questions.shuffled() // Xáo trộn câu hỏi
        currentQuestionIndex = 0
        selectedAnswerIdx = null
        textAnswer = ""
        isAnswerChecked = false
        isAnswerCorrect = false
        correctAnswersCount = 0
        heartsLostInLesson = 0
        isLessonCompleted = false
    }

    /** Chọn đáp án trắc nghiệm */
    fun selectAnswer(index: Int) {
        if (!isAnswerChecked) {
            selectedAnswerIdx = index
        }
    }

    /** Cập nhật văn bản điền từ */
    fun updateTextAnswer(text: String) {
        if (!isAnswerChecked) {
            textAnswer = text
        }
    }

    /** Kiểm tra đáp án */
    fun checkAnswer(onHeartLost: () -> Unit) {
        if (isAnswerChecked || currentQuestions.isEmpty()) return

        val q = currentQuestions[currentQuestionIndex]
        val isCorrect: Boolean

        if (q.isTextInput()) {
            val correctText = q.getCorrectTextAnswer().trim().lowercase()
            val userText = textAnswer.trim().lowercase()
            isCorrect = (userText == correctText)
        } else {
            isCorrect = (selectedAnswerIdx == q.correctAnswerIdx)
        }

        isAnswerChecked = true
        isAnswerCorrect = isCorrect

        if (isCorrect) {
            correctAnswersCount++
            SoundPlayer.playCorrect()
        } else {
            heartsLostInLesson++
            SoundPlayer.playIncorrect()
            onHeartLost()

            // Ghi nhận vào Sổ lỗi (Room Database cục bộ)
            viewModelScope.launch {
                try {
                    val mistake = MistakeEntity(
                        questionId = q.id,
                        chapterId = currentLesson?.id?.substringBeforeLast("_") ?: "",
                        lessonId = currentLesson?.id ?: "",
                        lessonTitle = currentLesson?.title ?: "",
                        questionText = q.questionText,
                        codeSnippet = q.codeSnippet,
                        optionsJson = q.options.joinToString("||"),
                        correctAnswerIdx = q.correctAnswerIdx,
                        explanation = q.explanation
                    )
                    mistakeDao.insertMistake(mistake)
                } catch (e: Exception) {
                    // Ignore duplicate
                }
            }
        }
    }

    /** Chuyển sang câu hỏi kế tiếp hoặc kết thúc bài */
    fun nextQuestion(onLessonFinished: (Int, Int) -> Unit) {
        if (currentQuestionIndex + 1 < currentQuestions.size) {
            currentQuestionIndex++
            selectedAnswerIdx = null
            textAnswer = ""
            isAnswerChecked = false
            isAnswerCorrect = false
        } else {
            // Hoàn thành toàn bộ bài học
            isLessonCompleted = true
            val total = currentQuestions.size
            val scorePercent = if (total > 0) (correctAnswersCount * 100) / total else 100
            val xpGained = 15

            // Đồng bộ tiến độ với Server và Room
            currentLesson?.let { l ->
                viewModelScope.launch {
                    // 1. Lưu Room
                    lessonDao.saveLessonProgress(
                        LessonProgress(
                            lessonId = l.id,
                            completed = true,
                            lastScorePercent = scorePercent,
                            unlockTime = System.currentTimeMillis()
                        )
                    )

                    // 2. Gửi tiến độ lên Cloud PostgreSQL
                    try {
                        apiService.submitLessonProgress(
                            LessonProgressRequest(
                                lessonId = l.id,
                                score = scorePercent,
                                xpGained = xpGained
                            )
                        )
                    } catch (e: Exception) {
                        // Offline mode: dữ liệu đã được bảo đảm an toàn ở Room local
                    }
                }
            }

            onLessonFinished(scorePercent, xpGained)
        }
    }
}
