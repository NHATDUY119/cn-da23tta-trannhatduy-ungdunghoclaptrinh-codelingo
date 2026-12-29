package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.AppUser
import com.example.data.api.ApiClient
import com.example.data.api.LoginRequest
import com.example.data.api.RegisterRequest
import com.example.data.api.UserDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ============================================================================
// FILE: AuthRepository.kt
//        KIẾN TRÚC 3 TẦNG: Xác thực trực tiếp qua Node.js REST API & Session SharedPreferences
// ============================================================================
class AuthRepository(private val context: Context? = null) {

    private val tag = "AuthRepository"
    private val prefs: SharedPreferences? by lazy {
        context?.getSharedPreferences("auth_session_prefs", Context.MODE_PRIVATE)
    }

    var latestUserDto: UserDto? = null
        private set

    private val _currentUserFlow = MutableStateFlow<AppUser?>(null)
    val currentUserFlow: StateFlow<AppUser?> = _currentUserFlow.asStateFlow()

    init {
        // Phục hồi phiên làm việc từ SharedPreferences hoặc Token
        restoreSession()
        if (isGuestUser()) getPersistentGuestId()
    }

    private fun restoreSession() {
        val p = prefs ?: return
        val savedUid = p.getString("user_uid", null)
        val savedEmail = p.getString("user_email", null)
        val savedName = p.getString("user_name", null)
        val isAnon = p.getBoolean("user_is_anon", false)

        if (!savedUid.isNullOrBlank()) {
            _currentUserFlow.value = AppUser(
                uid = savedUid,
                email = savedEmail,
                displayName = savedName,
                isAnonymous = isAnon
            )
        }
    }

    private fun saveSession(user: AppUser?) {
        val p = prefs ?: return
        if (user != null) {
            p.edit()
                .putString("user_uid", user.uid)
                .putString("user_email", user.email)
                .putString("user_name", user.displayName)
                .putBoolean("user_is_anon", user.isAnonymous)
                .apply()
        } else {
            p.edit().clear().apply()
        }
        _currentUserFlow.value = user
    }

    /** Kiểm tra xem người dùng đã đăng nhập chưa (Email hoặc Guest) */
    fun isUserLoggedIn(): Boolean = _currentUserFlow.value != null

    /** Kiểm tra người dùng có phải là tài khoản Ẩn danh (Guest) hay không */
    fun isGuestUser(): Boolean = _currentUserFlow.value?.isAnonymous == true

    /** Lấy UID của người dùng hiện tại */
    fun getCurrentUserId(): String? = _currentUserFlow.value?.uid

    /** Lấy Email của người dùng hiện tại */
    fun getCurrentUserEmail(): String? = _currentUserFlow.value?.email

    /** Lấy tên hiển thị của người dùng */
    fun getUserDisplayName(): String {
        val user = _currentUserFlow.value ?: return "Khách (Guest)"
        return when {
            !user.displayName.isNullOrBlank() -> user.displayName
            !user.email.isNullOrBlank() -> user.email.substringBefore("@")
            user.isAnonymous -> "Khách (Guest)"
            else -> "Học viên CodeLingo"
        }
    }

    private fun extractErrorMessage(res: retrofit2.Response<*>, fallback: String): String {
        val raw = runCatching { res.errorBody()?.string() }.getOrNull().orEmpty()
        if (raw.isNotBlank()) {
            val parsed = runCatching {
                val json = org.json.JSONObject(raw)
                json.optString("error").ifBlank { json.optString("message") }
            }.getOrNull()
            if (!parsed.isNullOrBlank()) return parsed
        }
        return fallback
    }

    /** Đăng ký tài khoản mới bằng Email + Password lên Node.js REST API */
    suspend fun signUpWithEmail(
        email: String,
        pass: String,
        displayName: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val ctx = context
        if (ctx == null) {
            onResult(false, "Lỗi ngữ cảnh ứng dụng (Context null)")
            return
        }
        if (email.isBlank() || pass.isBlank()) {
            onResult(false, "Vui lòng nhập đầy đủ Email và Mật khẩu")
            return
        }
        if (pass.length < 6) {
            onResult(false, "Mật khẩu phải có ít nhất 6 ký tự")
            return
        }

        try {
            val apiService = ApiClient.getService(ctx)
            val res = apiService.register(RegisterRequest(email.trim(), pass, displayName.trim()))

            if (res.isSuccessful && res.body()?.success == true && !res.body()?.user?.id.isNullOrBlank() && !res.body()?.token.isNullOrBlank()) {
                val body = res.body()!!
                ApiClient.setAuthToken(ctx, body.token)
                latestUserDto = body.user

                val user = AppUser(
                    uid = body.user?.id ?: "u_${System.currentTimeMillis()}",
                    email = body.user?.email ?: email.trim(),
                    displayName = body.user?.fullName ?: displayName.trim(),
                    isAnonymous = false
                )
                saveSession(user)
                onResult(true, null)
            } else {
                val errorMsg = res.body()?.error ?: res.body()?.message ?: extractErrorMessage(res, "Đăng ký không thành công (HTTP ${res.code()})")
                onResult(false, errorMsg)
            }
        } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
            Log.e(tag, "Lỗi đăng ký qua API", e)
            onResult(false, "Không thể kết nối máy chủ REST API: ${e.localizedMessage}")
        }
    }

    /** Đăng nhập bằng Email + Password qua Node.js REST API */
    suspend fun signInWithEmail(
        email: String,
        pass: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val ctx = context
        if (ctx == null) {
            onResult(false, "Lỗi ngữ cảnh ứng dụng (Context null)")
            return
        }
        if (email.isBlank() || pass.isBlank()) {
            onResult(false, "Vui lòng nhập Email và Mật khẩu")
            return
        }

        try {
            val apiService = ApiClient.getService(ctx)
            val res = apiService.login(LoginRequest(email.trim(), pass))

            if (res.isSuccessful && res.body()?.success == true && !res.body()?.user?.id.isNullOrBlank() && !res.body()?.token.isNullOrBlank()) {
                val body = res.body()!!
                ApiClient.setAuthToken(ctx, body.token)
                latestUserDto = body.user

                val user = AppUser(
                    uid = body.user?.id ?: "u_${System.currentTimeMillis()}",
                    email = body.user?.email ?: email.trim(),
                    displayName = body.user?.fullName ?: email.substringBefore("@"),
                    isAnonymous = false
                )
                saveSession(user)
                onResult(true, null)
            } else {
                val errorMsg = res.body()?.error ?: extractErrorMessage(res, "Sai email hoặc mật khẩu")
                onResult(false, errorMsg)
            }
        } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
            Log.e(tag, "Lỗi đăng nhập qua API", e)
            onResult(false, "Không thể kết nối máy chủ REST API: ${e.localizedMessage}")
        }
    }

    /** Đăng nhập ẩn danh (Trải nghiệm ngay / Guest Mode) - Lưu trữ độc lập trên thiết bị */
    suspend fun signInAnonymously(onResult: (Boolean, String?) -> Unit) {
        latestUserDto = null
        val p = prefs
        // Giữ nguyên định danh khách cố định trên máy này để không bị đổi UID mỗi lần vào Guest
        val guestId = getPersistentGuestId()

        val guestUser = AppUser(
            uid = guestId,
            email = null,
            displayName = "Khách (Guest)",
            isAnonymous = true
        )
        saveSession(guestUser)
        if (context != null) {
            ApiClient.setAuthToken(context, null)
        }
        onResult(true, null)
    }

    /** Đăng xuất tài khoản */
    fun signOut() {
        latestUserDto = null
        if (context != null) {
            ApiClient.setAuthToken(context, null)
        }
        saveSession(null)
    }
    fun getPersistentGuestId(): String {
        val identity=context?.getSharedPreferences("codelingo_guest_identity",Context.MODE_PRIVATE)
        return identity?.getString("uid",null) ?: (prefs?.getString("user_uid",null)?.takeIf { it.startsWith("guest_") } ?: prefs?.getString("persistent_guest_uid",null) ?: "guest_device_"+java.util.UUID.randomUUID().toString()).also {
            identity?.edit()?.putString("uid",it)?.apply()
        }
    }

}
