package com.audiooo.player.data.model

/** An artist derived from the local library. */
data class Artist(
    val name: String,
    val trackCount: Int,
    val albumCount: Int,
    val coverAlbumId: Long,
)
