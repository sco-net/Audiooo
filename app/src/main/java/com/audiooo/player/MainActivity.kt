package com.audiooo.player

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.audiooo.player.ui.AudioooApp
import com.audiooo.player.ui.components.MediaPermissionGate
import com.audiooo.player.ui.theme.AudioooTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        setContent {
            AudioooTheme {
                MediaPermissionGate {
                    AudioooApp()
                }
            }
        }
    }
}
