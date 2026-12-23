package com.notchkey.app.data.model

import androidx.annotation.StringRes
import com.notchkey.app.R

enum class GestureType(val key: String, @StringRes val labelRes: Int) {
    SINGLE_TAP("single_tap", R.string.gesture_single_tap),
    LONG_PRESS("long_press", R.string.gesture_long_press),
    DOUBLE_TAP("double_tap", R.string.gesture_double_tap),
    SWIPE_RIGHT_TO_LEFT("swipe_rtl", R.string.gesture_swipe_rtl),
    SWIPE_LEFT_TO_RIGHT("swipe_ltr", R.string.gesture_swipe_ltr);

    companion object {
        fun fromKey(key: String?): GestureType =
            entries.firstOrNull { it.key == key } ?: SINGLE_TAP
    }
}
