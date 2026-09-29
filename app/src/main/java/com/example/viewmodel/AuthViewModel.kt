package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiClient
import com.example.data.api.LoginRequest
import com.example.data.api.RegisterRequest
import com.example.data.api.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ============================================================================
// FILE: AuthViewModel.kt
// MÔ TẢ: ViewModel chuyên biệt quản lý Xác thực Người Dùng (Authentication)
//        Kết nối trực tiếp với RESTful API Node.js & Lưu trữ phiên bằng JWT Token
// ============================================================================
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService get() = ApiClient.getService(getApplication())

    private val _currentUser = MutableStateFlow<UserDto?>(null)
    val currentUser: StateFlow<UserDto?> = _currentUser.asStateFlow()

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isGuestMode by mutableStateOf(false)
        private set

    init {
        // Kiểm tra xem đã có Token đăng nhập trước đó chưa
        val savedToken = ApiClient.getAuthToken(application)
        if (!savedToken.isNullOrBlank()) {
            checkCurrentSession()
        }
    }

    /** Kiểm tra phiên đăng nhập hiện tại bằng Token */
    fun checkCurrentSession() {
        viewModelScope.launch {
            try {
                val res = apiService.getProfile()
                if (res.isSuccessful && res.body()?.user != null) {
                    _currentUser.value = res.body()?.user
                } else {
                    // Token hết hạn -> Xóa token
                    ApiClient.setAuthToken(getApplication(), null)
                    _currentUser.value = null
                }
            } catch (e: Exception) {
                // Lỗi mạng hoặc server chưa bật -> giữ nguyên trạng thái
            }
        }
    }

    /** Đăng nhập bằng Email và Password */
    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) {
            errorMessage = "Vui lòng nhập đầy đủ Email và Mật khẩu"
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val res = apiService.login(LoginRequest(email.trim(), pass))
                isLoading = false

                if (res.isSuccessful && res.body()?.success == true) {
                    val authBody = res.body()!!
                    ApiClient.setAuthToken(getApplication(), authBody.token)
                    _currentUser.value = authBody.user
                    isGuestMode = false
                    onSuccess()
                } else {
                    errorMessage = res.body()?.error ?: "Email hoặc mật khẩu không chính xác"
                }
            } catch (e: Exception) {
                isLoading = false
                errorMessage = "Không thể kết nối máy chủ: ${e.localizedMessage}"
            }
        }
    }

    /** Đăng ký tài khoản mới */
    fun register(email: String, pass: String, fullName: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank() || fullName.isBlank()) {
            errorMessage = "Vui lòng điền đầy đủ các thông tin"
            return
        }
        if (pass.length < 6) {
            errorMessage = "Mật khẩu phải từ 6 ký tự trở lên"
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val res = apiService.register(RegisterRequest(email.trim(), pass, fullName.trim()))
                isLoading = false

                if (res.isSuccessful && res.body()?.success == true) {
                    val authBody = res.body()!!
                    ApiClient.setAuthToken(getApplication(), authBody.token)
                    _currentUser.value = authBody.user
                    isGuestMode = false
                    onSuccess()
                } else {
                    errorMessage = res.body()?.error ?: "Đăng ký không thành công"
                }
            } catch (e: Exception) {
                isLoading = false
                errorMessage = "Lỗi kết nối máy chủ: ${e.localizedMessage}"
            }
        }
    }

    /** Chế độ trải nghiệm không cần đăng nhập (Khách / Guest) */
    fun loginAsGuest(onSuccess: () -> Unit) {
        isGuestMode = true
        _currentUser.value = UserDto(
            id = "guest_temp_id",
            email = "khach@codelingo.local",
            fullName = "Học viên Khách",
            role = "STUDENT",
            xp = 0,
            gems = 100,
            hearts = 10,
            streak = 0
        )
        onSuccess()
    }

    /** Đăng xuất tài khoản */
    fun logout(onLoggedOut: () -> Unit) {
        ApiClient.setAuthToken(getApplication(), null)
        _currentUser.value = null
        isGuestMode = false
        onLoggedOut()
    }
}
