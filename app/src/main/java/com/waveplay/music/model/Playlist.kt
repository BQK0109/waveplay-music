package com.waveplay.music.model

data class Playlist(
    val id: String,
    val name: String,
    val tracks: List<Track> = emptyList()
)
