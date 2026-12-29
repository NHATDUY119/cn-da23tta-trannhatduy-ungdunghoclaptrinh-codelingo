package com.example.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Chuyển dữ liệu v5 sang tài khoản đang sở hữu; không xóa tiến độ khi đổi phiên. */
class AccountMigration(private val legacyOwner: String) : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val schemas = listOf(
            Triple("user_progress", "id INTEGER NOT NULL, xp INTEGER NOT NULL, gems INTEGER NOT NULL, hearts INTEGER NOT NULL, lastHeartLostTimeMillis INTEGER NOT NULL, currentLanguage TEXT NOT NULL, streak INTEGER NOT NULL, lastActiveDate TEXT NOT NULL, streakFreezeCount INTEGER NOT NULL, doubleXpEndTimeMillis INTEGER NOT NULL", "id"),
            Triple("lesson_progress", "lessonId TEXT NOT NULL, completed INTEGER NOT NULL, lastScorePercent INTEGER NOT NULL, unlockTime INTEGER NOT NULL", "lessonId"),
            Triple("mistakes", "questionId TEXT NOT NULL, chapterId TEXT NOT NULL, lessonId TEXT NOT NULL, lessonTitle TEXT NOT NULL, questionText TEXT NOT NULL, codeSnippet TEXT NOT NULL, optionsJson TEXT NOT NULL, correctAnswerIdx INTEGER NOT NULL, explanation TEXT NOT NULL, timestampAdded INTEGER NOT NULL", "questionId")
        )
        schemas.forEach { (name, columns, key) ->
            db.execSQL("CREATE TABLE ${name}_new ($columns, userId TEXT NOT NULL, PRIMARY KEY(userId,$key))")
            val names = columns.split(", ").joinToString(",") { it.substringBefore(" ") }
            db.execSQL("INSERT INTO ${name}_new ($names,userId) SELECT $names, ? FROM $name", arrayOf(legacyOwner))
            db.execSQL("DROP TABLE $name")
            db.execSQL("ALTER TABLE ${name}_new RENAME TO $name")
        }
        db.execSQL("CREATE TABLE active_account (id INTEGER NOT NULL PRIMARY KEY, userId TEXT NOT NULL)")
        db.execSQL("INSERT INTO active_account VALUES(1,?)", arrayOf(legacyOwner))
        db.execSQL("CREATE TABLE pending_actions (eventId TEXT NOT NULL PRIMARY KEY, userId TEXT NOT NULL, kind TEXT NOT NULL, payload TEXT NOT NULL, occurredAt TEXT NOT NULL, sequence INTEGER NOT NULL, optimisticDelta TEXT NOT NULL, error TEXT NOT NULL)")
        db.execSQL("CREATE INDEX index_pending_actions_userId_sequence ON pending_actions(userId,sequence)")
        // Chuẩn hóa schema của ai_notes sau các migration cũ có DEFAULT khác nhau.
        db.execSQL("CREATE TABLE ai_notes_new (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,userId TEXT NOT NULL,questionText TEXT NOT NULL,codeSnippet TEXT NOT NULL,language TEXT NOT NULL,explanation TEXT NOT NULL,timestamp INTEGER NOT NULL)")
        db.execSQL("INSERT INTO ai_notes_new SELECT id,userId,questionText,codeSnippet,language,explanation,timestamp FROM ai_notes")
        db.execSQL("DROP TABLE ai_notes")
        db.execSQL("ALTER TABLE ai_notes_new RENAME TO ai_notes")
    }
}
