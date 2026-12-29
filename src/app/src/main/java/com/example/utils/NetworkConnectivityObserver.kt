package com.example.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

// ============================================================================
// FILE: NetworkConnectivityObserver.kt
// MÔ TẢ: Giám sát trạng thái kết nối mạng (Internet Connectivity) theo thời gian thực.
//        Sử dụng Android ConnectivityManager.NetworkCallback hiện đại.
//        Cung cấp Flow<Boolean> báo hiệu khi thiết bị Online hoặc Offline để
//        kích hoạt tiến trình đồng bộ dữ liệu tự động 2 chiều (Auto-Sync).
// ============================================================================
class NetworkConnectivityObserver(private val context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    /**
     * Kiểm tra trạng thái kết nối mạng tức thì tại thời điểm gọi
     */
    fun isCurrentlyConnected(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Luồng Flow phát tín hiệu trạng thái kết nối mạng thời gian thực
     * true = Có Internet (Wifi / Di động)
     * false = Mất kết nối (Offline)
     */
    fun observe(): Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                super.onAvailable(network)
                Log.d(TAG, "Mạng Internet đã kết nối (Online)")
                trySend(true)
            }

            override fun onLost(network: Network) {
                super.onLost(network)
                Log.d(TAG, "Mất kết nối Internet (Offline)")
                trySend(false)
            }

            override fun onUnavailable() {
                super.onUnavailable()
                trySend(false)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)

        // Phát trạng thái ban đầu
        trySend(isCurrentlyConnected())

        awaitClose {
            try {
                connectivityManager.unregisterNetworkCallback(callback)
            } catch (e: Exception) {
                Log.w(TAG, "Lỗi khi hủy đăng ký NetworkCallback: ${e.localizedMessage}")
            }
        }
    }.distinctUntilChanged()

    companion object {
        private const val TAG = "NetworkObserver"
    }
}
