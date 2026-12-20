package com.audiooo.player.data.model

/** A playable audio file stored on the device. */
data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long = 0L,
    val trackNumber: Int = 0,
    /** Folder below shared storage, e.g. `Music/Albums/`. Empty when unknown. */
    val relativePath: String = "",
)
