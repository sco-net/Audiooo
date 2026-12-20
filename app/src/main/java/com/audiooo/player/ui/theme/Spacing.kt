package com.audiooo.player.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing scale on a 4dp grid. Screens use these steps instead of raw numbers
 * so alignment stays consistent across the app.
 */
object AudioooSpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp

    /** Horizontal padding for every screen. */
    val screenHorizontal: Dp = 20.dp
}

/** Fixed component dimensions shared by screens and the mini player. */
object AudioooDimens {
    val topBarHeight: Dp = 56.dp
    val bottomBarHeight: Dp = 60.dp
    val trackRowHeight: Dp = 60.dp
    val trackArtwork: Dp = 44.dp
    val albumCardArtworkRadius: Dp = 14.dp
    val heroArtwork: Dp = 180.dp
    val artistHeroArtwork: Dp = 120.dp
    val playlistHeroArtwork: Dp = 150.dp
    val miniPlayerArtwork: Dp = 40.dp
    val miniPlayerHeight: Dp = 58.dp
    val playButton: Dp = 60.dp
    val transportIcon: Dp = 26.dp
    val iconButton: Dp = 40.dp
    val searchBarHeight: Dp = 44.dp
    val primaryButtonHeight: Dp = 46.dp
    val progressTrackHeight: Dp = 3.dp
}
