package com.waveplay.music.data

import android.content.Context
import com.waveplay.music.model.Playlist
import com.waveplay.music.model.Track
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class PlaylistRepository(context: Context) {

    private val prefs = context.getSharedPreferences("waveplay_playlists", Context.MODE_PRIVATE)

    fun loadPlaylists(): List<Playlist> {
        val raw = prefs.getString(KEY_PLAYLISTS, null)
        if (raw == null) {
            val defaults = listOf(
                Playlist(
                    id = "playlist_favorites",
                    name = "Yêu thích",
                    tracks = emptyList()
                )
            )
            savePlaylists(defaults)
            return defaults
        }

        val playlists = mutableListOf<Playlist>()
        try {
            val rootArray = JSONArray(raw)
            for (i in 0 until rootArray.length()) {
                val pObj = rootArray.getJSONObject(i)
                val pId = pObj.optString("id", UUID.randomUUID().toString())
                val pName = pObj.optString("name", "Playlist")
                val tracksArray = pObj.optJSONArray("tracks") ?: JSONArray()
                val tracks = mutableListOf<Track>()

                for (j in 0 until tracksArray.length()) {
                    val tObj = tracksArray.getJSONObject(j)
                    val uri = tObj.optString("uri", "")
                    if (uri.isBlank()) continue
                    tracks.add(
                        Track(
                            id = tObj.optString("id", UUID.randomUUID().toString()),
                            title = tObj.optString("title", "Không rõ tên bài"),
                            artist = tObj.optString("artist", ""),
                            album = tObj.optString("album", ""),
                            uri = uri,
                            artworkUri = tObj.optString("artworkUri", "").ifBlank { null },
                            durationMs = tObj.optLong("durationMs", 0L),
                            isOnline = tObj.optBoolean("isOnline", false),
                            sourceLabel = tObj.optString("sourceLabel", "")
                        )
                    )
                }

                playlists.add(Playlist(id = pId, name = pName, tracks = tracks))
            }
        } catch (_: Exception) {
            return emptyList()
        }

        return playlists
    }

    fun savePlaylists(playlists: List<Playlist>) {
        val rootArray = JSONArray()
        playlists.forEach { playlist ->
            val tracksArray = JSONArray()
            playlist.tracks.forEach { track ->
                val tObj = JSONObject().apply {
                    put("id", track.id)
                    put("title", track.title)
                    put("artist", track.artist)
                    put("album", track.album)
                    put("uri", track.uri)
                    put("artworkUri", track.artworkUri ?: "")
                    put("durationMs", track.durationMs)
                    put("isOnline", track.isOnline)
                    put("sourceLabel", track.sourceLabel)
                }
                tracksArray.put(tObj)
            }
            val pObj = JSONObject().apply {
                put("id", playlist.id)
                put("name", playlist.name)
                put("tracks", tracksArray)
            }
            rootArray.put(pObj)
        }
        prefs.edit().putString(KEY_PLAYLISTS, rootArray.toString()).apply()
    }

    companion object {
        private const val KEY_PLAYLISTS = "playlists_json"
    }
}
