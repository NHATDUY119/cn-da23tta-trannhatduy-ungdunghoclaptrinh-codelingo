package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.repository.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

class LearningToolsViewModel(application: Application, private val authRepo: AuthRepository, private val onStudy: () -> Unit) : AndroidViewModel(application) {
    private val repository = LearningToolsRepository(application)
    private var askJob: Job? = null
    private var followJob: Job? = null
    private var runJob: Job? = null
    var isAskingAi by mutableStateOf(false)
        private set
    var isAskingFollowUp by mutableStateOf(false)
        private set
    var aiExplanation by mutableStateOf<String?>(null)
        private set
    val aiChatHistory = mutableStateListOf<AiChatMessage>()
    var lastAiQuestion by mutableStateOf<Question?>(null)
        private set
    var lastAiUserAnswer by mutableStateOf("")
        private set
    var lastAiLanguage by mutableStateOf("python")
        private set
    var aiNoteSavedMessage by mutableStateOf<String?>(null)
        private set

    fun askAiTutor(question: Question, userAnswer: String, language: String) {
        askJob?.cancel()
        followJob?.cancel()
        lastAiQuestion = question
        lastAiUserAnswer = userAnswer
        lastAiLanguage = language
        aiNoteSavedMessage = null
        aiChatHistory.clear()
        askJob = viewModelScope.launch {
            isAskingAi = true
            isAskingFollowUp = false
            aiExplanation = null
            try {
                val res = repository.explain(
                    com.example.data.api.AiExplainRequest(
                        questionText = question.questionText,
                        codeSnippet = question.codeSnippet,
                        userAnswer = userAnswer,
                        correctAnswer = if (question.isTextInput()) question.getCorrectTextAnswer() else question.options.getOrNull(question.correctAnswerIdx) ?: "",
                        explanation = question.explanation,
                        language = language
                    )
                )
                val resp = res.body()?.tutorResponse
                if (res.isSuccessful && !resp.isNullOrBlank()) {
                    val finalResp = appendSourceIfMissing(resp, language)
                    aiExplanation = finalResp
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = finalResp))
                } else {
                    val fallback = question.explanation.ifBlank { "Không thể kết nối Trợ lý AI. Vui lòng thử lại sau!" }
                    val finalFallback = "$fallback\n\n📚 **Nguồn tham khảo:** Giáo trình chuẩn CodeLingo (${language.uppercase()})"
                    aiExplanation = finalFallback
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = finalFallback))
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                val source = "\n\n📚 **Nguồn tham khảo:** Giáo trình chuẩn CodeLingo (${language.uppercase()})"
                val errFallback = when (e) {
                    is java.net.SocketTimeoutException ->
                        "⏱️ [Kết nối quá hạn / Timeout]\nMáy chủ AI đang phản hồi lâu hơn thường lệ do mạng chậm. Bạn có thể nhấn Thử lại hoặc tham khảo giải thích sẵn có:\n\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}$source"
                    is java.net.UnknownHostException ->
                        "🌐 [Mất kết nối Internet]\nKhông thể kết nối đến máy chủ. Bạn vui lòng kiểm tra lại kết nối Wi-Fi hoặc 4G nhé!\n\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}$source"
                    else ->
                        "🤖 [Thông tin bài học]\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}$source"
                }
                aiExplanation = errFallback
                aiChatHistory.add(AiChatMessage(sender = "AI", content = errFallback))
            } finally {
                if(currentCoroutineContext().isActive) isAskingAi = false
            }
        }
    }

    /**
     * Thử lại truy vấn Gia sư AI cho bài học hiện tại nếu vừa bị timeout hoặc mất mạng
     */
    fun retryAiTutor() {
        val q = lastAiQuestion ?: return
        askAiTutor(q, lastAiUserAnswer, lastAiLanguage)
    }

    /**
     * Hỏi sâu hơn câu hỏi hiện tại (Contextual Multi-turn Follow-up).
     * Lưu câu hỏi vào lịch sử chat và hiển thị tiếp nối mà không làm mất câu trả lời trước đó.
     */
    fun askAiFollowUp(followUpQuestion: String) {
        val question = lastAiQuestion ?: return
        val trimmed = followUpQuestion.trim()
        if (trimmed.isBlank() || isAskingAi || isAskingFollowUp) return

        // Thêm ngay câu hỏi của học viên vào luồng chat
        aiChatHistory.add(AiChatMessage(sender = "USER", content = trimmed))
        aiNoteSavedMessage = null

        followJob = viewModelScope.launch {
            isAskingFollowUp = true
            try {
                val res = repository.explain(
                    com.example.data.api.AiExplainRequest(
                        questionText = question.questionText,
                        codeSnippet = question.codeSnippet,
                        userAnswer = lastAiUserAnswer,
                        correctAnswer = if (question.isTextInput()) question.getCorrectTextAnswer() else question.options.getOrNull(question.correctAnswerIdx) ?: "",
                        explanation = question.explanation,
                        language = lastAiLanguage,
                        followUpQuestion = trimmed
                    )
                )
                val resp = res.body()?.tutorResponse
                if (res.isSuccessful && !resp.isNullOrBlank()) {
                    val finalResp = appendSourceIfMissing(resp, lastAiLanguage)
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = finalResp))
                    aiExplanation = aiChatHistory.joinToString("\n\n---\n\n") {
                        if (it.sender == "USER") "💬 **Bạn hỏi:** ${it.content}" else it.content
                    }
                } else {
                    val errMsg = "⚠️ Chưa nhận được câu trả lời cho thắc mắc này. Vui lòng thử lại sau!"
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = errMsg))
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                val netErr = when (e) {
                    is java.net.SocketTimeoutException -> "⏱️ [Quá hạn phản hồi] Câu hỏi tiếp theo chưa nhận được phản hồi kịp thời do mạng chậm. Bạn hãy bấm gửi lại nhé!"
                    is java.net.UnknownHostException -> "🌐 [Mất kết nối Internet] Không có kết nối mạng Internet. Vui lòng kiểm tra lại đường truyền!"
                    else -> "🤖 Lỗi kết nối: ${e.localizedMessage ?: "Vui lòng thử lại sau!"}"
                }
                aiChatHistory.add(AiChatMessage(sender = "AI", content = netErr))
            } finally {
                if(currentCoroutineContext().isActive) isAskingFollowUp = false
            }
        }
    }

    /**
     * Lưu toàn bộ chuỗi hội thoại của Gia sư AI vào Room Database (Bí kíp AI) và thưởng +2 XP Tự học.
     */
    fun saveCurrentAiNote(customExplanation: String? = null) {
        val textToSave = customExplanation ?: if (aiChatHistory.isNotEmpty()) {
            aiChatHistory.joinToString("\n\n---\n\n") { msg ->
                if (msg.sender == "USER") "❓ **Học viên hỏi thêm:** ${msg.content}"
                else msg.content
            }
        } else {
            aiExplanation
        } ?: return

        val q = lastAiQuestion
        val qText = q?.questionText ?: "Kiến thức lập trình cốt lõi"
        val code = q?.codeSnippet ?: ""
        val lang = lastAiLanguage
        val currentUid = authRepo.getCurrentUserId() ?: return

        viewModelScope.launch {
            try {
                repository.saveNote(
                    AiNoteEntity(
                        userId = currentUid,
                        questionText = qText,
                        codeSnippet = code,
                        language = lang,
                        explanation = textToSave,
                        timestamp = System.currentTimeMillis()
                    )
                )
                if(authRepo.getCurrentUserId()!=currentUid)return@launch
                onStudy()
                aiNoteSavedMessage = "Đã lưu vào Bí kíp AI! (+2 XP Tự học) ⭐"
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                aiNoteSavedMessage = "Lỗi khi lưu bí kíp: ${e.localizedMessage}"
            }
        }
    }

    fun deleteAiNote(note: AiNoteEntity) {
        if(note.userId!=authRepo.getCurrentUserId())return
        viewModelScope.launch {
            repository.deleteNote(note.id)
        }
    }

    fun clearAiNoteSavedMessage() {
        aiNoteSavedMessage = null
    }

    fun clearAiExplanation() {
        askJob?.cancel()
        followJob?.cancel()
        aiExplanation = null
        aiChatHistory.clear()
        isAskingAi = false
        isAskingFollowUp = false
        aiNoteSavedMessage = null
    }

    // ── TÍNH NĂNG ĐỘT PHÁ: TRÌNH THỰC THI CODE TRỰC TUYẾN (CODE RUNNER) ──
    var isRunningCode by mutableStateOf(false)
        private set
    var codeRunOutput by mutableStateOf<String?>(null)
        private set
    var codeRunSuccess by mutableStateOf<Boolean?>(null)
        private set
    var codeRunExecutionTime by mutableStateOf<Long?>(null)
        private set

    fun runCodeOnline(code: String, language: String, stdin: String = "") {
        runJob?.cancel()
        runJob = viewModelScope.launch {
            isRunningCode = true
            codeRunOutput = "Đang kết nối Cloud Sandbox & thực thi mã nguồn..."
            codeRunSuccess = null
            codeRunExecutionTime = null
            try {
                val res = repository.run(
                    com.example.data.api.CodeRunRequest(
                        language = language.lowercase(),
                        code = code,
                        stdin = stdin
                    )
                )
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    codeRunOutput = body.output
                    codeRunSuccess = body.success
                    codeRunExecutionTime = body.executionTimeMs
                } else {
                    codeRunOutput = "Lỗi thực thi: HTTP ${res.code()}"
                    codeRunSuccess = false
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                codeRunOutput = "Lỗi kết nối máy chủ thực thi: ${e.localizedMessage}"
                codeRunSuccess = false
            } finally {
                if(currentCoroutineContext().isActive) isRunningCode = false
            }
        }
    }

    fun clearCodeRunOutput() {
        runJob?.cancel()
        codeRunOutput = null
        codeRunSuccess = null
        codeRunExecutionTime = null
        isRunningCode = false
    }


    private fun appendSourceIfMissing(content: String, language: String): String {
        if (content.contains("Nguồn tham khảo") || content.contains("docs.python.org") || content.contains("cppreference")) {
            return content
        }
        val defaultSource = when (language.lowercase()) {
            "c" -> "\n\n📚 **Nguồn tham khảo & kiểm chứng:**\n• Tiêu chuẩn ISO C (C99/C11) · https://en.cppreference.com/w/c\n• Đối chiếu: **Giáo trình lý thuyết CodeLingo (C)**"
            else -> "\n\n📚 **Nguồn tham khảo & kiểm chứng:**\n• Tài liệu chính thức Python Docs · https://docs.python.org/3/\n• Đối chiếu: **Giáo trình lý thuyết CodeLingo (Python)**"
        }
        return content.trimEnd() + defaultSource
    }

    fun close() { viewModelScope.cancel() }
}
