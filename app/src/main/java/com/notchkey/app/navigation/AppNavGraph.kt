package com.notchkey.app.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.notchkey.app.data.backup.BackupRestoreManager
import com.notchkey.app.data.model.GestureBinding
import com.notchkey.app.data.model.GestureType
import com.notchkey.app.data.model.NotchAction
import com.notchkey.app.data.prefs.NotchKeySettings
import com.notchkey.app.data.prefs.SettingsStore
import com.notchkey.app.ui.actions.ActionPickerScreen
import com.notchkey.app.ui.actions.AppSelectorScreen
import com.notchkey.app.ui.actions.DrawerConfigScreen
import com.notchkey.app.ui.calibrate.TouchAreaAdjustScreen
import com.notchkey.app.ui.home.HomeScreen
import com.notchkey.app.ui.permissions.PermissionsScreen
import com.notchkey.app.ui.settings.SettingsScreen
import com.notchkey.app.ui.system.AboutScreen
import com.notchkey.app.ui.system.LicensesScreen
import com.notchkey.app.ui.system.PolicyWebViewScreen
import com.notchkey.app.ui.system.SupportScreen
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val CALIBRATE = "calibrate"
    const val SETTINGS = "settings"
    const val PERMISSIONS = "permissions"
    const val SUPPORT = "support"
    const val ABOUT = "about"
    const val LICENSES = "licenses"
    const val DRAWER_CONFIG = "drawer_config"
    const val ACTION_PICKER = "action_picker/{gestureKey}"
    const val APP_SELECTOR = "app_selector/{target}"
    const val POLICY = "policy/{url}"

    fun actionPicker(gesture: GestureType) = "action_picker/${gesture.key}"
    fun appSelectorForGesture(gesture: GestureType) = "app_selector/gesture_${gesture.key}"
    fun appSelectorForDrawer() = "app_selector/drawer"
    fun policy(url: String) = "policy/${Uri.encode(url)}"
}

@Composable
fun AppNavGraph(
    settings: NotchKeySettings,
    settingsStore: SettingsStore,
    backupManager: BackupRestoreManager,
    onLanguageChanged: (String) -> Unit
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                settings = settings,
                onSelectTouchMode = { mode ->
                    scope.launch { settingsStore.setTouchMode(mode) }
                },
                onOpenCalibrate = { navController.navigate(Routes.CALIBRATE) },
                onOpenActionPicker = { gesture ->
                    navController.navigate(Routes.actionPicker(gesture))
                },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                onOpenSupport = { navController.navigate(Routes.SUPPORT) },
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
                onChangeLanguage = { code ->
                    scope.launch {
                        settingsStore.setLanguageCode(code)
                        onLanguageChanged(code)
                    }
                }
            )
        }

        composable(Routes.CALIBRATE) {
            TouchAreaAdjustScreen(
                config = settings.touchArea,
                onUpdateConfig = { cfg ->
                    scope.launch { settingsStore.updateTouchArea(cfg) }
                },
                onSetHighlight = { show ->
                    scope.launch { settingsStore.setTouchHighlight(show) }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                backupManager = backupManager,
                onSelectTheme = { mode ->
                    scope.launch { settingsStore.setThemeMode(mode) }
                },
                onToggleHaptic = { enabled ->
                    scope.launch { settingsStore.setHapticFeedback(enabled) }
                },
                onTogglePauseLandscape = { enabled ->
                    scope.launch { settingsStore.setPauseInLandscape(enabled) }
                },
                onTogglePocketMode = { enabled ->
                    scope.launch { settingsStore.setPocketMode(enabled) }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PERMISSIONS) {
            PermissionsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.SUPPORT) {
            SupportScreen(onClose = { navController.popBackStack() })
        }

        composable(Routes.ABOUT) {
            AboutScreen(
                autoUpdateEnabled = settings.autoUpdateCheck,
                onToggleAutoUpdate = { enabled ->
                    scope.launch { settingsStore.setAutoUpdateCheck(enabled) }
                },
                onOpenPrivacyPolicy = { url ->
                    navController.navigate(Routes.policy(url))
                },
                onClose = { navController.popBackStack() }
            )
        }

        composable(Routes.LICENSES) {
            LicensesScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.POLICY,
            arguments = listOf(navArgument("url") { type = NavType.StringType })
        ) { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("url").orEmpty()
            val url = Uri.decode(encoded).ifBlank { "https://github.com/amsi72/NotchKey/blob/main/PRIVACY.md" }
            PolicyWebViewScreen(
                url = url,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.ACTION_PICKER,
            arguments = listOf(navArgument("gestureKey") { type = NavType.StringType })
        ) { backStackEntry ->
            val gesture = GestureType.fromKey(backStackEntry.arguments?.getString("gestureKey"))
            val binding = settings.bindings[gesture] ?: GestureBinding(gesture)
            ActionPickerScreen(
                gesture = gesture,
                currentBinding = binding,
                brightnessLow = settings.brightnessLow,
                brightnessHigh = settings.brightnessHigh,
                onSelectSimpleAction = { action, extra1, extra2 ->
                    scope.launch {
                        settingsStore.setGestureBinding(
                            gesture = gesture,
                            action = action,
                            extraValue = extra1,
                            extraSecondary = extra2
                        )
                    }
                },
                onSaveBrightness = { low, high ->
                    scope.launch { settingsStore.setBrightnessLevels(low, high) }
                },
                onOpenAppSelector = {
                    navController.navigate(Routes.appSelectorForGesture(gesture))
                },
                onOpenDrawerConfig = {
                    navController.navigate(Routes.DRAWER_CONFIG)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DRAWER_CONFIG) {
            DrawerConfigScreen(
                config = settings.drawerConfig,
                onUpdateConfig = { cfg ->
                    scope.launch { settingsStore.updateDrawerConfig(cfg) }
                },
                onAddAppClick = {
                    navController.navigate(Routes.appSelectorForDrawer())
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.APP_SELECTOR,
            arguments = listOf(navArgument("target") { type = NavType.StringType })
        ) { backStackEntry ->
            val target = backStackEntry.arguments?.getString("target").orEmpty()
            val isDrawerTarget = target == "drawer"
            AppSelectorScreen(
                multiSelect = isDrawerTarget,
                initialSelectedPackages = if (isDrawerTarget) settings.drawerConfig.packages else emptyList(),
                onAppSelected = { packageName ->
                    scope.launch {
                        if (isDrawerTarget) {
                            val current = settings.drawerConfig.packages.toMutableList()
                            if (!current.contains(packageName)) {
                                current.add(packageName)
                                settingsStore.updateDrawerConfig(settings.drawerConfig.copy(packages = current))
                            }
                        } else if (target.startsWith("gesture_")) {
                            val gesture = GestureType.fromKey(target.removePrefix("gesture_"))
                            settingsStore.setGestureBinding(
                                gesture = gesture,
                                action = NotchAction.OPEN_APP,
                                extraValue = packageName
                            )
                        }
                    }
                    navController.popBackStack()
                },
                onMultipleAppsSelected = { packages ->
                    scope.launch {
                        settingsStore.updateDrawerConfig(
                            settings.drawerConfig.copy(packages = packages.distinct())
                        )
                    }
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
