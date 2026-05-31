package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

data class CodeLingoColors(
    val cyberBlack: Color,
    val cyberSurface: Color,
    val cyberSurfaceLight: Color,
    val cyberPrimary: Color,
    val cyberSecondary: Color,
    val cyberAccent: Color,
    val cyberYellow: Color,
    val cyberPink: Color,
    val cyberText: Color,
    val cyberMuted: Color,
    val keycapShadow: Color,
    val systemProgressStart: Color,
    val systemProgressEnd: Color
)

val LocalCodeLingoColors = compositionLocalOf<CodeLingoColors> { error("No colors provided") }

// The old static colors are now dynamic Composable getters pointing to the current theme!
val CyberBlack: Color @Composable get() = LocalCodeLingoColors.current.cyberBlack
val CyberSurface: Color @Composable get() = LocalCodeLingoColors.current.cyberSurface
val CyberSurfaceLight: Color @Composable get() = LocalCodeLingoColors.current.cyberSurfaceLight
val CyberPrimary: Color @Composable get() = LocalCodeLingoColors.current.cyberPrimary
val CyberSecondary: Color @Composable get() = LocalCodeLingoColors.current.cyberSecondary
val CyberAccent: Color @Composable get() = LocalCodeLingoColors.current.cyberAccent
val CyberYellow: Color @Composable get() = LocalCodeLingoColors.current.cyberYellow
val CyberPink: Color @Composable get() = LocalCodeLingoColors.current.cyberPink
val CyberText: Color @Composable get() = LocalCodeLingoColors.current.cyberText
val CyberMuted: Color @Composable get() = LocalCodeLingoColors.current.cyberMuted
val KeycapShadow: Color @Composable get() = LocalCodeLingoColors.current.keycapShadow
val SystemProgressStart: Color @Composable get() = LocalCodeLingoColors.current.systemProgressStart
val SystemProgressEnd: Color @Composable get() = LocalCodeLingoColors.current.systemProgressEnd
