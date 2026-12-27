package com.development.fathom.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.development.fathom.core.designsystem.component.fluid.FathomGradientMesh
import com.development.fathom.core.designsystem.component.media.FathomMiniPlayer
import com.development.fathom.core.designsystem.component.navigation.FathomBottomNav
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.util.dayPartOf
import com.development.fathom.data.fake.FakeData
import com.development.fathom.data.model.Track
import com.development.fathom.feature.library.LibraryFilter
import com.development.fathom.feature.library.LibraryScreen
import com.development.fathom.feature.library.LibraryState
import com.development.fathom.feature.nowplaying.NowPlayingAction
import com.development.fathom.feature.nowplaying.NowPlayingScreen
import com.development.fathom.feature.nowplaying.NowPlayingState
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import kotlin.time.Duration.Companion.milliseconds

@Preview
@Composable
fun FathomNavHost(
    modifier: Modifier = Modifier
) {
    val backstack = rememberNavBackStack(FathomRoute.Library)
    val currentTab = backstack.lastOrNull { it in fathomTabs } ?: FathomRoute.Library
    val showDock = backstack.lastOrNull()?.showDocks() == true
    var playing by rememberSaveable { mutableStateOf(false) }
    var nowPlayingOpen by rememberSaveable { mutableStateOf(false) }
    var queueOpen by rememberSaveable { mutableStateOf(false) }
    var libraryFilter by rememberSaveable { mutableStateOf(LibraryFilter.Recent) }
    var currentTrackId by rememberSaveable { mutableStateOf<String?>(null) }
    var libraryLoading by rememberSaveable { mutableStateOf(true) }
    val currentTrack = FakeData.tracks.firstOrNull { it.id == currentTrackId }
    var progress by rememberSaveable { mutableFloatStateOf(0f) }
    var shuffle by rememberSaveable { mutableStateOf(false) }
    var repeat by rememberSaveable { mutableStateOf(false) }
    var loveIds by rememberSaveable { mutableStateOf(setOf("2")) }

    val warmth by animateFloatAsState(
        targetValue = if (backstack.lastOrNull()?.warmMesh() == true) 1f else 0f,
        animationSpec = tween(FathomMotion.palette, easing = FathomMotion.tide)
    )

    fun play(track: Track) {
        currentTrackId = track.id
        progress = 0f
        playing = true
    }

    fun skip(by: Int) {
        val index = FakeData.tracks.indexOfFirst { it.id == currentTrackId }
        currentTrackId = FakeData.tracks[(index + by).mod(FakeData.tracks.size)].id
        progress = 0f
    }

    LaunchedEffect(Unit) {
        delay(1200.milliseconds)
        libraryLoading = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FathomTheme.colors.bgBase)
    ) {
        FathomGradientMesh(warmth = { warmth })
        Scaffold(
            modifier = Modifier.fillMaxSize(), containerColor = Color.Transparent, bottomBar = {
                AnimatedVisibility(
                    visible = showDock,
                    enter = slideInVertically(
                        tween(
                            FathomMotion.base,
                            easing = FathomMotion.glide
                        )
                    ) { it }
                            + fadeIn(
                        tween(
                            FathomMotion.base,
                            easing = FathomMotion.glide
                        )
                    ),
                    exit = slideOutVertically(
                        tween(
                            FathomMotion.base,
                            easing = FathomMotion.glide
                        )
                    ) { it }
                            + fadeOut(
                        tween(
                            FathomMotion.base,
                            easing = FathomMotion.glide
                        )
                    )
                ) {
                    FathomDock(
                        selectedId = currentTab.tabId(),
                        track = currentTrack,
                        playing = playing,
                        progress = { progress },
                        onToggle = { playing = !playing },
                        onSelect = { id ->
                            backstack.selectTab(fathomTabs.first { it.tabId() == id })
                        },
                        onExpand = { nowPlayingOpen = true })
                }
            }) { padding ->
            NavDisplay(
                modifier = Modifier,
                backStack = backstack,
                onBack = { backstack.removeLastOrNull() },
                entryProvider = entryProvider {
                    entry<FathomRoute.Splash> { PlaceholderScreen("Splash", padding) }
                    entry<FathomRoute.Onboarding> { PlaceholderScreen("Onboarding", padding) }
                    entry<FathomRoute.Login> { PlaceholderScreen("Login", padding) }
                    entry<FathomRoute.Register> { PlaceholderScreen("Register", padding) }
                    entry<FathomRoute.ForgotPassword> {
                        PlaceholderScreen(
                            "Forgot Password", padding
                        )
                    }
                    entry<FathomRoute.EmailSent> { PlaceholderScreen("Email Sent", padding) }
                    entry<FathomRoute.ResetPassword> {
                        PlaceholderScreen(
                            "Reset Password", padding
                        )
                    }
                    entry<FathomRoute.Library> {
                        val now = remember { LocalDateTime.now() }
                        LibraryScreen(
                            state = LibraryState(
                                userName = "Mara",
                                dayOfWeek = now.dayOfWeek,
                                dayPart = dayPartOf(now.hour),
                                filter = libraryFilter,
                                recent = FakeData.tracks.take(3),
                                tracks = FakeData.tracks,
                                currentTrackId = currentTrackId,
                                playing = playing,
                                loading = libraryLoading
                            ),
                            contentPadding = padding,
                            onFilterSelect = { libraryFilter = it },
                            onSearchClick = { backstack.selectTab(FathomRoute.Search) },
                            onTrackClick = { track -> play(track) },
                            onTrackMore = { _ ->

                            }
                        )
                    }
                    entry<FathomRoute.Playlists> {
                        PlaceholderScreen("Playlist", padding) {
                            backstack.add(FathomRoute.PlaylistDetail("p1"))
                        }
                    }
                    entry<FathomRoute.Search> { PlaceholderScreen("Search", padding) }
                    entry<FathomRoute.Profile> { PlaceholderScreen("Profile", padding) }
                    entry<FathomRoute.PlaylistDetail> { key ->
                        PlaceholderScreen(key.playlistId, padding)
                    }
                })
        }
        AnimatedVisibility(
            visible = nowPlayingOpen,
            enter = slideInVertically(
                tween(
                    FathomMotion.expand,
                    easing = FathomMotion.glide
                )
            ) { it },
            exit = slideOutVertically(
                tween(
                    FathomMotion.sheet,
                    easing = FathomMotion.recede
                )
            ) { it }) {
            FathomOverlay(warm = true) {
                currentTrack?.let {
                    NowPlayingScreen(
                        state = NowPlayingState(
                            track = it,
                            playing = playing,
                            shuffle = shuffle,
                            repeat = repeat,
                            loved = it.id in loveIds
                        ),
                        progress = { progress },
                        onAction = { action ->
                            when (action) {
                                NowPlayingAction.Collapse -> {
                                    nowPlayingOpen = false
                                }

                                NowPlayingAction.More -> {}
                                is NowPlayingAction.Seek -> {
                                    progress = action.fraction
                                }

                                NowPlayingAction.Shuffle -> {
                                    shuffle = !shuffle
                                }

                                NowPlayingAction.Previous -> {
                                    skip(-1)
                                }

                                NowPlayingAction.Toggle -> {
                                    playing = !playing
                                }

                                NowPlayingAction.Next -> {
                                    skip(1)
                                }

                                NowPlayingAction.Repeat -> {
                                    repeat = !repeat
                                }

                                NowPlayingAction.Love -> {
                                    loveIds = if (it.id in loveIds) {
                                        loveIds - it.id
                                    } else {
                                        loveIds + it.id
                                    }
                                }

                                NowPlayingAction.Queue -> {
                                    queueOpen = true
                                }
                            }
                        }
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = queueOpen,
            enter = slideInHorizontally(
                tween(
                    FathomMotion.slow,
                    easing = FathomMotion.glide
                )
            ) { it },
            exit = slideOutHorizontally(
                tween(
                    FathomMotion.slow,
                    easing = FathomMotion.recede
                )
            ) { it }
        ) {
            FathomOverlay(warm = false)
        }
        BackHandler(enabled = nowPlayingOpen) {
            if (queueOpen) queueOpen = false else nowPlayingOpen = false
        }
    }
}

@Composable
private fun FathomDock(
    selectedId: String,
    track: Track?,
    playing: Boolean,
    progress: () -> Float,
    onToggle: () -> Unit,
    onSelect: (String) -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(visible = track != null) {
            track?.let {
                FathomMiniPlayer(
                    title = it.title,
                    artist = it.artist,
                    playing = playing,
                    progress = progress,
                    onToggle = onToggle,
                    onExpand = onExpand
                )
            }
        }
        FathomBottomNav(selectedId = selectedId, onSelect = onSelect)
    }
}

@Composable
private fun FathomOverlay(
    warm: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = { }
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FathomTheme.colors.bgBase)
            .pointerInput(Unit) { }) {
        FathomGradientMesh(warmth = { if (warm) 1f else 0f })
        content()
    }
}