package com.development.fathom.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.development.fathom.core.designsystem.component.fluid.FathomGradientMesh
import com.development.fathom.core.designsystem.component.navigation.FathomBottomNav
import com.development.fathom.core.designsystem.theme.FathomTheme

@Preview
@Composable
fun FathomNavHost(
    modifier: Modifier = Modifier
) {
    val backstack = rememberNavBackStack(FathomRoute.Library)
    val currentTab = backstack.lastOrNull { it in fathomTabs } ?: FathomRoute.Library

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FathomTheme.colors.bgBase)
    ) {
        FathomGradientMesh()
        Scaffold(
            modifier = Modifier
                .fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                FathomDock(selectedId = currentTab.tabId()) { id ->
                    backstack.selectTab(fathomTabs.first { it.tabId() == id })
                }
            }
        ) { padding ->
            NavDisplay(
                modifier = Modifier.padding(padding),
                backStack = backstack,
                onBack = { backstack.removeLastOrNull() },
                entryProvider = entryProvider {
                    entry<FathomRoute.Splash> { PlaceholderScreen("Splash") }
                    entry<FathomRoute.Onboarding> { PlaceholderScreen("Onboarding") }
                    entry<FathomRoute.Login> { PlaceholderScreen("Login") }
                    entry<FathomRoute.Register> { PlaceholderScreen("Register") }
                    entry<FathomRoute.ForgotPassword> { PlaceholderScreen("Forgot Password") }
                    entry<FathomRoute.EmailSent> { PlaceholderScreen("Email Sent") }
                    entry<FathomRoute.ResetPassword> { PlaceholderScreen("Reset Password") }
                    entry<FathomRoute.Library> { PlaceholderScreen("Library") }
                    entry<FathomRoute.Playlists> { PlaceholderScreen("Playlist") }
                    entry<FathomRoute.Search> { PlaceholderScreen("Search") }
                    entry<FathomRoute.Profile> { PlaceholderScreen("Profile") }
                    entry<FathomRoute.PlaylistDetail> { key ->
                        PlaceholderScreen(key.playlistId)
                    }
                }
            )
        }
    }
}

@Composable
private fun FathomDock(
    selectedId: String,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FathomBottomNav(selectedId = selectedId, onSelect = onSelect)
    }
}