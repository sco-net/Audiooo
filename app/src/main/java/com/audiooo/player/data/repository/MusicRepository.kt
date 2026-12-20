package com.audiooo.player.data.repository

import androidx.room.withTransaction
import com.audiooo.player.data.database.AlbumSummaryRow
import com.audiooo.player.data.database.ArtistSummaryRow
import com.audiooo.player.data.database.AudioooDatabase
import com.audiooo.player.data.database.PlaylistDao
import com.audiooo.player.data.database.PlaylistEntity
import com.audiooo.player.data.database.PlaylistTrackEntity
import com.audiooo.player.data.database.TrackDao
import com.audiooo.player.data.database.TrackEntity
import com.audiooo.player.data.database.toTrack
import com.audiooo.player.data.library.MediaStoreScanner
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Artist
import com.audiooo.player.data.model.Playlist
import com.audiooo.player.data.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

/**
 * Single source of truth for the music library: MediaStore is the origin of the
 * audio files, Room caches their metadata plus user data (favourites, play
 * counts, playlists).
 */
class MusicRepository(
    private val database: AudioooDatabase,
    private val trackDao: TrackDao,
    private val playlistDao: PlaylistDao,
    private val scanner: MediaStoreScanner,
) {

    val tracks: Flow<List<Track>> =
        trackDao.observeAll().map { entities -> entities.map(TrackEntity::toTrack) }

    val favorites: Flow<List<Track>> =
        trackDao.observeFavorites().map { entities -> entities.map(TrackEntity::toTrack) }

    val favoritesCount: Flow<Int> = trackDao.observeFavoritesCount()

    val trackCount: Flow<Int> = trackDao.observeCount()

    /** Tracks stored in a Downloads folder, for the Downloads collection. */
    val downloads: Flow<List<Track>> =
        trackDao.observeDownloads().map { entities -> entities.map(TrackEntity::toTrack) }

    val downloadsCount: Flow<Int> = trackDao.observeDownloadsCount()

    val recentlyPlayedCount: Flow<Int> = trackDao.observeRecentlyPlayedCount()

    /** Album of the most recent play, or null before anything has been played. */
    val lastPlayedAlbum: Flow<Album?> =
        trackDao.observeLastPlayedAlbum().map { row -> row?.toAlbum() }

    private val _isScanning = MutableStateFlow(false)

    /** True while [refreshLibrary] is running, so screens can show progress. */
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    fun recentlyPlayed(limit: Int = RECENT_LIMIT): Flow<List<Track>> =
        trackDao.observeRecentlyPlayed(limit).map { entities -> entities.map(TrackEntity::toTrack) }

    fun observeTrack(id: Long): Flow<Track?> =
        trackDao.observeById(id).map { it?.toTrack() }

    /** Albums sorted alphabetically, grouped by MediaStore album id. */
    fun observeAlbums(): Flow<List<Album>> =
        trackDao.observeAlbums().map { rows -> rows.map { it.toAlbum() } }

    fun observeAlbumsByArtist(artist: String): Flow<List<Album>> =
        trackDao.observeAlbumsByArtist(artist).map { rows -> rows.map { it.toAlbum() } }

    /** Artists sorted alphabetically. */
    fun observeArtists(): Flow<List<Artist>> =
        trackDao.observeArtists().map { rows -> rows.map { it.toArtist() } }

    fun observeAlbumTracks(albumId: Long): Flow<List<Track>> =
        trackDao.observeAlbumTracks(albumId).map { entities -> entities.map(TrackEntity::toTrack) }

    fun observeArtistTracks(artist: String): Flow<List<Track>> =
        trackDao.observeArtistTracks(artist).map { entities -> entities.map(TrackEntity::toTrack) }

    fun observePlaylists(): Flow<List<Playlist>> =
        playlistDao.observeSummaries().map { rows ->
            rows.map { Playlist(id = it.id, name = it.name, trackCount = it.trackCount) }
        }

    fun observePlaylist(id: Long): Flow<PlaylistEntity?> = playlistDao.observePlaylist(id)

    fun observePlaylistTracks(id: Long): Flow<List<Track>> =
        playlistDao.observeTracks(id).map { entities -> entities.map(TrackEntity::toTrack) }

    fun hasLibraryPermission(): Boolean = scanner.hasPermission()

    /**
     * Syncs MediaStore into Room without losing user data: new files are
     * inserted, changed metadata is updated, deleted files are removed.
     * Returns the number of tracks found, or 0 when the permission is missing.
     */
    suspend fun refreshLibrary(): Int {
        if (!scanner.hasPermission()) return 0
        _isScanning.value = true
        try {
            return syncLibrary()
        } finally {
            _isScanning.value = false
        }
    }

    private suspend fun syncLibrary(): Int {
        val scanned = scanner.scan()
        database.withTransaction {
            val existing = trackDao.getAllOnce().associateBy { it.id }

            val newTracks = scanned.filter { it.id !in existing }
            if (newTracks.isNotEmpty()) trackDao.insertAll(newTracks)

            scanned.forEach { track ->
                val cached = existing[track.id] ?: return@forEach
                if (cached.hasSameMediaFields(track)) return@forEach
                trackDao.updateMediaFields(
                    id = track.id,
                    title = track.title,
                    artist = track.artist,
                    album = track.album,
                    albumId = track.albumId,
                    durationMs = track.durationMs,
                    trackNumber = track.trackNumber,
                    year = track.year,
                    dateAddedSec = track.dateAddedSec,
                )
            }

            val scannedIds = scanned.mapTo(HashSet()) { it.id }
            val removedIds = existing.keys.filterNot { it in scannedIds }
            if (removedIds.isNotEmpty()) trackDao.deleteByIds(removedIds)
        }
        return scanned.size
    }

    suspend fun setFavorite(trackId: Long, favorite: Boolean) =
        trackDao.setFavorite(trackId, favorite)

    suspend fun markPlayed(trackId: Long, timestamp: Long = System.currentTimeMillis()) =
        trackDao.markPlayed(trackId, timestamp)

    suspend fun createPlaylist(name: String): Long =
        playlistDao.insert(
            PlaylistEntity(
                name = name.trim(),
                createdAt = System.currentTimeMillis(),
            ),
        )

    suspend fun deletePlaylist(playlistId: Long) = playlistDao.delete(playlistId)

    /** Appends the track to the end of the playlist; duplicates are ignored. */
    suspend fun addToPlaylist(playlistId: Long, trackId: Long) {
        database.withTransaction {
            val nextPosition = playlistDao.maxPosition(playlistId) + 1
            playlistDao.insertTrack(
                PlaylistTrackEntity(
                    playlistId = playlistId,
                    trackId = trackId,
                    position = nextPosition,
                ),
            )
        }
    }

    suspend fun removeFromPlaylist(playlistId: Long, trackId: Long) =
        playlistDao.removeTrack(playlistId, trackId)

    private fun AlbumSummaryRow.toAlbum() = Album(
        id = albumId,
        name = name,
        artist = artist,
        trackCount = trackCount,
    )

    private fun ArtistSummaryRow.toArtist() = Artist(
        name = name,
        trackCount = trackCount,
        albumCount = albumCount,
        coverAlbumId = coverAlbumId,
    )

    private fun TrackEntity.hasSameMediaFields(other: TrackEntity): Boolean =
        title == other.title &&
            artist == other.artist &&
            album == other.album &&
            albumId == other.albumId &&
            durationMs == other.durationMs &&
            trackNumber == other.trackNumber &&
            year == other.year

    private companion object {
        const val RECENT_LIMIT = 20
    }
}
