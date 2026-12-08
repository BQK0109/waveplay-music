package com.waveplay.music.data

import com.waveplay.music.model.LyricLine
import com.waveplay.music.model.LyricsResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class LyricsRepository {

    suspend fun fetchLyrics(title: String, artist: String): LyricsResult = withContext(Dispatchers.IO) {
        val cleanTitle = cleanQueryPart(title)
        val cleanArtist = cleanQueryPart(artist)
            .takeIf { !it.equals("Nghệ sĩ không rõ", ignoreCase = true) && !it.equals("Stream Online", ignoreCase = true) }
            ?: ""

        if (cleanTitle.isBlank()) return@withContext LyricsResult()

        // First try title + artist, then fallback to title only
        val queries = buildList {
            if (cleanArtist.isNotBlank()) add("$cleanTitle $cleanArtist")
            add(cleanTitle)
        }

        for (query in queries) {
            val found = runCatching { searchLrcLib(query) }.getOrNull()
            if (found != null && !found.isEmpty) {
                return@withContext found
            }
        }

        LyricsResult()
    }

    private fun searchLrcLib(query: String): LyricsResult {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val url = "https://lrclib.net/api/search?q=$encoded"
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Starmusic/1.3.0 (https://github.com/starmusic)")
        }

        try {
            if (connection.responseCode !in 200..299) return LyricsResult()
            val body = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            val array = JSONArray(body)
            if (array.length() == 0) return LyricsResult()

            // Prefer first result that has syncedLyrics; otherwise take first with plainLyrics
            var fallbackPlain = ""
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val synced = obj.optString("syncedLyrics", "").takeIf { it.isNotBlank() && it != "null" }
                val plain = obj.optString("plainLyrics", "").takeIf { it.isNotBlank() && it != "null" } ?: ""
                if (synced != null) {
                    val parsed = parseLrc(synced)
                    if (parsed.isNotEmpty()) {
                        return LyricsResult(syncedLines = parsed, plainLyrics = plain)
                    }
                }
                if (fallbackPlain.isBlank() && plain.isNotBlank()) {
                    fallbackPlain = plain
                }
            }

            return LyricsResult(plainLyrics = fallbackPlain)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseLrc(rawLrc: String): List<LyricLine> {
        val regex = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?]""")
        val lines = mutableListOf<LyricLine>()

        rawLrc.lines().forEach { rawLine ->
            val matches = regex.findAll(rawLine).toList()
            if (matches.isEmpty()) return@forEach
            val text = rawLine.replace(regex, "").trim()
            if (text.isEmpty()) return@forEach

            matches.forEach { m ->
                val min = m.groupValues[1].toLongOrNull() ?: 0L
                val sec = m.groupValues[2].toLongOrNull() ?: 0L
                val fracRaw = m.groupValues[3]
                val millis = when (fracRaw.length) {
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    3 -> fracRaw.toLongOrNull() ?: 0L
                    else -> 0L
                }
                val totalMs = min * 60_000L + sec * 1000L + millis
                lines.add(LyricLine(timeMs = totalMs, text = text))
            }
        }

        return lines.sortedBy { it.timeMs }
    }

    private fun cleanQueryPart(input: String): String {
        return input
            .replace(Regex("""\([^)]*\)"""), " ")
            .replace(Regex("""\[[^\]]*]"""), " ")
            .replace(Regex("""(?i)\b(official|mv|video|audio|lyrics|lyric|feat\.?|ft\.?|remix|hd|4k)\b"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }
}
