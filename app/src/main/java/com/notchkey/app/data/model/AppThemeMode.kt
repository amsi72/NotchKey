package com.notchkey.app.data.model

import androidx.annotation.StringRes
import com.notchkey.app.R

enum class AppThemeMode(val key: String, @StringRes val labelRes: Int) {
    DARK("dark", R.string.theme_dark),
    LIGHT("light", R.string.theme_light),
    AMOLED("amoled", R.string.theme_amoled),
    LIQUID_GLASS("liquid_glass", R.string.theme_liquid_glass);

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}
