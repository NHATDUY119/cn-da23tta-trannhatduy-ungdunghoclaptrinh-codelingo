package com.example.data

// ============================================================================
// FILE: AppUser.kt
// MÔ TẢ: Đối tượng Người Dùng Độc Lập (Domain Model) cho Kiến Trúc 3 Tầng
//        Chuẩn hóa dữ liệu tương thích với Node.js REST API & PostgreSQL Backend
// ============================================================================
data class AppUser(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val role: String = "STUDENT",
    val isAnonymous: Boolean = false
)
