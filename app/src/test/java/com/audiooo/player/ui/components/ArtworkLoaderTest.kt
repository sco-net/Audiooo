package com.audiooo.player.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.toArgb
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class ArtworkLoaderTest {

    @Test
    fun `decodes an embedded picture down to the requested size`() {
        val source = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        source.eraseColor(AndroidColor.rgb(90, 140, 110))
        val bytes = java.io.ByteArrayOutputStream().use { stream ->
            source.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.toByteArray()
        }

        val decoded = ArtworkLoader.decodeBounded(bytes, 128)

        assertNotNull(decoded)
        assertEquals(128, maxOf(decoded!!.width, decoded.height))
    }

    @Test
    fun `sample size halves until the image fits the target`() {
        assertEquals(1, ArtworkLoader.sampleSize(400, 400, 512))
        assertEquals(4, ArtworkLoader.sampleSize(1000, 800, 200))
        assertEquals(1, ArtworkLoader.sampleSize(0, 0, 128))
    }

    @Test
    fun `accent keeps saturation and brightness readable on black`() {
        val art = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        art.eraseColor(AndroidColor.rgb(20, 200, 90))

        val accent = sampleAccent(art)

        assertNotNull(accent)
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(accent!!.toArgb(), hsv)
        assertTrue(hsv[1] in 0.25f..0.6f)
        assertTrue(hsv[2] in 0.55f..0.9f)
    }

    @Test
    fun `pure black artwork yields no accent`() {
        val art = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        art.eraseColor(AndroidColor.BLACK)

        assertNull(sampleAccent(art))
    }
}
