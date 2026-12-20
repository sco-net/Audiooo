package com.audiooo.player.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.audiooo.player.playback.PlaybackUiState
import com.audiooo.player.ui.components.AudioooMiniPlayer
import com.audiooo.player.ui.navigation.AudioooBottomNavigation
import com.audiooo.player.ui.navigation.navigateToTab
import com.audiooo.player.ui.navigation.AudioooDestination
import com.audiooo.player.ui.navigation.AudioooNavHost
import com.audiooo.player.ui.navigation.AudioooRoutes
import com.audiooo.player.ui.viewmodel.PlayerViewModel
import kotlinx.coroutines.flow.StateFlow

@Composable
fun AudioooApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    playerViewModel: PlayerViewModel = viewModel(factory = PlayerViewModel.Factory),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val playbackState by playerViewModel.state.collectAsStateWithLifecycle()
    val fullScreen = AudioooRoutes.isFullScreen(currentRoute)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!fullScreen) {
                Column {
                    AnimatedVisibility(
                        visible = playbackState.isActive,
                        enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 2 },
                        exit = fadeOut(tween(120)) + slideOutVertically(tween(120)) { it / 2 },
                    ) {
                        MiniPlayerWithProgress(
                            state = playbackState,
                            position = playerViewModel.positionMs,
                            onPlayPause = playerViewModel::togglePlayPause,
                            onPrevious = playerViewModel::skipToPrevious,
                            onNext = playerViewModel::skipToNext,
                            onOpen = {
                                navController.navigate(AudioooRoutes.NOW_PLAYING) {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    AudioooBottomNavigation(
                        currentRoute = currentRoute,
                        onDestinationSelected = navController::navigateToTab,
                    )
                }
            }
        },
    ) { innerPadding ->
        AudioooNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/**
 * Collects the playback tick inside the mini player only. Reading the position in
 * [AudioooApp] would recompose the Scaffold and the whole nav host twice a second.
 */
@Composable
private fun MiniPlayerWithProgress(
    state: PlaybackUiState,
    position: StateFlow<Long>,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpen: () -> Unit,
) {
    val positionMs by position.collectAsStateWithLifecycle()
    val progress = if (state.durationMs > 0L) {
        (positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    AudioooMiniPlayer(
        state = state,
        progress = progress,
        onPlayPause = onPlayPause,
        onPrevious = onPrevious,
        onNext = onNext,
        onOpen = onOpen,
    )
}
