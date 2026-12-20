package com.audiooo.player.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.audiooo.player.R
import com.audiooo.player.playback.PlaybackUiState
import com.audiooo.player.ui.theme.AudioooDimens
import com.audiooo.player.ui.theme.AudioooSpacing

/**
 * Playback bar above the bottom navigation: artwork, title, artist and the three
 * transport controls on a black surface. The progress line doubles as the
 * separation from the content above it, so no second divider is needed.
 */
@Composable
fun AudioooMiniPlayer(
    state: PlaybackUiState,
    progress: Float,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .clickable(onClick = onOpen),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(AudioooDimens.miniPlayerHeight)
                .padding(start = AudioooSpacing.lg, end = AudioooSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
        ) {
            AlbumArtwork(
                albumId = state.albumId,
                trackId = state.mediaId,
                modifier = Modifier.size(AudioooDimens.miniPlayerArtwork),
                cornerRadius = 8.dp,
                iconSize = 16.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AudioooIconButton(
                icon = AudioooIcons.Previous,
                contentDescription = stringResource(R.string.action_previous),
                onClick = onPrevious,
                enabled = state.hasPrevious,
                tint = MaterialTheme.colorScheme.onBackground,
                iconSize = 20.dp,
                modifier = Modifier.size(34.dp),
            )
            AudioooIconButton(
                icon = if (state.isPlaying) AudioooIcons.Pause else AudioooIcons.Play,
                contentDescription = stringResource(
                    if (state.isPlaying) R.string.action_pause else R.string.action_play,
                ),
                onClick = onPlayPause,
                tint = MaterialTheme.colorScheme.onBackground,
                iconSize = 26.dp,
                modifier = Modifier.size(42.dp),
            )
            AudioooIconButton(
                icon = AudioooIcons.Next,
                contentDescription = stringResource(R.string.action_next),
                onClick = onNext,
                enabled = state.hasNext,
                tint = MaterialTheme.colorScheme.onBackground,
                iconSize = 20.dp,
                modifier = Modifier.size(34.dp),
            )
        }
    }
}

/** Small play/pause icon that crossfades when the state changes. */
@Composable
fun AnimatedPlayPauseIcon(
    isPlaying: Boolean,
    tint: androidx.compose.ui.graphics.Color,
    size: androidx.compose.ui.unit.Dp,
) {
    AnimatedContent(
        targetState = isPlaying,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "playPauseIcon",
    ) { playing ->
        Icon(
            imageVector = if (playing) AudioooIcons.Pause else AudioooIcons.Play,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size),
        )
    }
}
