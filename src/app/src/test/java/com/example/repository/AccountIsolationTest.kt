package com.example.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.data.repository.ProgressSyncRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class AccountIsolationTest {
    @Test fun queueSurvivesDatabaseReopen_andDuplicateEnqueueRollsBackBalance() = runTest {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val name="queue_test_${System.nanoTime()}"
        var db=Room.databaseBuilder(context,AppDatabase::class.java,name).allowMainThreadQueries().build()
        try {
            val repo=ProgressSyncRepository(context,db,schedule={})
            repo.selectAccount("A")
            val event=repo.record("purchase",org.json.JSONObject().put("productId","heart"),"A") { it.copy(gems=85) }
            val duplicate=runCatching { repo.record("purchase",org.json.JSONObject().put("productId","heart"),"A",eventId=event) { it.copy(gems=70) } }
            assertTrue(duplicate.isFailure)
            assertEquals(85,db.syncDao().progress("A")!!.gems)
            db.close()
            db=Room.databaseBuilder(context,AppDatabase::class.java,name).allowMainThreadQueries().build()
            assertEquals(event,db.syncDao().pending("A").single().eventId)
            assertEquals(85,db.syncDao().progress("A")!!.gems)
        } finally { db.close();context.deleteDatabase(name) }
    }

    @Test fun switchingAccounts_preservesProgressAndQueue() = runTest {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).allowMainThreadQueries().build()
        try {
            db.syncDao().selectAccount(ActiveAccount(userId="A"))
            db.userProgressDao().saveUserProgress(UserProgress(userId="A",gems=85))
            db.lessonProgressDao().saveLessonProgress(LessonProgress("l1",true,100,userId="A"))
            db.syncDao().enqueue(PendingAction("e1","A","purchase","{}","2026-10-06T00:00:00.000Z",1,"{}"))
            db.syncDao().selectAccount(ActiveAccount(userId="B"))
            assertNull(db.userProgressDao().getUserProgressDirect())
            assertTrue(db.lessonProgressDao().getAllLessonProgressDirect().isEmpty())
            assertTrue(db.syncDao().pending("B").isEmpty())
            db.userProgressDao().saveUserProgress(UserProgress(userId="B",gems=20))
            db.syncDao().selectAccount(ActiveAccount(userId="A"))
            assertEquals(85,db.userProgressDao().getUserProgressDirect()?.gems)
            assertEquals(1,db.lessonProgressDao().getAllLessonProgressDirect().size)
            assertEquals(1,db.syncDao().pending("A").size)
        } finally { db.close() }
    }
}
