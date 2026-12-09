package com.waveplay.music.data

import android.content.Context
import com.waveplay.music.model.Track
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class OnlineTrackRepository(context: Context) {

    private val prefs = context.getSharedPreferences("waveplay_online_tracks", Context.MODE_PRIVATE)

    fun loadOnlineTracks(): List<Track> {
        val raw = prefs.getString(KEY_TRACKS, null)
        if (raw == null) {
            val defaults = defaultSampleTracks()
            saveOnlineTracks(defaults)
            return defaults
        }

        val result = mutableListOf<Track>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    Track(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        title = obj.optString("title", "Nhạc Online"),
                        artist = obj.optString("artist", "Stream URL"),
                        album = obj.optString("album", "Online"),
                        uri = obj.optString("uri", ""),
                        artworkUri = obj.optString("artworkUri", "").ifBlank { null },
                        durationMs = obj.optLong("durationMs", 0L),
                        isOnline = true,
                        sourceLabel = obj.optString("sourceLabel", "Drive")
                    )
                )
            }
        } catch (_: Exception) {
            return defaultSampleTracks()
        }
        return result.filter { it.uri.isNotBlank() }
    }

    fun saveOnlineTracks(tracks: List<Track>) {
        val array = JSONArray()
        tracks.forEach { track ->
            val obj = JSONObject().apply {
                put("id", track.id)
                put("title", track.title)
                put("artist", track.artist)
                put("album", track.album)
                put("uri", track.uri)
                put("artworkUri", track.artworkUri ?: "")
                put("durationMs", track.durationMs)
                put("sourceLabel", track.sourceLabel)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_TRACKS, array.toString()).apply()
    }

    private fun defaultSampleTracks(): List<Track> = listOf(
        Track(
            id = "online_sample_1",
            title = "SoundHelix Song 1 (Demo Online)",
            artist = "T. Schürger",
            album = "Online Demo",
            uri = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            isOnline = true
        ),
        Track(
            id = "online_sample_2",
            title = "SoundHelix Song 2 (Demo Online)",
            artist = "T. Schürger",
            album = "Online Demo",
            uri = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            isOnline = true
        ),
        Track(
            id = "online_sample_3",
            title = "SoundHelix Song 3 (Demo Online)",
            artist = "T. Schürger",
            album = "Online Demo",
            uri = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            isOnline = true
        )
    )

    companion object {
        private const val KEY_TRACKS = "tracks_json"
    }
}
