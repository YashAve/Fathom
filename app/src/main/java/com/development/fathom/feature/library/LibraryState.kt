package com.development.fathom.feature.library

import androidx.annotation.StringRes
import com.development.fathom.R
import com.development.fathom.core.util.DayPart
import com.development.fathom.data.model.Track
import java.time.DayOfWeek

enum class LibraryFilter(@param:StringRes val label: Int) {
    Recent(R.string.library_filter_recent),
    Loved(R.string.library_filter_loved),
    Albums(R.string.library_filter_albums),
    Artists(R.string.library_filter_artists)
}

data class LibraryState(
    val userName: String,
    val dayOfWeek: DayOfWeek,
    val dayPart: DayPart,
    val filter: LibraryFilter = LibraryFilter.Recent,
    val loading: Boolean = false,
    val recent: List<Track> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val currentTrackId: String? = null,
    val playing: Boolean = false
)