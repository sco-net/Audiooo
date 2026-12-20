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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MusicRepositoryTest {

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
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun favoriteStateIsStoredAndCleared() = runBlocking {
        database.trackDao().insertAll(listOf(track(id = 1), track(id = 2)))

        repository.setFavorite(trackId = 1, favorite = true)

        assertEquals(listOf(1L), repository.favorites.first().map { it.id })
        assertTrue(repository.tracks.first().first { it.id == 1L }.isFavorite)

        repository.setFavorite(trackId = 1, favorite = false)
        assertTrue(repository.favorites.first().isEmpty())
    }

    @Test
    fun playlistKeepsInsertionOrderAndIgnoresDuplicates() = runBlocking {
        database.trackDao().insertAll(listOf(track(id = 1), track(id = 2), track(id = 3)))
        val playlistId = repository.createPlaylist("Late Night")

        repository.addToPlaylist(playlistId, trackId = 3)
        repository.addToPlaylist(playlistId, trackId = 1)
        repository.addToPlaylist(playlistId, trackId = 3)

        assertEquals(listOf(3L, 1L), repository.observePlaylistTracks(playlistId).first().map { it.id })
        assertEquals(2, repository.observePlaylists().first().single().trackCount)
    }

    @Test
    fun removingFromPlaylistKeepsTheTrackInTheLibrary() = runBlocking {
        database.trackDao().insertAll(listOf(track(id = 1), track(id = 2)))
        val playlistId = repository.createPlaylist("Focus")
        repository.addToPlaylist(playlistId, trackId = 1)
        repository.addToPlaylist(playlistId, trackId = 2)

        repository.removeFromPlaylist(playlistId, trackId = 1)

        assertEquals(listOf(2L), repository.observePlaylistTracks(playlistId).first().map { it.id })
        assertEquals(2, repository.tracks.first().size)
    }

    @Test
    fun deletingPlaylistKeepsTracksAndRemovesPlaylist() = runBlocking {
        database.trackDao().insertAll(listOf(track(id = 1)))
        val playlistId = repository.createPlaylist("Weekend")
        repository.addToPlaylist(playlistId, trackId = 1)

        repository.deletePlaylist(playlistId)

        assertTrue(repository.observePlaylists().first().isEmpty())
        assertTrue(repository.observePlaylistTracks(playlistId).first().isEmpty())
        assertEquals(1, repository.tracks.first().size)
    }

    @Test
    fun recentlyPlayedIsOrderedByLastPlayedTime() = runBlocking {
        database.trackDao().insertAll(listOf(track(id = 1), track(id = 2)))

        repository.markPlayed(trackId = 1, timestamp = 1_000L)
        repository.markPlayed(trackId = 2, timestamp = 2_000L)

        assertEquals(listOf(2L, 1L), repository.recentlyPlayed().first().map { it.id })
    }

    @Test
    fun unknownTrackHasNoFavoriteState() = runBlocking {
        assertNull(repository.observeTrack(id = 99).first())
    }

    private fun track(id: Long) = TrackEntity(
        id = id,
        title = "Track $id",
        artist = "Artist",
        album = "Album",
        albumId = 1,
        durationMs = 180_000,
        trackNumber = id.toInt(),
        year = 2024,
        dateAddedSec = 1_700_000_000,
    )
}
