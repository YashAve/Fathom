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
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.development.fathom.R
import com.development.fathom.core.designsystem.component.core.FathomIconButton
import com.development.fathom.core.designsystem.component.fluid.FathomBlobVisualiser
import com.development.fathom.core.designsystem.component.media.FathomAlbumArt
import com.development.fathom.core.designsystem.theme.FathomBlobCorners
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography

@Composable
fun NowPlayingScreen(
    state: NowPLayingState,
    onCollapse: () -> Unit,
    onMore: () -> Unit,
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
                onClick = onCollapse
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
                onClick = onMore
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
    }
}