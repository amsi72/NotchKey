package com.notchkey.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.notchkey.app.data.model.AppThemeMode

@Composable
fun NotchCardSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val themeMode = LocalAppThemeMode.current
    val shape = RoundedCornerShape(cornerRadius)

    val containerModifier = when (themeMode) {
        AppThemeMode.LIQUID_GLASS -> {
            val glassBrush = Brush.linearGradient(
                colors = listOf(
                    Color(0xA6152238),
                    Color(0x850F172A)
                )
            )
            val specularBorder = Brush.linearGradient(
                colors = listOf(
                    Color(0xAA93C5FD),
                    Color(0x443B82F6),
                    Color(0x886366F1)
                )
            )
            modifier
                .clip(shape)
                .background(brush = glassBrush, shape = shape)
                .border(width = 1.2.dp, brush = specularBorder, shape = shape)
        }
        AppThemeMode.AMOLED -> {
            modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface, shape)
                .border(BorderStroke(1.dp, AmoledOutline), shape)
        }
        else -> {
            modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface, shape)
                .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)), shape)
        }
    }

    val finalModifier = if (onClick != null) {
        containerModifier.clickable(onClick = onClick)
    } else {
        containerModifier
    }

    Box(modifier = finalModifier, content = content)
}
