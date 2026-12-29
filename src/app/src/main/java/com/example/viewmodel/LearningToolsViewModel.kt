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
                    val effectiveSources = AiSourceHelper.resolveEffectiveSources(
                        serverSources = res.body()?.sources.orEmpty(),
                        rawText = resp,
                        language = language,
                        question = question
                    )
                    val finalResp = AiSourceHelper.ensureSourceSectionInMarkdown(resp, effectiveSources, language)
                    aiExplanation = finalResp
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = finalResp, sources = effectiveSources))
                } else {
                    val localSources = AiSourceHelper.suggestLocalSources(language, question)
                    val fallback = question.explanation.ifBlank { "Không thể kết nối Trợ lý AI. Vui lòng thử lại sau!" }
                    val finalFallback = AiSourceHelper.ensureSourceSectionInMarkdown(fallback, localSources, language)
                    aiExplanation = finalFallback
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = finalFallback, sources = localSources))
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                val localSources = AiSourceHelper.suggestLocalSources(language, question)
                val baseFallback = when (e) {
                    is java.net.SocketTimeoutException ->
                        "⏱️ [Kết nối quá hạn / Timeout]\nMáy chủ AI đang phản hồi lâu hơn thường lệ do mạng chậm. Bạn có thể nhấn Thử lại hoặc tham khảo giải thích sẵn có:\n\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}"
                    is java.net.UnknownHostException ->
                        "🌐 [Mất kết nối Internet]\nKhông thể kết nối đến máy chủ. Bạn vui lòng kiểm tra lại kết nối Wi-Fi hoặc 4G nhé!\n\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}"
                    else ->
                        "🤖 [Thông tin bài học]\n${question.explanation.ifBlank { "Hãy kiểm tra kỹ cú pháp của bài học!" }}"
                }
                val errFallback = AiSourceHelper.ensureSourceSectionInMarkdown(baseFallback, localSources, language)
                aiExplanation = errFallback
                aiChatHistory.add(AiChatMessage(sender = "AI", content = errFallback, sources = localSources))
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
                    val effectiveSources = AiSourceHelper.resolveEffectiveSources(
                        serverSources = res.body()?.sources.orEmpty(),
                        rawText = resp,
                        language = lastAiLanguage,
                        question = question,
                        followUp = trimmed
                    )
                    val finalResp = AiSourceHelper.ensureSourceSectionInMarkdown(resp, effectiveSources, lastAiLanguage)
                    aiChatHistory.add(AiChatMessage(sender = "AI", content = finalResp, sources = effectiveSources))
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
    private var lastWarmUpMillis: Long = 0L

    fun warmUpServer() {
        val now = System.currentTimeMillis()
        if (now - lastWarmUpMillis < 180_000L) return
        lastWarmUpMillis = now
        viewModelScope.launch {
            try {
                repository.warmUp()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                lastWarmUpMillis = 0L
            }
        }
    }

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


    fun close() { viewModelScope.cancel() }
}

object AiSourceHelper {
    private fun safeHttpUrl(rawUrl: String): String {
        val cleaned = rawUrl.trim().trimEnd('.', ',', ';', ')')
        return if (cleaned.startsWith("http://", ignoreCase = true) || cleaned.startsWith("https://", ignoreCase = true)) cleaned else ""
    }

    fun suggestLocalSources(
        language: String,
        question: Question? = null,
        followUp: String = ""
    ): List<com.example.data.api.AiSourceDto> {
        val isC = language.trim().equals("c", ignoreCase = true)
        val corpus = listOfNotNull(
            question?.questionText,
            question?.codeSnippet,
            question?.explanation,
            followUp
        ).joinToString(" ").lowercase()

        val official = if (isC) {
            when {
                listOf("printf", "scanf", "stdio", "%d", "%s", "%f").any { corpus.contains(it) } ->
                    com.example.data.api.AiSourceDto(
                        title = "cppreference C — Standard I/O (stdio.h)",
                        detail = "Đặc tả hàm printf(), scanf() và mã định dạng chuẩn C",
                        url = "https://en.cppreference.com/w/c/io",
                        type = "OFFICIAL_DOC"
                    )
                listOf("malloc", "calloc", "free", "stdlib").any { corpus.contains(it) } ->
                    com.example.data.api.AiSourceDto(
                        title = "cppreference C — Dynamic Memory Management",
                        detail = "Cấp phát và giải phóng vùng nhớ động theo chuẩn ISO C",
                        url = "https://en.cppreference.com/w/c/memory",
                        type = "OFFICIAL_DOC"
                    )
                listOf("con trỏ", "pointer", "địa chỉ", "int *", "char *", "*ptr", "null").any { corpus.contains(it) } ->
                    com.example.data.api.AiSourceDto(
                        title = "cppreference C — Pointer Declarations",
                        detail = "Con trỏ, địa chỉ bộ nhớ và toán tử giải tham chiếu",
                        url = "https://en.cppreference.com/w/c/language/pointer",
                        type = "OFFICIAL_DOC"
                    )
                listOf("for", "while", "switch", "if").any { corpus.contains(it) } ->
                    com.example.data.api.AiSourceDto(
                        title = "cppreference C — Control Flow",
                        detail = "Câu lệnh điều kiện và vòng lặp theo tiêu chuẩn ISO C",
                        url = "https://en.cppreference.com/w/c/language/for",
                        type = "OFFICIAL_DOC"
                    )
                else ->
                    com.example.data.api.AiSourceDto(
                        title = "cppreference C Reference (ISO C99/C11)",
                        detail = "Tài liệu tham chiếu chính thức ngôn ngữ C",
                        url = "https://en.cppreference.com/w/c",
                        type = "OFFICIAL_DOC"
                    )
            }
        } else {
            when {
                listOf("print", "input", "int(", "str(", "float(").any { corpus.contains(it) } ->
                    com.example.data.api.AiSourceDto(
                        title = "Python Docs — Built-in Functions",
                        detail = "Tài liệu hàm chuẩn print(), input(), ép kiểu trong Python",
                        url = "https://docs.python.org/3/library/functions.html",
                        type = "OFFICIAL_DOC"
                    )
                listOf("for", "while", "if", "elif", "range", "break", "continue").any { corpus.contains(it) } ->
                    com.example.data.api.AiSourceDto(
                        title = "Python Tutorial — Control Flow Tools",
                        detail = "Cấu trúc rẽ nhánh if/elif/else và vòng lặp for/while",
                        url = "https://docs.python.org/3/tutorial/controlflow.html",
                        type = "OFFICIAL_DOC"
                    )
                listOf("list", "dict", "tuple", "set").any { corpus.contains(it) } ->
                    com.example.data.api.AiSourceDto(
                        title = "Python Tutorial — Data Structures",
                        detail = "Cấu trúc dữ liệu List, Tuple, Set và Dictionary",
                        url = "https://docs.python.org/3/tutorial/datastructures.html",
                        type = "OFFICIAL_DOC"
                    )
                listOf("try", "except", "finally", "raise").any { corpus.contains(it) } ->
                    com.example.data.api.AiSourceDto(
                        title = "Python Tutorial — Errors and Exceptions",
                        detail = "Xử lý ngoại lệ an toàn với khối try/except",
                        url = "https://docs.python.org/3/tutorial/errors.html",
                        type = "OFFICIAL_DOC"
                    )
                else ->
                    com.example.data.api.AiSourceDto(
                        title = "Python 3 Official Documentation",
                        detail = "Tài liệu hướng dẫn và tham chiếu chuẩn Python 3",
                        url = "https://docs.python.org/3/",
                        type = "OFFICIAL_DOC"
                    )
            }
        }

        return listOf(official)
    }

    private fun isSelfReferentialSource(title: String): Boolean {
        val lower = title.lowercase()
        return lower.contains("codelingo") && (lower.contains("giáo trình") || lower.contains("cẩm nang"))
    }

    fun extractSourcesFromMarkdown(rawText: String): List<com.example.data.api.AiSourceDto> {
        val result = mutableListOf<com.example.data.api.AiSourceDto>()
        val mdLinkRegex = Regex("""\[([^\]]+)\]\((https?://[^\s)]+)\)""")
        for (match in mdLinkRegex.findAll(rawText)) {
            val url = safeHttpUrl(match.groups[2]?.value ?: "")
            val title = match.groups[1]?.value?.trim().orEmpty()
            if (url.isNotEmpty()) {
                result.add(
                    com.example.data.api.AiSourceDto(
                        title = title.ifBlank { url },
                        detail = "Tài liệu được Gia sư AI trích dẫn",
                        url = url,
                        type = "OFFICIAL_DOC"
                    )
                )
            }
        }
        val bareUrlRegex = Regex("""https?://[^\s)>]+""")
        for (match in bareUrlRegex.findAll(rawText)) {
            val url = safeHttpUrl(match.value)
            if (url.isNotEmpty() && result.none { it.url == url }) {
                result.add(
                    com.example.data.api.AiSourceDto(
                        title = url.substringAfter("://").substringBefore("/"),
                        detail = "Liên kết tham khảo từ Gia sư AI",
                        url = url,
                        type = "OFFICIAL_DOC"
                    )
                )
            }
        }
        return result
    }

    fun resolveEffectiveSources(
        serverSources: List<com.example.data.api.AiSourceDto>,
        rawText: String,
        language: String,
        question: Question? = null,
        followUp: String = ""
    ): List<com.example.data.api.AiSourceDto> {
        val normalizedServer = serverSources.mapNotNull { item ->
            val cleanUrl = safeHttpUrl(item.url)
            val cleanTitle = item.title.trim()
            if ((cleanTitle.isEmpty() && cleanUrl.isEmpty()) || isSelfReferentialSource(cleanTitle)) null
            else item.copy(
                title = cleanTitle.ifBlank { cleanUrl },
                url = cleanUrl,
                type = item.type.ifBlank { if (cleanUrl.isNotEmpty()) "OFFICIAL_DOC" else "USER_DOCUMENT" }
            )
        }
        val extracted = extractSourcesFromMarkdown(rawText)
        val combined = normalizedServer.ifEmpty { extracted + suggestLocalSources(language, question, followUp) }
        val deduped = mutableListOf<com.example.data.api.AiSourceDto>()
        val seenKeys = mutableSetOf<String>()
        for (src in combined) {
            val key = "${src.title.lowercase()}|${src.url.lowercase()}"
            if (seenKeys.add(key)) {
                deduped.add(src)
                if (deduped.size >= 3) break
            }
        }
        return deduped
    }

    fun ensureSourceSectionInMarkdown(
        content: String,
        sources: List<com.example.data.api.AiSourceDto>,
        language: String
    ): String {
        val hasHeading = content.contains("Nguồn tham khảo", ignoreCase = true)
        val hasUrl = content.contains("http://", ignoreCase = true) || content.contains("https://", ignoreCase = true)
        if (hasHeading && hasUrl) return content

        val effective = sources.ifEmpty { suggestLocalSources(language) }
        val lines = effective.joinToString("\n") { src ->
            val linkText = if (src.url.isNotEmpty()) "[${src.title}](${src.url})" else "**${src.title}**"
            val detailSuffix = if (src.detail.isNotBlank()) " — ${src.detail}" else ""
            "• $linkText$detailSuffix"
        }
        return if (!hasHeading) {
            "${content.trimEnd()}\n\n📚 **Nguồn tham khảo & kiểm chứng:**\n$lines"
        } else {
            "${content.trimEnd()}\n$lines"
        }
    }
}
