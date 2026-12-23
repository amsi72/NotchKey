package com.notchkey.app.data.backup

import android.content.Context
import android.net.Uri
import com.notchkey.app.data.model.AppThemeMode
import com.notchkey.app.data.model.DrawerConfig
import com.notchkey.app.data.model.GestureBinding
import com.notchkey.app.data.model.GestureType
import com.notchkey.app.data.model.NotchAction
import com.notchkey.app.data.model.TouchAreaConfig
import com.notchkey.app.data.model.TouchAreaMode
import com.notchkey.app.data.prefs.NotchKeySettings
import com.notchkey.app.data.prefs.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class BackupRestoreManager(
    private val context: Context,
    private val settingsStore: SettingsStore
) {

    suspend fun exportToUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val current = settingsStore.getSnapshot()
            val root = JSONObject().apply {
                put("schemaVersion", 1)
                put("themeMode", current.themeMode.key)
                put("languageCode", current.languageCode)
                put("hapticFeedback", current.hapticFeedback)
                put("pauseInLandscape", current.pauseInLandscape)
                put("pocketMode", current.pocketMode)
                put("autoUpdateCheck", current.autoUpdateCheck)
                put("brightnessLow", current.brightnessLow)
                put("brightnessHigh", current.brightnessHigh)

                put("touchArea", JSONObject().apply {
                    put("mode", current.touchArea.mode.key)
                    put("offsetX", current.touchArea.offsetX)
                    put("offsetY", current.touchArea.offsetY)
                    put("widthDp", current.touchArea.widthDp)
                    put("heightDp", current.touchArea.heightDp)
                })

                put("drawer", JSONObject().apply {
                    put("packages", JSONArray(current.drawerConfig.packages))
                    put("iconSizeDp", current.drawerConfig.iconSizeDp)
                    put("iconPackPackage", current.drawerConfig.iconPackPackage)
                })

                val bindingsObj = JSONObject()
                current.bindings.forEach { (gesture, binding) ->
                    bindingsObj.put(gesture.key, JSONObject().apply {
                        put("action", binding.action.key)
                        put("extraValue", binding.extraValue)
                        put("extraSecondary", binding.extraSecondary)
                    })
                }
                put("bindings", bindingsObj)
            }

            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(root.toString(2).toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: return@withContext false
            true
        }.getOrDefault(false)
    }

    suspend fun importFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val jsonText = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: return@withContext false

            val root = JSONObject(jsonText)
            val touchObj = root.optJSONObject("touchArea")
            val drawerObj = root.optJSONObject("drawer")
            val bindingsObj = root.optJSONObject("bindings")

            val drawerPackages = mutableListOf<String>()
            val arr = drawerObj?.optJSONArray("packages")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val pkg = arr.optString(i)
                    if (pkg.isNotBlank()) drawerPackages.add(pkg)
                }
            }

            val bindings = GestureType.entries.associateWith { gesture ->
                val item = bindingsObj?.optJSONObject(gesture.key)
                GestureBinding(
                    gesture = gesture,
                    action = NotchAction.fromKey(item?.optString("action")),
                    extraValue = item?.optString("extraValue").orEmpty(),
                    extraSecondary = item?.optString("extraSecondary").orEmpty()
                )
            }

            val restored = NotchKeySettings(
                themeMode = AppThemeMode.fromKey(root.optString("themeMode")),
                languageCode = root.optString("languageCode", "pt").ifBlank { "pt" },
                hapticFeedback = root.optBoolean("hapticFeedback", true),
                pauseInLandscape = root.optBoolean("pauseInLandscape", true),
                pocketMode = root.optBoolean("pocketMode", true),
                autoUpdateCheck = root.optBoolean("autoUpdateCheck", true),
                brightnessLow = root.optInt("brightnessLow", 20),
                brightnessHigh = root.optInt("brightnessHigh", 90),
                touchArea = TouchAreaConfig(
                    mode = TouchAreaMode.fromKey(touchObj?.optString("mode")),
                    offsetX = touchObj?.optInt("offsetX", 0) ?: 0,
                    offsetY = touchObj?.optInt("offsetY", 0) ?: 0,
                    widthDp = touchObj?.optInt("widthDp", 72) ?: 72,
                    heightDp = touchObj?.optInt("heightDp", 36) ?: 36,
                    showHighlight = false
                ),
                drawerConfig = DrawerConfig(
                    packages = drawerPackages,
                    iconSizeDp = drawerObj?.optInt("iconSizeDp", 44) ?: 44,
                    iconPackPackage = drawerObj?.optString("iconPackPackage").orEmpty()
                ),
                bindings = bindings
            )

            settingsStore.applyFullSettings(restored)
            true
        }.getOrDefault(false)
    }
}
