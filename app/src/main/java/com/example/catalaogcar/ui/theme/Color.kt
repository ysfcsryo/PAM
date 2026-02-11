package com.example.catalaogcar.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

val DarkBlue = Color(0xFF2D336B)
val MediumBlue = Color(0xFF7886C7)
val LightBlue = Color(0xFFA9B5DF)

// Dark theme colors
val DarkColorScheme = darkColorScheme(
    primary = DarkBlue,
    secondary = MediumBlue,
    tertiary = LightBlue,
    primaryContainer = DarkBlue,
    onPrimaryContainer = LightBlue,
    surface = Color(0xFF1A1C2E),
    background = Color(0xFF121212),
    onPrimary = LightBlue,
    onSecondary = Color.White,
    onTertiary = DarkBlue,
    onBackground = LightBlue,
    onSurface = LightBlue
)

// Light theme colors
val LightColorScheme = lightColorScheme(
    primary = DarkBlue,
    secondary = MediumBlue,
    tertiary = LightBlue,
    primaryContainer = MediumBlue,
    onPrimaryContainer = Color.White,
    surface = LightBlue.copy(alpha = 0.3f),
    background = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = DarkBlue,
    onSurface = DarkBlue
)

val DefaultPadding = 16.dp
val DefaultFontSize = 16.sp