package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// ============================================================================
// FILE: Dao.kt
// MÔ TẢ: Định nghĩa các DAO (Data Access Object) cho Room Database.
//
// DAO là interface chứa các phương thức truy vấn cơ sở dữ liệu.
// Room tự động sinh code triển khai (implementation) tại thời điểm biên dịch.
//
// HAI KIỂU TRẢ VỀ DỮ LIỆU:
//   1. Flow<T>   → Luồng dữ liệu phản ứng (Reactive Stream).
//                   Tự động phát lại (emit) giá trị mới mỗi khi dữ liệu trong DB thay đổi.
//                   Dùng cho UI cần cập nhật realtime (ví dụ: hiển thị XP trên Header).
//
//   2. suspend fun → Hàm treo (Coroutine), chỉ chạy 1 lần rồi trả kết quả.
//                     Dùng cho các thao tác đọc/ghi nhanh trong ViewModel.
// ============================================================================

// ────────────────────────────────────────────────────────────────────────────
// DAO cho bảng [user_progress] - Quản lý tiến độ tổng thể của người dùng
// ────────────────────────────────────────────────────────────────────────────
@Dao
interface UserProgressDao {

    /**
     * Lấy tiến độ người dùng dưới dạng Flow (luồng phản ứng).
     * → UI (Compose) sẽ tự động recompose mỗi khi dữ liệu thay đổi.
     * → Dùng cho Header bar (hiển thị XP, Hearts, Streak realtime).
     */
    @Query("SELECT * FROM user_progress WHERE id = 1 AND userId=(SELECT userId FROM active_account WHERE id=1) LIMIT 1")
    fun getUserProgressFlow(): Flow<UserProgress?>

    /**
     * Lấy tiến độ người dùng 1 lần (snapshot tại thời điểm gọi).
     * → Dùng trong các hàm xử lý logic (checkAnswer, buyHeart...) cần đọc nhanh
     *   rồi tính toán và ghi lại ngay lập tức.
     */
    @Query("SELECT * FROM user_progress WHERE id = 1 AND userId=(SELECT userId FROM active_account WHERE id=1) LIMIT 1")
    suspend fun getUserProgressDirect(): UserProgress?

    /**
     * Lưu/Cập nhật tiến độ người dùng.
     * OnConflictStrategy.REPLACE: Nếu đã tồn tại bản ghi có cùng Primary Key (id=1),
     * sẽ GHI ĐÈ (replace) toàn bộ dữ liệu thay vì báo lỗi.
     * → Vì bảng chỉ có 1 dòng (Singleton), nên mỗi lần gọi = cập nhật.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProgress(progress: UserProgress)
}

// ────────────────────────────────────────────────────────────────────────────
// DAO cho bảng [lesson_progress] - Quản lý trạng thái từng bài học
// ────────────────────────────────────────────────────────────────────────────
@Dao
interface LessonProgressDao {

    /**
     * Lấy danh sách tiến độ TẤT CẢ bài học dưới dạng Flow.
     * → HomeScreen dùng để tính toán bài nào đã hoàn thành,
     *   bài nào được mở khóa, và hiển thị % điểm trên mỗi nút bài học.
     */
    @Query("SELECT * FROM lesson_progress WHERE userId=(SELECT userId FROM active_account WHERE id=1)")
    fun getAllLessonProgressFlow(): Flow<List<LessonProgress>>

    /** Lấy danh sách tiến độ bài học trực tiếp (dùng cho đồng bộ Cloud). */
    @Query("SELECT * FROM lesson_progress WHERE userId=(SELECT userId FROM active_account WHERE id=1)")
    suspend fun getAllLessonProgressDirect(): List<LessonProgress>

    /**
     * Lưu/Cập nhật trạng thái hoàn thành của 1 bài học.
     * REPLACE: Nếu bài đã có bản ghi → ghi đè (cập nhật điểm mới).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLessonProgress(progress: LessonProgress)

    /** Lưu danh sách tiến độ bài học sau khi kéo từ Cloud về. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAllLessonProgress(progressList: List<LessonProgress>)

    /** Xóa toàn bộ tiến độ bài học (dùng khi reset dữ liệu). */
    @Query("DELETE FROM lesson_progress WHERE userId=(SELECT userId FROM active_account WHERE id=1)")
    suspend fun clearLessonProgress()
}

// ────────────────────────────────────────────────────────────────────────────
// DAO cho bảng [mistakes] - Quản lý "Sổ lỗi" (câu hỏi trả lời sai)
// ────────────────────────────────────────────────────────────────────────────
@Dao
interface MistakeDao {

    /**
     * Lấy tất cả câu hỏi sai dưới dạng Flow, sắp xếp theo thời gian mới nhất.
     * → MistakeBookScreen dùng để hiển thị danh sách lỗi sai cần ôn tập.
     * → Navigation dùng để hiển thị badge "có lỗi chưa sửa" trên BottomNav.
     */
    @Query("SELECT * FROM mistakes WHERE userId=(SELECT userId FROM active_account WHERE id=1) ORDER BY timestampAdded DESC, questionId ASC")
    fun getAllMistakesFlow(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE userId=(SELECT userId FROM active_account WHERE id=1) ORDER BY timestampAdded DESC, questionId ASC")
    suspend fun getAllMistakesDirect(): List<MistakeEntity>

    /**
     * Thêm 1 câu hỏi sai vào Sổ lỗi.
     * REPLACE: Nếu questionId đã tồn tại → ghi đè (tránh trùng lặp).
     * → Được gọi tự động khi người dùng trả lời sai trong LessonScreen.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity)

    /** Thêm danh sách câu hỏi sai sau khi kéo từ Cloud về. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMistakes(mistakes: List<MistakeEntity>)

    /**
     * Xóa 1 câu hỏi khỏi Sổ lỗi (khi người dùng trả lời đúng trong MistakeBookScreen).
     * → Xóa theo questionId cụ thể, không ảnh hưởng các câu khác.
     */
    @Query("DELETE FROM mistakes WHERE questionId = :questionId AND userId=(SELECT userId FROM active_account WHERE id=1)")
    suspend fun deleteMistake(questionId: String)

    @Query("DELETE FROM mistakes WHERE questionId=:questionId AND userId=:userId")
    suspend fun deleteMistakeForUser(questionId:String,userId:String)

    /** Xóa toàn bộ Sổ lỗi (dùng khi reset dữ liệu). */
    @Query("DELETE FROM mistakes WHERE userId=(SELECT userId FROM active_account WHERE id=1)")
    suspend fun clearAllMistakes()
}

// ────────────────────────────────────────────────────────────────────────────
// DAO cho bảng [ai_notes] - Quản lý cẩm nang bí kíp do Gia sư AI giải thích
// ────────────────────────────────────────────────────────────────────────────
@Dao
interface AiNoteDao {

    @Query("SELECT * FROM ai_notes WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAiNotesFlowByUserId(userId: String): Flow<List<AiNoteEntity>>

    @Query("SELECT * FROM ai_notes ORDER BY timestamp DESC")
    fun getAllAiNotesFlow(): Flow<List<AiNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiNote(note: AiNoteEntity)

    @Query("DELETE FROM ai_notes WHERE id = :noteId")
    suspend fun deleteAiNote(noteId: Long)

    @Query("DELETE FROM ai_notes WHERE userId = :userId")
    suspend fun clearAiNotesByUser(userId: String)

    @Query("DELETE FROM ai_notes")
    suspend fun clearAllAiNotes()
}
