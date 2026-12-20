package com.audiooo.player.playback

import androidx.media3.common.Player

/** Everything the UI needs to know about the current playback session. */
data class PlaybackUiState(
    val mediaId: Long? = null,
    val title: String = "",
    val artist: String = "",
    val albumId: Long = 0L,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
) {
    val isActive: Boolean get() = mediaId != null
}
