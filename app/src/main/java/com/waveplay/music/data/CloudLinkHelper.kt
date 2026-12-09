package com.waveplay.music.data

import com.waveplay.music.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class NormalizedCloudLink(
    val directUrl: String,
    val sourceLabel: String,
    val isGoogleDrive: Boolean
)

object CloudLinkHelper {

    private val DRIVE_FILE_D_REGEX = Regex("""drive\.google\.com/file/d/([a-zA-Z0-9_-]+)""")
    private val DRIVE_ID_PARAM_REGEX = Regex("""[?&]id=([a-zA-Z0-9_-]+)""")

    fun extractGoogleDriveFileId(rawUrl: String): String? {
        val url = rawUrl.trim()
        if (!url.contains("drive.google.com", ignoreCase = true) &&
            !url.contains("drive.usercontent.google.com", ignoreCase = true)
        ) {
            return null
        }

        DRIVE_FILE_D_REGEX.find(url)?.groupValues?.getOrNull(1)?.let { return it }
        DRIVE_ID_PARAM_REGEX.find(url)?.groupValues?.getOrNull(1)?.let { return it }
        return null
    }

    fun normalizeAudioUrl(rawUrl: String): NormalizedCloudLink {
        val trimmed = rawUrl.trim()

        // Google Drive share link -> direct streamable download URL
        val driveId = extractGoogleDriveFileId(trimmed)
        if (driveId != null) {
            return NormalizedCloudLink(
                directUrl = "https://drive.usercontent.google.com/download?id=$driveId&export=download&confirm=t",
                sourceLabel = "Drive",
                isGoogleDrive = true
            )
        }

        // Dropbox share link -> direct raw stream URL
        if (trimmed.contains("dropbox.com", ignoreCase = true)) {
            val directDropbox = when {
                trimmed.contains("dl=0") -> trimmed.replace("dl=0", "raw=1")
                trimmed.contains("dl=1") -> trimmed.replace("dl=1", "raw=1")
                trimmed.contains("raw=1") -> trimmed
                trimmed.contains("?") -> "$trimmed&raw=1"
                else -> "$trimmed?raw=1"
            }
            return NormalizedCloudLink(
                directUrl = directDropbox,
                sourceLabel = "Cloud",
                isGoogleDrive = false
            )
        }

        return NormalizedCloudLink(
            directUrl = trimmed,
            sourceLabel = "Full",
            isGoogleDrive = false
        )
    }

    suspend fun importJsonPlaylistFromUrl(rawUrl: String): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizeAudioUrl(rawUrl)
            val connection = (URL(normalized.directUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Starmusic/1.4.0 (Android)")
            }

            val body = try {
                if (connection.responseCode !in 200..299) {
                    throw IllegalStateException("Không tải được file danh sách (mã ${connection.responseCode})")
                }
                BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            } finally {
                connection.disconnect()
            }

            val trimmedBody = body.trim()
            val array = if (trimmedBody.startsWith("[")) {
                JSONArray(trimmedBody)
            } else {
                val root = JSONObject(trimmedBody)
                root.optJSONArray("tracks")
                    ?: root.optJSONArray("songs")
                    ?: root.optJSONArray("data")
                    ?: throw IllegalArgumentException("File JSON cần là mảng bài hát hoặc chứa trường 'tracks'")
            }

            val imported = mutableListOf<Track>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val url = item.optString("url", "").ifBlank { item.optString("uri", "") }.trim()
                if (url.isBlank()) continue

                val resolved = normalizeAudioUrl(url)
                val title = item.optString("title", "").ifBlank { "Bài hát Drive ${i + 1}" }
                val artist = item.optString("artist", "").ifBlank { "Google Drive" }
                val artwork = item.optString("artwork", "").ifBlank {
                    item.optString("artworkUri", "")
                }.ifBlank { null }

                imported.add(
                    Track(
                        id = "drive_${UUID.randomUUID()}",
                        title = title,
                        artist = artist,
                        album = "Google Drive",
                        uri = resolved.directUrl,
                        artworkUri = artwork,
                        isOnline = true,
                        sourceLabel = resolved.sourceLabel
                    )
                )
            }

            if (imported.isEmpty()) {
                throw IllegalStateException("Không tìm thấy bài hát hợp lệ nào trong file JSON")
            }
            imported
        }
    }
}
