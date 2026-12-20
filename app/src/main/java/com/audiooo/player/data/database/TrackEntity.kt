package com.audiooo.player.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.audiooo.player.data.model.Track

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val trackNumber: Int,
    val year: Int,
    val dateAddedSec: Long,
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long = 0L,
    val playCount: Int = 0,
    /** Folder below shared storage, e.g. `Music/Albums/`. Empty when unknown. */
    @ColumnInfo(defaultValue = "") val relativePath: String = "",
)

fun TrackEntity.toTrack(): Track = Track(
    id = id,
    title = title,
    artist = artist,
    album = album,
    albumId = albumId,
    durationMs = durationMs,
    isFavorite = isFavorite,
    lastPlayedAt = lastPlayedAt,
    trackNumber = trackNumber,
    relativePath = relativePath,
)
