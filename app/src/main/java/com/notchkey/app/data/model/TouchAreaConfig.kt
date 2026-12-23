package com.notchkey.app.data.model

import androidx.annotation.StringRes
import com.notchkey.app.R

enum class TouchAreaMode(val key: String, @StringRes val labelRes: Int) {
    NOTCH("notch", R.string.mode_notch),
    TOUCH_BAR("touch_bar", R.string.mode_touch_bar),
    VIRTUAL_HOLE("virtual_hole", R.string.mode_virtual_hole);

    companion object {
        fun fromKey(key: String?): TouchAreaMode =
            entries.firstOrNull { it.key == key } ?: NOTCH
    }
}

data class TouchAreaConfig(
    val mode: TouchAreaMode = TouchAreaMode.NOTCH,
    val offsetX: Int = 0,
    val offsetY: Int = 0,
    val widthDp: Int = 72,
    val heightDp: Int = 36,
    val showHighlight: Boolean = false
)
