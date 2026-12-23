package com.notchkey.app.data.model

data class DrawerAppItem(
    val packageName: String,
    val label: String
)

data class DrawerConfig(
    val packages: List<String> = emptyList(),
    val iconSizeDp: Int = 44,
    val iconPackPackage: String = ""
)
