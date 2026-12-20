package com.audiooo.player.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {

    @Query("SELECT * FROM tracks ORDER BY title COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE isFavorite = 1 ORDER BY title COLLATE NOCASE ASC")
    fun observeFavorites(): Flow<List<TrackEntity>>

    @Query("SELECT COUNT(*) FROM tracks WHERE isFavorite = 1")
    fun observeFavoritesCount(): Flow<Int>

    @Query("SELECT * FROM tracks WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT :limit")
    fun observeRecentlyPlayed(limit: Int): Flow<List<TrackEntity>>

    @Query("SELECT COUNT(*) FROM tracks WHERE lastPlayedAt > 0")
    fun observeRecentlyPlayedCount(): Flow<Int>

    /** Tracks living in a Downloads folder, matched case-insensitively by SQLite LIKE. */
    @Query(
        "SELECT * FROM tracks WHERE relativePath LIKE 'Download%' " +
            "ORDER BY title COLLATE NOCASE ASC",
    )
    fun observeDownloads(): Flow<List<TrackEntity>>

    @Query("SELECT COUNT(*) FROM tracks WHERE relativePath LIKE 'Download%'")
    fun observeDownloadsCount(): Flow<Int>

    /** Album of the most recent play, with its total track count, for the Home card. */
    @Query(
        "SELECT t.albumId AS albumId, t.album AS name, t.artist AS artist, " +
            "(SELECT COUNT(*) FROM tracks x WHERE x.albumId = t.albumId) AS trackCount " +
            "FROM tracks t WHERE t.lastPlayedAt > 0 ORDER BY t.lastPlayedAt DESC LIMIT 1",
    )
    fun observeLastPlayedAlbum(): Flow<AlbumSummaryRow?>

    @Query("SELECT * FROM tracks WHERE id = :id")
    fun observeById(id: Long): Flow<TrackEntity?>

    @Query("SELECT COUNT(*) FROM tracks")
    fun observeCount(): Flow<Int>

    @Query(
        "SELECT albumId AS albumId, album AS name, MIN(artist) AS artist, COUNT(*) AS trackCount " +
            "FROM tracks GROUP BY albumId ORDER BY album COLLATE NOCASE ASC",
    )
    fun observeAlbums(): Flow<List<AlbumSummaryRow>>

    @Query(
        "SELECT albumId AS albumId, album AS name, MIN(artist) AS artist, COUNT(*) AS trackCount " +
            "FROM tracks WHERE artist = :artist GROUP BY albumId ORDER BY album COLLATE NOCASE ASC",
    )
    fun observeAlbumsByArtist(artist: String): Flow<List<AlbumSummaryRow>>

    @Query(
        "SELECT artist AS name, COUNT(*) AS trackCount, COUNT(DISTINCT albumId) AS albumCount, " +
            "MIN(albumId) AS coverAlbumId FROM tracks GROUP BY artist ORDER BY artist COLLATE NOCASE ASC",
    )
    fun observeArtists(): Flow<List<ArtistSummaryRow>>

    @Query(
        "SELECT * FROM tracks WHERE albumId = :albumId " +
            "ORDER BY CASE WHEN trackNumber > 0 THEN trackNumber ELSE 9999 END ASC, " +
            "title COLLATE NOCASE ASC",
    )
    fun observeAlbumTracks(albumId: Long): Flow<List<TrackEntity>>

    @Query(
        "SELECT * FROM tracks WHERE artist = :artist " +
            "ORDER BY album COLLATE NOCASE ASC, " +
            "CASE WHEN trackNumber > 0 THEN trackNumber ELSE 9999 END ASC, " +
            "title COLLATE NOCASE ASC",
    )
    fun observeArtistTracks(artist: String): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks")
    suspend fun getAllOnce(): List<TrackEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(tracks: List<TrackEntity>)

    @Query(
        "UPDATE tracks SET title = :title, artist = :artist, album = :album, albumId = :albumId, " +
            "durationMs = :durationMs, trackNumber = :trackNumber, year = :year, " +
            "dateAddedSec = :dateAddedSec WHERE id = :id",
    )
    suspend fun updateMediaFields(
        id: Long,
        title: String,
        artist: String,
        album: String,
        albumId: Long,
        durationMs: Long,
        trackNumber: Int,
        year: Int,
        dateAddedSec: Long,
    )

    @Query("DELETE FROM tracks WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("UPDATE tracks SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE tracks SET lastPlayedAt = :timestamp, playCount = playCount + 1 WHERE id = :id")
    suspend fun markPlayed(id: Long, timestamp: Long)
}
