package com.audiooo.player.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.core.graphics.scale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * A calm colour sampled from the current cover art, used for the ambient glow
 * behind the player artwork. Sampling happens on a 8x8 downscale of the cached
 * bitmap, so it costs almost nothing and stays entirely on device.
 */
@Composable
fun rememberArtworkAccent(albumId: Long?, trackId: Long?): Color? {
    val context = LocalContext.current
    val accent by produceState<Color?>(initialValue = null, albumId, trackId) {
        val bitmap = ArtworkLoader.load(context, trackId, albumId, SAMPLE_PX)
        value = bitmap?.let(::sampleAccent)
    }
    return accent
}

internal fun sampleAccent(bitmap: Bitmap): Color? {
    val small = bitmap.scale(8, 8)
    val pixels = IntArray(8 * 8)
    small.getPixels(pixels, 0, 8, 0, 0, 8, 8)
    if (small !== bitmap) small.recycle()

    var red = 0L
    var green = 0L
    var blue = 0L
    var counted = 0
    for (pixel in pixels) {
        val alpha = AndroidColor.alpha(pixel)
        if (alpha < 200) continue
        val r = AndroidColor.red(pixel)
        val g = AndroidColor.green(pixel)
        val b = AndroidColor.blue(pixel)
        val luminance = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
        if (luminance < 0.05f || luminance > 0.96f) continue
        red += r
        green += g
        blue += b
        counted++
    }
    if (counted == 0) return null

    val hsv = floatArrayOf(0f, 0f, 0f)
    AndroidColor.RGBToHSV(
        (red / counted).toInt(),
        (green / counted).toInt(),
        (blue / counted).toInt(),
        hsv,
    )
    // Keep the glow readable on black without turning into a second accent.
    hsv[1] = hsv[1].coerceIn(0.25f, 0.6f)
    hsv[2] = hsv[2].coerceIn(0.55f, 0.9f)
    return Color(AndroidColor.HSVToColor(hsv))
}

private const val SAMPLE_PX = 48
