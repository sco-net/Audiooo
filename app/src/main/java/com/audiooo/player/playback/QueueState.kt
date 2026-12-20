package com.audiooo.player.playback

import androidx.media3.common.MediaItem

/** One entry in the playback queue. */
data class QueueItem(
    val index: Int,
    val trackId: Long,
    val title: String,
    val artist: String,
    val albumId: Long,
    val durationMs: Long,
)

/**
 * Immutable snapshot of the player queue. The operations are pure so the queue
 * screen can reorder optimistically and the same maths is unit tested.
 */
data class QueueState(
    val items: List<QueueItem> = emptyList(),
    val currentIndex: Int = -1,
) {
    val isEmpty: Boolean get() = items.isEmpty()

    val current: QueueItem? get() = items.getOrNull(currentIndex)

    val upcoming: List<QueueItem>
        get() = if (currentIndex >= 0) items.drop(currentIndex + 1) else items

    fun withCurrent(index: Int): QueueState =
        copy(currentIndex = index.takeIf { it in items.indices } ?: -1)

    /** Moves [from] to [to], keeping the playing track as the current one. */
    fun moved(from: Int, to: Int): QueueState {
        if (from !in items.indices || to !in items.indices || from == to) return this
        val reordered = items.toMutableList().apply { add(to, removeAt(from)) }
        val newCurrent = when {
            currentIndex == from -> to
            from < currentIndex && to >= currentIndex -> currentIndex - 1
            from > currentIndex && to <= currentIndex -> currentIndex + 1
            else -> currentIndex
        }
        return copy(items = reordered.reindexed(), currentIndex = newCurrent)
    }

    fun without(index: Int): QueueState {
        if (index !in items.indices) return this
        val remaining = items.filterIndexed { i, _ -> i != index }
        val newCurrent = when {
            currentIndex == index -> -1
            index < currentIndex -> currentIndex - 1
            else -> currentIndex
        }
        return copy(items = remaining.reindexed(), currentIndex = newCurrent)
    }

    fun cleared(): QueueState = QueueState()

    private fun List<QueueItem>.reindexed(): List<QueueItem> =
        mapIndexed { index, item -> item.copy(index = index) }
}

/** Maps a Media3 item back into a queue entry for display. */
fun MediaItem.toQueueItem(index: Int): QueueItem = QueueItem(
    index = index,
    trackId = mediaId.toLongOrNull() ?: -1L,
    title = mediaMetadata.title?.toString().orEmpty(),
    artist = mediaMetadata.artist?.toString().orEmpty(),
    albumId = mediaMetadata.extras?.getLong(EXTRA_ALBUM_ID) ?: 0L,
    durationMs = mediaMetadata.extras?.getLong(EXTRA_DURATION_MS) ?: 0L,
)
