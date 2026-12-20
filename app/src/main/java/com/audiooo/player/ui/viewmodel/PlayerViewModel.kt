package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.playback.PlaybackUiState
import com.audiooo.player.playback.PlayerConnection
import com.audiooo.player.playback.QueueState
import kotlinx.coroutines.flow.StateFlow

/** Exposes the playback session to the app shell (mini player) and the queue screen. */
class PlayerViewModel(private val playback: PlayerConnection) : ViewModel() {

    val state: StateFlow<PlaybackUiState> = playback.state

    val positionMs: StateFlow<Long> = playback.positionMs

    val queue: StateFlow<QueueState> = playback.queue

    fun togglePlayPause() = playback.togglePlayPause()

    fun skipToNext() = playback.skipToNext()

    fun skipToPrevious() = playback.skipToPrevious()

    fun seekTo(positionMs: Long) = playback.seekTo(positionMs)

    fun toggleShuffle() = playback.toggleShuffle()

    fun cycleRepeatMode() = playback.cycleRepeatMode()

    fun playQueueItem(index: Int) = playback.playQueueItem(index)

    fun moveQueueItem(from: Int, to: Int) = playback.moveQueueItem(from, to)

    fun removeQueueItem(index: Int) = playback.removeQueueItem(index)

    fun clearQueue() = playback.clearQueue()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = this.appContainer
                PlayerViewModel(container.playback)
            }
        }
    }
}
