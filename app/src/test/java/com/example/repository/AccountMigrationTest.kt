package com.example.repository

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class AccountMigrationTest {
    @Test fun allLegacyVersions_preserveDataAndValidateRoomSchema() = runTest {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val migrations=listOf(AppDatabase.MIGRATION_1_2,AppDatabase.MIGRATION_2_3,AppDatabase.MIGRATION_3_4,AppDatabase.MIGRATION_4_5)
        for(version in 1..6) {
            val name="migration_test_${version}_${System.nanoTime()}"
            val helper=FrameworkSQLiteOpenHelperFactory().create(SupportSQLiteOpenHelper.Configuration.builder(context).name(name)
                .callback(object:SupportSQLiteOpenHelper.Callback(version) {
                    override fun onCreate(db:SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE user_progress(id INTEGER NOT NULL PRIMARY KEY,xp INTEGER NOT NULL,hearts INTEGER NOT NULL,lastHeartLostTimeMillis INTEGER NOT NULL,currentLanguage TEXT NOT NULL,streak INTEGER NOT NULL,lastActiveDate TEXT NOT NULL)")
                        db.execSQL("CREATE TABLE lesson_progress(lessonId TEXT NOT NULL PRIMARY KEY,completed INTEGER NOT NULL,lastScorePercent INTEGER NOT NULL,unlockTime INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE mistakes(questionId TEXT NOT NULL PRIMARY KEY,chapterId TEXT NOT NULL,lessonId TEXT NOT NULL,lessonTitle TEXT NOT NULL,questionText TEXT NOT NULL,codeSnippet TEXT NOT NULL,optionsJson TEXT NOT NULL,correctAnswerIdx INTEGER NOT NULL,explanation TEXT NOT NULL,timestampAdded INTEGER NOT NULL)")
                        db.execSQL("INSERT INTO user_progress VALUES(1,245,7,123456789,'C',4,'2026-10-05')")
                        db.execSQL("INSERT INTO lesson_progress VALUES('l1',1,0,987654321)")
                        db.execSQL("INSERT INTO mistakes VALUES('q1','ch1','l1','Bài 1','Câu 1','','a||b',1,'Giải thích',13579)")
                        migrations.filter { it.endVersion<=version }.forEach { it.migrate(db) }
                        if(version>=2)db.execSQL("UPDATE user_progress SET gems=85")
                        if(version>=3)db.execSQL("UPDATE user_progress SET streakFreezeCount=1,doubleXpEndTimeMillis=24680")
                        if(version>=4)db.execSQL("INSERT INTO ai_notes(questionText,codeSnippet,language,explanation,timestamp) VALUES('Câu AI','','C','Giải thích AI',45678)")
                        if(version==6)AccountMigration("owner_A").migrate(db)
                    }
                    override fun onUpgrade(db:SupportSQLiteDatabase,oldVersion:Int,newVersion:Int)=error("Không nâng cấp fixture tại đây")
                }).build())
            helper.writableDatabase
            helper.close()
            val db=Room.databaseBuilder(context,AppDatabase::class.java,name).allowMainThreadQueries()
                .addMigrations(*migrations.toTypedArray(),AccountMigration("owner_A"),AppDatabase.MIGRATION_6_7,AppDatabase.MIGRATION_7_8).build()
            try {
                val progress=db.userProgressDao().getUserProgressDirect()!!
                assertEquals("owner_A",progress.userId)
                assertEquals(245,progress.xp)
                assertEquals(if(version>=2)85 else 100,progress.gems)
                assertEquals(123456789L,progress.lastHeartLostTimeMillis)
                assertEquals(if(version>=3)1 else 0,progress.streakFreezeCount)
                assertEquals(0,db.lessonProgressDao().getAllLessonProgressDirect().single().lastScorePercent)
                assertEquals(13579L,db.mistakeDao().getAllMistakesDirect().single().timestampAdded)
                assertTrue(db.syncDao().pending("owner_A").isEmpty())
                val cursor=db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM ai_notes")
                cursor.use { assertTrue(it.moveToFirst());assertEquals(if(version>=4)1 else 0,it.getInt(0)) }
            } finally { db.close();context.deleteDatabase(name) }
        }
    }
}
