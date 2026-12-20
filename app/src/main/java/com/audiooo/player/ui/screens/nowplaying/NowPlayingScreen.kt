package com.audiooo.player.ui.screens.nowplaying

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import com.audiooo.player.R
import com.audiooo.player.playback.PlaybackUiState
import com.audiooo.player.ui.components.AlbumArtwork
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIconButton
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooPlaybackControls
import com.audiooo.player.ui.components.AudioooSlider
import com.audiooo.player.ui.components.rememberArtworkAccent
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.util.formatDuration
import com.audiooo.player.ui.viewmodel.NowPlayingUiState
import com.audiooo.player.ui.viewmodel.NowPlayingViewModel

@Composable
fun NowPlayingRoute(
    onBack: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    viewModel: NowPlayingViewModel = viewModel(factory = NowPlayingViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val positionMs by viewModel.positionMs.collectAsStateWithLifecycle()

    NowPlayingScreen(
        state = state,
        positionMs = { positionMs },
        onBack = onBack,
        onPlayPause = viewModel::togglePlayPause,
        onNext = viewModel::skipToNext,
        onPrevious = viewModel::skipToPrevious,
        onSeek = viewModel::seekTo,
        onToggleShuffle = viewModel::toggleShuffle,
        onCycleRepeat = viewModel::cycleRepeatMode,
        onToggleFavorite = viewModel::toggleFavorite,
        onOpenQueue = onOpenQueue,
        onOpenEqualizer = onOpenEqualizer,
    )
}

@Composable
fun NowPlayingScreen(
    state: NowPlayingUiState,
    positionMs: () -> Long,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playback = state.playback

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = AudioooSpacing.screenHorizontal,
                end = AudioooSpacing.screenHorizontal,
                bottom = AudioooSpacing.md,
            ),
    ) {
        PlayerHeader(onBack = onBack, onOpenQueue = onOpenQueue)

        if (!playback.isActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = AudioooSpacing.xxl),
                contentAlignment = Alignment.Center,
            ) {
                AudioooEmptyState(
                    icon = AudioooIcons.MusicNote,
                    title = stringResource(R.string.player_nothing_playing),
                    message = stringResource(R.string.player_nothing_playing_body),
                )
            }
            return@Column
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = AudioooSpacing.xs),
        ) {
            val availableForArtwork = (maxHeight - PLAYER_CONTROLS_HEIGHT).coerceAtLeast(140.dp)
            val artworkSide = min(maxWidth, availableForArtwork)

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
            ) {
                ArtworkBlock(
                    albumId = playback.albumId,
                    trackId = playback.mediaId,
                    side = artworkSide,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AudioooSpacing.xxl),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playback.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = playback.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = AudioooSpacing.xxs),
                        )
                    }
                    AudioooIconButton(
                        icon = if (state.isFavorite) {
                            AudioooIcons.Favorite
                        } else {
                            AudioooIcons.FavoriteBorder
                        },
                        contentDescription = stringResource(
                            if (state.isFavorite) {
                                R.string.menu_remove_favorite
                            } else {
                                R.string.menu_add_favorite
                            },
                        ),
                        onClick = onToggleFavorite,
                        tint = if (state.isFavorite) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        iconSize = 21.dp,
                    )
                }

                SeekBar(
                    positionMs = positionMs,
                    durationMs = playback.durationMs,
                    onSeek = onSeek,
                    modifier = Modifier.padding(top = AudioooSpacing.md),
                )

                AudioooPlaybackControls(
                    isPlaying = playback.isPlaying,
                    hasNext = playback.hasNext,
                    hasPrevious = playback.hasPrevious,
                    shuffleEnabled = playback.shuffleEnabled,
                    repeatMode = playback.repeatMode,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    modifier = Modifier.padding(top = AudioooSpacing.md),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AudioooSpacing.md),
                    horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.sm),
                ) {
                    PlayerPill(
                        icon = AudioooIcons.Equalizer,
                        label = stringResource(R.string.equalizer_title),
                        onClick = onOpenEqualizer,
                    )
                    if (state.queueSize > 0) {
                        PlayerPill(
                            icon = AudioooIcons.QueueMusic,
                            label = stringResource(R.string.queue_count, state.queueSize),
                            onClick = onOpenQueue,
                        )
                    }
                }
            }
        }
    }
}

/** Vertical space the title block, seek bar, transport and pills need below the artwork. */
private val PLAYER_CONTROLS_HEIGHT = 260.dp

@Composable
private fun PlayerHeader(
    onBack: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AudioooSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AudioooIconButton(
            icon = AudioooIcons.ChevronDown,
            contentDescription = stringResource(R.string.action_close),
            onClick = onBack,
            tint = MaterialTheme.colorScheme.onBackground,
            iconSize = 24.dp,
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.player_library_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AudioooIconButton(
            icon = AudioooIcons.QueueMusic,
            contentDescription = stringResource(R.string.queue_title),
            onClick = onOpenQueue,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            iconSize = 20.dp,
        )
    }
}

/**
 * Artwork with a soft glow sampled from the cover itself. The glow is the only
 * decoration on the screen: it keeps the black canvas from feeling flat without
 * competing with the type.
 */
@Composable
private fun ArtworkBlock(
    albumId: Long,
    trackId: Long?,
    side: Dp,
) {
    val accent = rememberArtworkAccent(albumId = albumId, trackId = trackId)
    val glow by animateColorAsState(
        targetValue = accent ?: MaterialTheme.colorScheme.primary,
        animationSpec = tween(600),
        label = "artworkGlow",
    )
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(side),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(side * 1.45f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            glow.copy(alpha = 0.26f),
                            glow.copy(alpha = 0.05f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        AlbumArtwork(
            albumId = albumId,
            trackId = trackId,
            modifier = Modifier
                .size(side)
                .border(1.dp, Color.White.copy(alpha = 0.06f), shape),
            cornerRadius = 20.dp,
            iconSize = 48.dp,
        )
    }
}

/** Quiet pill for the secondary player entry points. */
@Composable
private fun PlayerPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = AudioooSpacing.lg, vertical = AudioooSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.sm),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SeekBar(
    positionMs: () -> Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var dragPosition by remember { mutableStateOf<Long?>(null) }
    val shown = dragPosition ?: positionMs().coerceIn(0L, durationMs.coerceAtLeast(0L))

    Column(modifier = modifier) {
        AudioooSlider(
            value = shown.toFloat(),
            onValueChange = { dragPosition = it.toLong() },
            valueRange = 0f..durationMs.coerceAtLeast(1L).toFloat(),
            onValueChangeFinished = {
                dragPosition?.let(onSeek)
                dragPosition = null
            },
            enabled = durationMs > 0L,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatDuration(shown),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = formatDuration(durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun NowPlayingScreenPreview() {
    AudioooTheme {
        NowPlayingScreen(
            state = NowPlayingUiState(
                playback = PlaybackUiState(
                    mediaId = 1,
                    title = "Midnight Drive",
                    artist = "Neon Coast",
                    albumId = 1,
                    isPlaying = true,
                    durationMs = 214_000,
                    shuffleEnabled = true,
                    repeatMode = Player.REPEAT_MODE_ALL,
                    hasNext = true,
                    hasPrevious = true,
                ),
                isFavorite = true,
                queueSize = 12,
            ),
            positionMs = { 74_000 },
            onBack = {},
            onPlayPause = {},
            onNext = {},
            onPrevious = {},
            onSeek = {},
            onToggleShuffle = {},
            onCycleRepeat = {},
            onToggleFavorite = {},
            onOpenQueue = {},
            onOpenEqualizer = {},
        )
    }
}
