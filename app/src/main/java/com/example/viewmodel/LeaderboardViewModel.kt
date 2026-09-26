package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LeaderboardUser
import com.example.data.api.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ============================================================================
// FILE: LeaderboardViewModel.kt
// MÔ TẢ: ViewModel chuyên biệt quản lý Bảng Xếp Hạng Toàn Cầu (Cloud Leaderboard)
//        Truy vấn từ PostgreSQL thông qua Retrofit 2 với cơ chế Cache & Fallback
// ============================================================================
class LeaderboardViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.getService(application)

    private val _leaderboardUsers = MutableStateFlow<List<LeaderboardUser>>(emptyList())
    val leaderboardUsers: StateFlow<List<LeaderboardUser>> = _leaderboardUsers.asStateFlow()

    var isRefreshing by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        fetchLeaderboard()
    }

    /** Tải bảng xếp hạng từ Node.js API (PostgreSQL DENSE_RANK) */
    fun fetchLeaderboard(currentUserId: String? = null) {
        isRefreshing = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val res = apiService.getLeaderboard(50)
                isRefreshing = false

                if (res.isSuccessful && res.body()?.success == true) {
                    val list = res.body()!!.leaderboard.map { dto ->
                        LeaderboardUser(
                            userId = dto.userId,
                            displayName = dto.displayName,
                            xp = dto.xp,
                            streak = dto.streak,
                            rank = dto.rank,
                            isCurrentUser = (dto.userId == currentUserId)
                        )
                    }
                    _leaderboardUsers.value = list
                } else {
                    errorMessage = res.body()?.error ?: "Không thể tải bảng xếp hạng"
                    loadFallbackLeaderboard(currentUserId)
                }
            } catch (e: Exception) {
                isRefreshing = false
                errorMessage = "Chế độ ngoại tuyến: ${e.localizedMessage}"
                loadFallbackLeaderboard(currentUserId)
            }
        }
    }

    /** Dữ liệu giả lập phong phú khi học viên không có kết nối mạng */
    private fun loadFallbackLeaderboard(currentUserId: String?) {
        val fallbackList = listOf(
            LeaderboardUser("fb_1", "CyberDev_01", 1250, 14, 1),
            LeaderboardUser("fb_2", "NguyenVanA", 980, 7, 2),
            LeaderboardUser("fb_3", "TranThiB", 850, 5, 3),
            LeaderboardUser("fb_4", "PythonMaster", 720, 3, 4),
            LeaderboardUser("fb_5", "CodeNinja_VN", 610, 2, 5),
            LeaderboardUser(currentUserId ?: "curr", "Bạn (Hiện tại)", 240, 1, 6, isCurrentUser = true)
        )
        _leaderboardUsers.value = fallbackList
    }
}
