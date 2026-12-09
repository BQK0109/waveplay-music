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
    private val DRIVE_FOLDER_REGEX = Regex("""drive\.google\.com/(?:drive/(?:u/\d+/)?(?:mobile/)?)?folders/([a-zA-Z0-9_-]+)""")
    private val DRIVE_ID_PARAM_REGEX = Regex("""[?&]id=([a-zA-Z0-9_-]+)""")
    private val RESOURCE_KEY_REGEX = Regex("""[?&]resourcekey=([a-zA-Z0-9_-]+)""")

    private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "wav", "flac", "ogg", "aac", "opus", "wma")

    fun extractGoogleDriveFolderId(rawUrl: String): String? {
        val url = rawUrl.trim()
        if (!url.contains("drive.google.com", ignoreCase = true)) return null
        return DRIVE_FOLDER_REGEX.find(url)?.groupValues?.getOrNull(1)
    }

    fun extractGoogleDriveFileId(rawUrl: String): String? {
        val url = rawUrl.trim()
        if (!url.contains("drive.google.com", ignoreCase = true) &&
            !url.contains("drive.usercontent.google.com", ignoreCase = true)
        ) {
            return null
        }
        if (extractGoogleDriveFolderId(url) != null) return null

        DRIVE_FILE_D_REGEX.find(url)?.groupValues?.getOrNull(1)?.let { return it }
        DRIVE_ID_PARAM_REGEX.find(url)?.groupValues?.getOrNull(1)?.let { return it }
        return null
    }

    fun normalizeAudioUrl(rawUrl: String): NormalizedCloudLink {
        val trimmed = rawUrl.trim()

        val driveId = extractGoogleDriveFileId(trimmed)
        if (driveId != null) {
            return NormalizedCloudLink(
                directUrl = "https://drive.usercontent.google.com/download?id=$driveId&export=download&confirm=t",
                sourceLabel = "Drive",
                isGoogleDrive = true
            )
        }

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

    suspend fun scanGoogleDriveFolder(rawFolderUrl: String): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val folderId = extractGoogleDriveFolderId(rawFolderUrl)
                ?: throw IllegalArgumentException("Link không phải thư mục Google Drive hợp lệ")
            val resourceKey = RESOURCE_KEY_REGEX.find(rawFolderUrl)?.groupValues?.getOrNull(1)
            val embedUrl = buildString {
                append("https://drive.google.com/embeddedfolderview?id=")
                append(folderId)
                if (!resourceKey.isNullOrBlank()) {
                    append("&resourcekey=")
                    append(resourceKey)
                }
                append("#list")
            }

            val html = httpGet(embedUrl)
            if (html.contains("accounts.google.com", ignoreCase = true) && !html.contains("flip-entry")) {
                throw IllegalStateException("Thư mục đang bị khóa riêng tư! Hãy bật chia sẻ 'Bất kỳ ai có đường liên kết' cho thư mục trên Google Drive.")
            }

            val entryRegex = Regex(
                """id="entry-([a-zA-Z0-9_-]+)".*?class="flip-entry-title">([^<]+)<""",
                setOf(RegexOption.DOT_MATCHES_ALL)
            )
            val linkFallbackRegex = Regex(
                """drive\.google\.com/file/d/([a-zA-Z0-9_-]+)/view.*?class="flip-entry-title">([^<]+)<""",
                setOf(RegexOption.DOT_MATCHES_ALL)
            )

            val matches = entryRegex.findAll(html).toList().ifEmpty {
                linkFallbackRegex.findAll(html).toList()
            }

            val tracks = mutableListOf<Track>()
            val seenIds = mutableSetOf<String>()

            for (match in matches) {
                val fileId = match.groupValues[1].trim()
                val rawName = decodeHtmlEntities(match.groupValues[2].trim())
                if (fileId.isEmpty() || !seenIds.add(fileId)) continue

                val ext = rawName.substringAfterLast('.', "").lowercase()
                if (ext !in AUDIO_EXTENSIONS) continue

                val baseName = rawName.substringBeforeLast('.')
                val (parsedTitle, parsedArtist) = parseTitleAndArtist(baseName)
                val directUrl = "https://drive.usercontent.google.com/download?id=$fileId&export=download&confirm=t"

                tracks.add(
                    Track(
                        id = "drive_$fileId",
                        title = parsedTitle,
                        artist = parsedArtist,
                        album = "Google Drive",
                        uri = directUrl,
                        artworkUri = null,
                        isOnline = true,
                        sourceLabel = "Drive"
                    )
                )
            }

            if (tracks.isEmpty()) {
                throw IllegalStateException("Không tìm thấy file nhạc (.mp3, .m4a, .flac, .wav) nào trong thư mục này. Hãy kiểm tra lại quyền chia sẻ công khai của thư mục!")
            }

            tracks.sortedBy { it.title.lowercase() }
        }
    }

    suspend fun importJsonPlaylistFromUrl(rawUrl: String): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizeAudioUrl(rawUrl)
            val body = httpGet(normalized.directUrl)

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

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) Starmusic/2.1")
        }

        return try {
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Không tải được dữ liệu (mã ${connection.responseCode})")
            }
            BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseTitleAndArtist(baseName: String): Pair<String, String> {
        val clean = baseName.trim()
        val parts = clean.split(" - ", limit = 2)
        return if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
            parts[0].trim() to parts[1].trim()
        } else {
            clean.ifBlank { "Nhạc Google Drive" } to "Google Drive"
        }
    }

    private fun decodeHtmlEntities(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
    }
}
