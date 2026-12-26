package com.development.fathom.feature.nowplaying

import com.development.fathom.data.model.Track

data class NowPLayingState(
    val track: Track,
    val playing: Boolean,
    val progress: Float,
    val shuffle: Boolean = false,
    val repeat: Boolean = false,
    val loved: Boolean = false
)