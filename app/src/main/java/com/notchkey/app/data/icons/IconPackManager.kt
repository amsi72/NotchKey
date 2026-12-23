package com.notchkey.app.data.icons

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.XmlResourceParser
import android.graphics.drawable.Drawable
import org.xmlpull.v1.XmlPullParser

data class InstalledIconPack(
    val packageName: String,
    val label: String
)

class IconPackManager(private val context: Context) {

    private val iconPackActions = listOf(
        "org.adw.launcher.THEMES",
        "com.novalauncher.THEME",
        "com.gau.go.launcherex.theme",
        "com.anddoes.launcher.THEME"
    )

    fun getInstalledIconPacks(): List<InstalledIconPack> {
        val pm = context.packageManager
        val found = LinkedHashMap<String, InstalledIconPack>()
        iconPackActions.forEach { action ->
            val intent = Intent(action)
            val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolved.forEach { info ->
                val pkg = info.activityInfo?.packageName ?: return@forEach
                if (!found.containsKey(pkg)) {
                    val label = info.loadLabel(pm)?.toString()?.ifBlank { pkg } ?: pkg
                    found[pkg] = InstalledIconPack(packageName = pkg, label = label)
                }
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    fun loadAppIcon(targetPackage: String, iconPackPackage: String): Drawable? {
        val pm = context.packageManager
        if (iconPackPackage.isNotBlank()) {
            val packDrawable = resolveFromIconPack(pm, targetPackage, iconPackPackage)
            if (packDrawable != null) return packDrawable
        }
        return runCatching { pm.getApplicationIcon(targetPackage) }.getOrNull()
    }

    private fun resolveFromIconPack(
        pm: PackageManager,
        targetPackage: String,
        iconPackPackage: String
    ): Drawable? {
        return runCatching {
            val packRes = pm.getResourcesForApplication(iconPackPackage)
            val xmlId = packRes.getIdentifier("appfilter", "xml", iconPackPackage)
            if (xmlId == 0) return null

            val launchIntent = pm.getLaunchIntentForPackage(targetPackage)
            val componentName = launchIntent?.component?.flattenToShortString().orEmpty()
            val parser: XmlResourceParser = packRes.getXml(xmlId)
            var matchedDrawableName: String? = null

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                    val componentAttr = parser.getAttributeValue(null, "component").orEmpty()
                    val drawableAttr = parser.getAttributeValue(null, "drawable").orEmpty()
                    if (drawableAttr.isNotBlank() &&
                        (componentAttr.contains(targetPackage) ||
                            (componentName.isNotBlank() && componentAttr.contains(componentName)))
                    ) {
                        matchedDrawableName = drawableAttr
                        break
                    }
                }
                eventType = parser.next()
            }
            parser.close()

            val drawableName = matchedDrawableName ?: return null
            val resId = packRes.getIdentifier(drawableName, "drawable", iconPackPackage)
            if (resId != 0) packRes.getDrawable(resId, null) else null
        }.getOrNull()
    }
}
