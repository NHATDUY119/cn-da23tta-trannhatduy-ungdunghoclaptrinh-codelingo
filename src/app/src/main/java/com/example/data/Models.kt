package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// ============================================================================
// FILE: Models.kt
// MÔ TẢ: Định nghĩa toàn bộ cấu trúc dữ liệu (Data Models) của ứng dụng.
//         Bao gồm cả Entity cho Room Database và các Data Class thuần (Plain Data Class).
//
// CÁC LỚP CHÍNH:
//   - UserProgress   → Lưu tiến độ tổng thể của người dùng (XP, mạng sống, streak...)
//   - LessonProgress  → Lưu trạng thái hoàn thành của từng bài học
//   - MistakeEntity   → Lưu câu hỏi mà người dùng trả lời sai vào "Sổ lỗi"
//   - Question         → Cấu trúc một câu hỏi trong bài học (dùng tĩnh, không lưu DB)
//   - Lesson           → Cấu trúc một bài học (chứa danh sách câu hỏi)
//   - Chapter          → Cấu trúc một chương (chứa danh sách bài học)
//   - DailyQuest       → Cấu trúc nhiệm vụ hàng ngày
// ============================================================================

// ╔══════════════════════════════════════════════════════════════════════════╗
// ║                    ROOM DATABASE ENTITIES                               ║
// ║  (Các bảng được lưu trữ vĩnh viễn trong SQLite thông qua Room)        ║
// ╚══════════════════════════════════════════════════════════════════════════╝

/**
 * [UserProgress] - Bảng lưu tiến độ tổng thể của người dùng.
 *
 * Mỗi tài khoản có một dòng id = 1. Khóa gồm userId và id.
 *
 * Các trường dữ liệu:
 * - [xp]: Điểm kinh nghiệm tích lũy. Dùng để đổi mạng sống ở Cửa hàng.
 * - [hearts]: Số mạng sống hiện tại (tối đa 10). Mất 1 mạng khi trả lời sai.
 * - [lastHeartLostTimeMillis]: Mốc thời gian (milliseconds) lần cuối bị mất mạng.
 *   Dùng để tính toán cơ chế tự động hồi mạng (mỗi 10 phút hồi 1 tim).
 *   Giá trị = 0L nghĩa là mạng đang đầy (10/10), không cần hồi.
 * - [currentLanguage]: Ngôn ngữ lập trình đang học ("Python" hoặc "C").
 * - [streak]: Số ngày học liên tiếp (chuỗi streak). Reset về 0 nếu bỏ lỡ 1 ngày.
 * - [lastActiveDate]: Ngày cuối cùng người dùng hoàn thành bài học (định dạng "yyyy-MM-dd").
 */
@Entity(tableName = "user_progress", primaryKeys = ["userId", "id"])
data class UserProgress(
    val id: Int = 1,            // Singleton: chỉ có 1 bản ghi duy nhất
    val xp: Int = 0,                        // Điểm kinh nghiệm tích lũy (dùng để xếp hạng)
    val gems: Int = 100,                    // Kim cương Cyber Gems (dùng mua vật phẩm trong Shop, tặng 100 khởi đầu)
    val hearts: Int = 10,                   // Số mạng sống (tối đa 10)
    val lastHeartLostTimeMillis: Long = 0,  // Timestamp lần cuối mất mạng (dùng cho hồi mạng tự động)
    val currentLanguage: String = "Python", // Ngôn ngữ đang học hiện tại
    val streak: Int = 0,                    // Chuỗi ngày học liên tiếp
    val lastActiveDate: String = "",        // Ngày hoạt động cuối cùng (ISO: "yyyy-MM-dd")
    val streakFreezeCount: Int = 0,         // Số lượt Đóng Băng Chuỗi Ngày đang sở hữu (tối đa 2)
    val userId: String = "guest_local",
    val doubleXpEndTimeMillis: Long = 0L    // Mốc thời gian kết thúc hiệu ứng 2X XP Booster (0 = không kích hoạt)
)

/** Trừ 1 tim an toàn và tự khởi tạo mốc hồi tim nếu tim dưới mức tối đa nhưng mất mốc. */
fun UserProgress.withLostHeart(nowMillis: Long, minimumHearts: Int = 0): UserProgress {
    val nextHearts = maxOf(minOf(minimumHearts, hearts), hearts - 1)
    val nextLostTime = if (nextHearts < hearts && (hearts >= 10 || lastHeartLostTimeMillis <= 0L)) {
        nowMillis
    } else {
        lastHeartLostTimeMillis
    }
    return copy(hearts = nextHearts, lastHeartLostTimeMillis = nextLostTime)
}

/**
 * [LessonProgress] - Bảng lưu trạng thái hoàn thành của từng bài học.
 *
 * Mỗi bài học có 1 bản ghi riêng (Primary Key = lessonId).
 * Dùng để:
 * - Xác định bài nào đã hoàn thành → mở khóa bài tiếp theo trên HomeScreen.
 * - Lưu điểm cao nhất (best score) để hiển thị phần trăm hoàn thành.
 * - Phân biệt lần đầu làm vs luyện lại (ảnh hưởng đến XP nhận được).
 */
@Entity(tableName = "lesson_progress", primaryKeys = ["userId", "lessonId"])
data class LessonProgress(
    val lessonId: String,       // ID duy nhất của bài học (ví dụ: "py_ch1_l1")
    val completed: Boolean = false,          // Đã hoàn thành ít nhất 1 lần chưa?
    val lastScorePercent: Int = 0,           // Điểm cao nhất đạt được (0-100%)
    val userId: String = "guest_local",
    val unlockTime: Long = 0                 // Thời điểm hoàn thành (timestamp milliseconds)
)

/**
 * [MistakeEntity] - Bảng lưu các câu hỏi mà người dùng trả lời SAI.
 *
 * Khi trả lời sai trong LessonScreen, câu hỏi đó tự động được insert vào bảng này.
 * Người dùng có thể vào "Sổ lỗi" (MistakeBookScreen) để ôn tập lại.
 * Nếu trả lời đúng trong Sổ lỗi → câu hỏi bị xóa khỏi bảng + nhận +2 XP.
 *
 * Lưu ý:
 * - [optionsJson]: Các lựa chọn được lưu dạng chuỗi, phân tách bằng "||".
 *   Ví dụ: "print()||printf()||echo()||console.log()"
 * - [correctAnswerIdx]: Index (0-based) của đáp án đúng trong danh sách options.
 *   Nếu = -1 → câu hỏi dạng điền text (text input), không phải trắc nghiệm.
 */
@Entity(tableName = "mistakes", primaryKeys = ["userId", "questionId"])
data class MistakeEntity(
    val questionId: String,     // ID câu hỏi (duy nhất, trùng với Question.id)
    val chapterId: String,                   // ID chương chứa câu hỏi (dùng để lọc theo ngôn ngữ)
    val lessonId: String,                    // ID bài học chứa câu hỏi
    val lessonTitle: String,                 // Tiêu đề bài học (hiển thị trên UI Sổ lỗi)
    val questionText: String,                // Nội dung câu hỏi
    val codeSnippet: String,                 // Đoạn code mẫu kèm theo (có thể rỗng)
    val optionsJson: String,                 // Các đáp án, phân tách bằng "||"
    val correctAnswerIdx: Int,               // Chỉ số đáp án đúng (0-based), -1 = dạng điền text
    val explanation: String,                 // Giải thích đáp án đúng
    val userId: String = "guest_local",
    val timestampAdded: Long = System.currentTimeMillis() // Thời điểm câu hỏi bị ghi vào sổ lỗi
)

/**
 * Extension function kiểm tra câu hỏi trong Sổ lỗi có phải dạng điền text không.
 * Nếu [correctAnswerIdx] == -1 → dạng text input, người dùng phải gõ đáp án.
 */
fun MistakeEntity.isTextInput(): Boolean = this.correctAnswerIdx == -1 || this.optionsJson.isBlank()

/**
 * Extension function lấy đáp án đúng cho câu hỏi dạng điền text.
 * Đáp án đúng luôn là phần tử đầu tiên trong chuỗi optionsJson (trước dấu "||" đầu tiên).
 */
fun MistakeEntity.getCorrectTextAnswer(): String = this.optionsJson.split("||").firstOrNull() ?: ""

// ╔══════════════════════════════════════════════════════════════════════════╗
// ║                 PLAIN DATA CLASSES (Không lưu vào Room DB)              ║
// ║  (Dùng để biểu diễn cấu trúc bài học tĩnh, được hardcode trong code)  ║
// ╚══════════════════════════════════════════════════════════════════════════╝

/**
 * [Question] - Đại diện cho MỘT câu hỏi trong bài học.
 *
 * Có 2 loại câu hỏi:
 * 1. Trắc nghiệm (Multiple Choice): [correctAnswerIdx] >= 0, người dùng chọn 1 trong [options].
 * 2. Điền text (Text Input): [correctAnswerIdx] == -1, đáp án đúng nằm ở [options][0].
 *
 * Khi bắt đầu bài học, thứ tự câu hỏi và thứ tự đáp án đều được xáo trộn ngẫu nhiên
 * (shuffle) bởi AppViewModel.startLesson() để tăng tính thử thách.
 */
data class Question(
    val id: String,                          // ID duy nhất (ví dụ: "py_ch1_l1_q1")
    val questionText: String,                // Nội dung câu hỏi hiển thị cho người dùng
    val codeSnippet: String,                 // Đoạn code mẫu (hiển thị trong TerminalCodeBlock)
    val options: List<String>,               // Danh sách các lựa chọn (trắc nghiệm hoặc [0] = đáp án text)
    val correctAnswerIdx: Int,               // Chỉ số đáp án đúng (0-based), -1 = câu hỏi điền text
    val explanation: String                  // Giải thích tại sao đáp án đó đúng (hiển thị sau khi check)
)

/** Kiểm tra câu hỏi có phải dạng điền text không (correctAnswerIdx == -1 hoặc options rỗng) */
fun Question.isTextInput(): Boolean = this.correctAnswerIdx == -1 || this.options.isEmpty()

/** Lấy đáp án đúng cho câu hỏi dạng điền text (phần tử đầu tiên trong options) */
fun Question.getCorrectTextAnswer(): String = this.options.firstOrNull() ?: ""

/**
 * [Lesson] - Đại diện cho MỘT bài học trong chương.
 *
 * Mỗi bài học chứa danh sách câu hỏi [questions].
 * Bài học phải được hoàn thành tuần tự (bài trước xong mới mở bài sau).
 */
data class Lesson(
    val id: String,                          // ID duy nhất (ví dụ: "py_ch1_l1")
    val title: String,                       // Tên bài học hiển thị trên UI
    val description: String,                 // Mô tả ngắn gọn nội dung bài học
    val estimatedMinutes: Int = 5,           // Thời gian ước tính hoàn thành (phút)
    val questions: List<Question>            // Danh sách câu hỏi trong bài
)

/**
 * [Chapter] - Đại diện cho MỘT chương trong lộ trình học.
 *
 * Mỗi chương nhóm nhiều bài học liên quan theo chủ đề.
 * Ví dụ: Chapter "Biến & Kiểu dữ liệu" chứa các bài về int, float, string...
 */
data class Chapter(
    val id: String,                          // ID duy nhất (ví dụ: "py_ch1")
    val title: String,                       // Tên chương
    val subtitle: String,                    // Mô tả phụ (hiển thị dưới tên chương)
    val lessons: List<Lesson>                // Danh sách bài học thuộc chương
)

/**
 * [DailyQuest] - Đại diện cho MỘT nhiệm vụ hàng ngày.
 *
 * Hệ thống có 4 nhiệm vụ mặc định, được làm mới mỗi ngày:
 * 1. "Hoàn thành bài học" → Hoàn thành 2 bài học trong ngày → Thưởng +1 Tim
 * 2. "Luyện tập chính xác" → Trả lời đúng 10 câu hỏi bất kỳ → Thưởng +10 XP
 * 3. "Ôn tập Sổ lỗi" → Khắc phục 2 câu sai trong Sổ lỗi → Thưởng +5 XP
 * 4. "Bài học điểm tuyệt đối" → Đạt 100% độ chính xác ở 1 bài học → Thưởng +20 Kim cương
 *
 * Tiến độ được lưu trong SharedPreferences (không dùng Room cho phần này).
 */
data class DailyQuest(
    val id: Int,                             // ID nhiệm vụ (1, 2, hoặc 3)
    val title: String,                       // Tên nhiệm vụ
    val description: String,                 // Mô tả yêu cầu
    val target: Int,                         // Mục tiêu cần đạt (ví dụ: 2 bài học)
    var progress: Int = 0,                   // Tiến độ hiện tại
    var isClaimed: Boolean = false,          // Đã nhận thưởng chưa?
    val rewardType: String,                  // Loại phần thưởng: "XP" hoặc "HEART"
    val rewardAmount: Int                    // Số lượng phần thưởng
)

/**
 * [LeaderboardUser] - Đại diện cho một người dùng trên Bảng Xếp Hạng Toàn Cầu (Cloud Real-time Leaderboard).
 */
data class LeaderboardUser(
    val userId: String = "",
    val displayName: String = "Ẩn danh",
    val xp: Int = 0,
    val streak: Int = 0,
    val rank: Int = 0,
    val isCurrentUser: Boolean = false
)

/**
 * [UserCompetency] - Mô hình hóa 5 trục năng lực học tập cho Biểu đồ Radar Chart.
 */
data class UserCompetency(
    val syntaxScore: Float = 40f,          // Cú pháp cơ bản & Kiểu dữ liệu
    val conditionalsScore: Float = 30f,    // Cấu trúc rẽ nhánh & So sánh
    val loopsScore: Float = 25f,           // Vòng lặp for/while
    val dataStructuresScore: Float = 20f,  // Mảng & Danh sách
    val functionsScore: Float = 15f,       // Hàm & Thuật toán
    val overallLevel: String = "Tập sự",
    val strongestSkill: String = "Cú pháp cơ bản",
    val suggestion: String = "Hãy hoàn thành thêm các bài học để tăng cường toàn bộ kỹ năng!"
)

/**
 * [AiChatMessage] - Đại diện cho một lượt tin nhắn trong chuỗi hội thoại với Gia sư AI.
 * @param sender "AI" (phản hồi của Gia sư) hoặc "USER" (câu hỏi đào sâu của học viên)
 * @param content Nội dung tin nhắn
 * @param timestamp Thời điểm gửi
 */
data class AiChatMessage(
    val sender: String,
    val content: String,
    val sources: List<com.example.data.api.AiSourceDto> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

