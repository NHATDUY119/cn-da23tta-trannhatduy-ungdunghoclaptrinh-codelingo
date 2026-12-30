package com.example.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.data.*
import com.example.data.api.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/** Dùng chung giữa đổi phiên, thao tác cục bộ và đồng bộ; request gắn token của đúng phiên. */
object SessionTransactions { val mutex = Mutex() }

class SessionExpiredException : IllegalStateException("Phiên không hợp lệ. Vui lòng đăng nhập lại.")

class ProgressSyncRepository(private val context: Context, private val database: AppDatabase = AppDatabase.getDatabase(context),
    private val apiProvider: (String) -> ApiService = { ApiClient.getServiceForToken(context,it) },
    private val schedule: (Context) -> Unit = SyncWorker::schedule,
    private val mutex: Mutex = SessionTransactions.mutex) {
    val pendingFlow = database.syncDao().pendingFlow()
    private val chestRewardsByEvent = mutableMapOf<String, com.example.domain.ChestReward>()
    fun takeChestReward(eventId: String): com.example.domain.ChestReward? = synchronized(chestRewardsByEvent) {
        chestRewardsByEvent.remove(eventId)
    }
    private val userAdapter=com.squareup.moshi.Moshi.Builder().addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory()).build().adapter(UserDto::class.java)
    suspend fun hasAccount(userId:String)=database.syncDao().progress(userId)!=null
    suspend fun snapshot(userId:String):Pair<UserProgress,List<LessonProgress>>? = mutex.withLock {
        database.withTransaction { database.syncDao().progress(userId)?.let { it to database.syncDao().lessons(userId) } }
    }
    private fun format() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
    private fun millis(value: String?): Long = value?.let { runCatching { format().parse(it)?.time }.getOrNull() } ?: 0L
    private fun dto(user: UserDto) = UserProgress(userId = user.id, xp = user.xp, gems = user.gems, hearts = user.hearts,
        streak = user.streak, currentLanguage = user.currentLanguage, lastActiveDate = user.lastActiveDate?.take(10) ?: "",
        streakFreezeCount = user.streakFreezeCount, doubleXpEndTimeMillis = millis(user.doubleXpEndAt), lastHeartLostTimeMillis = millis(user.lastHeartLostAt))

    // Retry có thể trả snapshot của giao dịch cũ. Không lùi trạng thái đã xác nhận.
    private suspend fun confirmedBase(user:UserDto):UserProgress {
        val previous=database.syncDao().confirmed(user.id)
        if(previous!=null && previous.stateRevision>user.stateRevision) {
            return dto(userAdapter.fromJson(previous.payload) ?: error("Không đọc được trạng thái đã xác nhận."))
        }
        database.syncDao().confirm(ConfirmedUser(user.id,user.stateRevision,userAdapter.toJson(user)))
        return dto(user)
    }

    suspend fun selectAccount(userId: String, initial: UserDto? = null) = mutex.withLock {
        database.withTransaction {
            database.syncDao().selectAccount(ActiveAccount(userId = userId))
            if (database.syncDao().progress(userId) == null) database.userProgressDao().saveUserProgress(initial?.let(::dto) ?: UserProgress(userId = userId))
        }
    }

    suspend fun record(kind: String, payload: JSONObject, owner: String? = null,
                       lesson: LessonProgress? = null, mistake: MistakeEntity? = null,
                       resolvedQuestionId: String? = null,
                       eventId: String = UUID.randomUUID().toString(),
                       scheduleSync: Boolean = true,
                       transform: (UserProgress) -> UserProgress = { it }): String = mutex.withLock {
        val userId = owner ?: database.syncDao().activeUserId() ?: error("Chưa chọn tài khoản.")
        check(database.syncDao().activeUserId() == userId) { "Phiên làm việc đã thay đổi." }
        database.withTransaction {
            val before = database.syncDao().progress(userId) ?: UserProgress(userId = userId)
            val after = transform(before).copy(userId = userId)
            database.userProgressDao().saveUserProgress(after)
            lesson?.let { database.lessonProgressDao().saveLessonProgress(it.copy(userId = userId)) }
            mistake?.let { database.mistakeDao().insertMistake(it.copy(userId = userId)) }
            if (!userId.startsWith("guest_") && userId != "legacy_unassigned") {
                val delta = JSONObject().put("xp", after.xp-before.xp).put("gems",after.gems-before.gems)
                    .put("hearts",after.hearts-before.hearts).put("freeze",after.streakFreezeCount-before.streakFreezeCount)
                lesson?.let { delta.put("lessonId",it.lessonId).put("score",it.lastScorePercent) }
                val resolvedId = resolvedQuestionId ?: if (kind == "mistakeResolve" && after.xp > before.xp) payload.optString("questionId") else ""
                if (resolvedId.isNotEmpty()) delta.put("resolvedQuestionId", resolvedId)
                if(after.currentLanguage!=before.currentLanguage)delta.put("language",after.currentLanguage)
                if(after.doubleXpEndTimeMillis!=before.doubleXpEndTimeMillis)delta.put("booster",after.doubleXpEndTimeMillis)
                if(after.lastHeartLostTimeMillis!=before.lastHeartLostTimeMillis)delta.put("heartTime",after.lastHeartLostTimeMillis)
                if(after.lastActiveDate!=before.lastActiveDate)delta.put("day",after.lastActiveDate).put("streak",after.streak)
                database.syncDao().enqueue(PendingAction(eventId,userId,kind,payload.toString(),format().format(Date()),System.currentTimeMillis(),delta.toString()))
            }
        }
        if (scheduleSync && !userId.startsWith("guest_") && userId != "legacy_unassigned") schedule(context)
        eventId
    }

    private fun extractChestReward(action: PendingAction, dataMap: Map<String, Any?>?): com.example.domain.ChestReward? {
        if (action.kind != "purchase") return null
        val rType = dataMap?.get("rewardType") as? String
        val xpAmt = (dataMap?.get("xpGained") as? Number)?.toInt() ?: 0
        val gemAmt = (dataMap?.get("gemsGained") as? Number)?.toInt() ?: 0
        val heartAmt = (dataMap?.get("heartsGained") as? Number)?.toInt() ?: 0
        return when (rType) {
            "xp" -> if (xpAmt > 0) com.example.domain.ChestReward("xp", xpAmt, "+$xpAmt XP ⚡") else null
            "gems" -> if (gemAmt > 0) com.example.domain.ChestReward("gems", gemAmt, "+$gemAmt Kim cương 💎") else null
            "hearts" -> if (heartAmt > 0) com.example.domain.ChestReward("hearts", heartAmt, "+$heartAmt Tim ❤️") else null
            else -> null
        }
    }

    /**
     * Gửi ưu tiên DUY NHẤT 1 event độc lập (như mở Rương may mắn) qua POST /api/progress/events
     * mà không phải chờ toàn bộ hàng đợi cũ (lesson/answer) hay tải lại summary/mistakes.
     * Nếu server báo 409 (ví dụ thiếu kim cương do event cộng thưởng cũ chưa lên server),
     * hàm tự fallback đẩy các event cũ trước rồi thử lại đúng event đó.
     */
    suspend fun flushSingleEvent(userId: String, eventId: String): Result<Unit> = mutex.withLock {
        try {
            if (userId.startsWith("guest_") || userId == "legacy_unassigned") return@withLock Result.success(Unit)
            check(database.syncDao().activeUserId() == userId) { "Phiên làm việc đã thay đổi." }
            val session = context.getSharedPreferences("auth_session_prefs", Context.MODE_PRIVATE)
            check(session.getString("user_uid", null) == userId) { "Phiên làm việc đã thay đổi." }
            val token = ApiClient.getAuthToken(context) ?: throw SessionExpiredException()
            val api = apiProvider(token)

            val allPending = database.syncDao().pending(userId).filter { it.error.isEmpty() }
            val target = allPending.find { it.eventId == eventId } ?: return@withLock Result.success(Unit)

            suspend fun sendOne(action: PendingAction): Pair<Int, String> {
                val request = ProgressEventRequest(action.eventId, action.kind, jsonMap(JSONObject(action.payload)), action.occurredAt)
                val response = api.submitEvent(request)
                val body = response.body()
                return if (response.isSuccessful && body?.success == true && body.user?.id == userId) {
                    extractChestReward(action, body.data)?.let { reward ->
                        synchronized(chestRewardsByEvent) { chestRewardsByEvent[action.eventId] = reward }
                    }
                    database.withTransaction {
                        database.syncDao().acknowledge(action.eventId, userId)
                        database.userProgressDao().saveUserProgress(project(confirmedBase(body.user), database.syncDao().pending(userId)))
                    }
                    200 to ""
                } else {
                    val errMsg = runCatching { JSONObject(response.errorBody()?.string() ?: "{}").optString("error") }.getOrNull().orEmpty()
                    response.code() to errMsg
                }
            }

            val (code, errMsg) = sendOne(target)
            if (code == 200) {
                if (allPending.size > 1) schedule(context)
                return@withLock Result.success(Unit)
            }
            if (code == 401 || code == 403) throw SessionExpiredException()

            // Nếu server chưa đủ số dư (409) và đang còn event cũ chờ đồng bộ: đẩy FIFO event cũ trước rồi thử lại target
            if (code == 409 && allPending.any { it.eventId != eventId }) {
                for (action in allPending.filter { it.eventId != eventId }) {
                    val (prevCode, prevMsg) = sendOne(action)
                    if (prevCode == 200) continue
                    if (prevCode in listOf(400, 404, 409, 422)) {
                        database.syncDao().reject(action.eventId, userId, prevMsg.ifBlank { "Thao tác bị từ chối ($prevCode)." })
                    } else {
                        if (prevCode == 401 || prevCode == 403) throw SessionExpiredException()
                        schedule(context)
                        error("Chưa đồng bộ được dữ liệu (HTTP $prevCode).")
                    }
                }
                val (retryCode, retryMsg) = sendOne(target)
                if (retryCode == 200) return@withLock Result.success(Unit)
                if (retryCode in listOf(400, 404, 409, 422)) {
                    database.syncDao().reject(target.eventId, userId, retryMsg.ifBlank { "Thao tác bị từ chối ($retryCode)." })
                    error(retryMsg.ifBlank { "Thao tác bị từ chối ($retryCode)." })
                }
                schedule(context)
                error("Chưa đồng bộ được dữ liệu (HTTP $retryCode).")
            }

            if (code in listOf(400, 404, 409, 422)) {
                database.syncDao().reject(target.eventId, userId, errMsg.ifBlank { "Thao tác bị từ chối ($code)." })
                error(errMsg.ifBlank { "Thao tác bị từ chối ($code)." })
            }
            schedule(context)
            error("Chưa đồng bộ được dữ liệu (HTTP $code).")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e !is SessionExpiredException && !userId.startsWith("guest_") && userId != "legacy_unassigned") {
                schedule(context)
            }
            Result.failure(e)
        }
    }

    /**
     * Đẩy nhanh các event đang chờ theo thứ tự FIFO qua POST /api/progress/events
     * mà không kéo lại summary + mistakes (giúp mở Rương may mắn nhanh hơn 3-4x).
     * Khi lỗi mạng/server tạm thời sẽ lên lịch SyncWorker để tự retry.
     */
    suspend fun flushPendingEvents(userId: String): Result<Unit> = mutex.withLock {
        try {
            if (userId.startsWith("guest_") || userId == "legacy_unassigned") return@withLock Result.success(Unit)
            check(database.syncDao().activeUserId() == userId) { "Phiên làm việc đã thay đổi." }
            val session = context.getSharedPreferences("auth_session_prefs", Context.MODE_PRIVATE)
            check(session.getString("user_uid", null) == userId) { "Phiên làm việc đã thay đổi." }
            val token = ApiClient.getAuthToken(context) ?: throw SessionExpiredException()
            val api = apiProvider(token)
            var rejected = 0
            for (action in database.syncDao().pending(userId).filter { it.error.isEmpty() }) {
                val request = ProgressEventRequest(action.eventId, action.kind, jsonMap(JSONObject(action.payload)), action.occurredAt)
                val response = api.submitEvent(request)
                val body = response.body()
                if (response.isSuccessful && body?.success == true && body.user?.id == userId) {
                    extractChestReward(action, body.data)?.let { reward ->
                        synchronized(chestRewardsByEvent) { chestRewardsByEvent[action.eventId] = reward }
                    }
                    database.withTransaction {
                        database.syncDao().acknowledge(action.eventId, userId)
                        database.userProgressDao().saveUserProgress(project(confirmedBase(body.user), database.syncDao().pending(userId)))
                    }
                } else if (response.code() in listOf(400, 404, 409, 422)) {
                    val message = runCatching { JSONObject(response.errorBody()?.string() ?: "{}").optString("error") }.getOrNull().orEmpty()
                    database.syncDao().reject(action.eventId, userId, message.ifBlank { "Thao tác bị từ chối (${response.code()})." })
                    rejected++
                } else {
                    if (response.code() == 401 || response.code() == 403) throw SessionExpiredException()
                    schedule(context)
                    error("Chưa đồng bộ được dữ liệu (HTTP ${response.code()}).")
                }
            }
            if (rejected > 0) error("Có $rejected thao tác bị từ chối.")
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e !is SessionExpiredException && !userId.startsWith("guest_") && userId != "legacy_unassigned") {
                schedule(context)
            }
            Result.failure(e)
        }
    }

    private fun project(base: UserProgress, actions: List<PendingAction>): UserProgress = actions.filter { it.error.isEmpty() }.fold(base) { p, action ->
        val d=JSONObject(action.optimisticDelta)
        p.copy(xp=maxOf(0,p.xp+d.optInt("xp")),gems=maxOf(0,p.gems+d.optInt("gems")),hearts=(p.hearts+d.optInt("hearts")).coerceIn(0,10),
            streakFreezeCount=(p.streakFreezeCount+d.optInt("freeze")).coerceIn(0,2),currentLanguage=d.optString("language",p.currentLanguage),
            doubleXpEndTimeMillis=d.optLong("booster",p.doubleXpEndTimeMillis),lastHeartLostTimeMillis=d.optLong("heartTime",p.lastHeartLostTimeMillis),
            lastActiveDate=d.optString("day",p.lastActiveDate),streak=d.optInt("streak",p.streak))
    }

    suspend fun sync(userId: String): Result<ProgressSummaryResponse> = mutex.withLock {
        try {
            if(userId.startsWith("guest_") || userId == "legacy_unassigned") return@withLock Result.success(ProgressSummaryResponse(true))
            check(database.syncDao().activeUserId()==userId) { "Phiên làm việc đã thay đổi." }
            val session=context.getSharedPreferences("auth_session_prefs",Context.MODE_PRIVATE)
            check(session.getString("user_uid",null)==userId) { "Phiên làm việc đã thay đổi." }
            val token=ApiClient.getAuthToken(context) ?: throw SessionExpiredException()
            val api=apiProvider(token)
            var rejected=0
            for(action in database.syncDao().pending(userId).filter{it.error.isEmpty()}) {
                val request=ProgressEventRequest(action.eventId,action.kind,jsonMap(JSONObject(action.payload)),action.occurredAt)
                val response=api.submitEvent(request)
                val body=response.body()
                if(response.isSuccessful && body?.success==true && body.user?.id==userId) {
                    extractChestReward(action, body.data)?.let { reward ->
                        synchronized(chestRewardsByEvent) { chestRewardsByEvent[action.eventId] = reward }
                    }
                    database.withTransaction {
                        database.syncDao().acknowledge(action.eventId,userId)
                        database.userProgressDao().saveUserProgress(project(confirmedBase(body.user),database.syncDao().pending(userId)))
                    }
                } else if(response.code() in listOf(400,404,409,422)) {
                    val message=runCatching { JSONObject(response.errorBody()?.string() ?: "{}").optString("error") }.getOrNull().orEmpty()
                    database.syncDao().reject(action.eventId,userId,message.ifBlank { "Thao tác bị từ chối (${response.code()})." })
                    rejected++
                } else {
                    if(response.code()==401 || response.code()==403) throw SessionExpiredException()
                    error("Chưa đồng bộ được dữ liệu (HTTP ${response.code()}).")
                }
            }
            val summary=api.getProgressSummary()
            val data=summary.body()
            if(summary.code()==401 || summary.code()==403) throw SessionExpiredException()
            if(!summary.isSuccessful || data?.success!=true || data.user?.id!=userId) error("Không tải được trạng thái Cloud.")
            val mistakes=api.getMistakes()
            if(!mistakes.isSuccessful || mistakes.body()?.success!=true)error("Không tải được Sổ lỗi Cloud.")
            database.withTransaction {
                database.userProgressDao().saveUserProgress(project(confirmedBase(data.user),database.syncDao().pending(userId)))
                database.syncDao().clearLessons(userId)
                data.completedLessons.forEach { item -> database.lessonProgressDao().saveLessonProgress(LessonProgress(item.lessonId,item.isCompleted,item.bestScore,userId)) }
                database.syncDao().clearMistakes(userId)
                val syncBaseTs = System.currentTimeMillis()
                database.mistakeDao().insertAllMistakes(
                    mistakes.body()!!.mistakes.mapIndexed { idx, dto ->
                        dto.toEntity(userId, fallbackTimestamp = syncBaseTs - idx * 1000L)
                    }
                )
                database.syncDao().pending(userId).filter { it.error.isEmpty() }.forEach { action ->
                    val delta=JSONObject(action.optimisticDelta)
                    if(delta.has("lessonId"))database.lessonProgressDao().saveLessonProgress(LessonProgress(delta.getString("lessonId"),true,delta.optInt("score"),userId=userId))
                    if(delta.has("resolvedQuestionId"))database.mistakeDao().deleteMistake(delta.getString("resolvedQuestionId"))
                }
            }
            persistSummary(userId,data)
            val unresolved=database.syncDao().pending(userId).count{it.error.isNotEmpty()}
            if(rejected>0 || unresolved>0) error("Có $unresolved thao tác bị từ chối. Xem trạng thái đồng bộ để biết chi tiết.")
            Result.success(data)
        } catch(e: kotlinx.coroutines.CancellationException) { throw e }
        catch(e: Exception) { Result.failure(e) }
    }

    private fun persistSummary(userId: String, data: ProgressSummaryResponse) {
        val prefs=context.getSharedPreferences("codelingo_prefs",Context.MODE_PRIVATE)
        val prefix=userId
        val q=data.quests
        val values=listOf(q?.lessons ?: 0,q?.correctAnswers ?: 0,q?.mistakesFixed ?: 0,q?.perfectLessons ?: 0)
        val day=q?.day?.take(10) ?: SimpleDateFormat("yyyy-MM-dd",Locale.US).apply { timeZone=TimeZone.getTimeZone("Asia/Bangkok") }.format(Date())
        prefs.edit().apply {
            putString("${prefix}_quest_date",day)
            values.forEachIndexed { i,value -> putInt("${prefix}_quest_${i+1}_prog",value);putBoolean("${prefix}_quest_${i+1}_claimed",q?.claimed?.contains(i+1)==true) }
            putLong("cloud_summary_$userId",System.currentTimeMillis())
        }.apply()
        // Hợp nhất mốc thưởng Server với mốc đã nhận trên thiết bị (tránh ghi đè làm mất mốc local đã nhận)
        val rushPrefs = context.getSharedPreferences("output_rush_prefs", Context.MODE_PRIVATE)
        val localRush = rushPrefs.getStringSet("$userId:claims", null) ?: emptySet()
        val serverRush = data.rushClaims.filter { it.startsWith("rush:") }.map { it.removePrefix("rush:") }.toSet()
        rushPrefs.edit().putStringSet("$userId:claims", HashSet(localRush + serverRush)).apply()

        val bugHuntPrefs = context.getSharedPreferences("bug_hunt_prefs", Context.MODE_PRIVATE)
        val localBug = bugHuntPrefs.getStringSet("$userId:claims", null) ?: emptySet()
        val serverBug = data.bugHuntClaims.filter { it.startsWith("bughunt:") }.map { it.removePrefix("bughunt:") }.toSet()
        bugHuntPrefs.edit().putStringSet("$userId:claims", HashSet(localBug + serverBug)).apply()
    }

    suspend fun discardRejected(userId: String) = mutex.withLock {
        check(database.syncDao().activeUserId()==userId) { "Phiên làm việc đã thay đổi." }
        database.withTransaction {
            database.syncDao().pending(userId).filter { it.error.isNotEmpty() }.forEach { database.syncDao().acknowledge(it.eventId,userId) }
        }
    }

    private fun jsonMap(obj: JSONObject): Map<String,Any?> = obj.keys().asSequence().associateWith { key ->
        fun convert(value: Any?): Any? = when(value) {
            null,JSONObject.NULL -> null
            is JSONObject -> jsonMap(value)
            is org.json.JSONArray -> (0 until value.length()).map { convert(value.get(it)) }
            else -> value
        }
        convert(obj.get(key))
    }
}
