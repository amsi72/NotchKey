package com.notchkey.app.ui.home

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.notchkey.app.R
import com.notchkey.app.data.model.GestureType
import com.notchkey.app.data.model.NotchAction
import com.notchkey.app.data.model.TouchAreaMode
import com.notchkey.app.data.prefs.NotchKeySettings
import com.notchkey.app.service.NotchAccessibilityService
import com.notchkey.app.ui.components.GestureActionCard
import com.notchkey.app.ui.components.ServiceStatusHeader
import com.notchkey.app.ui.theme.NotchCardSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    settings: NotchKeySettings,
    onSelectTouchMode: (TouchAreaMode) -> Unit,
    onOpenCalibrate: () -> Unit,
    onOpenActionPicker: (GestureType) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAbout: () -> Unit,
    onChangeLanguage: (String) -> Unit
) {
    val context = LocalContext.current
    val isServiceActive by NotchAccessibilityService.isRunning.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(R.string.menu_settings)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_settings)) },
                                leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenSettings()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_permissions)) },
                                leadingIcon = { Icon(Icons.Rounded.Security, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenPermissions()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_backup)) },
                                leadingIcon = { Icon(Icons.Rounded.Backup, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenSettings()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_language)) },
                                leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    showLanguageDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_support)) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_support),
                                        contentDescription = null,
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onOpenSupport()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_about)) },
                                leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onOpenAbout()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NotchCardSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ServiceStatusHeader(
                            isActive = isServiceActive,
                            onEnableClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                }
                            }
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.touch_mode_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TouchAreaMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = settings.touchArea.mode == mode,
                                        onClick = { onSelectTouchMode(mode) },
                                        label = {
                                            Text(
                                                text = stringResource(mode.labelRes),
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenCalibrate,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(text = stringResource(R.string.calibrate_touch_area))
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.gestures_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                )
            }

            items(GestureType.entries, key = { it.key }) { gesture ->
                val binding = settings.bindings[gesture] ?: return@items
                val extraSummary = remember(binding, settings.drawerConfig.packages) {
                    when (binding.action) {
                        NotchAction.OPEN_APP -> {
                            runCatching {
                                val appInfo = context.packageManager.getApplicationInfo(binding.extraValue, 0)
                                context.packageManager.getApplicationLabel(appInfo).toString()
                            }.getOrNull()
                        }
                        NotchAction.QUICK_DIAL, NotchAction.OPEN_URL, NotchAction.AUTOMATION_TASK -> {
                            binding.extraValue.takeIf { it.isNotBlank() }
                        }
                        NotchAction.MINI_APP_DRAWER -> {
                            if (settings.drawerConfig.packages.isNotEmpty()) {
                                "${settings.drawerConfig.packages.size} apps"
                            } else {
                                null
                            }
                        }
                        NotchAction.TOGGLE_BRIGHTNESS -> "${settings.brightnessLow}% / ${settings.brightnessHigh}%"
                        else -> null
                    }
                }

                GestureActionCard(
                    binding = binding,
                    extraSummary = extraSummary,
                    onEditClick = { onOpenActionPicker(gesture) },
                    onTestClick = {
                        val triggered = NotchAccessibilityService.triggerTestGesture(gesture)
                        if (!triggered) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.service_inactive_desc),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showLanguageDialog) {
        val options = listOf(
            "pt" to R.string.lang_pt,
            "en" to R.string.lang_en,
            "es" to R.string.lang_es
        )
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.language_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.forEach { (code, labelRes) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.languageCode == code,
                                onClick = {
                                    showLanguageDialog = false
                                    onChangeLanguage(code)
                                }
                            )
                            Text(
                                text = stringResource(labelRes),
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }
}
