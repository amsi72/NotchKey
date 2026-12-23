package com.notchkey.app.ui.calibrate

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notchkey.app.R
import com.notchkey.app.data.model.TouchAreaConfig
import com.notchkey.app.data.model.TouchAreaMode
import com.notchkey.app.ui.components.NotchBackTopBar
import com.notchkey.app.ui.theme.NotchCardSurface
import com.notchkey.app.ui.theme.notchFilterChipColors
import com.notchkey.app.ui.theme.notchOutlinedButtonColors
import com.notchkey.app.ui.theme.notchSliderColors
import com.notchkey.app.ui.theme.notchSwitchColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TouchAreaAdjustScreen(
    config: TouchAreaConfig,
    onUpdateConfig: (TouchAreaConfig) -> Unit,
    onSetHighlight: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    DisposableEffect(Unit) {
        onSetHighlight(true)
        onDispose {
            onSetHighlight(false)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            NotchBackTopBar(
                title = stringResource(R.string.calibrate_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NotchCardSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.calibrate_presets),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val waterdropSelected = config.mode == TouchAreaMode.NOTCH && config.widthDp == 72 && config.heightDp == 36
                        FilterChip(
                            selected = waterdropSelected,
                            colors = notchFilterChipColors(),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = waterdropSelected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            onClick = {
                                onUpdateConfig(config.copy(mode = TouchAreaMode.NOTCH, offsetX = 0, offsetY = 0, widthDp = 72, heightDp = 36))
                            },
                            label = { Text(stringResource(R.string.preset_waterdrop)) }
                        )
                        val punchSelected = config.mode == TouchAreaMode.NOTCH && config.widthDp == 52 && config.heightDp == 36
                        FilterChip(
                            selected = punchSelected,
                            colors = notchFilterChipColors(),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = punchSelected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            onClick = {
                                onUpdateConfig(config.copy(mode = TouchAreaMode.NOTCH, offsetX = 0, offsetY = 0, widthDp = 52, heightDp = 36))
                            },
                            label = { Text(stringResource(R.string.preset_punch_hole)) }
                        )
                        val pillSelected = config.mode == TouchAreaMode.NOTCH && config.widthDp == 124 && config.heightDp == 38
                        FilterChip(
                            selected = pillSelected,
                            colors = notchFilterChipColors(),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = pillSelected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            onClick = {
                                onUpdateConfig(config.copy(mode = TouchAreaMode.NOTCH, offsetX = 0, offsetY = 0, widthDp = 124, heightDp = 38))
                            },
                            label = { Text(stringResource(R.string.preset_pill)) }
                        )
                        val touchBarSelected = config.mode == TouchAreaMode.TOUCH_BAR
                        FilterChip(
                            selected = touchBarSelected,
                            colors = notchFilterChipColors(),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = touchBarSelected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            onClick = {
                                onUpdateConfig(config.copy(mode = TouchAreaMode.TOUCH_BAR, offsetX = 0, offsetY = 0, widthDp = 360, heightDp = 36))
                            },
                            label = { Text(stringResource(R.string.preset_touch_bar)) }
                        )
                        val virtualSelected = config.mode == TouchAreaMode.VIRTUAL_HOLE
                        FilterChip(
                            selected = virtualSelected,
                            colors = notchFilterChipColors(),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = virtualSelected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            onClick = {
                                onUpdateConfig(config.copy(mode = TouchAreaMode.VIRTUAL_HOLE, offsetX = 0, offsetY = 20, widthDp = 64, heightDp = 40))
                            },
                            label = { Text(stringResource(R.string.preset_virtual)) }
                        )
                    }
                }
            }

            NotchCardSurface(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FineSliderRow(
                        label = stringResource(R.string.calibrate_pos_x, config.offsetX),
                        value = config.offsetX,
                        range = -400..400,
                        step = 4,
                        onValueChange = { onUpdateConfig(config.copy(offsetX = it)) }
                    )
                    FineSliderRow(
                        label = stringResource(R.string.calibrate_pos_y, config.offsetY),
                        value = config.offsetY,
                        range = 0..220,
                        step = 4,
                        onValueChange = { onUpdateConfig(config.copy(offsetY = it)) }
                    )
                    if (config.mode != TouchAreaMode.TOUCH_BAR) {
                        FineSliderRow(
                            label = stringResource(R.string.calibrate_width, config.widthDp),
                            value = config.widthDp,
                            range = 24..280,
                            step = 4,
                            onValueChange = { onUpdateConfig(config.copy(widthDp = it)) }
                        )
                    }
                    FineSliderRow(
                        label = stringResource(R.string.calibrate_height, config.heightDp),
                        value = config.heightDp,
                        range = 20..120,
                        step = 2,
                        onValueChange = { onUpdateConfig(config.copy(heightDp = it)) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.calibrate_highlight),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = config.showHighlight,
                            onCheckedChange = { onSetHighlight(it) },
                            colors = notchSwitchColors()
                        )
                    }

                    Text(
                        text = stringResource(R.string.calibrate_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    onUpdateConfig(
                        TouchAreaConfig(
                            mode = TouchAreaMode.NOTCH,
                            offsetX = 0,
                            offsetY = 0,
                            widthDp = 72,
                            heightDp = 36,
                            showHighlight = config.showHighlight
                        )
                    )
                },
                colors = notchOutlinedButtonColors(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.reset))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FineSliderRow(
    label: String,
    value: Int,
    range: IntRange,
    step: Int,
    onValueChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onValueChange((value - step).coerceIn(range.first, range.last)) }) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Slider(
                value = value.toFloat().coerceIn(range.first.toFloat(), range.last.toFloat()),
                onValueChange = { onValueChange(it.roundToInt().coerceIn(range.first, range.last)) },
                valueRange = range.first.toFloat()..range.last.toFloat(),
                colors = notchSliderColors(),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onValueChange((value + step).coerceIn(range.first, range.last)) }) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
