package com.audiooo.player.data.model

/** A user-created playlist with its track count. */
data class Playlist(
    val id: Long,
    val name: String,
    val trackCount: Int,
)
