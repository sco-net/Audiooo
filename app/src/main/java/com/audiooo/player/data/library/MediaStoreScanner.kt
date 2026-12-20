package com.audiooo.player.data.library

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.audiooo.player.data.database.TrackEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads audio metadata from [MediaStore]. Never touches the network. */
class MediaStoreScanner(private val context: Context) {

    fun hasPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
    }

    suspend fun scan(): List<TrackEntity> = withContext(Dispatchers.IO) {
        val hasRelativePath = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val projection = buildList {
            add(MediaStore.Audio.Media._ID)
            add(MediaStore.Audio.Media.TITLE)
            add(MediaStore.Audio.Media.ARTIST)
            add(MediaStore.Audio.Media.ALBUM)
            add(MediaStore.Audio.Media.ALBUM_ID)
            add(MediaStore.Audio.Media.DURATION)
            add(MediaStore.Audio.Media.TRACK)
            add(MediaStore.Audio.Media.YEAR)
            add(MediaStore.Audio.Media.DATE_ADDED)
            add(if (hasRelativePath) MediaStore.Audio.Media.RELATIVE_PATH else MediaStore.Audio.Media.DATA)
        }.toTypedArray()
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val tracks = mutableListOf<TrackEntity>()

        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC",
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val yearColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)
            val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val folderColumn = cursor.getColumnIndexOrThrow(
                if (hasRelativePath) {
                    MediaStore.Audio.Media.RELATIVE_PATH
                } else {
                    MediaStore.Audio.Media.DATA
                },
            )

            while (cursor.moveToNext()) {
                val duration = cursor.getLong(durationColumn)
                if (duration <= 0) continue
                val id = cursor.getLong(idColumn)
                tracks += TrackEntity(
                    id = id,
                    title = cursor.getString(titleColumn)?.clean() ?: "Unknown title",
                    artist = cursor.getString(artistColumn)?.clean() ?: UNKNOWN_ARTIST,
                    album = cursor.getString(albumColumn)?.clean() ?: UNKNOWN_ALBUM,
                    albumId = cursor.getLong(albumIdColumn),
                    durationMs = duration,
                    trackNumber = cursor.getInt(trackColumn),
                    year = cursor.getInt(yearColumn),
                    dateAddedSec = cursor.getLong(dateAddedColumn),
                    relativePath = folderOf(cursor.getString(folderColumn), hasRelativePath),
                )
            }
        }
        tracks
    }

    /** Album art lives in MediaStore; the URI is resolved lazily by the artwork loader. */
    fun albumArtUri(albumId: Long) = ContentUris.withAppendedId(ALBUM_ART_BASE_URI, albumId)

    private fun String.clean(): String =
        trim().takeIf { it.isNotEmpty() && it != MediaStore.UNKNOWN_STRING } ?: ""

    private companion object {
        const val UNKNOWN_ARTIST = "Unknown artist"
        const val UNKNOWN_ALBUM = "Unknown album"
        val ALBUM_ART_BASE_URI = "content://media/external/audio/albumart".toUri()
    }
}

private val VOLUME_PREFIX = Regex("^/?storage/emulated/\\d+/?")

/**
 * Normalises the folder MediaStore reports to a shared-storage relative folder
 * ending in a slash. API 29+ gives a relative folder directly; older versions
 * only expose the absolute path of the file, whose volume prefix is stripped.
 */
internal fun folderOf(value: String?, isRelative: Boolean): String {
    val raw = value?.trim().orEmpty()
    if (raw.isEmpty()) return ""
    val folder = if (isRelative) raw else raw.substringBeforeLast('/')
    val relative = VOLUME_PREFIX.replace(folder, "").trim('/')
    return if (relative.isEmpty()) "" else "$relative/"
}
