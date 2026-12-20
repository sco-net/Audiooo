package com.audiooo.player.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.audiooo.player.TestAudioooApplication
import com.audiooo.player.ui.theme.AudioooTheme
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders each tab to a PNG under app/build/screenshots so the layout can be
 * reviewed without a device or emulator.
 */
@RunWith(AndroidJUnit4::class)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = TestAudioooApplication::class,
)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AudioooScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun captureAllTabs() {
        composeRule.setContent { AudioooTheme { AudioooApp() } }
        capture("home")

        composeRule.onNodeWithTag("tab_library").performClick()
        capture("library")

        composeRule.onNodeWithTag("tab_playlists").performClick()
        capture("playlists")
    }

    private fun capture(name: String) {
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
