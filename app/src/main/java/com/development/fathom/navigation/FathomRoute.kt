package com.development.fathom.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface FathomRoute : NavKey {
    @Serializable
    data object Splash : FathomRoute

    @Serializable
    data object Onboarding : FathomRoute

    @Serializable
    data object Login : FathomRoute

    @Serializable
    data object Register : FathomRoute

    @Serializable
    data object ForgotPassword : FathomRoute

    @Serializable
    data object EmailSent : FathomRoute

    @Serializable
    data object ResetPassword : FathomRoute

    @Serializable
    data object Library : FathomRoute

    @Serializable
    data object Playlists : FathomRoute

    @Serializable
    data object Search : FathomRoute

    @Serializable
    data object Profile : FathomRoute

    @Serializable
    data class PlaylistDetail(val playlistId: String) : FathomRoute
}

val fathomTabs = listOf(
    FathomRoute.Library,
    FathomRoute.Playlists,
    FathomRoute.Search,
    FathomRoute.Profile
)

fun NavKey.tabId(): String =
    when (this) {
        FathomRoute.Playlists -> "playlist"
        FathomRoute.Search -> "search"
        FathomRoute.Profile -> "profile"
        else -> "library"
    }

fun MutableList<NavKey>.selectTab(tab: NavKey) {
    if (lastOrNull() == tab) return
    while (size > 1) removeLastOrNull()
    if (tab != FathomRoute.Library) add(tab)
}

fun NavKey.showDocks(): Boolean =
    this in fathomTabs || this is FathomRoute.PlaylistDetail

fun NavKey.warmMesh(): Boolean =
    this != FathomRoute.Playlists && this != FathomRoute.Search