package com.development.fathom.data.model

data class Playlist(
    val id: String,
    val name: String,
    val note: String,
    val tracks: List<Track>
) {
    val durationMs: Long
        get() = tracks.sumOf { it.durationMs }
}