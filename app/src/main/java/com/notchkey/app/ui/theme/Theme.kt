package com.notchkey.app.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.notchkey.app.data.model.AppThemeMode

val LocalAppThemeMode = staticCompositionLocalOf { AppThemeMode.DARK }

private val DarkColors = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF6366F1),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFF0D1117),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF161E2E),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF222E44),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569),
    error = StatusDangerRed,
    onError = Color(0xFFFFFFFF)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF3F6FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2ECFA),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0xFF94A3B8),
    error = StatusDangerRed,
    onError = Color(0xFFFFFFFF)
)

private val AmoledColors = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF6366F1),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF0B101B),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF151E30),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155),
    error = StatusDangerRed,
    onError = Color(0xFFFFFFFF)
)

private val LiquidGlassColors = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF6366F1),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0x52050810),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xCC121B2E),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xAA1E293B),
    onSurfaceVariant = Color(0xFFE2E8F0),
    outline = Color(0x9993C5FD),
    error = StatusDangerRed,
    onError = Color(0xFFFFFFFF)
)

@Composable
fun NotchKeyTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.DARK -> DarkColors
        AppThemeMode.LIGHT -> LightColors
        AppThemeMode.AMOLED -> AmoledColors
        AppThemeMode.LIQUID_GLASS -> LiquidGlassColors
    }

    CompositionLocalProvider(
        LocalAppThemeMode provides themeMode,
        LocalContentColor provides colorScheme.onBackground
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NotchKeyTypography,
            content = content
        )
    }
}
