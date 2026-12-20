package com.audiooo.player.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.audiooo.player.R
import com.audiooo.player.ui.components.AudioooIcons

/** Top-level tabs reachable from the bottom navigation bar. */
enum class AudioooDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Home(
        route = "home",
        labelRes = R.string.nav_home,
        icon = AudioooIcons.Home,
    ),
    Library(
        route = "library",
        labelRes = R.string.nav_library,
        icon = AudioooIcons.Library,
    ),
    Playlists(
        route = "playlists",
        labelRes = R.string.nav_playlists,
        icon = AudioooIcons.Playlists,
    ),
}
