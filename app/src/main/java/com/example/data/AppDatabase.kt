package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
        UserProgress::class,    // Bảng tiến độ người dùng (XP, gems, hearts, streak...)
        LessonProgress::class,  // Bảng trạng thái bài học (đã hoàn thành, điểm...)
        MistakeEntity::class    // Bảng sổ lỗi (câu hỏi trả lời sai)
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Các DAO để truy cập từng bảng trong database
    abstract fun userProgressDao(): UserProgressDao     // DAO cho bảng user_progress
    abstract fun lessonProgressDao(): LessonProgressDao // DAO cho bảng lesson_progress
    abstract fun mistakeDao(): MistakeDao               // DAO cho bảng mistakes

    companion object {
        /**
         * Migration từ Version 1 lên Version 2:
         * Thêm cột `gems` (Kim cương/Cyber Gems) vào bảng `user_progress` với giá trị mặc định là 100.
         * Đảm bảo không làm mất dữ liệu XP, Hearts và Streak cũ của người học.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_progress ADD COLUMN gems INTEGER NOT NULL DEFAULT 100")
            }
        }

        /**
         * @Volatile: Đảm bảo giá trị của INSTANCE luôn được đọc từ bộ nhớ chính (main memory),
         * không bị cache lại trong từng thread riêng.
         */
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Lấy instance duy nhất của database.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "codelingo_database"
                )
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

