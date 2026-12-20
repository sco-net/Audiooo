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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AlbumDetailUiState(
    val albumId: Long = 0L,
    val name: String = "",
    val artist: String = "",
    val tracks: List<Track> = emptyList(),
    val totalDurationMs: Long = 0L,
    val currentTrackId: Long? = null,
)

class AlbumDetailViewModel(
    private val repository: MusicRepository,
    private val playback: PlayerConnection,
    private val albumId: Long,
) : ViewModel() {

    val uiState: StateFlow<AlbumDetailUiState> = combine(
        repository.observeAlbumTracks(albumId),
        playback.state.map { it.mediaId }.distinctUntilChanged(),
    ) { tracks, currentTrackId ->
        AlbumDetailUiState(
            albumId = albumId,
            name = tracks.firstOrNull()?.album.orEmpty(),
            artist = tracks.firstOrNull()?.artist.orEmpty(),
            tracks = tracks,
            totalDurationMs = tracks.sumOf { it.durationMs },
            currentTrackId = currentTrackId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = AlbumDetailUiState(albumId = albumId),
    )

    fun playAll() = playback.playQueue(uiState.value.tracks, 0)

    fun play(track: Track) {
        val tracks = uiState.value.tracks
        playback.playQueue(tracks, tracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0))
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { repository.setFavorite(track.id, !track.isFavorite) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(albumId: Long) = viewModelFactory {
            initializer {
                val container = this.appContainer
                AlbumDetailViewModel(container.repository, container.playback, albumId)
            }
        }
    }
}
