package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// ============================================================================
// FILE: AppDatabase.kt
// MÔ TẢ: Cấu hình và khởi tạo Room Database cho ứng dụng CodeLingo.
//
// THIẾT KẾ:
//   - Sử dụng mẫu Singleton Pattern để đảm bảo chỉ có DUY NHẤT 1 instance
//     database trong toàn bộ vòng đời ứng dụng, tránh lãng phí tài nguyên.
//   - Database gồm 3 bảng (entities): UserProgress, LessonProgress, MistakeEntity.
//   - Mỗi bảng được truy cập thông qua một DAO (Data Access Object) riêng.
//
// LUỒNG DỮ LIỆU:
//   AppViewModel → gọi DAO → DAO thực thi SQL trên Database → trả kết quả
// ============================================================================

/**
 * [AppDatabase] - Lớp trừu tượng đại diện cho cơ sở dữ liệu Room.
 *
 * @Database annotation khai báo:
 * - [entities]: Danh sách các Entity (bảng) trong database.
 * - [version]: Phiên bản schema. Khi thay đổi cấu trúc bảng, cần tăng version.
 * - [exportSchema]: false = không xuất file JSON schema (tiết kiệm dung lượng build).
 */
@Database(
    entities = [
        UserProgress::class,    // Bảng tiến độ người dùng (XP, hearts, streak...)
        LessonProgress::class,  // Bảng trạng thái bài học (đã hoàn thành, điểm...)
        MistakeEntity::class    // Bảng sổ lỗi (câu hỏi trả lời sai)
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Các DAO để truy cập từng bảng trong database
    abstract fun userProgressDao(): UserProgressDao     // DAO cho bảng user_progress
    abstract fun lessonProgressDao(): LessonProgressDao // DAO cho bảng lesson_progress
    abstract fun mistakeDao(): MistakeDao               // DAO cho bảng mistakes

    companion object {
        /**
         * @Volatile: Đảm bảo giá trị của INSTANCE luôn được đọc từ bộ nhớ chính (main memory),
         * không bị cache lại trong từng thread riêng.
         * Điều này rất quan trọng trong môi trường đa luồng (multi-threaded) vì Room Database
         * thường được truy cập từ nhiều Coroutine chạy song song.
         */
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Lấy instance duy nhất của database.
         *
         * Sử dụng kỹ thuật Double-Checked Locking:
         * 1. Kiểm tra INSTANCE == null (ngoài synchronized) → nhanh vì không cần khóa.
         * 2. Nếu null → vào synchronized block → kiểm tra lại → tạo mới.
         *
         * [fallbackToDestructiveMigration]: Khi version database thay đổi mà không có
         * Migration Strategy cụ thể, Room sẽ XÓA SẠCH dữ liệu cũ và tạo lại bảng mới.
         * → Phù hợp cho giai đoạn phát triển, nhưng cần cẩn thận khi lên production.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,  // Dùng applicationContext để tránh memory leak
                    AppDatabase::class.java,
                    "codelingo_database"          // Tên file database SQLite trên thiết bị
                )
                .fallbackToDestructiveMigration() // Xóa sạch DB khi thay đổi version (không migrate)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

