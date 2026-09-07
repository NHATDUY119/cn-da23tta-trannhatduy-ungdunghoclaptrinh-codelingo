package com.example.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ============================================================================
// FILE: AuthRepository.kt
// MÔ TẢ: Repository quản lý Xác thực Người Dùng (Firebase Authentication).
//
// Hỗ trợ:
// 1. Đăng ký tài khoản mới bằng Email + Password + Display Name.
// 2. Đăng nhập tài khoản Email + Password truyền thống.
// 3. Đăng nhập Ẩn danh (Guest Mode / Trải nghiệm ngay).
// 4. Đăng xuất tài khoản an toàn.
// ============================================================================
class AuthRepository(
    private val auth: FirebaseAuth? = try { FirebaseAuth.getInstance() } catch (e: Exception) { null }
) {

    private val _currentUserFlow = MutableStateFlow<FirebaseUser?>(auth?.currentUser)
    val currentUserFlow: StateFlow<FirebaseUser?> = _currentUserFlow.asStateFlow()

    init {
        auth?.addAuthStateListener { firebaseAuth ->
            _currentUserFlow.value = firebaseAuth.currentUser
        }
    }

    /** Kiểm tra xem người dùng đã đăng nhập chưa (Email hoặc Guest) */
    fun isUserLoggedIn(): Boolean = auth?.currentUser != null

    /** Kiểm tra người dùng có phải là tài khoản Ẩn danh (Guest) hay không */
    fun isGuestUser(): Boolean = auth?.currentUser?.isAnonymous == true

    /** Lấy UID của người dùng hiện tại */
    fun getCurrentUserId(): String? = auth?.currentUser?.uid

    /** Lấy Email của người dùng hiện tại */
    fun getCurrentUserEmail(): String? = auth?.currentUser?.email

    /** Lấy tên hiển thị của người dùng */
    fun getUserDisplayName(): String {
        val user = auth?.currentUser ?: return "Khách (Guest)"
        return when {
            !user.displayName.isNullOrBlank() -> user.displayName!!
            !user.email.isNullOrBlank() -> user.email!!.substringBefore("@")
            user.isAnonymous -> "Khách (Guest)"
            else -> "Học viên CodeLingo"
        }
    }

    /** Đăng ký tài khoản mới bằng Email + Password */
    suspend fun signUpWithEmail(
        email: String,
        pass: String,
        displayName: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (email.isBlank() || pass.isBlank()) {
            onResult(false, "Vui lòng nhập đầy đủ Email và Mật khẩu")
            return
        }
        if (pass.length < 6) {
            onResult(false, "Mật khẩu phải có ít nhất 6 ký tự")
            return
        }
        if (auth == null) {
            onResult(false, "Firebase Auth không khả dụng trong môi trường này")
            return
        }

        try {
            auth.createUserWithEmailAndPassword(email.trim(), pass.trim())
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        if (displayName.isNotBlank() && user != null) {
                            val profileUpdates = UserProfileChangeRequest.Builder()
                                .setDisplayName(displayName.trim())
                                .build()
                            user.updateProfile(profileUpdates).addOnCompleteListener {
                                _currentUserFlow.value = auth.currentUser
                                onResult(true, null)
                            }
                        } else {
                            _currentUserFlow.value = user
                            onResult(true, null)
                        }
                    } else {
                        val errMessage = when (task.exception?.message) {
                            else -> task.exception?.localizedMessage ?: "Đăng ký thất bại"
                        }
                        onResult(false, errMessage)
                    }
                }
        } catch (e: Exception) {
            onResult(false, e.localizedMessage ?: "Lỗi hệ thống khi đăng ký")
        }
    }

    /** Đăng nhập bằng Email + Password */
    suspend fun signInWithEmail(
        email: String,
        pass: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (auth == null) {
            onResult(false, "Firebase Auth không khả dụng trong môi trường này")
            return
        }
        if (email.isBlank() || pass.isBlank()) {
            onResult(false, "Vui lòng nhập Email và Mật khẩu")
            return
        }

        try {
            auth.signInWithEmailAndPassword(email.trim(), pass.trim())
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _currentUserFlow.value = auth.currentUser
                        onResult(true, null)
                    } else {
                        onResult(false, task.exception?.localizedMessage ?: "Sai email hoặc mật khẩu")
                    }
                }
        } catch (e: Exception) {
            onResult(false, e.localizedMessage ?: "Lỗi hệ thống khi đăng nhập")
        }
    }

    /** Đăng nhập ẩn danh (Trải nghiệm ngay / Guest Mode) */
    suspend fun signInAnonymously(onResult: (Boolean, String?) -> Unit) {
        if (auth == null) {
            onResult(false, "Firebase Auth không có sẵn trong môi trường thử nghiệm")
            return
        }
        try {
            auth.signInAnonymously()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _currentUserFlow.value = auth.currentUser
                        onResult(true, null)
                    } else {
                        onResult(false, task.exception?.localizedMessage ?: "Đăng nhập ẩn danh thất bại")
                    }
                }
        } catch (e: Exception) {
            onResult(false, e.localizedMessage ?: "Lỗi kết nối Authentication")
        }
    }

    /** Đăng xuất tài khoản */
    fun signOut() {
        auth?.signOut()
        _currentUserFlow.value = null
    }
}
