package com.waveplay.music.model

data class LyricLine(
    val timeMs: Long,
    val text: String
)

data class LyricsResult(
    val syncedLines: List<LyricLine> = emptyList(),
    val plainLyrics: String = ""
) {
    val isEmpty: Boolean
        get() = syncedLines.isEmpty() && plainLyrics.isBlank()
}
