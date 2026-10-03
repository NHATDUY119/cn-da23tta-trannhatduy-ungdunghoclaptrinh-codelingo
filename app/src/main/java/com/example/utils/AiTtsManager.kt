package com.example.utils

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

// ============================================================================
// FILE: AiTtsManager.kt
// MÔ TẢ: Bộ quản lý Giọng nói Tiếng Việt (Text-to-Speech Engine) cho Gia sư AI
//
// ĐẶC ĐIỂM:
//   - Tích hợp Android Native TextToSpeech Engine, không phụ thuộc API trả phí.
//   - Tự động làm sạch cú pháp Markdown & Code block trước khi phát âm.
//   - Quản lý trạng thái phát âm phản ứng (Reactive StateFlow) cho Compose UI.
//   - An toàn vòng đời: tự động dừng khi đóng hộp thoại, chống rò rỉ bộ nhớ.
// ============================================================================
object AiTtsManager : TextToSpeech.OnInitListener {

    private const val TAG = "AiTtsManager"

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isVietnameseSupported = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _currentUtteranceId = MutableStateFlow<String?>(null)
    val currentUtteranceId: StateFlow<String?> = _currentUtteranceId.asStateFlow()

    /**
     * Khởi tạo TTS Engine với applicationContext để tránh memory leak.
     */
    fun init(context: Context) {
        if (tts == null) {
            try {
                tts = TextToSpeech(context.applicationContext, this)
            } catch (e: Exception) {
                Log.e(TAG, "Không thể khởi tạo TextToSpeech Engine", e)
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            setupVietnameseLanguage()
            setupProgressListener()
            Log.d(TAG, "TextToSpeech Engine đã sẵn sàng.")
        } else {
            Log.e(TAG, "Khởi tạo TextToSpeech thất bại với mã lỗi: $status")
            isInitialized = false
        }
    }

    /**
     * Cấu hình ngôn ngữ tiếng Việt (vi-VN hoặc vi fallback), tối ưu chất lượng và tốc độ
     */
    private fun setupVietnameseLanguage() {
        val ttsEngine = tts ?: return
        val viLocale = Locale.forLanguageTag("vi-VN")
        var result = ttsEngine.setLanguage(viLocale)

        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            val genericVi = Locale.forLanguageTag("vi")
            result = ttsEngine.setLanguage(genericVi)
        }

        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(TAG, "Gói giọng nói Tiếng Việt chưa được cài đặt trên thiết bị này.")
            isVietnameseSupported = false
        } else {
            isVietnameseSupported = true
            try {
                // Ưu tiên chọn Voice tiếng Việt tự nhiên và chất lượng cao nhất
                val viVoices = ttsEngine.voices?.filter { it.locale.language.startsWith("vi") }
                val bestVoice = viVoices?.maxByOrNull { v ->
                    var score = 0
                    if (v.quality >= android.speech.tts.Voice.QUALITY_HIGH) score += 10
                    if (v.name.contains("natural", ignoreCase = true) || v.name.contains("neural", ignoreCase = true)) score += 20
                    score
                }
                if (bestVoice != null) {
                    ttsEngine.voice = bestVoice
                }
            } catch (e: Exception) {
                Log.d(TAG, "Không thể lọc voice nâng cao: ${e.message}")
            }

            // Tốc độ đọc dứt khoát, hiện đại (1.15x) và cao độ tự nhiên (1.02x)
            ttsEngine.setSpeechRate(1.15f)
            ttsEngine.setPitch(1.02f)
        }
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
                _currentUtteranceId.value = utteranceId
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
                _currentUtteranceId.value = null
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
                _currentUtteranceId.value = null
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _isSpeaking.value = false
                _currentUtteranceId.value = null
                Log.w(TAG, "Lỗi phát âm utteranceId=$utteranceId, errorCode=$errorCode")
            }
        })
    }

    /**
     * Phát âm lời giải của Gia sư AI.
     * @param id Mã định danh của tin nhắn
     * @param rawMarkdown Nội dung bài giải Markdown từ AI
     * @param context Context để hiển thị thông báo nếu thiết bị chưa cài giọng nói
     */
    fun speak(id: String, rawMarkdown: String, context: Context? = null) {
        if (!isInitialized || tts == null) {
            context?.let { init(it) }
        }

        // Nếu đang phát chính tin nhắn này thì bấm vào sẽ dừng lại (Toggle)
        if (_isSpeaking.value && _currentUtteranceId.value == id) {
            stop()
            return
        }

        // Dừng câu nói trước đó nếu đang đọc dở
        stop()

        if (!isVietnameseSupported) {
            context?.let {
                Toast.makeText(
                    it,
                    "Thiết bị của bạn chưa cài gói giọng nói Tiếng Việt trong Cài đặt máy.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val speechText = cleanMarkdownForSpeech(rawMarkdown)
        if (speechText.isBlank()) return

        try {
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            tts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, params, id)
            _currentUtteranceId.value = id
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi gọi tts.speak()", e)
            _isSpeaking.value = false
            _currentUtteranceId.value = null
        }
    }

    /**
     * Dừng phát âm ngay lập tức
     */
    fun stop() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi gọi tts.stop()", e)
        } finally {
            _isSpeaking.value = false
            _currentUtteranceId.value = null
        }
    }

    /**
     * Giải phóng tài nguyên khi đóng ứng dụng
     */
    fun shutdown() {
        stop()
        try {
            tts?.shutdown()
            tts = null
            isInitialized = false
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi gọi tts.shutdown()", e)
        }
    }

    /**
     * Thuật toán làm sạch Markdown thông minh:
     * - Loại bỏ cú pháp Markdown (dấu thăng, dấu sao, tiêu đề).
     * - Chuyển đổi khối code block thành câu dẫn sư phạm mềm mại.
     * - Giữ trọn logic phân tích của Gia sư AI.
     */
    fun cleanMarkdownForSpeech(markdown: String): String {
        var text = markdown

        // 0. Lược bỏ các câu chào dông dài, rập khuôn kiểu "Chào hacker tương lai...", "Tôi là AI Mentor..."
        text = text.replace(Regex("(?i)^[\\s\\S]*?(Chào|Hello|Hi)\\s+.*?(hacker|bạn|học viên|CodeLingo)[^.!?\\n]*[.!?\\n]+"), "")
        text = text.replace(Regex("(?i)Chào mừng bạn đến với thế giới[^.!?\\n]*[.!?\\n]+"), "")

        // 1. Xử lý khối code block ```language ... ```
        val codeBlockRegex = Regex("```(?:[a-zA-Z0-9_+-]*)\\n([\\s\\S]*?)```")
        text = text.replace(codeBlockRegex) { matchResult ->
            val codeLines = matchResult.groupValues[1].trim().lines()
            if (codeLines.size <= 2) {
                " Ví dụ dòng lệnh: " + codeLines.joinToString(", ").replace("\"", "") + ". "
            } else {
                " Mời bạn quan sát đoạn mã nguồn ví dụ hiển thị trong khung màn hình. "
            }
        }

        // 2. Xử lý inline code `code`
        text = text.replace(Regex("`([^`]+)`"), "$1")

        // 3. Xử lý tiêu đề markdown (# ## ###)
        text = text.replace(Regex("(?m)^#{1,6}\\s*"), "")

        // 4. Xử lý in đậm, in nghiêng (**text**, *text*, __text__)
        text = text.replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
        text = text.replace(Regex("\\*([^*]+)\\*"), "$1")
        text = text.replace(Regex("__([^_]+)__"), "$1")
        text = text.replace(Regex("_([^_]+)_"), "$1")

        // 5. Xử lý danh sách đầu dòng (- , * , + , 1. 2.)
        text = text.replace(Regex("(?m)^[\\s]*[-*+]\\s+"), "")
        text = text.replace(Regex("(?m)^[\\s]*\\d+\\.\\s+"), "")

        // 6. Xử lý trích dẫn (> quote)
        text = text.replace(Regex("(?m)^>\\s*"), "")

        // 7. Loại bỏ ký hiệu URL [text](url)
        text = text.replace(Regex("\\[([^\\]]+)\\]\\([^)]+\\)"), "$1")

        // 8. Chuẩn hóa khoảng trắng và ngắt dòng
        text = text.replace(Regex("[ \t]+"), " ")
        text = text.replace(Regex("\\n{2,}"), "\n")

        return text.trim()
    }
}
