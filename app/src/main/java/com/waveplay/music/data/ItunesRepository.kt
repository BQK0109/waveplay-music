package com.waveplay.music.data

import com.waveplay.music.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class SearchSuggestion(
    val displayText: String,
    val subtitle: String,
    val queryText: String,
    val isArtist: Boolean = false
)

class ItunesRepository {

    suspend fun findArtworkUrl(title: String, artist: String): String? = withContext(Dispatchers.IO) {
        val cleanTitle = title
            .replace(Regex("""\([^)]*\)"""), " ")
            .replace(Regex("""\[[^\]]*]"""), " ")
            .replace(Regex("""(?i)\b(official|lyric|lyrics|video|audio|mv|remix|cover|hd|4k)\b"""), " ")
            .replace("-", " ")
            .replace("_", " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        val cleanArtist = artist
            .takeIf { !it.equals("Google Drive", ignoreCase = true) && !it.equals("Nghệ sĩ không rõ", ignoreCase = true) }
            ?.replace(Regex("""\([^)]*\)"""), " ")
            ?.replace(Regex("""(?i)\b(official|lyric|lyrics|video|audio|mv)\b"""), " ")
            ?.trim()
            ?: ""

        val query = listOf(cleanTitle, cleanArtist).filter { it.isNotBlank() }.joinToString(" ").trim()
        if (query.length < 2) return@withContext null

        runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://itunes.apple.com/search?term=$encoded&country=vn&media=music&entity=song&limit=1"
            val json = httpGet(url)
            val results = JSONObject(json).optJSONArray("results") ?: return@runCatching null
            if (results.length() == 0) return@runCatching null
            val rawArt = results.optJSONObject(0)?.optString("artworkUrl100", "")?.trim().orEmpty()
            if (rawArt.startsWith("http")) rawArt.replace("100x100bb", "600x600bb") else null
        }.getOrNull()
    }

    suspend fun searchSongs(query: String, limit: Int = 25): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val url = "https://itunes.apple.com/search?term=$encoded&country=vn&media=music&entity=song&limit=$limit"
            val json = httpGet(url)
            parseTracks(json)
        }
    }

    suspend fun getSuggestions(query: String, limit: Int = 7): List<SearchSuggestion> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        runCatching {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val url = "https://itunes.apple.com/search?term=$encoded&country=vn&media=music&entity=song&limit=12"
            val json = httpGet(url)
            val results = JSONObject(json).optJSONArray("results") ?: return@runCatching emptyList()

            val suggestions = mutableListOf<SearchSuggestion>()
            val seen = mutableSetOf<String>()

            // Collect matching artists first if query strongly matches artist name
            for (i in 0 until results.length()) {
                if (suggestions.size >= limit) break
                val item = results.optJSONObject(i) ?: continue
                val artist = item.optString("artistName", "").trim()
                if (artist.isNotEmpty() && artist.contains(trimmed, ignoreCase = true)) {
                    val key = "artist_${artist.lowercase()}"
                    if (seen.add(key)) {
                        suggestions.add(
                            SearchSuggestion(
                                displayText = artist,
                                subtitle = "Ca sĩ",
                                queryText = artist,
                                isArtist = true
                            )
                        )
                    }
                }
            }

            // Collect song title suggestions
            for (i in 0 until results.length()) {
                if (suggestions.size >= limit) break
                val item = results.optJSONObject(i) ?: continue
                val title = item.optString("trackName", "").trim()
                val artist = item.optString("artistName", "").trim()
                if (title.isEmpty()) continue

                val key = "song_${title.lowercase()}_${artist.lowercase()}"
                if (seen.add(key)) {
                    suggestions.add(
                        SearchSuggestion(
                            displayText = title,
                            subtitle = artist,
                            queryText = "$title $artist".trim(),
                            isArtist = false
                        )
                    )
                }
            }

            suggestions
        }.getOrDefault(emptyList())
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Starmusic/1.3.0 (Android)")
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("iTunes API trả mã $code")
            }
            return BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseTracks(rawJson: String): List<Track> {
        val root = JSONObject(rawJson)
        val results = root.optJSONArray("results") ?: return emptyList()
        val tracks = mutableListOf<Track>()

        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val previewUrl = item.optString("previewUrl", "").trim()
            if (previewUrl.isEmpty()) continue

            val trackId = item.optLong("trackId", 0L)
            val title = item.optString("trackName", "Không rõ tên bài").ifBlank { "Không rõ tên bài" }
            val artist = item.optString("artistName", "Ca sĩ").ifBlank { "Ca sĩ" }
            val album = item.optString("collectionName", "")
            val rawArt = item.optString("artworkUrl100", "").trim()
            val highResArt = if (rawArt.isNotEmpty()) {
                rawArt.replace("100x100bb", "600x600bb")
            } else {
                null
            }

            tracks.add(
                Track(
                    id = "itunes_$trackId",
                    title = title,
                    artist = artist,
                    album = album,
                    uri = previewUrl,
                    artworkUri = highResArt,
                    durationMs = 30_000L,
                    isOnline = true,
                    sourceLabel = "30s"
                )
            )
        }

        return tracks
    }
}
