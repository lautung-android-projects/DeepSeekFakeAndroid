package com.lautung.deepseek_fake.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// DeepSeek brand colors - Dark theme
val DeepSeekBackground = Color(0xFF171717)
val DeepSeekSurface = Color(0xFF2B2B2B)
val DeepSeekPrimary = Color(0xFF2B9DDA)
val DeepSeekSecondary = Color(0xFF3EB8B0)
val DeepSeekOnPrimary = Color.White
val DeepSeekOnBackground = Color(0xFFE8E8E8)
val DeepSeekOnSurface = Color(0xFFE8E8E8)
val DeepSeekError = Color(0xFFE53935)
val DeepSeekUserBubble = Color(0xFF2B9DDA)
val DeepSeekAiBubble = Color(0xFF3A3A3A)

// Light theme colors
val LightBackground = Color(0xFFF5F5F5)
val LightSurface = Color(0xFFFFFFFF)
val LightPrimary = Color(0xFF2B9DDA)
val LightSecondary = Color(0xFF3EB8B0)
val LightOnPrimary = Color.White
val LightOnBackground = Color(0xFF1A1A1A)
val LightOnSurface = Color(0xFF1A1A1A)
val LightError = Color(0xFFE53935)
val LightUserBubble = Color(0xFF2B9DDA)
val LightAiBubble = Color(0xFFE8E8E8)

private val DarkColorScheme = darkColorScheme(
    primary = DeepSeekPrimary,
    secondary = DeepSeekSecondary,
    tertiary = DeepSeekSecondary,
    background = DeepSeekBackground,
    surface = DeepSeekSurface,
    onPrimary = DeepSeekOnPrimary,
    onSecondary = DeepSeekOnPrimary,
    onTertiary = DeepSeekOnPrimary,
    onBackground = DeepSeekOnBackground,
    onSurface = DeepSeekOnSurface,
    error = DeepSeekError,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = LightSecondary,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightAiBubble,
    onPrimary = LightOnPrimary,
    onSecondary = LightOnPrimary,
    onTertiary = LightOnPrimary,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface,
    error = LightError,
    onError = Color.White
)

@Composable
fun DeepSeekFakeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val backgroundColor = if (darkTheme) DeepSeekBackground else LightSurface
            window.statusBarColor = backgroundColor.toArgb()
            window.navigationBarColor = backgroundColor.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
