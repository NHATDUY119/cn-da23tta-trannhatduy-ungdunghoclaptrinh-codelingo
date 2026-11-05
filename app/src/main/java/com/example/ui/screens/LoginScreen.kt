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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import kotlinx.coroutines.launch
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
    var showServerConfigDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // ── NÚT CẤU HÌNH SERVER RÕ RÀNG TRÊN MÀN HÌNH Đăng nhập ──
        Surface(
            onClick = { showServerConfigDialog = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 8.dp)
                .heightIn(min = 44.dp),
            shape = RoundedCornerShape(24.dp),
            color = IceBlueContainer,
            border = BorderStroke(1.dp, CyberSurfaceLight)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = "Cấu hình Server",
                    tint = CyberPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Máy chủ Cloud",
                    color = CyberPrimary,
                    fontSize = 13.sp,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CyberSurface)
                .border(1.dp, CyberSurfaceLight, RoundedCornerShape(28.dp))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── LINH VẬT CODELINGO (CYBER MASCOT) ──
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(IceBlueContainer)
                    .border(2.dp, CyberSurfaceLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.mascot_cyber_cat),
                    contentDescription = "CodeLingo Mascot",
                    modifier = Modifier.size(92.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CodeLingo",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = AppFont,
                color = CyberPrimary,
                letterSpacing = 0.sp
            )

            Text(
                text = if (isSignUpMode) "Tạo tài khoản mới để sao lưu tiến độ" else "Đăng nhập để đồng bộ thành tích",
                fontSize = 14.sp,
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
                    shape = RoundedCornerShape(16.dp),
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
                            fontSize = 14.sp,
                            color = CyberText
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

            // ── NÚT Đăng nhập / ĐĂNG KÝ CHÍNH ──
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
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyHeroBg),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth().padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = NavyHeroText, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = if (isSignUpMode) "Tạo tài khoản" else "Đăng nhập",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyHeroText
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
                    fontSize = 14.sp,
                    color = CyberMuted
                )
                Text(
                    text = if (isSignUpMode) "Đăng nhập ngay" else "Đăng ký mới",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberSecondary,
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
            Button(
                onClick = {
                    isLoading = true
                    viewModel.continueAsGuest { success, _ ->
                        isLoading = false
                        viewModel.navigateTo(AppScreen.HOME)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = IceBlueContainer,
                    contentColor = CyberPrimary
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RocketLaunch,
                    contentDescription = "Guest",
                    tint = CyberPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Học thử ngay",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberPrimary
                )
            }
        }

        // ── DIALOG CẤU HÌNH SERVER REST API TRỰC TIẾP ──
        if (showServerConfigDialog) {
            var tempUrl by remember { mutableStateOf(viewModel.customServerUrl) }
            var pingResult by remember { mutableStateOf<String?>(null) }
            var isPinging by remember { mutableStateOf(false) }
            val coroutineScope = rememberCoroutineScope()

            AlertDialog(
                onDismissRequest = { showServerConfigDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Dns, contentDescription = null, tint = CyberSecondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cấu hình Máy Chủ API", fontWeight = FontWeight.Bold, color = CyberText, fontSize = 16.sp)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Chọn hoặc nhập địa chỉ máy chủ Node.js REST API:",
                            fontSize = 14.sp,
                            color = CyberMuted
                        )
                        OutlinedTextField(
                            value = tempUrl,
                            onValueChange = { tempUrl = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("http://localhost:3000", fontSize = 12.sp) },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = AppFont,
                                fontSize = 14.sp,
                                color = CyberText
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { tempUrl = "https://codelingo-server.vercel.app" },
                                modifier = Modifier.weight(1.2f),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                            ) {
                                Text("☁️ Vercel Cloud", fontSize = 12.sp, color = CyberYellow, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { tempUrl = "http://localhost:3000" },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                            ) {
                                Text("USB (Cáp)", fontSize = 12.sp, color = CyberPrimary)
                            }
                            OutlinedButton(
                                onClick = { tempUrl = "http://192.168.0.105:3000" },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                            ) {
                                Text("Wi-Fi LAN", fontSize = 12.sp, color = CyberSecondary)
                            }
                        }
                        Button(
                            onClick = {
                                viewModel.updateCustomServerUrl(tempUrl)
                                isPinging = true
                                pingResult = "Đang kiểm tra..."
                                coroutineScope.launch {
                                    val (ok, msg) = com.example.data.api.ApiClient.pingServer(context)
                                    isPinging = false
                                    pingResult = msg
                                }
                            },
                            enabled = !isPinging,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary)
                        ) {
                            Text(if (isPinging) "Đang kiểm tra..." else "Kiểm tra kết nối (Ping)", color = CyberBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        if (pingResult != null) {
                            Text(
                                text = pingResult ?: "",
                                fontSize = 12.sp,
                                color = if (pingResult?.contains("thành công") == true) CyberPrimary else CyberAccent,
                                fontFamily = AppFont
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.updateCustomServerUrl(tempUrl)
                            showServerConfigDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary)
                    ) {
                        Text("Lưu & Đóng", color = CyberBlack, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = CyberSurface,
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}
