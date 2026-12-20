package com.audiooo.player.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.audiooo.player.ui.theme.AudioooTheme
import java.io.File
import java.io.FileOutputStream

/** Renders [content] at the rule's screen size into build/screenshots. */
internal fun ComposeContentTestRule.captureScreen(
    name: String,
    content: @Composable () -> Unit,
) {
    setContent {
        AudioooTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                content()
            }
        }
    }
    val bitmap = onRoot().captureToImage().asAndroidBitmap()
    val dir = File("build/screenshots").apply { mkdirs() }
    FileOutputStream(File(dir, "$name.png")).use {
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
    }
}
