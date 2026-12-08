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

class AudiusRepository {

    @Volatile
    private var activeHost: String = DEFAULT_HOST

    suspend fun getTrendingTracks(limit: Int = 30): Result<List<Track>> = withContext(Dispatchers.IO) {
        val path = "/v1/tracks/trending?limit=$limit&time=week&app_name=$APP_NAME"
        fetchTracksWithFallback(path)
    }

    suspend fun searchTracks(query: String, limit: Int = 30): Result<List<Track>> = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val path = "/v1/tracks/search?query=$encoded&limit=$limit&app_name=$APP_NAME"
        fetchTracksWithFallback(path)
    }

    private fun fetchTracksWithFallback(path: String): Result<List<Track>> {
        val firstAttempt = runCatching {
            val host = activeHost
            val json = httpGet("$host$path")
            parseTracks(json, host)
        }
        if (firstAttempt.isSuccess) return firstAttempt

        return runCatching {
            val discoveredHost = discoverHealthyHost() ?: DEFAULT_HOST
            activeHost = discoveredHost
            val json = httpGet("$discoveredHost$path")
            parseTracks(json, discoveredHost)
        }
    }

    private fun discoverHealthyHost(): String? {
        return try {
            val raw = httpGet(DEFAULT_HOST)
            val data = JSONObject(raw).optJSONArray("data") ?: return null
            if (data.length() > 0) data.optString(0).trimEnd('/') else null
        } catch (_: Exception) {
            null
        }
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Starmusic/1.2 (Android)")
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Máy chủ Audius phản hồi mã $code")
            }
            return BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseTracks(rawJson: String, host: String): List<Track> {
        val root = JSONObject(rawJson)
        val dataArray = root.optJSONArray("data") ?: return emptyList()
        val tracks = mutableListOf<Track>()

        for (i in 0 until dataArray.length()) {
            val item = dataArray.optJSONObject(i) ?: continue
            if (item.has("is_streamable") && !item.optBoolean("is_streamable", true)) {
                continue
            }

            val id = item.optString("id", "").trim()
            if (id.isEmpty()) continue

            val title = item.optString("title", "Không rõ tên bài").ifBlank { "Không rõ tên bài" }
            val userObj = item.optJSONObject("user")
            val artist = userObj?.optString("name", "")
                ?.ifBlank { userObj.optString("handle", "Nghệ sĩ Audius") }
                ?: "Nghệ sĩ Audius"

            val genre = item.optString("genre", "Audius")
            val durationSeconds = item.optLong("duration", 0L)

            val artworkObj = item.optJSONObject("artwork")
            val artworkUrl = artworkObj?.optString("480x480", "")?.ifBlank {
                artworkObj.optString("150x150", "").ifBlank {
                    artworkObj.optString("1000x1000", "")
                }
            }?.ifBlank { null }

            val streamUrl = "$host/v1/tracks/$id/stream?app_name=$APP_NAME"

            tracks.add(
                Track(
                    id = "audius_$id",
                    title = title,
                    artist = artist,
                    album = genre.ifBlank { "Audius" },
                    uri = streamUrl,
                    artworkUri = artworkUrl,
                    durationMs = durationSeconds * 1000L,
                    isOnline = true,
                    sourceLabel = "Full"
                )
            )
        }

        return tracks
    }

    companion object {
        private const val DEFAULT_HOST = "https://api.audius.co"
        private const val APP_NAME = "Starmusic"
    }
}
