package com.development.fathom.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

@Preview
@Composable
fun FathomNavHost(
    modifier: Modifier = Modifier
) {
    val backstack = rememberNavBackStack(FathomRoute.Library)
    val currentTab = backstack.lastOrNull { it in fathomTabs } ?: FathomRoute.Library
    val showDock = backstack.lastOrNull()?.showDocks() == true
    var started by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }

    val warmth by animateFloatAsState(
        targetValue = if (backstack.lastOrNull()?.warmMesh() == true) 1f else 0f,
        animationSpec = tween(FathomMotion.palette, easing = FathomMotion.tide)
    )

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
                        started = started,
                        playing = playing,
                        onToggle = { playing = !playing }) { id ->
                        backstack.selectTab(fathomTabs.first { it.tabId() == id })
                    }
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
                        PlaceholderScreen("Library", padding) {
                            started = true
                            playing = true
                        }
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
    }
}

@Composable
private fun FathomDock(
    selectedId: String,
    modifier: Modifier = Modifier,
    started: Boolean,
    playing: Boolean,
    onToggle: () -> Unit,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(visible = started) {
            FathomMiniPlayer(
                title = "Undertow",
                artist = "Ilse Fen",
                playing = playing,
                progress = 0.24f,
                onToggle = onToggle
            )
        }
        FathomBottomNav(selectedId = selectedId, onSelect = onSelect)
    }
}