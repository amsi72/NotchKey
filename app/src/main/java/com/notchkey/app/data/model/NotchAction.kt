package com.notchkey.app.data.model

import androidx.annotation.StringRes
import com.notchkey.app.R

enum class ActionCategory(@StringRes val labelRes: Int) {
    DEFAULT(R.string.cat_default),
    EXCLUSIVE(R.string.cat_exclusive),
    ACTIONS(R.string.cat_actions),
    COMMUNICATION(R.string.cat_communication),
    ACCESS(R.string.cat_access),
    MODES(R.string.cat_modes),
    TOOLS(R.string.cat_tools),
    MEDIA(R.string.cat_media),
    SYSTEM(R.string.cat_system)
}

enum class NotchAction(
    val key: String,
    val category: ActionCategory,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val requiresConfig: Boolean = false
) {
    NONE("none", ActionCategory.DEFAULT, R.string.action_none, R.string.action_none_desc),
    SCROLL_TO_TOP("scroll_to_top", ActionCategory.DEFAULT, R.string.action_scroll_top, R.string.action_scroll_top_desc),

    MINI_APP_DRAWER("mini_app_drawer", ActionCategory.EXCLUSIVE, R.string.action_mini_drawer, R.string.action_mini_drawer_desc, true),
    AUTOMATION_TASK("automation_task", ActionCategory.EXCLUSIVE, R.string.action_automation, R.string.action_automation_desc, true),

    SCREENSHOT("screenshot", ActionCategory.ACTIONS, R.string.action_screenshot, R.string.action_screenshot_desc),
    TOGGLE_FLASHLIGHT("toggle_flashlight", ActionCategory.ACTIONS, R.string.action_flashlight, R.string.action_flashlight_desc),
    POWER_MENU("power_menu", ActionCategory.ACTIONS, R.string.action_power_menu, R.string.action_power_menu_desc),

    QUICK_DIAL("quick_dial", ActionCategory.COMMUNICATION, R.string.action_quick_dial, R.string.action_quick_dial_desc, true),
    NEW_SMS("new_sms", ActionCategory.COMMUNICATION, R.string.action_new_sms, R.string.action_new_sms_desc),

    OPEN_CAMERA("open_camera", ActionCategory.ACCESS, R.string.action_open_camera, R.string.action_open_camera_desc),
    RECENT_APPS("recent_apps", ActionCategory.ACCESS, R.string.action_recents, R.string.action_recents_desc),
    OPEN_APP("open_app", ActionCategory.ACCESS, R.string.action_open_app, R.string.action_open_app_desc, true),

    AUTO_ROTATE("auto_rotate", ActionCategory.MODES, R.string.action_auto_rotate, R.string.action_auto_rotate_desc),
    TOGGLE_DND("toggle_dnd", ActionCategory.MODES, R.string.action_dnd, R.string.action_dnd_desc),

    QR_SCANNER("qr_scanner", ActionCategory.TOOLS, R.string.action_qr_scanner, R.string.action_qr_scanner_desc),
    OPEN_URL("open_url", ActionCategory.TOOLS, R.string.action_open_url, R.string.action_open_url_desc, true),

    MEDIA_PLAY_PAUSE("media_play_pause", ActionCategory.MEDIA, R.string.action_media_play_pause, R.string.action_media_play_pause_desc),
    MEDIA_NEXT("media_next", ActionCategory.MEDIA, R.string.action_media_next, R.string.action_media_next_desc),
    MEDIA_PREVIOUS("media_previous", ActionCategory.MEDIA, R.string.action_media_prev, R.string.action_media_prev_desc),

    TOGGLE_BRIGHTNESS("toggle_brightness", ActionCategory.SYSTEM, R.string.action_brightness_toggle, R.string.action_brightness_toggle_desc, true),
    TOGGLE_SOUND_MUTE("toggle_sound_mute", ActionCategory.SYSTEM, R.string.action_sound_mute, R.string.action_sound_mute_desc),
    TOGGLE_SOUND_VIBRATE("toggle_sound_vibrate", ActionCategory.SYSTEM, R.string.action_sound_vibrate, R.string.action_sound_vibrate_desc),
    LOCK_SCREEN("lock_screen", ActionCategory.SYSTEM, R.string.action_lock_screen, R.string.action_lock_screen_desc);

    companion object {
        fun fromKey(key: String?): NotchAction =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

data class GestureBinding(
    val gesture: GestureType,
    val action: NotchAction = NotchAction.NONE,
    val extraValue: String = "",
    val extraSecondary: String = ""
)
