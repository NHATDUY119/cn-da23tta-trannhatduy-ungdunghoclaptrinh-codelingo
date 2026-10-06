package com.example.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.data.api.*
import com.example.data.repository.*
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Response
import java.lang.reflect.Proxy

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class ProgressSyncTest {
    private fun api(handler:(String,Array<out Any?>)->Any):ApiService = Proxy.newProxyInstance(
        ApiService::class.java.classLoader,arrayOf(ApiService::class.java)
    ) { _,method,args -> handler(method.name,args ?: emptyArray()) } as ApiService

    @Test fun lostResponse_keepsQueue_thenRetriesSameEventWithoutDoubleReward() = runTest {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).allowMainThreadQueries().build()
        context.getSharedPreferences("auth_session_prefs",Context.MODE_PRIVATE).edit().putString("user_uid","A").commit()
        ApiClient.setAuthToken(context,"token_A")
        var serverGems=100
        val applied=mutableSetOf<String>()
        val received=mutableListOf<String>()
        var dropResponse=true
        val fake=api { method,args ->
            when(method) {
                "submitEvent" -> {
                    val event=args[0] as ProgressEventRequest
                    received.add(event.eventId)
                    if(applied.add(event.eventId))serverGems-=15
                    if(dropResponse){dropResponse=false;throw java.io.IOException("Mất phản hồi")}
                    Response.success(ProgressEventResponse(true,UserDto(id="A",gems=serverGems)))
                }
                "getProgressSummary" -> Response.success(ProgressSummaryResponse(true,UserDto(id="A",gems=serverGems),quests=QuestActivityDto("2026-10-06",lessons=2,claimed=listOf(1))))
                "getMistakes" -> Response.success(MistakesResponse(true))
                else -> error("Không được gọi $method")
            }
        }
        try {
            val repo=ProgressSyncRepository(context,db,{fake},{})
            repo.selectAccount("A")
            val id=repo.record("purchase",JSONObject().put("productId","heart"),"A") { it.copy(gems=it.gems-15) }
            assertEquals(85,db.syncDao().progress("A")!!.gems)
            assertTrue(repo.sync("A").isFailure)
            assertEquals(id,db.syncDao().pending("A").single().eventId)
            assertTrue(repo.sync("A").isSuccess)
            assertEquals(listOf(id,id),received)
            assertEquals(85,serverGems)
            assertEquals(85,db.syncDao().progress("A")!!.gems)
            assertTrue(db.syncDao().pending("A").isEmpty())
            assertTrue(context.getSharedPreferences("codelingo_prefs",Context.MODE_PRIVATE).getBoolean("A_quest_1_claimed",false))
            repo.selectAccount("B")
            assertTrue(repo.sync("A").isFailure)
            assertEquals(2,received.size)
        } finally { db.close() }
    }

    @Test fun oldRetryResponse_doesNotLowerConfirmedRevisionWhenSummaryFails() = runTest {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).allowMainThreadQueries().build()
        context.getSharedPreferences("auth_session_prefs",Context.MODE_PRIVATE).edit().putString("user_uid","A").commit()
        ApiClient.setAuthToken(context,"token_A")
        var old=false
        val fake=api { method,_ -> when(method) {
            "submitEvent" -> Response.success(ProgressEventResponse(true,UserDto(id="A",gems=100,stateRevision=1)))
            "getProgressSummary" -> if(old)throw java.io.IOException("Mất mạng") else Response.success(ProgressSummaryResponse(true,UserDto(id="A",gems=85,stateRevision=2)))
            "getMistakes" -> Response.success(MistakesResponse(true))
            else -> error(method)
        } }
        try {
            val repo=ProgressSyncRepository(context,db,{fake},{})
            repo.selectAccount("A")
            assertTrue(repo.sync("A").isSuccess)
            repo.record("language",JSONObject().put("language","C"),"A")
            old=true
            assertTrue(repo.sync("A").isFailure)
            assertEquals(85,db.syncDao().progress("A")!!.gems)
            assertEquals(2L,db.syncDao().confirmed("A")!!.stateRevision)
            assertTrue(db.syncDao().pending("A").isEmpty())
        }finally { db.close() }
    }
    @Test fun rejectedPurchase_rollsBackProjection_andSurvivesUntilReviewed() = runTest {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).allowMainThreadQueries().build()
        context.getSharedPreferences("auth_session_prefs",Context.MODE_PRIVATE).edit().putString("user_uid","A").commit()
        ApiClient.setAuthToken(context,"token_A")
        val fake=api { method,_ -> when(method) {
            "submitEvent" -> Response.error<ProgressEventResponse>(409,"{\"error\":\"Không đủ Gems\"}".toResponseBody())
            "getProgressSummary" -> Response.success(ProgressSummaryResponse(true,UserDto(id="A",gems=5,hearts=7)))
            "getMistakes" -> Response.success(MistakesResponse(true))
            else -> error(method)
        } }
        try {
            val repo=ProgressSyncRepository(context,db,{fake},{})
            repo.selectAccount("A")
            repo.record("purchase",JSONObject().put("productId","heart"),"A") { it.copy(gems=85,hearts=8) }
            assertTrue(repo.sync("A").isFailure)
            assertEquals(5,db.syncDao().progress("A")!!.gems)
            assertEquals(7,db.syncDao().progress("A")!!.hearts)
            assertEquals("Không đủ Gems",db.syncDao().pending("A").single().error)
            repo.discardRejected("A")
            assertTrue(db.syncDao().pending("A").isEmpty())
        } finally { db.close() }
    }
}
