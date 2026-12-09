package com.waveplay.music.data

import com.waveplay.music.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class RadioRepository {

    private val hosts = listOf(
        "https://de1.api.radio-browser.info",
        "https://at1.api.radio-browser.info",
        "https://nl1.api.radio-browser.info"
    )

    suspend fun loadStations(category: String = "vn", limit: Int = 25): Result<List<Track>> = withContext(Dispatchers.IO) {
        val path = when (category.lowercase()) {
            "vn" -> "/json/stations/search?countrycode=VN&hidebroken=true&order=votes&reverse=true&limit=$limit"
            "lofi" -> "/json/stations/search?tag=lofi&hidebroken=true&order=votes&reverse=true&limit=$limit"
            "chill" -> "/json/stations/search?tag=chillout&hidebroken=true&order=votes&reverse=true&limit=$limit"
            "jazz" -> "/json/stations/search?tag=jazz&hidebroken=true&order=votes&reverse=true&limit=$limit"
            "acoustic" -> "/json/stations/search?tag=acoustic&hidebroken=true&order=votes&reverse=true&limit=$limit"
            "pop" -> "/json/stations/search?tag=pop&hidebroken=true&order=votes&reverse=true&limit=$limit"
            else -> {
                val enc = URLEncoder.encode(category.trim(), "UTF-8")
                "/json/stations/search?name=$enc&hidebroken=true&order=votes&reverse=true&limit=$limit"
            }
        }

        var lastError: Throwable? = null
        for (host in hosts) {
            val attempt = runCatching {
                val body = httpGet("$host$path")
                parseStations(body)
            }
            if (attempt.isSuccess) {
                return@withContext attempt
            } else {
                lastError = attempt.exceptionOrNull()
            }
        }
        Result.failure(lastError ?: IllegalStateException("Không tải được danh sách Radio"))
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Starmusic/3.0.0 (Android)")
        }
        return try {
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Radio API trả mã ${connection.responseCode}")
            }
            BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseStations(rawJson: String): List<Track> {
        val array = JSONArray(rawJson)
        val result = mutableListOf<Track>()
        val seen = mutableSetOf<String>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val streamUrl = item.optString("url_resolved", "")
                .ifBlank { item.optString("url", "") }
                .trim()
            if (!streamUrl.startsWith("http") || !seen.add(streamUrl)) continue

            val uuid = item.optString("stationuuid", "$i")
            val name = item.optString("name", "Radio Live").trim().ifBlank { "Radio Live" }
            val country = item.optString("country", "").trim()
            val tags = item.optString("tags", "").split(",").take(2).joinToString(" • ").trim()
            val subtitle = listOf(country, tags).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Live Radio 24/7" }
            val favicon = item.optString("favicon", "").trim().takeIf { it.startsWith("http") }

            result.add(
                Track(
                    id = "radio_$uuid",
                    title = name,
                    artist = subtitle,
                    album = "Radio 24/7",
                    uri = streamUrl,
                    artworkUri = favicon,
                    durationMs = 0L,
                    isOnline = true,
                    sourceLabel = "LIVE"
                )
            )
        }
        return result
    }
}
