package com.example.utils

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ============================================================================
// FILE: SoundPlayer.kt
// MÔ TẢ: Quản lý phát hiệu ứng âm thanh (Sound Effects) cho ứng dụng.
//
// THIẾT KẾ:
//   - Sử dụng ToneGenerator (Android API) để phát âm thanh DTMF (bàn phím điện thoại).
//   - Mỗi hiệu ứng âm thanh được tạo bằng cách kết hợp nhiều nốt DTMF
//     với độ trễ (delay) khác nhau, tạo ra giai điệu gamification đặc trưng.
//   - Chạy trên Dispatchers.IO (luồng nền) để không chặn UI.
//   - Có cờ [isSoundEnabled] cho phép bật/tắt âm thanh toàn cục từ Settings.
//
// CÁC HIỆU ỨNG ÂM THANH:
//   - playCorrect()   → 4 nốt đi lên (arpeggio tăng tiến) → Trả lời đúng
//   - playVictory()   → Fanfare kéo dài (Ta-Da!) → Hoàn thành bài học
//   - playIncorrect() → 2 nốt đi xuống (âm nặng) → Trả lời sai / Bị từ chối
//   - playClick()     → 1 nốt nhẹ ngắn → Bấm nút / Tương tác UI
// ============================================================================
object SoundPlayer {

    /** Instance của ToneGenerator - phát âm thanh qua kênh STREAM_MUSIC */
    private var toneGenerator: ToneGenerator? = null

    /** Cờ bật/tắt âm thanh toàn cục - được đồng bộ với SharedPreferences qua ViewModel */
    var isSoundEnabled: Boolean = true

    init {
        // Khởi tạo ToneGenerator với âm lượng tối đa (100%)
        // Bọc trong try-catch vì một số thiết bị có thể không hỗ trợ
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        } catch (e: Exception) {
            Log.e("SoundPlayer", "Could not initialize ToneGenerator", e)
        }
    }

    /**
     * Phát âm thanh khi trả lời ĐÚNG.
     * Hiệu ứng: 4 nốt arpeggio đi lên (3 → 6 → 9 → D), tạo cảm giác "Level Up".
     * Mỗi nốt kéo dài 60-200ms, delay giữa các nốt 70-90ms.
     */
    fun playCorrect() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                // Gamification "Success / Level-Up" (4 nốt arpeggio đi lên tăng tiến)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_3, 60)
                delay(70)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_6, 60)
                delay(70)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_9, 80)
                delay(90)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_D, 200) // D là nốt cao nhất
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing correct sound", e)
            }
        }
    }

    /**
     * Phát âm thanh khi HOÀN THÀNH bài học.
     * Hiệu ứng: Fanfare (Ta-Da!) - 4 nốt hùng tráng, nốt cuối kéo dài 400ms.
     */
    fun playVictory() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                // Fanfare (Ta-Da!)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_1, 100)
                delay(110)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_5, 100)
                delay(110)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_9, 100)
                delay(110)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_D, 400)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing victory sound", e)
            }
        }
    }

    /**
     * Phát âm thanh khi trả lời SAI hoặc thao tác bị từ chối.
     * Hiệu ứng: "Access Denied" - 2 nốt đi xuống (A → 0), âm thanh nặng nề.
     */
    fun playIncorrect() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                // Cyberpunk "Access Denied / System Error" (2 nốt đi xuống, âm thanh nặng)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_A, 100)
                delay(120)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_0, 250)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing incorrect sound", e)
            }
        }
    }

    /**
     * Phát âm thanh click nhẹ khi bấm nút hoặc tương tác UI.
     * Hiệu ứng: 1 nốt prompt ngắn 50ms, mô phỏng tiếng phím bấm cơ (mechanical key).
     */
    fun playClick() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                // Light key switch click
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 50)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing click sound", e)
            }
        }
    }

    /**
     * Phát âm thanh khi chém đòn Refactor Slash hoặc tấn công vật lý.
     */
    fun playBossSlash() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_8, 60)
                delay(50)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_B, 100)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing slash sound", e)
            }
        }
    }

    /**
     * Phát âm thanh Boss bị trúng đòn đau.
     */
    fun playBossHurt() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_4, 80)
                delay(60)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_1, 140)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing boss hurt sound", e)
            }
        }
    }

    /**
     * Phát âm thanh khi kích hoạt Khiên Try-Catch Shield phòng thủ.
     */
    fun playShield() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
                delay(70)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing shield sound", e)
            }
        }
    }

    /**
     * Phát âm thanh Đòn tất sát Kill -9 Ultimate Terminal bùng nổ sấm sét.
     */
    fun playUltimate() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_C, 80)
                delay(70)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_D, 100)
                delay(90)
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 250)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing ultimate sound", e)
            }
        }
    }

    /**
     * Phát âm thanh Hồi máu Hot-reload Potion.
     */
    fun playHeal() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_2, 70)
                delay(70)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_5, 90)
                delay(80)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_8, 120)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing heal sound", e)
            }
        }
    }

    /**
     * Phát âm thanh khi Thất bại (Hero ngã xuống, Game Over).
     */
    fun playDefeat() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_9, 120)
                delay(130)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_6, 150)
                delay(150)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_3, 300)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing defeat sound", e)
            }
        }
    }
}

