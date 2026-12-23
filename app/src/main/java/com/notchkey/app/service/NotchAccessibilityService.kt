package com.notchkey.app.service

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.accessibility.AccessibilityEvent
import com.notchkey.app.action.ActionExecutor
import com.notchkey.app.data.model.GestureType
import com.notchkey.app.data.prefs.NotchKeySettings
import com.notchkey.app.data.prefs.SettingsStore
import com.notchkey.app.overlay.MiniAppDrawerOverlay
import com.notchkey.app.overlay.TouchOverlayController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class NotchAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var settingsStore: SettingsStore
    private lateinit var overlayController: TouchOverlayController
    private lateinit var miniDrawerOverlay: MiniAppDrawerOverlay
    private lateinit var actionExecutor: ActionExecutor

    @Volatile
    private var currentSettings: NotchKeySettings = NotchKeySettings()

    companion object {
        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        @Volatile
        private var instance: NotchAccessibilityService? = null

        fun triggerTestGesture(gesture: GestureType): Boolean {
            val svc = instance ?: return false
            svc.handleGesture(gesture, bypassPocketCheck = true)
            return true
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isRunning.value = true

        settingsStore = SettingsStore(applicationContext)
        miniDrawerOverlay = MiniAppDrawerOverlay(this)
        actionExecutor = ActionExecutor(
            context = this,
            accessibilityService = this,
            onToggleMiniDrawer = {
                miniDrawerOverlay.toggle(currentSettings.drawerConfig, currentSettings.themeMode)
            }
        )
        overlayController = TouchOverlayController(
            context = this,
            onGestureDetected = { gesture -> handleGesture(gesture, bypassPocketCheck = false) }
        )

        serviceScope.launch {
            settingsStore.settingsFlow.collectLatest { settings ->
                currentSettings = settings
                overlayController.attachOrUpdate(
                    config = settings.touchArea,
                    pauseInLandscape = settings.pauseInLandscape
                )
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Active window state is queried on demand by ScrollToTopEngine
    }

    override fun onInterrupt() {
        miniDrawerOverlay.dismiss()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (::overlayController.isInitialized) {
            overlayController.onConfigurationChanged(currentSettings.pauseInLandscape)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _isRunning.value = false
        instance = null
        if (::overlayController.isInitialized) overlayController.detach()
        if (::miniDrawerOverlay.isInitialized) miniDrawerOverlay.dismiss()
        if (::actionExecutor.isInitialized) actionExecutor.release()
        serviceScope.cancel()
    }

    private fun handleGesture(gesture: GestureType, bypassPocketCheck: Boolean) {
        val settings = currentSettings
        if (!bypassPocketCheck && settings.pocketMode) {
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            if (km.isKeyguardLocked) return
        }

        val binding = settings.bindings[gesture] ?: return
        if (settings.hapticFeedback) {
            vibrateBriefly()
        }
        actionExecutor.execute(binding, settings)
    }

    private fun vibrateBriefly() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.vibrate(VibrationEffect.createOneShot(24L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}
