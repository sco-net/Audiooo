package com.audiooo.player.data.model

/** An album derived from the local library, identified by its MediaStore album id. */
data class Album(
    val id: Long,
    val name: String,
    val artist: String,
    val trackCount: Int,
    val coverAlbumId: Long = id,
)
