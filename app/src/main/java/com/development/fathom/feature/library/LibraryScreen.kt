package com.development.fathom.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.development.fathom.R
import com.development.fathom.core.designsystem.component.core.FathomChip
import com.development.fathom.core.designsystem.component.core.FathomIconButton
import com.development.fathom.core.designsystem.component.core.FathomSectionLabel
import com.development.fathom.core.designsystem.component.core.FathomWordmark
import com.development.fathom.core.designsystem.component.feedback.FathomLoadingState
import com.development.fathom.core.designsystem.component.media.FathomTrackRow
import com.development.fathom.core.designsystem.component.navigation.FathomTopAppBar
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography
import com.development.fathom.core.util.displayName
import com.development.fathom.core.util.toClock
import com.development.fathom.data.model.Track

@Composable
fun LibraryScreen(
    state: LibraryState,
    contentPadding: PaddingValues,
    onFilterSelect: (LibraryFilter) -> Unit,
    onSearchClick: () -> Unit,
    onTrackClick: (Track) -> Unit,
    onTrackMore: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .consumeWindowInsets(contentPadding),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        )
    ) {
        item {
            FathomTopAppBar(leading = {
                FathomWordmark(size = 20.sp)
            }, actions = {
                FathomIconButton(
                    icon = Icons.Outlined.Search,
                    label = stringResource(R.string.library_search),
                    onClick = onSearchClick
                )
                FathomIconButton(
                    icon = Icons.Outlined.Notifications,
                    label = stringResource(R.string.library_whats_new)
                ) { }
            })
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.library_day_label,
                        state.dayOfWeek.displayName(),
                        stringResource(state.dayPart.label)
                    ).uppercase(), style = FathomTypography.labelSmall.copy(
                        color = FathomTheme.colors.fgTertiary
                    )
                )
                Text(
                    text = stringResource(
                        state.dayPart.greeting, state.userName
                    ), style = FathomTypography.displayMedium.copy(
                        color = FathomTheme.colors.fgPrimary
                    )
                )
            }
        }
        item {
            Spacer(
                modifier = Modifier.height(20.dp)
            )
            FlowRow(
                Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FathomChip(
                    text = stringResource(LibraryFilter.Recent.label),
                    selected = LibraryFilter.Recent == state.filter,
                    count = if (state.filter == LibraryFilter.Recent) state.tracks.size else null
                ) { onFilterSelect(LibraryFilter.Recent) }
                FathomChip(
                    text = stringResource(LibraryFilter.Loved.label),
                    selected = LibraryFilter.Loved == state.filter,
                    count = null
                ) { onFilterSelect(LibraryFilter.Loved) }
                FathomChip(
                    text = stringResource(LibraryFilter.Albums.label),
                    selected = LibraryFilter.Albums == state.filter,
                    count = null
                ) { onFilterSelect(LibraryFilter.Albums) }
                FathomChip(
                    text = stringResource(LibraryFilter.Artists.label),
                    selected = LibraryFilter.Artists == state.filter,
                    count = null
                ) { onFilterSelect(LibraryFilter.Artists) }
            }
        }
        if (state.loading) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                FathomLoadingState(
                    modifier = Modifier.padding(horizontal = 12.dp), count = 4
                )
            }
        } else {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                FathomSectionLabel(
                    text = stringResource(R.string.library_recently_played),
                    count = state.tracks.size,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                )
            }
            items(state.recent, key = { "recent-${it.id}" }) { track ->
                LibraryTrackRow(
                    track = track,
                    currentTrackId = state.currentTrackId,
                    playing = state.playing,
                    onClick = { onTrackClick(track) },
                    onMore = { onTrackMore(track) }
                )
            }
            item {
                Spacer(modifier = Modifier.height(20.dp))
                FathomSectionLabel(
                    text = stringResource(R.string.library_all_tracks),
                    count = state.tracks.size,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                )
            }
            items(state.tracks, key = { "all-${it.id}" }) { track ->
                LibraryTrackRow(
                    track = track,
                    currentTrackId = state.currentTrackId,
                    playing = state.playing,
                    onClick = { onTrackClick(track) },
                    onMore = { onTrackMore(track) }
                )
            }
        }
    }
}

@Composable
private fun LibraryTrackRow(
    track: Track,
    currentTrackId: String?,
    playing: Boolean,
    onClick: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    FathomTrackRow(
        title = track.title,
        artist = track.artist,
        duration = track.durationMs.toClock(),
        playing = track.id == currentTrackId,
        paused = !playing,
        onClick = onClick,
        onMore = onMore,
        modifier = modifier.padding(vertical = 1.dp)
    )
}