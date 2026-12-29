package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "active_account")
data class ActiveAccount(@PrimaryKey val id: Int = 1, val userId: String)

@Entity(tableName="confirmed_users")
data class ConfirmedUser(@PrimaryKey val userId:String,val stateRevision:Long,val payload:String)

@Entity(tableName = "pending_actions", indices = [Index(value = ["userId", "sequence"])])
data class PendingAction(
    @PrimaryKey val eventId: String,
    val userId: String,
    val kind: String,
    val payload: String,
    val occurredAt: String,
    val sequence: Long,
    val optimisticDelta: String,
    val error: String = ""
)

@Dao
interface SyncDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE)
    suspend fun confirm(user:ConfirmedUser)
    @Query("SELECT * FROM confirmed_users WHERE userId=:userId")
    suspend fun confirmed(userId:String):ConfirmedUser?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun selectAccount(account: ActiveAccount)
    @Query("SELECT userId FROM active_account WHERE id=1")
    suspend fun activeUserId(): String?
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun enqueue(action: PendingAction)
    @Query("SELECT * FROM pending_actions WHERE userId=:userId ORDER BY sequence,rowid")
    suspend fun pending(userId: String): List<PendingAction>
    @Query("SELECT * FROM pending_actions WHERE userId=(SELECT userId FROM active_account WHERE id=1) ORDER BY sequence,rowid")
    fun pendingFlow(): Flow<List<PendingAction>>
    @Query("DELETE FROM pending_actions WHERE eventId=:eventId AND userId=:userId")
    suspend fun acknowledge(eventId: String, userId: String)
    @Query("UPDATE pending_actions SET error=:error WHERE eventId=:eventId AND userId=:userId")
    suspend fun reject(eventId: String, userId: String, error: String)
    @Query("SELECT * FROM user_progress WHERE userId=:userId AND id=1")
    suspend fun progress(userId: String): UserProgress?
    @Query("SELECT * FROM lesson_progress WHERE userId=:userId")
    suspend fun lessons(userId: String): List<LessonProgress>
    @Query("DELETE FROM lesson_progress WHERE userId=:userId")
    suspend fun clearLessons(userId: String)
    @Query("DELETE FROM mistakes WHERE userId=:userId")
    suspend fun clearMistakes(userId: String)
}
