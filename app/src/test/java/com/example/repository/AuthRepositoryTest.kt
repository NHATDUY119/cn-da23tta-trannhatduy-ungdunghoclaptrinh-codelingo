package com.example.repository

import com.example.data.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// ============================================================================
// FILE: AuthRepositoryTest.kt
// MÔ TẢ: Unit Tests cho AuthRepository kiểm định định danh và xác thực Email người dùng.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AuthRepositoryTest {

    @Test
    fun isUserLoggedIn_returnsFalseWhenNoUserLoggedIn() {
        val repo = AuthRepository(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        assertFalse(repo.isUserLoggedIn())
    }

    @Test
    fun getUserDisplayName_returnsDefaultNameWhenNoUserLoggedIn() {
        val repo = AuthRepository(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        val name = repo.getUserDisplayName()
        assertEquals("Khách (Guest)", name)
    }

    @Test
    fun signUpWithEmail_failsWhenEmailOrPasswordIsEmpty() = runTest {
        val repo = AuthRepository(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        repo.signUpWithEmail("", "", "") { success, error ->
            assertFalse(success)
            assertEquals("Vui lòng nhập đầy đủ Email và Mật khẩu", error)
        }
    }

    @Test
    fun signUpWithEmail_failsWhenPasswordIsTooShort() = runTest {
        val repo = AuthRepository(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        repo.signUpWithEmail("test@gmail.com", "123", "User") { success, error ->
            assertFalse(success)
            assertEquals("Mật khẩu phải có ít nhất 6 ký tự", error)
        }
    }
}
