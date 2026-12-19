package com.development.fathom.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface FathomRoute : NavKey {
    @Serializable
    data object Splash : NavKey
    @Serializable
    data object Onboarding : NavKey
    @Serializable
    data object Login : NavKey
    @Serializable
    data object Register : NavKey
    @Serializable
    data object ForgotPassword : NavKey
    @Serializable
    data object EmailSent : NavKey
    @Serializable
    data object ResetPassword : NavKey
    @Serializable
    data object Library : NavKey
    @Serializable
    data object Playlists : NavKey
    @Serializable
    data object Search : NavKey
    @Serializable
    data object Profile : NavKey
    @Serializable
    data class PlaylistDetail(val playlistId: String) : NavKey
}

val fathomTabs = listOf(
    FathomRoute.Library,
    FathomRoute.Playlists,
    FathomRoute.Search,
    FathomRoute.Profile
)