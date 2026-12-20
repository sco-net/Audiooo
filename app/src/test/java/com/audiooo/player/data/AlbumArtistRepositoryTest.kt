package com.audiooo.player.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.audiooo.player.data.database.AudioooDatabase
import com.audiooo.player.data.database.TrackEntity
import com.audiooo.player.data.library.MediaStoreScanner
import com.audiooo.player.data.repository.MusicRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AlbumArtistRepositoryTest {

    private lateinit var database: AudioooDatabase
    private lateinit var repository: MusicRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AudioooDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MusicRepository(
            database = database,
            trackDao = database.trackDao(),
            playlistDao = database.playlistDao(),
            scanner = MediaStoreScanner(context),
        )
        runBlocking { database.trackDao().insertAll(sampleTracks) }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun albumsAreGroupedByIdAndSortedAlphabetically() = runBlocking {
        val albums = repository.observeAlbums().first()

        assertEquals(listOf("After Hours", "Night Shift", "Slow Light"), albums.map { it.name })
        assertEquals(listOf(3, 1, 2), albums.map { it.trackCount })
        assertEquals(listOf(10L, 11L, 20L), albums.map { it.id })
        assertEquals("Neon Coast", albums.first().artist)
    }

    @Test
    fun albumTracksAreOrderedByTrackNumberWithUnknownLast() = runBlocking {
        val tracks = repository.observeAlbumTracks(albumId = 10).first()

        assertEquals(listOf("Opening", "Middle", "Untitled"), tracks.map { it.title })
        assertEquals(listOf(1, 2, 0), tracks.map { it.trackNumber })
    }

    @Test
    fun artistsAggregateAlbumAndTrackCounts() = runBlocking {
        val artists = repository.observeArtists().first()

        assertEquals(listOf("Lumen", "Neon Coast"), artists.map { it.name })
        val neon = artists.first { it.name == "Neon Coast" }
        assertEquals(2, neon.albumCount)
        assertEquals(4, neon.trackCount)
        assertEquals(10L, neon.coverAlbumId)

        val lumen = artists.first { it.name == "Lumen" }
        assertEquals(1, lumen.albumCount)
        assertEquals(2, lumen.trackCount)
    }

    @Test
    fun artistTracksAreGroupedByAlbumThenTrackNumber() = runBlocking {
        val tracks = repository.observeArtistTracks("Neon Coast").first()

        assertEquals(listOf("Opening", "Middle", "Untitled", "Late"), tracks.map { it.title })
    }

    @Test
    fun artistAlbumsAreFilteredAndSorted() = runBlocking {
        val albums = repository.observeAlbumsByArtist("Neon Coast").first()

        assertEquals(listOf("After Hours", "Night Shift"), albums.map { it.name })
    }

    @Test
    fun unknownArtistQueriesReturnNothing() = runBlocking {
        assertEquals(emptyList<String>(), repository.observeArtistTracks("Nobody").first().map { it.title })
        assertEquals(emptyList<Long>(), repository.observeAlbumTracks(999L).first().map { it.id })
    }

    private val sampleTracks = listOf(
        track(id = 1, title = "Opening", artist = "Neon Coast", album = "After Hours", albumId = 10, number = 1),
        track(id = 2, title = "Middle", artist = "Neon Coast", album = "After Hours", albumId = 10, number = 2),
        track(id = 3, title = "Untitled", artist = "Neon Coast", album = "After Hours", albumId = 10, number = 0),
        track(id = 4, title = "Late", artist = "Neon Coast", album = "Night Shift", albumId = 11, number = 1),
        track(id = 5, title = "Paper Planes", artist = "Lumen", album = "Slow Light", albumId = 20, number = 1),
        track(id = 6, title = "Slow Motion", artist = "Lumen", album = "Slow Light", albumId = 20, number = 2),
    )

    private fun track(
        id: Long,
        title: String,
        artist: String,
        album: String,
        albumId: Long,
        number: Int,
    ) = TrackEntity(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumId = albumId,
        durationMs = 180_000,
        trackNumber = number,
        year = 2024,
        dateAddedSec = 1_700_000_000,
    )
}
