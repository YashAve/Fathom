package com.development.fathom.feature.nowplaying

import com.development.fathom.data.model.Track

data class NowPlayingState(
    val track: Track,
    val playing: Boolean,
    val progress: Float,
    val shuffle: Boolean = false,
    val repeat: Boolean = false,
    val loved: Boolean = false
)

sealed interface NowPlayingAction {
    data object Collapse : NowPlayingAction
    data object More : NowPlayingAction
    data object Toggle : NowPlayingAction
    data object Previous : NowPlayingAction
    data object Next : NowPlayingAction
    data object Shuffle : NowPlayingAction
    data object Repeat : NowPlayingAction
    data object Love : NowPlayingAction
    data object Queue : NowPlayingAction
    data class Seek(val fraction: Float) : NowPlayingAction
}