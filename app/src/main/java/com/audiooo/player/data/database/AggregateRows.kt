package com.audiooo.player.data.database

/** Projection for grouped album rows. */
data class AlbumSummaryRow(
    val albumId: Long,
    val name: String,
    val artist: String,
    val trackCount: Int,
)

/** Projection for grouped artist rows. */
data class ArtistSummaryRow(
    val name: String,
    val trackCount: Int,
    val albumCount: Int,
    val coverAlbumId: Long,
)
