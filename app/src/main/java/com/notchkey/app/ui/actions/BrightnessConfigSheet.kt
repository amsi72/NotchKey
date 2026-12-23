package com.notchkey.app.ui.actions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notchkey.app.R
import com.notchkey.app.ui.theme.notchOutlinedButtonColors
import com.notchkey.app.ui.theme.notchPrimaryButtonColors
import com.notchkey.app.ui.theme.notchSliderColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrightnessConfigSheet(
    initialLow: Int,
    initialHigh: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var low by remember { mutableIntStateOf(initialLow.coerceIn(5, 90)) }
    var high by remember { mutableIntStateOf(initialHigh.coerceIn(15, 100)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.brightness_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column {
                Text(
                    text = stringResource(R.string.brightness_low, low),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Slider(
                    value = low.toFloat(),
                    onValueChange = {
                        low = it.roundToInt().coerceIn(5, 90)
                        if (high <= low) high = (low + 10).coerceAtMost(100)
                    },
                    valueRange = 5f..90f,
                    colors = notchSliderColors()
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.brightness_high, high),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Slider(
                    value = high.toFloat(),
                    onValueChange = {
                        high = it.roundToInt().coerceIn(15, 100)
                        if (low >= high) low = (high - 10).coerceAtLeast(5)
                    },
                    valueRange = 15f..100f,
                    colors = notchSliderColors()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    colors = notchOutlinedButtonColors(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.cancel))
                }
                Button(
                    onClick = { onSave(low, high) },
                    colors = notchPrimaryButtonColors(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}
