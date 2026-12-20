package com.audiooo.player.ui.screens.queue

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.audiooo.player.playback.QueueItem
import kotlin.math.roundToInt

/**
 * Drag-to-reorder state for the queue. Row heights are fixed, so the target slot
 * is simply the drag distance divided by the row height. Kept out of the
 * composable so the index maths can be unit tested.
 */
internal class QueueDragState(initial: List<QueueItem>) {

    var items by mutableStateOf(initial)
        private set

    var draggingIndex by mutableIntStateOf(NO_DRAG)
        private set

    var startIndex by mutableIntStateOf(NO_DRAG)
        private set

    var offsetY by mutableFloatStateOf(0f)
        private set

    val isDragging: Boolean get() = draggingIndex != NO_DRAG

    fun isDraggingPosition(position: Int): Boolean = draggingIndex == position

    /** Begins a drag for the queue entry with [queueIndex] (its player index). */
    fun start(queueIndex: Int) {
        val position = items.indexOfFirst { it.index == queueIndex }
        if (position < 0) return
        startIndex = position
        draggingIndex = position
        offsetY = 0f
    }

    /** Moves the dragged row by [deltaY] pixels, swapping rows as it passes them. */
    fun drag(deltaY: Float, rowHeightPx: Float) {
        if (draggingIndex == NO_DRAG || rowHeightPx <= 0f) return
        offsetY += deltaY
        val steps = (offsetY / rowHeightPx).roundToInt()
        val target = (draggingIndex + steps).coerceIn(0, items.lastIndex)
        if (target != draggingIndex) {
            val moved = items.toMutableList().apply { add(target, removeAt(draggingIndex)) }
            offsetY -= (target - draggingIndex) * rowHeightPx
            draggingIndex = target
            items = moved
        }
    }

    /** Ends the drag and returns the from/to positions when the order changed. */
    fun end(): Pair<Int, Int>? {
        val change = if (startIndex != NO_DRAG && draggingIndex != NO_DRAG &&
            startIndex != draggingIndex
        ) {
            startIndex to draggingIndex
        } else {
            null
        }
        reset()
        return change
    }

    fun cancel(original: List<QueueItem>) {
        reset()
        items = original
    }

    private fun reset() {
        startIndex = NO_DRAG
        draggingIndex = NO_DRAG
        offsetY = 0f
    }

    companion object {
        const val NO_DRAG = -1
    }
}
