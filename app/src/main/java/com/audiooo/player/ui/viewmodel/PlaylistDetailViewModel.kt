package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.data.model.Track
import com.audiooo.player.data.repository.MusicRepository
import com.audiooo.player.playback.PlayerConnection
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlaylistDetailUiState(
    val playlistId: Long = 0L,
    val name: String = "",
    val tracks: List<Track> = emptyList(),
    val currentTrackId: Long? = null,
)

class PlaylistDetailViewModel(
    private val playlistId: Long,
    private val repository: MusicRepository,
    private val playback: PlayerConnection,
) : ViewModel() {

    val uiState: StateFlow<PlaylistDetailUiState> = combine(
        repository.observePlaylist(playlistId),
        repository.observePlaylistTracks(playlistId),
        playback.state,
    ) { playlist, tracks, playbackState ->
        PlaylistDetailUiState(
            playlistId = playlistId,
            name = playlist?.name.orEmpty(),
            tracks = tracks,
            currentTrackId = playbackState.mediaId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = PlaylistDetailUiState(playlistId = playlistId),
    )

    fun playAll() {
        val tracks = uiState.value.tracks
        if (tracks.isNotEmpty()) playback.playQueue(tracks, startIndex = 0)
    }

    fun play(track: Track) {
        val queue = uiState.value.tracks
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playback.playQueue(queue.ifEmpty { listOf(track) }, index)
    }

    fun removeTrack(track: Track) {
        viewModelScope.launch { repository.removeFromPlaylist(playlistId, track.id) }
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { repository.setFavorite(track.id, !track.isFavorite) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(playlistId: Long) = viewModelFactory {
            initializer {
                val container = this.appContainer
                PlaylistDetailViewModel(playlistId, container.repository, container.playback)
            }
        }
    }
}
