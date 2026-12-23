package com.notchkey.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.notchkey.app.data.model.AppThemeMode
import com.notchkey.app.data.prefs.NotchKeySettings
import com.notchkey.app.engine.UpdateChecker
import com.notchkey.app.navigation.AppNavGraph
import com.notchkey.app.ui.theme.NotchKeyTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var appliedLanguage: String = "pt"

    override fun attachBaseContext(newBase: Context) {
        val lang = runCatching {
            val store = (newBase.applicationContext as? NotchKeyApp)?.settingsStore
            if (store != null) {
                runBlocking { store.settingsFlow.first().languageCode }
            } else {
                "pt"
            }
        }.getOrDefault("pt")
        appliedLanguage = lang
        super.attachBaseContext(wrapLocaleContext(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as NotchKeyApp
        val settingsStore = app.settingsStore
        val backupManager = app.backupManager

        setContent {
            val settings by settingsStore.settingsFlow.collectAsState(initial = NotchKeySettings())

            LaunchedEffect(settings.themeMode) {
                configureWindowForTheme(settings.themeMode)
            }

            LaunchedEffect(settings.autoUpdateCheck) {
                if (settings.autoUpdateCheck) {
                    val now = System.currentTimeMillis()
                    if (now - settings.lastUpdateCheckMs >= UpdateChecker.CHECK_INTERVAL_MS) {
                        settingsStore.setLastUpdateCheckMs(now)
                        val release = UpdateChecker(this@MainActivity).checkLatestRelease()
                        if (release != null) {
                            Toast.makeText(
                                this@MainActivity,
                                getString(R.string.update_available_title, release.versionName),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }

            NotchKeyTheme(themeMode = settings.themeMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    AppNavGraph(
                        settings = settings,
                        settingsStore = settingsStore,
                        backupManager = backupManager,
                        onLanguageChanged = { newCode ->
                            if (newCode != appliedLanguage) {
                                recreate()
                            }
                        }
                    )
                }
            }
        }
    }

    private fun configureWindowForTheme(mode: AppThemeMode) {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        val isLight = mode == AppThemeMode.LIGHT
        insetsController.isAppearanceLightStatusBars = isLight
        insetsController.isAppearanceLightNavigationBars = isLight

        if (mode == AppThemeMode.LIQUID_GLASS) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
            window.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
            val bgColor = when (mode) {
                AppThemeMode.LIGHT -> AndroidColor.parseColor("#F3F6FC")
                AppThemeMode.AMOLED -> AndroidColor.BLACK
                else -> AndroidColor.parseColor("#0D1117")
            }
            window.setBackgroundDrawable(ColorDrawable(bgColor))
        }
    }

    private fun wrapLocaleContext(base: Context, languageCode: String): Context {
        val locale = when (languageCode) {
            "en" -> Locale.ENGLISH
            "es" -> Locale("es")
            else -> Locale("pt", "BR")
        }
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}
