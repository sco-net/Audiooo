package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.data.repository.MusicRepository
import com.audiooo.player.playback.PlaybackUiState
import com.audiooo.player.playback.PlayerConnection
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NowPlayingUiState(
    val playback: PlaybackUiState = PlaybackUiState(),
    val isFavorite: Boolean = false,
    val queueSize: Int = 0,
)

class NowPlayingViewModel(
    private val repository: MusicRepository,
    private val playback: PlayerConnection,
) : ViewModel() {

    val positionMs: StateFlow<Long> = playback.positionMs

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<NowPlayingUiState> = combine(playback.state, playback.queue) { state, queue ->
        state to queue.items.size
    }
        .flatMapLatest { (playbackState, queueSize) ->
            val favorite = playbackState.mediaId
                ?.let { repository.observeTrack(it).map { track -> track?.isFavorite == true } }
                ?: flowOf(false)
            favorite.map { isFavorite ->
                NowPlayingUiState(playbackState, isFavorite, queueSize)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = NowPlayingUiState(),
        )

    fun togglePlayPause() = playback.togglePlayPause()

    fun skipToNext() = playback.skipToNext()

    fun skipToPrevious() = playback.skipToPrevious()

    fun seekTo(positionMs: Long) = playback.seekTo(positionMs)

    fun toggleShuffle() = playback.toggleShuffle()

    fun cycleRepeatMode() = playback.cycleRepeatMode()

    fun toggleFavorite() {
        val mediaId = uiState.value.playback.mediaId ?: return
        val newValue = !uiState.value.isFavorite
        viewModelScope.launch { repository.setFavorite(mediaId, newValue) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        val Factory = viewModelFactory {
            initializer {
                val container = this.appContainer
                NowPlayingViewModel(container.repository, container.playback)
            }
        }
    }
}
