package com.audiooo.player.playback

import com.audiooo.player.playback.QueueItem
import com.audiooo.player.ui.screens.queue.QueueDragState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QueueDragStateTest {

    private val rowHeight = 100f
    private val items = (0 until 4).map { index ->
        QueueItem(
            index = index,
            trackId = index.toLong(),
            title = "Track $index",
            artist = "Artist",
            albumId = 1,
            durationMs = 100_000,
        )
    }

    @Test
    fun draggingDownSwapsRowsOnceTheNextRowIsPassed() {
        val drag = QueueDragState(items)

        drag.start(queueIndex = 0)
        drag.drag(deltaY = 40f, rowHeightPx = rowHeight)
        assertEquals(listOf(0, 1, 2, 3), drag.items.map { it.index })

        drag.drag(deltaY = 30f, rowHeightPx = rowHeight)
        assertEquals(listOf(1, 0, 2, 3), drag.items.map { it.index })
        assertEquals(1, drag.draggingIndex)
    }

    @Test
    fun draggingUpMovesTheRowTowardsTheTop() {
        val drag = QueueDragState(items)

        drag.start(queueIndex = 3)
        drag.drag(deltaY = -110f, rowHeightPx = rowHeight)

        assertEquals(listOf(0, 1, 3, 2), drag.items.map { it.index })
        assertEquals(2, drag.draggingIndex)
    }

    @Test
    fun dragStopsAtTheListEdges() {
        val drag = QueueDragState(items)

        drag.start(queueIndex = 0)
        drag.drag(deltaY = -900f, rowHeightPx = rowHeight)
        assertEquals(0, drag.draggingIndex)

        drag.drag(deltaY = 5_000f, rowHeightPx = rowHeight)
        assertEquals(items.lastIndex, drag.draggingIndex)
    }

    @Test
    fun endReportsTheMoveAndClearsTheDrag() {
        val drag = QueueDragState(items)

        drag.start(queueIndex = 0)
        drag.drag(deltaY = 210f, rowHeightPx = rowHeight)
        val change = drag.end()

        assertEquals(0 to 2, change)
        assertFalse(drag.isDragging)
        assertEquals(-1, drag.draggingIndex)
        assertEquals(0f, drag.offsetY, 0.001f)
    }

    @Test
    fun endWithoutMovementReportsNothing() {
        val drag = QueueDragState(items)

        drag.start(queueIndex = 2)
        assertNull(drag.end())
        assertEquals(listOf(0, 1, 2, 3), drag.items.map { it.index })
    }

    @Test
    fun cancelRestoresTheOriginalOrder() {
        val drag = QueueDragState(items)

        drag.start(queueIndex = 0)
        drag.drag(deltaY = 240f, rowHeightPx = rowHeight)
        assertEquals(listOf(1, 2, 0, 3), drag.items.map { it.index })

        drag.cancel(items)
        assertEquals(listOf(0, 1, 2, 3), drag.items.map { it.index })
        assertFalse(drag.isDragging)
    }

    @Test
    fun startingOnAnUnknownEntryIsIgnored() {
        val drag = QueueDragState(items)

        drag.start(queueIndex = 99)

        assertFalse(drag.isDragging)
        assertEquals(listOf(0, 1, 2, 3), drag.items.map { it.index })
    }

    @Test
    fun dragWithoutStartDoesNothing() {
        val drag = QueueDragState(items)

        drag.drag(deltaY = 500f, rowHeightPx = rowHeight)

        assertTrue(drag.items.map { it.index } == listOf(0, 1, 2, 3))
    }
}
