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
import com.development.fathom.core.designsystem.component.core.FathomWordmark
import com.development.fathom.core.designsystem.component.navigation.FathomTopAppBar
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography
import com.development.fathom.core.util.displayName

@Composable
fun LibraryScreen(
    state: LibraryState,
    contentPadding: PaddingValues,
    onFilterSelect: (LibraryFilter) -> Unit,
    onSearchClick: () -> Unit,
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
            FathomTopAppBar(
                leading = {
                    FathomWordmark(size = 20.sp)
                },
                actions = {
                    FathomIconButton(
                        icon = Icons.Outlined.Search,
                        label = stringResource(R.string.library_search),
                        onClick = onSearchClick
                    )
                    FathomIconButton(
                        icon = Icons.Outlined.Notifications,
                        label = stringResource(R.string.library_whats_new)
                    ) { }
                }
            )
        }
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.library_day_label,
                        state.dayOfWeek.displayName(),
                        stringResource(state.dayPart.label)
                    ).uppercase(),
                    style = FathomTypography.labelSmall.copy(
                        color = FathomTheme.colors.fgTertiary
                    )
                )
                Text(
                    text = stringResource(
                        state.dayPart.greeting,
                        state.userName
                    ),
                    style = FathomTypography.displayMedium.copy(
                        color = FathomTheme.colors.fgPrimary
                    )
                )
            }
        }
        item {
            Spacer(
                modifier = Modifier
                    .height(20.dp)
            )
            FlowRow(
                Modifier
                    .padding(horizontal = 12.dp),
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
    }
}