package com.notchkey.app.ui.system

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notchkey.app.BuildConfig
import com.notchkey.app.R
import com.notchkey.app.engine.ReleaseInfo
import com.notchkey.app.engine.UpdateChecker
import com.notchkey.app.ui.components.NotchCloseOnlyTopBar
import com.notchkey.app.ui.theme.notchPrimaryButtonColors
import com.notchkey.app.ui.theme.notchSwitchColors
import kotlinx.coroutines.launch

private const val GITHUB_URL = "https://github.com/amsi72/NotchKey"
private const val PRIVACY_URL = "https://github.com/amsi72/NotchKey/blob/main/PRIVACY.md"
private const val CONTACT_EMAIL = "amsi72@111072.xyz"

@Composable
fun AboutScreen(
    autoUpdateEnabled: Boolean,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onOpenPrivacyPolicy: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val updateChecker = remember { UpdateChecker(context) }

    var historyExpanded by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }
    var availableRelease by remember { mutableStateOf<ReleaseInfo?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            NotchCloseOnlyTopBar(
                title = stringResource(R.string.about_title),
                onClose = onClose
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Top centered branding
            Image(
                painter = painterResource(R.drawable.ic_about_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.about_version_format,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Clean flat actions list matching official AMSI72 standard
            AboutActionRow(
                icon = Icons.Outlined.Code,
                title = stringResource(R.string.about_github),
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
                    }
                }
            )
            AboutActionRow(
                icon = Icons.Outlined.Email,
                title = stringResource(R.string.about_feedback),
                onClick = {
                    val mailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CONTACT_EMAIL")).apply {
                        putExtra(Intent.EXTRA_SUBJECT, "NotchKey v${BuildConfig.VERSION_NAME}")
                    }
                    runCatching { context.startActivity(mailIntent) }
                }
            )
            AboutActionRow(
                icon = Icons.Outlined.PrivacyTip,
                title = stringResource(R.string.about_privacy),
                onClick = { onOpenPrivacyPolicy(PRIVACY_URL) }
            )

            // Verificacao automatica (no left icon, blue switch on the right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.about_auto_update),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = autoUpdateEnabled,
                    onCheckedChange = onToggleAutoUpdate,
                    colors = notchSwitchColors()
                )
            }

            AboutActionRow(
                icon = Icons.Outlined.SystemUpdate,
                title = if (isChecking) {
                    stringResource(R.string.update_checking)
                } else {
                    stringResource(R.string.about_check_update)
                },
                onClick = {
                    if (isChecking) return@AboutActionRow
                    isChecking = true
                    scope.launch {
                        val release = updateChecker.checkLatestRelease()
                        isChecking = false
                        if (release != null) {
                            availableRelease = release
                        } else {
                            Toast.makeText(
                                context,
                                context.getString(R.string.update_up_to_date),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            )

            // Expandable Version History (collapsed by default, no left icon)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { historyExpanded = !historyExpanded }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.about_version_history),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (historyExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = historyExpanded) {
                Text(
                    text = stringResource(R.string.about_changelog),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Official centered AMSI72 footer
            Image(
                painter = painterResource(R.drawable.amsi72),
                contentDescription = stringResource(R.string.about_developer),
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.about_made_with),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.about_developer),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            )
            Text(
                text = stringResource(R.string.about_copyright),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.about_rights),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    val release = availableRelease
    if (release != null) {
        AlertDialog(
            onDismissRequest = { availableRelease = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = stringResource(R.string.update_available_title, release.versionName),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = release.changelog.ifBlank { stringResource(R.string.update_download_install) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    colors = notchPrimaryButtonColors(),
                    onClick = {
                        val apkUrl = release.downloadUrl
                        availableRelease = null
                        if (apkUrl.isNullOrBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.releasePageUrl)))
                            }
                            return@Button
                        }
                        if (!context.packageManager.canRequestPackageInstalls()) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.update_install_permission),
                                Toast.LENGTH_LONG
                            ).show()
                            val permIntent = Intent(
                                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:${context.packageName}")
                            )
                            runCatching { context.startActivity(permIntent) }
                            return@Button
                        }
                        Toast.makeText(
                            context,
                            context.getString(R.string.update_downloading),
                            Toast.LENGTH_SHORT
                        ).show()
                        scope.launch {
                            val ok = updateChecker.downloadAndInstallApk(apkUrl)
                            if (ok) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.update_install_started),
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.releasePageUrl)))
                                }
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.update_download_install))
                }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    onClick = {
                        val url = release.releasePageUrl
                        availableRelease = null
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }
                ) {
                    Text(stringResource(R.string.update_open_release))
                }
            }
        )
    }
}

@Composable
private fun AboutActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
