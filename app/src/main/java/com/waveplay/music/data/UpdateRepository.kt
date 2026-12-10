package com.waveplay.music.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val releasePageUrl: String
)

class UpdateRepository {

    suspend fun checkForUpdate(currentVersion: String): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val apiUrl = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"
            val connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 12_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "MoonTune/$currentVersion (Android)")
            }

            val body = try {
                val code = connection.responseCode
                if (code == 404) return@runCatching null
                if (code !in 200..299) {
                    throw IllegalStateException("GitHub API trả mã $code (hãy đảm bảo repo đã chuyển sang Public)")
                }
                BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            } finally {
                connection.disconnect()
            }

            val root = JSONObject(body)
            val tagName = root.optString("tag_name", "").trim()
            val cleanLatest = tagName.removePrefix("v").removePrefix("V").trim()
            if (cleanLatest.isEmpty() || !isNewerVersion(cleanLatest, currentVersion)) {
                return@runCatching null
            }

            val releaseNotes = root.optString("body", "").trim()
            val htmlUrl = root.optString("html_url", "https://github.com/$GITHUB_REPO/releases/latest")
            val assets = root.optJSONArray("assets")
            var apkUrl = ""
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url", "")
                        break
                    }
                }
            }

            if (apkUrl.isBlank()) return@runCatching null

            AppUpdateInfo(
                latestVersion = cleanLatest,
                releaseNotes = releaseNotes,
                apkDownloadUrl = apkUrl,
                releasePageUrl = htmlUrl
            )
        }
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val targetFile = File(updatesDir, "MoonTune-update.apk")
            if (targetFile.exists()) targetFile.delete()

            val connection = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "MoonTune-Updater/Android")
            }

            try {
                if (connection.responseCode !in 200..299) {
                    throw IllegalStateException("Không tải được file cập nhật (mã ${connection.responseCode})")
                }
                val totalLength = connection.contentLengthLong
                var downloaded = 0L
                var lastPct = -1

                connection.inputStream.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalLength > 0L) {
                                val pct = ((downloaded * 100) / totalLength).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    onProgress(pct)
                                }
                            }
                        }
                    }
                }
                onProgress(100)
                targetFile
            } finally {
                connection.disconnect()
            }
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val lParts = latest.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val cParts = current.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(lParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    companion object {
        const val GITHUB_REPO = "BQK0109/waveplay-music"
    }
}
