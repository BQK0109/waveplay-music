package com.waveplay.music.data

import android.util.Xml
import com.waveplay.music.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class PodcastShow(
    val id: String,
    val title: String,
    val author: String,
    val artworkUri: String?,
    val feedUrl: String
)

class PodcastRepository {

    suspend fun searchShows(query: String = "podcast việt nam", limit: Int = 18): Result<List<PodcastShow>> = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(query.trim().ifBlank { "podcast việt nam" }, "UTF-8")
            val url = "https://itunes.apple.com/search?term=$encoded&country=vn&media=podcast&entity=podcast&limit=$limit"
            val json = httpGet(url)
            val results = JSONObject(json).optJSONArray("results") ?: return@runCatching emptyList()
            val shows = mutableListOf<PodcastShow>()

            for (i in 0 until results.length()) {
                val item = results.optJSONObject(i) ?: continue
                val feedUrl = item.optString("feedUrl", "").trim()
                if (!feedUrl.startsWith("http")) continue
                val id = item.optLong("collectionId", i.toLong()).toString()
                val title = item.optString("collectionName", "Podcast").ifBlank { "Podcast" }
                val author = item.optString("artistName", "Podcaster").ifBlank { "Podcaster" }
                val artwork = item.optString("artworkUrl600", "")
                    .ifBlank { item.optString("artworkUrl100", "") }
                    .takeIf { it.startsWith("http") }

                shows.add(PodcastShow(id = id, title = title, author = author, artworkUri = artwork, feedUrl = feedUrl))
            }
            shows
        }
    }

    suspend fun loadEpisodes(show: PodcastShow, limit: Int = 25): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(show.feedUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Starmusic/3.0.0 (Android)")
            }

            try {
                if (connection.responseCode !in 200..299) {
                    throw IllegalStateException("Không tải được RSS Podcast (mã ${connection.responseCode})")
                }
                val parser = Xml.newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(connection.inputStream, null)

                val episodes = mutableListOf<Track>()
                var inItem = false
                var currentTag = ""
                var title = ""
                var audioUrl = ""
                var durationStr = ""

                var eventType = parser.eventType
                while (eventType != XmlPullParser.END_DOCUMENT && episodes.size < limit) {
                    when (eventType) {
                        XmlPullParser.START_TAG -> {
                            currentTag = parser.name.lowercase()
                            if (currentTag == "item") {
                                inItem = true
                                title = ""
                                audioUrl = ""
                                durationStr = ""
                            } else if (inItem && currentTag == "enclosure") {
                                val urlAttr = parser.getAttributeValue(null, "url")?.trim() ?: ""
                                if (urlAttr.startsWith("http")) {
                                    audioUrl = urlAttr
                                }
                            }
                        }

                        XmlPullParser.TEXT -> {
                            if (inItem) {
                                val text = parser.text?.trim() ?: ""
                                if (text.isNotEmpty()) {
                                    when (currentTag) {
                                        "title" -> if (title.isEmpty()) title = text
                                        "itunes:duration", "duration" -> if (durationStr.isEmpty()) durationStr = text
                                    }
                                }
                            }
                        }

                        XmlPullParser.END_TAG -> {
                            if (parser.name.equals("item", ignoreCase = true) && inItem) {
                                if (audioUrl.isNotBlank()) {
                                    episodes.add(
                                        Track(
                                            id = "pod_${show.id}_${episodes.size}",
                                            title = title.ifBlank { "${show.title} #${episodes.size + 1}" },
                                            artist = show.author,
                                            album = show.title,
                                            uri = audioUrl,
                                            artworkUri = show.artworkUri,
                                            durationMs = parseDurationMs(durationStr),
                                            isOnline = true,
                                            sourceLabel = "Podcast"
                                        )
                                    )
                                }
                                inItem = false
                            }
                            currentTag = ""
                        }
                    }
                    eventType = parser.next()
                }
                episodes
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun parseDurationMs(raw: String): Long {
        if (raw.isBlank()) return 0L
        raw.toLongOrNull()?.let { return it * 1000L }
        val parts = raw.split(":").mapNotNull { it.toLongOrNull() }
        return when (parts.size) {
            3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]) * 1000L
            2 -> (parts[0] * 60 + parts[1]) * 1000L
            else -> 0L
        }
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
                throw IllegalStateException("Podcast API trả mã ${connection.responseCode}")
            }
            BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
