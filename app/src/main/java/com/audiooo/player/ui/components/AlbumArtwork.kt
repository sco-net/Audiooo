package com.audiooo.player.ui.components

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.scale
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads cover art straight from the device: the MediaStore album art provider
 * first, then the picture embedded in the audio file itself. Results are kept
 * in a byte-bounded memory cache so scrolling stays smooth and nothing is
 * decoded twice. No image library and no network.
 */
object ArtworkLoader {

    private const val CACHE_BYTES = 24 * 1024 * 1024
    private const val MAX_MISSES = 256

    private val albumArtUri: Uri = "content://media/external/audio/albumart".toUri()

    private val cache = object : LruCache<String, Bitmap>(CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    /** Tracks that genuinely have no artwork, so the retriever is not hit again. */
    private val misses = ArrayDeque<String>()

    suspend fun load(
        context: Context,
        trackId: Long?,
        albumId: Long?,
        sizePx: Int,
    ): Bitmap? {
        val key = "${trackId ?: 0L}:${albumId ?: 0L}:$sizePx"
        cache.get(key)?.let { return it }
        synchronized(misses) { if (key in misses) return null }

        val bitmap = withContext(Dispatchers.IO) { read(context, trackId, albumId, sizePx) }
        if (bitmap != null) {
            cache.put(key, bitmap)
        } else {
            synchronized(misses) {
                misses.addLast(key)
                if (misses.size > MAX_MISSES) misses.removeFirst()
            }
        }
        return bitmap
    }

    private fun read(context: Context, trackId: Long?, albumId: Long?, sizePx: Int): Bitmap? =
        fromAlbumArt(context, albumId, sizePx) ?: fromEmbeddedPicture(context, trackId, sizePx)

    private fun fromAlbumArt(context: Context, albumId: Long?, sizePx: Int): Bitmap? {
        if (albumId == null || albumId <= 0L) return null
        return runCatching {
            val uri = ContentUris.withAppendedId(albumArtUri, albumId)
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                context.contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null)
            } else {
                context.contentResolver.openInputStream(uri)?.use(BitmapFactory::decodeStream)
            }
            bitmap?.scaledTo(sizePx)
        }.getOrNull()
    }

    private fun fromEmbeddedPicture(context: Context, trackId: Long?, sizePx: Int): Bitmap? {
        if (trackId == null || trackId <= 0L) return null
        val retriever = MediaMetadataRetriever()
        return try {
            val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, trackId)
            retriever.setDataSource(context, uri)
            val bytes = retriever.embeddedPicture ?: return null
            decodeBounded(bytes, sizePx)
        } catch (t: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    internal fun decodeBounded(bytes: ByteArray, sizePx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, sizePx)
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.scaledTo(sizePx)
    }

    internal fun sampleSize(width: Int, height: Int, target: Int): Int {
        if (width <= 0 || height <= 0 || target <= 0) return 1
        var sample = 1
        while (width / (sample * 2) >= target && height / (sample * 2) >= target) sample *= 2
        return sample
    }

    private fun Bitmap.scaledTo(sizePx: Int): Bitmap {
        val longest = maxOf(width, height)
        if (sizePx <= 0 || longest <= sizePx) return this
        val scale = sizePx.toFloat() / longest
        return scale(
            (width * scale).toInt().coerceAtLeast(1),
            (height * scale).toInt().coerceAtLeast(1),
        )
    }
}

/**
 * Cover art for a track or an album. Falls back to a deterministic gradient
 * tile with a note glyph when the file carries no picture, so every row, card
 * and the player always show something composed.
 */
@Composable
fun AlbumArtwork(
    albumId: Long?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    iconSize: Dp = 20.dp,
    trackId: Long? = null,
) {
    val context = LocalContext.current
    // 0 until the tile is measured: decoding at a guessed size and then again at the
    // real one doubled the artwork work for every tile on first scroll.
    var targetPx by remember { mutableIntStateOf(0) }
    val seed = trackId ?: albumId ?: 0L
    val bitmap by produceState<Bitmap?>(initialValue = null, trackId, albumId, targetPx) {
        if (targetPx > 0) value = ArtworkLoader.load(context, trackId, albumId, targetPx)
    }

    Box(
        modifier = modifier
            .onSizeChanged { size -> targetPx = artworkBucket(size.width, size.height) }
            .clip(RoundedCornerShape(cornerRadius))
            .background(artworkBrush(seed)),
        contentAlignment = Alignment.Center,
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            DefaultArtwork(iconSize = iconSize)
        }
    }
}

/**
 * Placeholder artwork for content without embedded art (playlists, empty
 * albums). Uses the same deterministic gradient as [AlbumArtwork].
 */
@Composable
fun AudioooPlaceholderArtwork(
    seed: Long,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    icon: androidx.compose.ui.graphics.vector.ImageVector = AudioooIcons.Playlists,
    iconSize: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(artworkBrush(seed)),
        contentAlignment = Alignment.Center,
    ) {
        DefaultArtwork(icon = icon, iconSize = iconSize)
    }
}

/** Soft light falling from the top-left corner, drawn over the base gradient. */
@Composable
private fun DefaultArtwork(
    icon: androidx.compose.ui.graphics.vector.ImageVector = AudioooIcons.MusicNote,
    iconSize: Dp = 20.dp,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.055f), Color.Transparent),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Deterministic, very low-saturation gradient so artwork-less tracks still look
 * intentional. The hue stays in the green-grey range to sit next to the accent
 * without turning into decoration.
 */
private fun artworkBrush(seed: Long): Brush {
    val hue = ARTWORK_HUE_START + (((seed % 97) * 29) % ARTWORK_HUE_SPAN)
    return Brush.linearGradient(
        listOf(
            Color.hsl(hue.toFloat(), 0.13f, 0.15f),
            Color.hsl((hue + 12f), 0.16f, 0.08f),
            Color.hsl((hue + 22f), 0.18f, 0.05f),
        ),
    )
}

/** Decode at roughly the size the tile is drawn at, rounded to a few buckets. */
private fun artworkBucket(widthPx: Int, heightPx: Int): Int {
    val longest = maxOf(widthPx, heightPx)
    return when {
        longest <= 96 -> 96
        longest <= 192 -> 192
        longest <= 384 -> 384
        longest <= 768 -> 768
        else -> 1024
    }
}

private const val ARTWORK_HUE_START = 148L
private const val ARTWORK_HUE_SPAN = 34L
