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
        MistakeEntity::class,   // Bảng sổ lỗi (câu hỏi trả lời sai)
        ActiveAccount::class, PendingAction::class, ConfirmedUser::class,
        AiNoteEntity::class,    // Bảng bí kíp cẩm nang do Gia sư AI giải thích
        GameCatalogEntity::class, // Bảng ngân hàng câu hỏi game OTA
        GameSessionEntity::class  // Bảng lịch sử ván chơi game
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Các DAO để truy cập từng bảng trong database
    abstract fun syncDao(): SyncDao
    abstract fun userProgressDao(): UserProgressDao     // DAO cho bảng user_progress
    abstract fun lessonProgressDao(): LessonProgressDao // DAO cho bảng lesson_progress
    abstract fun mistakeDao(): MistakeDao               // DAO cho bảng mistakes
    abstract fun aiNoteDao(): AiNoteDao                 // DAO cho bảng ai_notes
    abstract fun gameDao(): GameDao                     // DAO cho minigame OTA & sessions

    companion object {
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `game_catalogs` (" +
                    "`gameType` TEXT NOT NULL, " +
                    "`language` TEXT NOT NULL, " +
                    "`revision` INTEGER NOT NULL, " +
                    "`payloadJson` TEXT NOT NULL, " +
                    "`updatedAt` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`gameType`, `language`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `game_sessions` (" +
                    "`id` TEXT NOT NULL, " +
                    "`userId` TEXT NOT NULL, " +
                    "`gameType` TEXT NOT NULL, " +
                    "`language` TEXT NOT NULL, " +
                    "`score` INTEGER NOT NULL, " +
                    "`correctCount` INTEGER NOT NULL, " +
                    "`wrongCount` INTEGER NOT NULL, " +
                    "`bestStreak` INTEGER NOT NULL, " +
                    "`endReason` TEXT NOT NULL, " +
                    "`tierRank` INTEGER NOT NULL, " +
                    "`commandsJson` TEXT NOT NULL, " +
                    "`createdAt` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`id`))"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_game_sessions_userId_createdAt` ON `game_sessions` (`userId`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_game_sessions_gameType_language_score` ON `game_sessions` (`gameType`, `language`, `score`)")
            }
        }
        val MIGRATION_6_7=object:Migration(6,7) {
            override fun migrate(db:SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE confirmed_users(userId TEXT NOT NULL PRIMARY KEY,stateRevision INTEGER NOT NULL,payload TEXT NOT NULL)")
            }
        }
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
         * Migration từ Version 2 lên Version 3:
         * Bổ sung tính năng Gamification nâng cao:
         * - `streakFreezeCount`: Số lượt Đóng Băng Chuỗi Ngày (mặc định 0).
         * - `doubleXpEndTimeMillis`: Timestamp kết thúc 2X XP Booster (mặc định 0L).
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_progress ADD COLUMN streakFreezeCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_progress ADD COLUMN doubleXpEndTimeMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * Migration từ Version 3 lên Version 4:
         * Thêm bảng `ai_notes` để lưu trữ cẩm nang bí kíp do Gia sư AI giải thích
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS ai_notes (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "questionText TEXT NOT NULL, " +
                    "codeSnippet TEXT NOT NULL, " +
                    "language TEXT NOT NULL, " +
                    "explanation TEXT NOT NULL, " +
                    "timestamp INTEGER NOT NULL)"
                )
            }
        }

        /**
         * Migration từ Version 4 lên Version 5:
         * Thêm cột `userId` vào bảng `ai_notes` để cô lập danh sách bí kíp AI theo từng tài khoản
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ai_notes ADD COLUMN userId TEXT NOT NULL DEFAULT 'guest_local'")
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
                val legacyOwner = context.getSharedPreferences("auth_session_prefs", Context.MODE_PRIVATE)
                    .getString("user_uid", null) ?: "legacy_unassigned"
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "codelingo_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, AccountMigration(legacyOwner), MIGRATION_6_7, MIGRATION_7_8)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("INSERT INTO active_account VALUES(1,?)", arrayOf(legacyOwner))
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
