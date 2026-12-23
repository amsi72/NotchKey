package com.notchkey.app.engine

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import com.notchkey.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class ReleaseInfo(
    val versionName: String,
    val downloadUrl: String?,
    val releasePageUrl: String,
    val changelog: String
)

class UpdateChecker(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    companion object {
        const val REPO_RELEASES_API = "https://api.github.com/repos/amsi72/NotchKey/releases/latest"
        const val REPO_RELEASES_WEB = "https://github.com/amsi72/NotchKey/releases"
        const val CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L
    }

    suspend fun checkLatestRelease(): ReleaseInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(REPO_RELEASES_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "NotchKey-Android/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val rawTag = json.optString("tag_name").trim()
                val cleanTag = rawTag.removePrefix("v").removePrefix("V")
                if (cleanTag.isBlank()) return@withContext null

                val htmlUrl = json.optString("html_url").ifBlank { REPO_RELEASES_WEB }
                val releaseNotes = json.optString("body").trim()
                var apkUrl: String? = null
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url")
                            break
                        }
                    }
                }

                if (isNewerVersion(cleanTag, BuildConfig.VERSION_NAME)) {
                    ReleaseInfo(
                        versionName = cleanTag,
                        downloadUrl = apkUrl,
                        releasePageUrl = htmlUrl,
                        changelog = releaseNotes
                    )
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    suspend fun downloadAndInstallApk(apkUrl: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updatesDir, "notchkey_update.apk")

            val request = Request.Builder()
                .url(apkUrl)
                .header("User-Agent", "NotchKey-Android/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext false
                val input = response.body?.byteStream() ?: return@withContext false
                apkFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            if (!apkFile.exists() || apkFile.length() <= 0L) return@withContext false

            val packageInstaller = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            val sessionId = packageInstaller.createSession(params)
            val session = packageInstaller.openSession(sessionId)

            session.openWrite("notchkey_apk", 0, apkFile.length()).use { out ->
                apkFile.inputStream().use { input ->
                    input.copyTo(out)
                }
                session.fsync(out)
            }

            val intent = Intent(context, UpdateInstallReceiver::class.java)
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pendingIntent = PendingIntent.getBroadcast(context, sessionId, intent, flags)
            session.commit(pendingIntent.intentSender)
            session.close()
            true
        }.getOrDefault(false)
    }

    fun isNewerVersion(remote: String, local: String): Boolean {
        val remoteParts = remote.removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val localParts = local.removePrefix("v").removePrefix("V").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }
}
