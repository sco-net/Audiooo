package com.audiooo.player.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.audiooo.player.R
import com.audiooo.player.ui.theme.AudioooDimens

/**
 * Transport controls for the full-screen player: shuffle, previous,
 * play/pause, next and repeat. The play button is the visual anchor; shuffle
 * and repeat light up in the accent colour when active.
 */
@Composable
fun AudioooPlaybackControls(
    isPlaying: Boolean,
    hasNext: Boolean,
    hasPrevious: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        AudioooIconButton(
            icon = AudioooIcons.Shuffle,
            contentDescription = stringResource(R.string.action_shuffle),
            onClick = onToggleShuffle,
            tint = if (shuffleEnabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            iconSize = 20.dp,
        )
        AudioooIconButton(
            icon = AudioooIcons.Previous,
            contentDescription = stringResource(R.string.action_previous),
            onClick = onPrevious,
            enabled = hasPrevious,
            tint = MaterialTheme.colorScheme.onBackground,
            iconSize = AudioooDimens.transportIcon,
            modifier = Modifier.size(48.dp),
        )
        PlayPauseButton(isPlaying = isPlaying, onClick = onPlayPause)
        AudioooIconButton(
            icon = AudioooIcons.Next,
            contentDescription = stringResource(R.string.action_next),
            onClick = onNext,
            enabled = hasNext,
            tint = MaterialTheme.colorScheme.onBackground,
            iconSize = AudioooDimens.transportIcon,
            modifier = Modifier.size(48.dp),
        )
        AudioooIconButton(
            icon = if (repeatMode == Player.REPEAT_MODE_ONE) {
                AudioooIcons.RepeatOne
            } else {
                AudioooIcons.Repeat
            },
            contentDescription = stringResource(R.string.action_repeat),
            onClick = onCycleRepeat,
            tint = if (repeatMode != Player.REPEAT_MODE_OFF) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            iconSize = 20.dp,
        )
    }
}

@Composable
private fun PlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(120),
        label = "playButtonScale",
    )
    Box(
        modifier = Modifier
            .size(AudioooDimens.playButton)
            .scale(scale)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedPlayPauseIcon(
            isPlaying = isPlaying,
            tint = MaterialTheme.colorScheme.onPrimary,
            size = 26.dp,
        )
    }
}
