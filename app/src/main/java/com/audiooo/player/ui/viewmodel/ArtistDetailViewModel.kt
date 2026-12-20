package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.data.model.Album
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

data class ArtistDetailUiState(
    val name: String = "",
    val albums: List<Album> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val currentTrackId: Long? = null,
)

class ArtistDetailViewModel(
    private val repository: MusicRepository,
    private val playback: PlayerConnection,
    private val artistName: String,
) : ViewModel() {

    val uiState: StateFlow<ArtistDetailUiState> = combine(
        repository.observeArtistTracks(artistName),
        repository.observeAlbumsByArtist(artistName),
        playback.state.map { it.mediaId }.distinctUntilChanged(),
    ) { tracks, albums, currentTrackId ->
        ArtistDetailUiState(
            name = artistName,
            albums = albums,
            tracks = tracks,
            currentTrackId = currentTrackId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = ArtistDetailUiState(name = artistName),
    )

    fun playAll() = playback.playQueue(uiState.value.tracks, 0)

    fun play(track: Track) {
        val tracks = uiState.value.tracks
        playback.playQueue(tracks, tracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0))
    }

    fun playAlbum(album: Album) {
        viewModelScope.launch {
            val tracks = uiState.value.tracks.filter { it.albumId == album.id }
            playback.playQueue(tracks, 0)
        }
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { repository.setFavorite(track.id, !track.isFavorite) }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(artistName: String) = viewModelFactory {
            initializer {
                val container = this.appContainer
                ArtistDetailViewModel(container.repository, container.playback, artistName)
            }
        }
    }
}
