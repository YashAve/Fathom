package com.development.fathom.feature.nowplaying

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.development.fathom.R
import com.development.fathom.core.designsystem.component.core.FathomIconButton
import com.development.fathom.core.designsystem.component.core.FathomIconButtonSize
import com.development.fathom.core.designsystem.component.fluid.FathomBlobVisualiser
import com.development.fathom.core.designsystem.component.fluid.FathomPlayButton
import com.development.fathom.core.designsystem.component.fluid.FathomWaveFormScrubber
import com.development.fathom.core.designsystem.component.media.FathomAlbumArt
import com.development.fathom.core.designsystem.theme.FathomBlobCorners
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography

@Composable
fun NowPlayingScreen(
    state: NowPlayingState,
    progress: () -> Float,
    onAction: (NowPlayingAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 12.dp, end = 12.dp, bottom = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FathomIconButton(
                icon = Icons.Outlined.KeyboardArrowDown,
                label = stringResource(R.string.np_collapse),
                onClick = { onAction(NowPlayingAction.Collapse) }
            )
            Text(
                text = stringResource(R.string.np_now_playing).uppercase(),
                style = FathomTypography.labelSmall.copy(
                    color = FathomTheme.colors.fgTertiary
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            FathomIconButton(
                icon = Icons.Outlined.MoreVert,
                label = stringResource(R.string.np_track_options),
                onClick = { onAction(NowPlayingAction.More) }
            )
        }
        FathomBlobVisualiser(
            modifier = Modifier.padding(
                top = 2.dp,
                bottom = 6.dp
            ),
            size = 288.dp,
            playing = state.playing
        ) {
            FathomAlbumArt(
                title = state.track.title,
                artist = state.track.artist,
                size = 162.dp,
                shape = FathomBlobCorners.blob1
            )
        }
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = state.track.title,
                style = FathomTypography.displayMedium.copy(
                    color = FathomTheme.colors.fgPrimary
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = state.track.artist,
                style = FathomTypography.bodyLarge.copy(
                    color = FathomTheme.colors.fgSecondary
                )
            )
            Text(
                text = state.track.album.uppercase(),
                style = FathomTypography.labelSmall.copy(
                    color = FathomTheme.colors.fgTertiary
                )
            )
        }
        FathomWaveFormScrubber(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 10.dp),
            seed = state.track.id.hashCode(),
            durationMs = state.track.durationMs,
            progress = progress,
            onSeek = { onAction(NowPlayingAction.Seek(it)) }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FathomIconButton(
                icon = Icons.Outlined.Shuffle,
                label = stringResource(R.string.np_shuffle),
                active = state.shuffle,
                onClick = { onAction(NowPlayingAction.Shuffle) }
            )
            FathomIconButton(
                icon = Icons.Outlined.SkipPrevious,
                label = stringResource(R.string.np_previous),
                size = FathomIconButtonSize.Large,
                onClick = { onAction(NowPlayingAction.Previous) }
            )
            FathomPlayButton(
                playing = state.playing,
                onToggle = { onAction(NowPlayingAction.Toggle) },
                size = 76.dp
            )
            FathomIconButton(
                icon = Icons.Outlined.SkipNext,
                label = stringResource(R.string.np_next),
                size = FathomIconButtonSize.Large,
                onClick = { onAction(NowPlayingAction.Next) }
            )
            FathomIconButton(
                icon = Icons.Outlined.Repeat,
                label = stringResource(R.string.np_repeat),
                active = state.repeat,
                onClick = { onAction(NowPlayingAction.Repeat) }
            )
        }
        Row(
            modifier = Modifier
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            FathomIconButton(
                icon = Icons.Outlined.FavoriteBorder,
                label = stringResource(R.string.np_love),
                size = FathomIconButtonSize.Small,
                active = state.loved,
                onClick = { onAction(NowPlayingAction.Love) }
            )
            FathomIconButton(
                icon = Icons.AutoMirrored.Outlined.QueueMusic,
                label = stringResource(R.string.np_queue),
                size = FathomIconButtonSize.Small,
                onClick = { onAction(NowPlayingAction.Queue) }
            )
            FathomIconButton(
                icon = Icons.Outlined.Share,
                label = stringResource(R.string.np_share),
                size = FathomIconButtonSize.Small
            )
            FathomIconButton(
                icon = Icons.AutoMirrored.Outlined.VolumeUp,
                label = stringResource(R.string.np_volume),
                size = FathomIconButtonSize.Small
            )
        }
    }
}