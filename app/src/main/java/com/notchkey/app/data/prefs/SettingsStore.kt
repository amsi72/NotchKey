package com.notchkey.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.notchkey.app.data.model.AppThemeMode
import com.notchkey.app.data.model.DrawerConfig
import com.notchkey.app.data.model.GestureBinding
import com.notchkey.app.data.model.GestureType
import com.notchkey.app.data.model.NotchAction
import com.notchkey.app.data.model.TouchAreaConfig
import com.notchkey.app.data.model.TouchAreaMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.notchKeyDataStore: DataStore<Preferences> by preferencesDataStore(name = "notchkey_settings")

data class NotchKeySettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val languageCode: String = "pt",
    val hapticFeedback: Boolean = true,
    val pauseInLandscape: Boolean = true,
    val pocketMode: Boolean = true,
    val autoUpdateCheck: Boolean = true,
    val lastUpdateCheckMs: Long = 0L,
    val touchArea: TouchAreaConfig = TouchAreaConfig(),
    val drawerConfig: DrawerConfig = DrawerConfig(),
    val brightnessLow: Int = 20,
    val brightnessHigh: Int = 90,
    val bindings: Map<GestureType, GestureBinding> = defaultBindings()
) {
    companion object {
        fun defaultBindings(): Map<GestureType, GestureBinding> = mapOf(
            GestureType.SINGLE_TAP to GestureBinding(GestureType.SINGLE_TAP, NotchAction.SCROLL_TO_TOP),
            GestureType.LONG_PRESS to GestureBinding(GestureType.LONG_PRESS, NotchAction.TOGGLE_FLASHLIGHT),
            GestureType.DOUBLE_TAP to GestureBinding(GestureType.DOUBLE_TAP, NotchAction.SCREENSHOT),
            GestureType.SWIPE_RIGHT_TO_LEFT to GestureBinding(GestureType.SWIPE_RIGHT_TO_LEFT, NotchAction.MEDIA_NEXT),
            GestureType.SWIPE_LEFT_TO_RIGHT to GestureBinding(GestureType.SWIPE_LEFT_TO_RIGHT, NotchAction.MEDIA_PREVIOUS)
        )
    }
}

class SettingsStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val PAUSE_LANDSCAPE = booleanPreferencesKey("pause_landscape")
        val POCKET_MODE = booleanPreferencesKey("pocket_mode")
        val AUTO_UPDATE_CHECK = booleanPreferencesKey("auto_update_check")
        val LAST_UPDATE_CHECK_MS = longPreferencesKey("last_update_check_ms")

        val TOUCH_MODE = stringPreferencesKey("touch_mode")
        val TOUCH_OFFSET_X = intPreferencesKey("touch_offset_x")
        val TOUCH_OFFSET_Y = intPreferencesKey("touch_offset_y")
        val TOUCH_WIDTH_DP = intPreferencesKey("touch_width_dp")
        val TOUCH_HEIGHT_DP = intPreferencesKey("touch_height_dp")
        val TOUCH_HIGHLIGHT = booleanPreferencesKey("touch_highlight")

        val DRAWER_PACKAGES = stringPreferencesKey("drawer_packages")
        val DRAWER_ICON_SIZE = intPreferencesKey("drawer_icon_size")
        val DRAWER_ICON_PACK = stringPreferencesKey("drawer_icon_pack")

        val BRIGHTNESS_LOW = intPreferencesKey("brightness_low")
        val BRIGHTNESS_HIGH = intPreferencesKey("brightness_high")

        fun actionKey(gesture: GestureType) = stringPreferencesKey("gesture_${gesture.key}_action")
        fun extraKey(gesture: GestureType) = stringPreferencesKey("gesture_${gesture.key}_extra")
        fun extra2Key(gesture: GestureType) = stringPreferencesKey("gesture_${gesture.key}_extra2")
    }

    val settingsFlow: Flow<NotchKeySettings> = context.notchKeyDataStore.data.map { prefs ->
        val defaults = NotchKeySettings.defaultBindings()
        val bindings = GestureType.entries.associateWith { gesture ->
            val defaultBinding = defaults[gesture] ?: GestureBinding(gesture, NotchAction.NONE)
            val action = prefs[Keys.actionKey(gesture)]?.let { NotchAction.fromKey(it) } ?: defaultBinding.action
            val extra = prefs[Keys.extraKey(gesture)] ?: ""
            val extra2 = prefs[Keys.extra2Key(gesture)] ?: ""
            GestureBinding(gesture = gesture, action = action, extraValue = extra, extraSecondary = extra2)
        }

        val drawerPackagesRaw = prefs[Keys.DRAWER_PACKAGES].orEmpty()
        val drawerPackages = if (drawerPackagesRaw.isBlank()) {
            emptyList()
        } else {
            drawerPackagesRaw.split("|").filter { it.isNotBlank() }
        }

        NotchKeySettings(
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "pt",
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            pauseInLandscape = prefs[Keys.PAUSE_LANDSCAPE] ?: true,
            pocketMode = prefs[Keys.POCKET_MODE] ?: true,
            autoUpdateCheck = prefs[Keys.AUTO_UPDATE_CHECK] ?: true,
            lastUpdateCheckMs = prefs[Keys.LAST_UPDATE_CHECK_MS] ?: 0L,
            touchArea = TouchAreaConfig(
                mode = TouchAreaMode.fromKey(prefs[Keys.TOUCH_MODE]),
                offsetX = prefs[Keys.TOUCH_OFFSET_X] ?: 0,
                offsetY = prefs[Keys.TOUCH_OFFSET_Y] ?: 0,
                widthDp = (prefs[Keys.TOUCH_WIDTH_DP] ?: 72).coerceIn(24, 360),
                heightDp = (prefs[Keys.TOUCH_HEIGHT_DP] ?: 36).coerceIn(20, 120),
                showHighlight = prefs[Keys.TOUCH_HIGHLIGHT] ?: false
            ),
            drawerConfig = DrawerConfig(
                packages = drawerPackages,
                iconSizeDp = (prefs[Keys.DRAWER_ICON_SIZE] ?: 44).coerceIn(32, 64),
                iconPackPackage = prefs[Keys.DRAWER_ICON_PACK] ?: ""
            ),
            brightnessLow = (prefs[Keys.BRIGHTNESS_LOW] ?: 20).coerceIn(5, 95),
            brightnessHigh = (prefs[Keys.BRIGHTNESS_HIGH] ?: 90).coerceIn(10, 100),
            bindings = bindings
        )
    }

    suspend fun getSnapshot(): NotchKeySettings = settingsFlow.first()

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.notchKeyDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setLanguageCode(code: String) {
        context.notchKeyDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.notchKeyDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setPauseInLandscape(enabled: Boolean) {
        context.notchKeyDataStore.edit { it[Keys.PAUSE_LANDSCAPE] = enabled }
    }

    suspend fun setPocketMode(enabled: Boolean) {
        context.notchKeyDataStore.edit { it[Keys.POCKET_MODE] = enabled }
    }

    suspend fun setAutoUpdateCheck(enabled: Boolean) {
        context.notchKeyDataStore.edit { it[Keys.AUTO_UPDATE_CHECK] = enabled }
    }

    suspend fun setLastUpdateCheckMs(timestampMs: Long) {
        context.notchKeyDataStore.edit { it[Keys.LAST_UPDATE_CHECK_MS] = timestampMs }
    }

    suspend fun updateTouchArea(config: TouchAreaConfig) {
        context.notchKeyDataStore.edit { prefs ->
            prefs[Keys.TOUCH_MODE] = config.mode.key
            prefs[Keys.TOUCH_OFFSET_X] = config.offsetX
            prefs[Keys.TOUCH_OFFSET_Y] = config.offsetY
            prefs[Keys.TOUCH_WIDTH_DP] = config.widthDp.coerceIn(24, 360)
            prefs[Keys.TOUCH_HEIGHT_DP] = config.heightDp.coerceIn(20, 120)
            prefs[Keys.TOUCH_HIGHLIGHT] = config.showHighlight
        }
    }

    suspend fun setTouchMode(mode: TouchAreaMode) {
        context.notchKeyDataStore.edit { it[Keys.TOUCH_MODE] = mode.key }
    }

    suspend fun setTouchHighlight(show: Boolean) {
        context.notchKeyDataStore.edit { it[Keys.TOUCH_HIGHLIGHT] = show }
    }

    suspend fun updateDrawerConfig(config: DrawerConfig) {
        context.notchKeyDataStore.edit { prefs ->
            prefs[Keys.DRAWER_PACKAGES] = config.packages.joinToString("|")
            prefs[Keys.DRAWER_ICON_SIZE] = config.iconSizeDp.coerceIn(32, 64)
            prefs[Keys.DRAWER_ICON_PACK] = config.iconPackPackage
        }
    }

    suspend fun setBrightnessLevels(low: Int, high: Int) {
        context.notchKeyDataStore.edit { prefs ->
            prefs[Keys.BRIGHTNESS_LOW] = low.coerceIn(5, 95)
            prefs[Keys.BRIGHTNESS_HIGH] = high.coerceIn(10, 100)
        }
    }

    suspend fun setGestureBinding(
        gesture: GestureType,
        action: NotchAction,
        extraValue: String = "",
        extraSecondary: String = ""
    ) {
        context.notchKeyDataStore.edit { prefs ->
            prefs[Keys.actionKey(gesture)] = action.key
            prefs[Keys.extraKey(gesture)] = extraValue
            prefs[Keys.extra2Key(gesture)] = extraSecondary
        }
    }

    suspend fun applyFullSettings(settings: NotchKeySettings) {
        context.notchKeyDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = settings.themeMode.key
            prefs[Keys.LANGUAGE_CODE] = settings.languageCode
            prefs[Keys.HAPTIC_FEEDBACK] = settings.hapticFeedback
            prefs[Keys.PAUSE_LANDSCAPE] = settings.pauseInLandscape
            prefs[Keys.POCKET_MODE] = settings.pocketMode
            prefs[Keys.AUTO_UPDATE_CHECK] = settings.autoUpdateCheck
            prefs[Keys.TOUCH_MODE] = settings.touchArea.mode.key
            prefs[Keys.TOUCH_OFFSET_X] = settings.touchArea.offsetX
            prefs[Keys.TOUCH_OFFSET_Y] = settings.touchArea.offsetY
            prefs[Keys.TOUCH_WIDTH_DP] = settings.touchArea.widthDp.coerceIn(24, 360)
            prefs[Keys.TOUCH_HEIGHT_DP] = settings.touchArea.heightDp.coerceIn(20, 120)
            prefs[Keys.TOUCH_HIGHLIGHT] = false
            prefs[Keys.DRAWER_PACKAGES] = settings.drawerConfig.packages.joinToString("|")
            prefs[Keys.DRAWER_ICON_SIZE] = settings.drawerConfig.iconSizeDp.coerceIn(32, 64)
            prefs[Keys.DRAWER_ICON_PACK] = settings.drawerConfig.iconPackPackage
            prefs[Keys.BRIGHTNESS_LOW] = settings.brightnessLow.coerceIn(5, 95)
            prefs[Keys.BRIGHTNESS_HIGH] = settings.brightnessHigh.coerceIn(10, 100)
            settings.bindings.forEach { (gesture, binding) ->
                prefs[Keys.actionKey(gesture)] = binding.action.key
                prefs[Keys.extraKey(gesture)] = binding.extraValue
                prefs[Keys.extra2Key(gesture)] = binding.extraSecondary
            }
        }
    }
}
