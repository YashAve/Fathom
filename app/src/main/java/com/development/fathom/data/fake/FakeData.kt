package com.development.fathom.data.fake

import com.development.fathom.data.model.Playlist
import com.development.fathom.data.model.Track

object FakeData {
    val tracks: List<Track> = listOf(
        Track("1", "Slow Tide", "Mara Vess", "Slow Tide", 252_000),
        Track("2", "Undertow", "Ilse Fen", "Saltglass", 228_000),
        Track("3", "Harbour Light", "Nils Ora", "Shoreline", 341_000),
        Track("4", "Blue Hour", "Ade Marlow", "Blue Hour", 177_000),
        Track("5", "Saltglass", "Kori Vane", "Saltglass", 273_000),
        Track("6", "Signal Bloom", "Tessa Rune", "Signal Bloom", 201_000),
        Track("7", "Nightwater", "Juno Sile", "Nightwater", 364_000),
        Track("8", "Low Green", "Mara Vess", "Slow Tide", 215_000),
        Track("9", "Ferry Song", "Nils Ora", "Shoreline", 242_000),
        Track("10", "Glasswater", "Ilse Fen", "Saltglass", 316_000),
        Track("11", "Tern", "Ade Marlow", "Blue Hour", 164_000),
        Track("12", "Long Shallows", "Juno Sile", "Nightwater", 432_000)
    )

    private fun pick(vararg ids: Int): List<Track> = ids.map { tracks[it - 1] }

    val playlists: List<Playlist> = listOf(
        Playlist("late-tide", "Late tide", "For the hour after everyone leaves.", pick(2, 7, 10, 5, 12, 3)),
        Playlist("slow-morning", "Slow morning", "Nothing before the second coffee.", pick(1, 4, 8, 9, 11, 6)),
        Playlist("undercurrent", "Undercurrent", "Deeper water, lower light.", pick(7, 12, 10, 2)),
        Playlist("harbour", "Harbour", "Everything that sounds like arriving.", pick(3, 9, 1, 6, 5)),
        Playlist("shorebirds", "Shorebirds", "Short, bright, gone again.", pick(11, 4, 6)),
        Playlist("deep-green", "Deep green", "Rooms with the blinds down.", pick(8, 12, 7, 10))
    )
}