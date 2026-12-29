package com.example.data.repository

import android.content.Context
import androidx.work.*
import com.example.data.AppDatabase
import java.util.concurrent.TimeUnit

class SyncWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context,parameters) {
    override suspend fun doWork(): Result {
        val uid=AppDatabase.getDatabase(applicationContext).syncDao().activeUserId() ?: return Result.success()
        if(uid.startsWith("guest_") || uid == "legacy_unassigned")return Result.success()
        val result=ProgressSyncRepository(applicationContext).sync(uid)
        if(result.isSuccess)return Result.success()
        if(result.exceptionOrNull() is SessionExpiredException)return Result.failure()
        val pending=AppDatabase.getDatabase(applicationContext).syncDao().pending(uid)
        return if(pending.any { it.error.isEmpty() })Result.retry() else Result.failure()
    }
    companion object {
        fun schedule(context: Context) {
            val request=OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL,30,TimeUnit.SECONDS).build()
            WorkManager.getInstance(context).enqueueUniqueWork("codelingo_progress_sync",ExistingWorkPolicy.APPEND_OR_REPLACE,request)
        }
    }
}
