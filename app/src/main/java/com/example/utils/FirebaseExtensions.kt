package com.example.utils

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// ============================================================================
// FILE: FirebaseExtensions.kt
// MÔ TẢ: Extension functions hỗ trợ chuyển đổi Google Tasks (Firebase API)
//         thành Kotlin Coroutines Suspend Function một cách bất đồng bộ.
// ============================================================================

/**
 * Chuyển đổi Firebase Task<T> thành Coroutine Suspend Function.
 * Cho phép gọi tuần tự trong Coroutine Scope thay vì lồng ghép Callback Listener.
 */
suspend fun <T> Task<T>.awaitTask(): T =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { result ->
            if (continuation.isActive) {
                continuation.resume(result)
            }
        }
        addOnFailureListener { exception ->
            if (continuation.isActive) {
                continuation.resumeWithException(exception)
            }
        }
        addOnCanceledListener {
            if (continuation.isActive) {
                continuation.cancel()
            }
        }
    }
