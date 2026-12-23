package com.notchkey.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RecentActors
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notchkey.app.R
import com.notchkey.app.data.model.ActionCategory
import com.notchkey.app.data.model.GestureBinding
import com.notchkey.app.data.model.NotchAction
import com.notchkey.app.ui.theme.NotchCardSurface

fun actionIcon(action: NotchAction): ImageVector = when (action) {
    NotchAction.NONE -> Icons.Rounded.Block
    NotchAction.SCROLL_TO_TOP -> Icons.Rounded.KeyboardDoubleArrowUp
    NotchAction.MINI_APP_DRAWER -> Icons.Rounded.Apps
    NotchAction.AUTOMATION_TASK -> Icons.Rounded.AutoAwesome
    NotchAction.SCREENSHOT -> Icons.Rounded.Screenshot
    NotchAction.TOGGLE_FLASHLIGHT -> Icons.Rounded.FlashlightOn
    NotchAction.POWER_MENU -> Icons.Rounded.PowerSettingsNew
    NotchAction.QUICK_DIAL -> Icons.Rounded.Call
    NotchAction.NEW_SMS -> Icons.Rounded.Sms
    NotchAction.OPEN_CAMERA -> Icons.Rounded.CameraAlt
    NotchAction.RECENT_APPS -> Icons.Rounded.RecentActors
    NotchAction.OPEN_APP -> Icons.Rounded.Launch
    NotchAction.AUTO_ROTATE -> Icons.Rounded.ScreenRotation
    NotchAction.TOGGLE_DND -> Icons.Rounded.DoNotDisturbOn
    NotchAction.QR_SCANNER -> Icons.Rounded.QrCodeScanner
    NotchAction.OPEN_URL -> Icons.Rounded.Language
    NotchAction.MEDIA_PLAY_PAUSE -> Icons.Rounded.PlayArrow
    NotchAction.MEDIA_NEXT -> Icons.Rounded.SkipNext
    NotchAction.MEDIA_PREVIOUS -> Icons.Rounded.SkipPrevious
    NotchAction.TOGGLE_BRIGHTNESS -> Icons.Rounded.Brightness6
    NotchAction.TOGGLE_SOUND_MUTE -> Icons.Rounded.VolumeOff
    NotchAction.TOGGLE_SOUND_VIBRATE -> Icons.Rounded.Vibration
    NotchAction.LOCK_SCREEN -> Icons.Rounded.Lock
}

@Composable
fun categoryAccentColor(category: ActionCategory): Color {
    val isLight = com.notchkey.app.ui.theme.LocalAppThemeMode.current == com.notchkey.app.data.model.AppThemeMode.LIGHT
    return if (isLight) {
        when (category) {
            ActionCategory.DEFAULT -> Color(0xFF2563EB)
            ActionCategory.EXCLUSIVE -> Color(0xFF7C3AED)
            ActionCategory.ACTIONS -> Color(0xFFD97706)
            ActionCategory.COMMUNICATION -> Color(0xFF059669)
            ActionCategory.ACCESS -> Color(0xFF0891B2)
            ActionCategory.MODES -> Color(0xFFDB2777)
            ActionCategory.TOOLS -> Color(0xFF4F46E5)
            ActionCategory.MEDIA -> Color(0xFFE11D48)
            ActionCategory.SYSTEM -> Color(0xFF475569)
        }
    } else {
        when (category) {
            ActionCategory.DEFAULT -> Color(0xFF60A5FA)
            ActionCategory.EXCLUSIVE -> Color(0xFFA78BFA)
            ActionCategory.ACTIONS -> Color(0xFFFBBF24)
            ActionCategory.COMMUNICATION -> Color(0xFF34D399)
            ActionCategory.ACCESS -> Color(0xFF22D3EE)
            ActionCategory.MODES -> Color(0xFFF472B6)
            ActionCategory.TOOLS -> Color(0xFF818CF8)
            ActionCategory.MEDIA -> Color(0xFFFB7185)
            ActionCategory.SYSTEM -> Color(0xFF94A3B8)
        }
    }
}

@Composable
fun GestureActionCard(
    binding: GestureBinding,
    extraSummary: String?,
    onEditClick: () -> Unit,
    onTestClick: () -> Unit
) {
    val accent = categoryAccentColor(binding.action.category)
    NotchCardSurface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onEditClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = actionIcon(binding.action),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(binding.gesture.labelRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(binding.action.titleRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .background(accent.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                    if (!extraSummary.isNullOrBlank()) {
                        Text(
                            text = extraSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (binding.action != NotchAction.NONE) {
                IconButton(onClick = onTestClick) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = stringResource(R.string.test_action),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
