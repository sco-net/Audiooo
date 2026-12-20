package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.playback.PlayerConnection
import com.audiooo.player.playback.QueueState
import kotlinx.coroutines.flow.StateFlow

class QueueViewModel(private val playback: PlayerConnection) : ViewModel() {

    val queue: StateFlow<QueueState> = playback.queue

    fun play(index: Int) = playback.playQueueItem(index)

    fun move(from: Int, to: Int) = playback.moveQueueItem(from, to)

    fun remove(index: Int) = playback.removeQueueItem(index)

    fun clear() = playback.clearQueue()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = this.appContainer
                QueueViewModel(container.playback)
            }
        }
    }
}
