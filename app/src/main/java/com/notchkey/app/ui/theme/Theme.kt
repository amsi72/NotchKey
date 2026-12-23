package com.notchkey.app.ui.theme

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
    primary = DarkPrimary,
    onPrimary = Color.White,
    secondary = DarkSecondary,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = StatusDangerRed,
    onError = Color.White
)

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    secondary = LightSecondary,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = StatusDangerRed,
    onError = Color.White
)

private val AmoledColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color.White,
    secondary = DarkSecondary,
    onSecondary = Color.White,
    background = AmoledBackground,
    onBackground = DarkOnBackground,
    surface = AmoledSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = AmoledSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = AmoledOutline,
    error = StatusDangerRed,
    onError = Color.White
)

private val LiquidGlassColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color.White,
    secondary = DarkSecondary,
    onSecondary = Color.White,
    background = Color(0x52050810),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0x99121B2E),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0x881E293B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0x7793C5FD),
    error = StatusDangerRed,
    onError = Color.White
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

    CompositionLocalProvider(LocalAppThemeMode provides themeMode) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NotchKeyTypography,
            content = content
        )
    }
}
