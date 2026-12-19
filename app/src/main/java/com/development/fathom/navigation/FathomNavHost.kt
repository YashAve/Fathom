package com.development.fathom.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay

@Preview
@Composable
fun FathomNavHost(
    modifier: Modifier = Modifier
) {
    val backstack = rememberNavBackStack(FathomRoute.Library)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
    ) { padding ->
        NavDisplay(
            modifier = modifier.padding(padding),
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