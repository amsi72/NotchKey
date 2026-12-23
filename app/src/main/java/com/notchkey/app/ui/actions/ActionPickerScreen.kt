package com.notchkey.app.ui.actions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notchkey.app.R
import com.notchkey.app.data.model.ActionCategory
import com.notchkey.app.data.model.GestureBinding
import com.notchkey.app.data.model.GestureType
import com.notchkey.app.data.model.NotchAction
import com.notchkey.app.ui.components.NotchBackTopBar
import com.notchkey.app.ui.components.actionIcon
import com.notchkey.app.ui.components.categoryAccentColor
import com.notchkey.app.ui.theme.NotchCardSurface
import com.notchkey.app.ui.theme.notchFilterChipColors
import com.notchkey.app.ui.theme.notchOutlinedTextFieldColors

@Composable
fun ActionPickerScreen(
    gesture: GestureType,
    currentBinding: GestureBinding,
    brightnessLow: Int,
    brightnessHigh: Int,
    onSelectSimpleAction: (NotchAction, String, String) -> Unit,
    onSaveBrightness: (Int, Int) -> Unit,
    onOpenAppSelector: () -> Unit,
    onOpenDrawerConfig: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ActionCategory?>(null) }

    var showQuickDialSheet by remember { mutableStateOf(false) }
    var showUrlSheet by remember { mutableStateOf(false) }
    var showAutomationSheet by remember { mutableStateOf(false) }
    var showBrightnessSheet by remember { mutableStateOf(false) }

    val filteredActions = remember(query, selectedCategory) {
        val q = query.trim().lowercase()
        NotchAction.entries.filter { action ->
            val catOk = selectedCategory == null || action.category == selectedCategory
            val title = context.getString(action.titleRes).lowercase()
            val desc = context.getString(action.descRes).lowercase()
            val queryOk = q.isBlank() || title.contains(q) || desc.contains(q)
            catOk && queryOk
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            NotchBackTopBar(
                title = "${stringResource(R.string.action_picker_title)} • ${stringResource(gesture.labelRes)}",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                singleLine = true,
                colors = notchOutlinedTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val allSelected = selectedCategory == null
                    FilterChip(
                        selected = allSelected,
                        onClick = { selectedCategory = null },
                        colors = notchFilterChipColors(),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = allSelected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        label = { Text(stringResource(R.string.cat_all)) }
                    )
                }
                items(ActionCategory.entries) { category ->
                    val catSelected = selectedCategory == category
                    FilterChip(
                        selected = catSelected,
                        onClick = { selectedCategory = category },
                        colors = notchFilterChipColors(),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = catSelected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        label = { Text(stringResource(category.labelRes)) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredActions, key = { it.key }) { action ->
                    val accent = categoryAccentColor(action.category)
                    val isSelected = currentBinding.action == action

                    NotchCardSurface(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            when (action) {
                                NotchAction.OPEN_APP -> onOpenAppSelector()
                                NotchAction.MINI_APP_DRAWER -> {
                                    onSelectSimpleAction(NotchAction.MINI_APP_DRAWER, "", "")
                                    onOpenDrawerConfig()
                                }
                                NotchAction.QUICK_DIAL -> showQuickDialSheet = true
                                NotchAction.OPEN_URL -> showUrlSheet = true
                                NotchAction.AUTOMATION_TASK -> showAutomationSheet = true
                                NotchAction.TOGGLE_BRIGHTNESS -> showBrightnessSheet = true
                                else -> {
                                    onSelectSimpleAction(action, "", "")
                                    onBack()
                                }
                            }
                        }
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = actionIcon(action),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(action.titleRes),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(action.descRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickDialSheet) {
        QuickDialConfigSheet(
            initialValue = if (currentBinding.action == NotchAction.QUICK_DIAL) currentBinding.extraValue else "",
            onDismiss = { showQuickDialSheet = false },
            onSave = { number ->
                showQuickDialSheet = false
                onSelectSimpleAction(NotchAction.QUICK_DIAL, number, "")
                onBack()
            }
        )
    }

    if (showUrlSheet) {
        UrlConfigSheet(
            initialUrl = if (currentBinding.action == NotchAction.OPEN_URL) currentBinding.extraValue else "",
            onDismiss = { showUrlSheet = false },
            onSave = { url ->
                showUrlSheet = false
                onSelectSimpleAction(NotchAction.OPEN_URL, url, "")
                onBack()
            }
        )
    }

    if (showAutomationSheet) {
        AutomationConfigSheet(
            initialAction = if (currentBinding.action == NotchAction.AUTOMATION_TASK) currentBinding.extraValue else "",
            initialPackage = if (currentBinding.action == NotchAction.AUTOMATION_TASK) currentBinding.extraSecondary else "",
            onDismiss = { showAutomationSheet = false },
            onSave = { act, pkg ->
                showAutomationSheet = false
                onSelectSimpleAction(NotchAction.AUTOMATION_TASK, act, pkg)
                onBack()
            }
        )
    }

    if (showBrightnessSheet) {
        BrightnessConfigSheet(
            initialLow = brightnessLow,
            initialHigh = brightnessHigh,
            onDismiss = { showBrightnessSheet = false },
            onSave = { low, high ->
                showBrightnessSheet = false
                onSaveBrightness(low, high)
                onSelectSimpleAction(NotchAction.TOGGLE_BRIGHTNESS, "", "")
                onBack()
            }
        )
    }
}
