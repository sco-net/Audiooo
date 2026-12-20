package com.audiooo.player.playback

import android.content.ContentUris
import android.net.Uri
import androidx.core.net.toUri
import android.provider.MediaStore
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.audiooo.player.data.model.Track

const val EXTRA_ALBUM_ID = "com.audiooo.player.extra.ALBUM_ID"
const val EXTRA_TRACK_ID = "com.audiooo.player.extra.TRACK_ID"
const val EXTRA_DURATION_MS = "com.audiooo.player.extra.DURATION_MS"

private val AUDIO_CONTENT_URI: Uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
private val ALBUM_ART_CONTENT_URI: Uri = "content://media/external/audio/albumart".toUri()

/** Builds a Media3 item that points at the local file only. */
fun Track.toMediaItem(): MediaItem {
    val mediaMetadata = MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(artist)
        .setAlbumTitle(album)
        .setIsBrowsable(false)
        .setIsPlayable(true)
        .setExtras(
            Bundle().apply {
                putLong(EXTRA_ALBUM_ID, albumId)
                putLong(EXTRA_TRACK_ID, id)
                putLong(EXTRA_DURATION_MS, durationMs)
            },
        )
        .apply {
            if (albumId > 0L) {
                setArtworkUri(ContentUris.withAppendedId(ALBUM_ART_CONTENT_URI, albumId))
            }
        }
        .build()

    return MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(ContentUris.withAppendedId(AUDIO_CONTENT_URI, id))
        .setMediaMetadata(mediaMetadata)
        .build()
}
