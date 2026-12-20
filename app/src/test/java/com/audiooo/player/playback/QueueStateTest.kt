package com.audiooo.player.playback

import com.audiooo.player.data.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class QueueStateTest {

    private val queue = QueueState(
        items = listOf(
            item(0, "A"),
            item(1, "B"),
            item(2, "C"),
            item(3, "D"),
            item(4, "E"),
        ),
        currentIndex = 2,
    )

    @Test
    fun movingAnItemBeforeTheCurrentTrackKeepsTheSameTrackCurrent() {
        val moved = queue.moved(from = 0, to = 4)

        assertEquals(listOf("B", "C", "D", "E", "A"), moved.items.map { it.title })
        assertEquals("C", moved.current?.title)
        assertEquals(1, moved.currentIndex)
        assertEquals(listOf(0, 1, 2, 3, 4), moved.items.map { it.index })
    }

    @Test
    fun movingAnItemAfterTheCurrentTrackKeepsTheSameTrackCurrent() {
        val moved = queue.moved(from = 4, to = 0)

        assertEquals(listOf("E", "A", "B", "C", "D"), moved.items.map { it.title })
        assertEquals("C", moved.current?.title)
        assertEquals(3, moved.currentIndex)
    }

    @Test
    fun movingTheCurrentTrackUpdatesTheCurrentIndex() {
        val moved = queue.moved(from = 2, to = 0)

        assertEquals(listOf("C", "A", "B", "D", "E"), moved.items.map { it.title })
        assertEquals("C", moved.current?.title)
        assertEquals(0, moved.currentIndex)
    }

    @Test
    fun movingWithinTheSameSideLeavesTheCurrentIndexAlone() {
        val moved = queue.moved(from = 3, to = 4)

        assertEquals(listOf("A", "B", "C", "E", "D"), moved.items.map { it.title })
        assertEquals(2, moved.currentIndex)
    }

    @Test
    fun invalidOrNoOpMovesAreIgnored() {
        assertEquals(queue, queue.moved(from = 2, to = 2))
        assertEquals(queue, queue.moved(from = -1, to = 3))
        assertEquals(queue, queue.moved(from = 1, to = 9))
    }

    @Test
    fun removingAnUpcomingTrackReindexesTheQueue() {
        val trimmed = queue.without(4)

        assertEquals(listOf("A", "B", "C", "D"), trimmed.items.map { it.title })
        assertEquals(2, trimmed.currentIndex)
        assertEquals(listOf(0, 1, 2, 3), trimmed.items.map { it.index })
    }

    @Test
    fun removingATrackBeforeTheCurrentOneShiftsTheIndex() {
        val trimmed = queue.without(0)

        assertEquals("C", trimmed.current?.title)
        assertEquals(1, trimmed.currentIndex)
    }

    @Test
    fun removingTheCurrentTrackClearsTheCurrentPointer() {
        val trimmed = queue.without(2)

        assertNull(trimmed.current)
        assertEquals(-1, trimmed.currentIndex)
        assertEquals(4, trimmed.items.size)
    }

    @Test
    fun clearingEmptiesTheQueue() {
        val cleared = queue.cleared()

        assertTrue(cleared.isEmpty)
        assertEquals(-1, cleared.currentIndex)
        assertTrue(cleared.upcoming.isEmpty())
    }

    @Test
    fun upcomingSkipsTheCurrentTrack() {
        assertEquals(listOf("D", "E"), queue.upcoming.map { it.title })
        assertEquals(queue.items, queue.copy(currentIndex = -1).upcoming)
    }

    @Test
    fun mediaItemMapsBackToQueueEntry() {
        val track = Track(
            id = 42,
            title = "Midnight Drive",
            artist = "Neon Coast",
            album = "After Hours",
            albumId = 7,
            durationMs = 214_000,
        )

        val item = track.toMediaItem().toQueueItem(index = 3)

        assertEquals(3, item.index)
        assertEquals(42L, item.trackId)
        assertEquals("Midnight Drive", item.title)
        assertEquals("Neon Coast", item.artist)
        assertEquals(7L, item.albumId)
        assertEquals(214_000L, item.durationMs)
    }

    private fun item(index: Int, title: String) = QueueItem(
        index = index,
        trackId = index.toLong(),
        title = title,
        artist = "Artist",
        albumId = 1,
        durationMs = 180_000,
    )
}
