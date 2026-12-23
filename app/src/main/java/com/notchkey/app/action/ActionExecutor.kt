package com.notchkey.app.action

import android.accessibilityservice.AccessibilityService
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import android.widget.Toast
import com.notchkey.app.R
import com.notchkey.app.data.model.GestureBinding
import com.notchkey.app.data.model.NotchAction
import com.notchkey.app.data.prefs.NotchKeySettings

class ActionExecutor(
    private val context: Context,
    private val accessibilityService: AccessibilityService?,
    private val onToggleMiniDrawer: () -> Unit
) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val automationDispatcher = AutomationDispatcher(context)
    private val scrollToTopEngine = accessibilityService?.let { ScrollToTopEngine(it) }

    @Volatile
    private var isTorchOn = false

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            isTorchOn = enabled
        }
    }

    init {
        runCatching {
            cameraManager.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }
    }

    fun release() {
        runCatching {
            cameraManager.unregisterTorchCallback(torchCallback)
        }
    }

    fun execute(binding: GestureBinding, settings: NotchKeySettings) {
        when (binding.action) {
            NotchAction.NONE -> Unit
            NotchAction.SCROLL_TO_TOP -> scrollToTopEngine?.scrollToTop()
            NotchAction.MINI_APP_DRAWER -> onToggleMiniDrawer()
            NotchAction.AUTOMATION_TASK -> automationDispatcher.dispatch(binding.extraValue, binding.extraSecondary)
            NotchAction.SCREENSHOT -> performScreenshot()
            NotchAction.TOGGLE_FLASHLIGHT -> toggleFlashlight()
            NotchAction.POWER_MENU -> accessibilityService?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_POWER_DIALOG)
            NotchAction.QUICK_DIAL -> performQuickDial(binding.extraValue)
            NotchAction.NEW_SMS -> openNewSms()
            NotchAction.OPEN_CAMERA -> openCamera()
            NotchAction.RECENT_APPS -> accessibilityService?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
            NotchAction.OPEN_APP -> openSelectedApp(binding.extraValue)
            NotchAction.AUTO_ROTATE -> toggleAutoRotate()
            NotchAction.TOGGLE_DND -> toggleDnd()
            NotchAction.QR_SCANNER -> openQrScanner()
            NotchAction.OPEN_URL -> openUrl(binding.extraValue)
            NotchAction.MEDIA_PLAY_PAUSE -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            NotchAction.MEDIA_NEXT -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            NotchAction.MEDIA_PREVIOUS -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            NotchAction.TOGGLE_BRIGHTNESS -> toggleBrightness(settings.brightnessLow, settings.brightnessHigh)
            NotchAction.TOGGLE_SOUND_MUTE -> toggleSoundMute()
            NotchAction.TOGGLE_SOUND_VIBRATE -> toggleSoundVibrate()
            NotchAction.LOCK_SCREEN -> performLockScreen()
        }
    }

    private fun performScreenshot() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            accessibilityService?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT)
        } else {
            showToast(R.string.toast_api28_required)
        }
    }

    private fun performLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            accessibilityService?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
        } else {
            showToast(R.string.toast_api28_required)
        }
    }

    private fun toggleFlashlight() {
        runCatching {
            val backCameraId = cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            } ?: cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }

            if (backCameraId == null) {
                showToast(R.string.toast_no_flash)
                return
            }
            val nextState = !isTorchOn
            cameraManager.setTorchMode(backCameraId, nextState)
            isTorchOn = nextState
        }.onFailure {
            showToast(R.string.toast_no_flash)
        }
    }

    private fun performQuickDial(rawNumber: String) {
        val number = rawNumber.trim()
        if (number.isBlank()) {
            showToast(R.string.toast_action_not_configured)
            return
        }
        val encoded = number.replace("#", "%23")
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun openNewSms() {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun openSelectedApp(packageName: String) {
        if (packageName.isBlank()) {
            showToast(R.string.toast_action_not_configured)
            return
        }
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launchIntent) }
        } else {
            showToast(R.string.toast_action_not_configured)
        }
    }

    private fun toggleAutoRotate() {
        if (!Settings.System.canWrite(context)) {
            showToast(R.string.toast_write_settings_required)
            return
        }
        val current = Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0)
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            if (current == 1) 0 else 1
        )
    }

    private fun toggleDnd() {
        if (!notificationManager.isNotificationPolicyAccessGranted) {
            showToast(R.string.toast_dnd_required)
            return
        }
        val current = notificationManager.currentInterruptionFilter
        val next = if (current == NotificationManager.INTERRUPTION_FILTER_ALL) {
            NotificationManager.INTERRUPTION_FILTER_PRIORITY
        } else {
            NotificationManager.INTERRUPTION_FILTER_ALL
        }
        notificationManager.setInterruptionFilter(next)
    }

    private fun openQrScanner() {
        val intent = Intent(context, QrScannerActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun openUrl(rawUrl: String) {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            showToast(R.string.toast_action_not_configured)
            return
        }
        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
    }

    private fun toggleBrightness(lowPercent: Int, highPercent: Int) {
        if (!Settings.System.canWrite(context)) {
            showToast(R.string.toast_write_settings_required)
            return
        }
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )
        val current = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        val lowVal = (lowPercent.coerceIn(5, 95) * 255) / 100
        val highVal = (highPercent.coerceIn(10, 100) * 255) / 100
        val mid = (lowVal + highVal) / 2
        val target = if (current <= mid) highVal else lowVal
        Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, target)
    }

    private fun toggleSoundMute() {
        if (!notificationManager.isNotificationPolicyAccessGranted) {
            showToast(R.string.toast_dnd_required)
            return
        }
        val next = if (audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT) {
            AudioManager.RINGER_MODE_NORMAL
        } else {
            AudioManager.RINGER_MODE_SILENT
        }
        runCatching { audioManager.ringerMode = next }
    }

    private fun toggleSoundVibrate() {
        val next = if (audioManager.ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
            AudioManager.RINGER_MODE_NORMAL
        } else {
            AudioManager.RINGER_MODE_VIBRATE
        }
        runCatching { audioManager.ringerMode = next }
    }

    private fun showToast(resId: Int) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, context.getString(resId), Toast.LENGTH_SHORT).show()
        }
    }
}
