package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel

// ============================================================================
// FILE: LoginScreen.kt
// MÔ TẢ: Màn hình Đăng Nhập & Đăng Ký phong cách Cyberpunk Glassmorphism.
// ============================================================================
@Composable
fun LoginScreen(viewModel: AppViewModel) {
    var isSignUpMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CyberSurface)
                .border(1.dp, Brush.linearGradient(listOf(CyberPrimary, CyberSecondary)), RoundedCornerShape(24.dp))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── LOGO BRANDING ──
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(CyberPrimary, CyberSecondary))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = "CodeLingo Logo",
                    tint = CyberBlack,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CODELINGO",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = JetBrainsMonoFont,
                color = CyberPrimary,
                letterSpacing = 2.sp
            )

            Text(
                text = if (isSignUpMode) "Tạo tài khoản mới để sao lưu tiến độ" else "Đăng nhập để đồng bộ thành tích",
                fontSize = 13.sp,
                color = CyberMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── THÔNG BÁO LỖI (NẾU CÓ) ──
            AnimatedVisibility(visible = errorMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = CyberAccent.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, CyberAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Error",
                            tint = CyberAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // ── FORM NHẬP TÊN HIỂN THỊ (KHI ĐĂNG KÝ) ──
            AnimatedVisibility(visible = isSignUpMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Tên hiển thị", color = CyberMuted) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = CyberPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPrimary,
                        unfocusedBorderColor = CyberSurfaceLight,
                        focusedTextColor = CyberText,
                        unfocusedTextColor = CyberText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )
            }

            // ── FORM NHẬP EMAIL ──
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMessage = null },
                label = { Text("Email", color = CyberMuted) },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = CyberPrimary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = CyberSurfaceLight,
                    focusedTextColor = CyberText,
                    unfocusedTextColor = CyberText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ── FORM NHẬP MẬT KHẨU ──
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMessage = null },
                label = { Text("Mật khẩu", color = CyberMuted) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CyberPrimary) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Password",
                            tint = CyberMuted
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = CyberSurfaceLight,
                    focusedTextColor = CyberText,
                    unfocusedTextColor = CyberText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── NÚT ĐĂNG NHẬP / ĐĂNG KÝ CHÍNH ──
            Button(
                onClick = {
                    focusManager.clearFocus()
                    isLoading = true
                    errorMessage = null

                    if (isSignUpMode) {
                        viewModel.signUpWithEmail(email, password, displayName) { success, msg ->
                            isLoading = false
                            if (success) {
                                viewModel.navigateTo(AppScreen.HOME)
                            } else {
                                errorMessage = msg
                            }
                        }
                    } else {
                        viewModel.signInWithEmail(email, password) { success, msg ->
                            isLoading = false
                            if (success) {
                                viewModel.navigateTo(AppScreen.HOME)
                            } else {
                                errorMessage = msg
                            }
                        }
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(CyberPrimary, CyberSecondary))),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = CyberBlack, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = if (isSignUpMode) "ĐĂNG KÝ TÀI KHOẢN" else "ĐĂNG NHẬP",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── NÚT NÂNG CẤP MỐI CHUYỂN ĐỔI CHẾ ĐỘ ──
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSignUpMode) "Đã có tài khoản? " else "Chưa có tài khoản? ",
                    fontSize = 13.sp,
                    color = CyberMuted
                )
                Text(
                    text = if (isSignUpMode) "Đăng nhập ngay" else "Đăng ký mới",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberYellow,
                    modifier = Modifier.clickable {
                        isSignUpMode = !isSignUpMode
                        errorMessage = null
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(color = CyberSurfaceLight, thickness = 1.dp)

            Spacer(modifier = Modifier.height(20.dp))

            // ── NÚT TRẢI NGHIỆM NGAY (GUEST MODE - DÙNG THỬ KHÔNG CẦN EMAIL) ──
            OutlinedButton(
                onClick = {
                    isLoading = true
                    viewModel.continueAsGuest { success, _ ->
                        isLoading = false
                        viewModel.navigateTo(AppScreen.HOME)
                    }
                },
                border = BorderStroke(1.dp, CyberYellow),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RocketLaunch,
                    contentDescription = "Guest",
                    tint = CyberYellow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Trải Nghiệm Ngay (Guest Mode)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberYellow
                )
            }
        }
    }
}
