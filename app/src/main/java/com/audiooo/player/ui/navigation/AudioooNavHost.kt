package com.audiooo.player.ui.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.audiooo.player.ui.screens.album.AlbumDetailRoute
import com.audiooo.player.ui.screens.collection.CollectionKind
import com.audiooo.player.ui.screens.collection.CollectionRoute
import com.audiooo.player.ui.screens.artist.ArtistDetailRoute
import com.audiooo.player.ui.screens.equalizer.EqualizerRoute
import com.audiooo.player.ui.screens.home.HomeRoute
import com.audiooo.player.ui.screens.library.LibraryRoute
import com.audiooo.player.ui.screens.nowplaying.NowPlayingRoute
import com.audiooo.player.ui.screens.playlist.PlaylistDetailRoute
import com.audiooo.player.ui.screens.playlists.PlaylistsRoute
import com.audiooo.player.ui.screens.queue.QueueRoute
import com.audiooo.player.ui.screens.search.SearchRoute
import com.audiooo.player.ui.screens.settings.SettingsRoute

private const val TRANSITION_MILLIS = 240

/** Routes that are not bottom navigation tabs. */
object AudioooRoutes {
    const val NOW_PLAYING = "now_playing"
    const val QUEUE = "queue"
    const val EQUALIZER = "equalizer"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val COLLECTION = "collection/{collectionKind}"
    const val PLAYLIST_DETAIL = "playlist/{playlistId}"
    const val ALBUM_DETAIL = "album/{albumId}"
    const val ARTIST_DETAIL = "artist/{artistName}"

    const val PLAYLIST_ID_ARG = "playlistId"
    const val ALBUM_ID_ARG = "albumId"
    const val ARTIST_NAME_ARG = "artistName"
    const val COLLECTION_KIND_ARG = "collectionKind"

    fun playlistDetail(playlistId: Long): String = "playlist/$playlistId"

    fun albumDetail(albumId: Long): String = "album/$albumId"

    fun artistDetail(artistName: String): String = "artist/${Uri.encode(artistName)}"

    fun collection(kind: CollectionKind): String = "collection/${kind.routeKey}"

    /** Screens that cover the whole window and hide the bottom bar. */
    val fullScreenRoutes: Set<String> = setOf(NOW_PLAYING, QUEUE, EQUALIZER)

    fun isFullScreen(route: String?): Boolean = route in fullScreenRoutes
}

@Composable
fun AudioooNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AudioooDestination.Home.route,
        modifier = modifier,
        enterTransition = {
            fadeIn(tween(TRANSITION_MILLIS)) +
                slideInVertically(tween(TRANSITION_MILLIS)) { it / 40 }
        },
        exitTransition = { fadeOut(tween(TRANSITION_MILLIS / 2)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
        popExitTransition = {
            fadeOut(tween(TRANSITION_MILLIS)) +
                slideOutVertically(tween(TRANSITION_MILLIS)) { it / 40 }
        },
    ) {
        composable(AudioooDestination.Home.route) {
            HomeRoute(
                onOpenSearch = { navController.navigate(AudioooRoutes.SEARCH) },
                onOpenSettings = { navController.navigate(AudioooRoutes.SETTINGS) },
                onOpenAlbum = { albumId ->
                    navController.navigate(AudioooRoutes.albumDetail(albumId))
                },
                onOpenCollection = { kind ->
                    navController.navigate(AudioooRoutes.collection(kind))
                },
                onOpenLocalFiles = {
                    navController.navigateToTab(AudioooDestination.Library)
                },
                onOpenPlaylist = { playlistId ->
                    navController.navigate(AudioooRoutes.playlistDetail(playlistId))
                },
                onOpenPlaylists = {
                    navController.navigateToTab(AudioooDestination.Playlists)
                },
            )
        }
        composable(AudioooDestination.Library.route) {
            LibraryRoute(
                onOpenAlbum = { albumId ->
                    navController.navigate(AudioooRoutes.albumDetail(albumId))
                },
                onOpenArtist = { artistName ->
                    navController.navigate(AudioooRoutes.artistDetail(artistName))
                },
            )
        }
        composable(AudioooDestination.Playlists.route) {
            PlaylistsRoute(
                onOpenPlaylist = { playlistId ->
                    navController.navigate(AudioooRoutes.playlistDetail(playlistId))
                },
            )
        }
        composable(
            route = AudioooRoutes.PLAYLIST_DETAIL,
            arguments = listOf(
                navArgument(AudioooRoutes.PLAYLIST_ID_ARG) { type = NavType.LongType },
            ),
            enterTransition = { slideInFromEnd() },
            popExitTransition = { slideOutToEnd() },
        ) { entry ->
            PlaylistDetailRoute(
                playlistId = entry.arguments?.getLong(AudioooRoutes.PLAYLIST_ID_ARG) ?: 0L,
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = AudioooRoutes.ALBUM_DETAIL,
            arguments = listOf(
                navArgument(AudioooRoutes.ALBUM_ID_ARG) { type = NavType.LongType },
            ),
            enterTransition = { slideInFromEnd() },
            popExitTransition = { slideOutToEnd() },
        ) { entry ->
            AlbumDetailRoute(
                albumId = entry.arguments?.getLong(AudioooRoutes.ALBUM_ID_ARG) ?: 0L,
                onBack = { navController.popBackStack() },
                onOpenArtist = { artistName ->
                    navController.navigate(AudioooRoutes.artistDetail(artistName))
                },
            )
        }
        composable(
            route = AudioooRoutes.ARTIST_DETAIL,
            arguments = listOf(
                navArgument(AudioooRoutes.ARTIST_NAME_ARG) { type = NavType.StringType },
            ),
            enterTransition = { slideInFromEnd() },
            popExitTransition = { slideOutToEnd() },
        ) { entry ->
            ArtistDetailRoute(
                artistName = Uri.decode(
                    entry.arguments?.getString(AudioooRoutes.ARTIST_NAME_ARG).orEmpty(),
                ),
                onBack = { navController.popBackStack() },
                onOpenAlbum = { albumId ->
                    navController.navigate(AudioooRoutes.albumDetail(albumId))
                },
            )
        }
        composable(
            route = AudioooRoutes.SEARCH,
            enterTransition = { slideInFromEnd() },
            popExitTransition = { slideOutToEnd() },
        ) {
            SearchRoute(
                onBack = { navController.popBackStack() },
                onOpenAlbum = { albumId ->
                    navController.navigate(AudioooRoutes.albumDetail(albumId))
                },
                onOpenArtist = { artistName ->
                    navController.navigate(AudioooRoutes.artistDetail(artistName))
                },
            )
        }
        composable(
            route = AudioooRoutes.SETTINGS,
            enterTransition = { slideInFromEnd() },
            popExitTransition = { slideOutToEnd() },
        ) {
            SettingsRoute(
                onBack = { navController.popBackStack() },
                onOpenEqualizer = {
                    navController.navigate(AudioooRoutes.EQUALIZER) { launchSingleTop = true }
                },
                onOpenDownloads = {
                    navController.navigate(AudioooRoutes.collection(CollectionKind.Downloads))
                },
            )
        }
        composable(
            route = AudioooRoutes.COLLECTION,
            arguments = listOf(
                navArgument(AudioooRoutes.COLLECTION_KIND_ARG) { type = NavType.StringType },
            ),
            enterTransition = { slideInFromEnd() },
            popExitTransition = { slideOutToEnd() },
        ) { entry ->
            val kind = CollectionKind.fromRouteKey(
                entry.arguments?.getString(AudioooRoutes.COLLECTION_KIND_ARG),
            )
            if (kind == null) {
                navController.popBackStack()
            } else {
                CollectionRoute(
                    kind = kind,
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable(
            route = AudioooRoutes.NOW_PLAYING,
            enterTransition = { slideInVertically(tween(TRANSITION_MILLIS)) { it } },
            exitTransition = { slideOutVertically(tween(TRANSITION_MILLIS)) { it } },
            popEnterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
            popExitTransition = { slideOutVertically(tween(TRANSITION_MILLIS)) { it } },
        ) {
            NowPlayingRoute(
                onBack = { navController.popBackStack() },
                onOpenQueue = {
                    navController.navigate(AudioooRoutes.QUEUE) { launchSingleTop = true }
                },
                onOpenEqualizer = {
                    navController.navigate(AudioooRoutes.EQUALIZER) { launchSingleTop = true }
                },
            )
        }
        composable(
            route = AudioooRoutes.QUEUE,
            enterTransition = { slideInVertically(tween(TRANSITION_MILLIS)) { it } },
            popExitTransition = { slideOutVertically(tween(TRANSITION_MILLIS)) { it } },
        ) {
            QueueRoute(onBack = { navController.popBackStack() })
        }
        composable(
            route = AudioooRoutes.EQUALIZER,
            enterTransition = { slideInVertically(tween(TRANSITION_MILLIS)) { it } },
            popExitTransition = { slideOutVertically(tween(TRANSITION_MILLIS)) { it } },
        ) {
            EqualizerRoute(onBack = { navController.popBackStack() })
        }
    }
}

private fun slideInFromEnd() =
    slideInHorizontally(tween(TRANSITION_MILLIS)) { it / 3 } + fadeIn(tween(TRANSITION_MILLIS))

private fun slideOutToEnd() =
    slideOutHorizontally(tween(TRANSITION_MILLIS)) { it / 3 } + fadeOut(tween(TRANSITION_MILLIS))
