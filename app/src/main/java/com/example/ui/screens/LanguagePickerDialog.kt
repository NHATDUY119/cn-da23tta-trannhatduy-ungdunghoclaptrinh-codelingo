package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.JetBrainsMonoFont
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import com.example.data.*
import com.example.ui.theme.*
import com.example.utils.SoundPlayer
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

import com.example.ui.theme.*
import com.example.ui.*

@Composable
fun LanguagePickerDialog(
    currentLanguage: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neonGlow(color = CyberSecondary.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.5f, backgroundAlpha = 0.5f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "HỌC NGÔN NGỮ NÀO?",
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CyberSecondary
                )
                
                // Python Selector
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect("Python") }
                        .glassmorphism(
                            shape = RoundedCornerShape(12.dp), 
                            borderAlpha = if (currentLanguage == "Python") 0.8f else 0.3f, 
                            backgroundAlpha = if (currentLanguage == "Python") 0.4f else 0.1f
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🐍", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Python 3 Core",
                                color = CyberText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Mô hình kịch bản, cú pháp vi mô.",
                                color = CyberMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // C Selector
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect("C") }
                        .glassmorphism(
                            shape = RoundedCornerShape(12.dp), 
                            borderAlpha = if (currentLanguage == "C") 0.8f else 0.3f, 
                            backgroundAlpha = if (currentLanguage == "C") 0.4f else 0.1f
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "💾", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "C Programming",
                                color = CyberText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Quản lý bộ nhớ, con trỏ dữ liệu.",
                                color = CyberMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                
                KeycapButton(
                    onClick = onDismiss,
                    containerColor = CyberSecondary,
                    accentColor = CyberSecondary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ĐÓNG", color = CyberBlack, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}

