package com.audiooo.player.ui.screens.queue

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.playback.QueueItem
import com.audiooo.player.playback.QueueState
import com.audiooo.player.ui.components.AlbumArtwork
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIconButton
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooSectionHeader
import com.audiooo.player.ui.components.AudioooTopBar
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.util.formatDuration
import com.audiooo.player.ui.viewmodel.QueueViewModel

private val QueueRowHeight = 60.dp

@Composable
fun QueueRoute(
    onBack: () -> Unit,
    viewModel: QueueViewModel = viewModel(factory = QueueViewModel.Factory),
) {
    val queue by viewModel.queue.collectAsStateWithLifecycle()
    var confirmClear by remember { mutableStateOf(false) }

    QueueScreen(
        queue = queue,
        onBack = onBack,
        onPlayItem = viewModel::play,
        onRemove = viewModel::remove,
        onMove = viewModel::move,
        onClearRequest = { confirmClear = true },
    )

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text(stringResource(R.string.queue_clear_confirm_title)) },
            text = { Text(stringResource(R.string.queue_clear_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clear()
                        confirmClear = false
                    },
                ) {
                    Text(
                        text = stringResource(R.string.queue_clear),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

@Composable
fun QueueScreen(
    queue: QueueState,
    onBack: () -> Unit,
    onPlayItem: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onMove: (Int, Int) -> Unit,
    onClearRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val baseIndex = (queue.currentIndex + 1).coerceAtLeast(0)
    val upcoming = queue.upcoming
    val drag = remember(upcoming) { QueueDragState(upcoming) }
    val rowHeightPx = with(LocalDensity.current) { QueueRowHeight.toPx() }

    Column(modifier = modifier.fillMaxSize()) {
        AudioooTopBar(
            onBack = onBack,
            backIcon = AudioooIcons.ChevronDown,
            backDescription = stringResource(R.string.action_close),
            title = stringResource(R.string.queue_title),
            subtitle = if (queue.isEmpty) {
                stringResource(R.string.queue_subtitle)
            } else {
                stringResource(R.string.queue_count, queue.items.size)
            },
            modifier = Modifier.padding(start = AudioooSpacing.xs, end = AudioooSpacing.sm),
            actions = {
                if (!queue.isEmpty) {
                    TextButton(onClick = onClearRequest) {
                        Text(
                            text = stringResource(R.string.queue_clear),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            },
        )

        if (queue.isEmpty) {
            Box(modifier = Modifier.padding(horizontal = AudioooSpacing.screenHorizontal)) {
                AudioooEmptyState(
                    icon = AudioooIcons.QueueMusic,
                    title = stringResource(R.string.queue_empty_title),
                    message = stringResource(R.string.queue_empty_body),
                )
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = AudioooSpacing.md,
                end = AudioooSpacing.md,
                top = AudioooSpacing.xs,
                bottom = AudioooSpacing.xxxl,
            ),
        ) {
            queue.current?.let { current ->
                item(key = "now-playing-label") {
                    AudioooSectionHeader(
                        title = stringResource(R.string.queue_now_playing),
                        modifier = Modifier.padding(
                            start = AudioooSpacing.xs,
                            top = AudioooSpacing.md,
                            bottom = AudioooSpacing.xs,
                        ),
                    )
                }
                item(key = "now-playing-row") {
                    QueueRow(
                        item = current,
                        isCurrent = true,
                        isDragging = false,
                        onPlay = {},
                        onRemove = null,
                        modifier = Modifier.height(QueueRowHeight),
                    )
                }
            }

            item(key = "up-next-label") {
                AudioooSectionHeader(
                    title = stringResource(R.string.queue_up_next),
                    modifier = Modifier.padding(
                        start = AudioooSpacing.xs,
                        top = AudioooSpacing.xxl,
                        bottom = AudioooSpacing.xs,
                    ),
                )
            }

            itemsIndexed(drag.items, key = { _, item -> "queue-${item.index}" }) { position, item ->
                val isDragging = drag.isDraggingPosition(position)
                QueueRow(
                    item = item,
                    isCurrent = false,
                    isDragging = isDragging,
                    onPlay = { onPlayItem(baseIndex + position) },
                    onRemove = { onRemove(baseIndex + position) },
                    modifier = Modifier
                        .height(QueueRowHeight)
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragging) drag.offsetY else 0f
                            shadowElevation = if (isDragging) 12f else 0f
                        }
                        .pointerInput(item.index) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { drag.start(item.index) },
                                onDrag = { change, amount ->
                                    change.consume()
                                    drag.drag(amount.y, rowHeightPx)
                                },
                                onDragEnd = {
                                    drag.end()?.let { (from, to) ->
                                        onMove(baseIndex + from, baseIndex + to)
                                    }
                                },
                                onDragCancel = { drag.cancel(upcoming) },
                            )
                        },
                )
            }
        }
    }
}

@Composable
private fun QueueRow(
    item: QueueItem,
    isCurrent: Boolean,
    isDragging: Boolean,
    onPlay: () -> Unit,
    onRemove: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(
                when {
                    isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    isDragging -> MaterialTheme.colorScheme.surfaceContainerHigh
                    else -> androidx.compose.ui.graphics.Color.Transparent
                },
            )
            .clickable(enabled = !isCurrent, onClick = onPlay)
            .padding(horizontal = AudioooSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.sm),
    ) {
        Box(
            modifier = Modifier.size(18.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Icon(
                imageVector = if (isCurrent) AudioooIcons.Play else AudioooIcons.DragHandle,
                contentDescription = stringResource(
                    if (isCurrent) R.string.queue_now_playing else R.string.queue_reorder,
                ),
                tint = if (isCurrent) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(16.dp),
            )
        }

        AlbumArtwork(
            albumId = item.albumId,
            trackId = item.trackId,
            modifier = Modifier.size(38.dp),
            cornerRadius = 10.dp,
            iconSize = 14.dp,
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = formatDuration(item.durationMs),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (onRemove != null) {
            AudioooIconButton(
                icon = AudioooIcons.Close,
                contentDescription = stringResource(R.string.queue_remove),
                onClick = onRemove,
                iconSize = 16.dp,
                modifier = Modifier.size(32.dp),
            )
        } else {
            Box(modifier = Modifier.size(8.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF080A09)
@Composable
private fun QueueScreenPreview() {
    AudioooTheme {
        QueueScreen(
            queue = QueueState(
                items = listOf(
                    QueueItem(0, 1, "Midnight Drive", "Neon Coast", 1, 214_000),
                    QueueItem(1, 2, "Paper Planes", "Lumen", 2, 187_000),
                    QueueItem(2, 3, "Static Bloom", "Neon Coast", 1, 243_000),
                ),
                currentIndex = 1,
            ),
            onBack = {},
            onPlayItem = {},
            onRemove = {},
            onMove = { _, _ -> },
            onClearRequest = {},
        )
    }
}
