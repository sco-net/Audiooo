package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Playlist
import com.audiooo.player.data.repository.MusicRepository
import com.audiooo.player.playback.PlayerConnection
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    /** Album of the most recent play, shown in the wide card. Null before the first play. */
    val lastPlayedAlbum: Album? = null,
    val favoritesCount: Int = 0,
    val recentlyPlayedCount: Int = 0,
    val downloadsCount: Int = 0,
    val trackCount: Int = 0,
    val playlists: List<Playlist> = emptyList(),
    val currentTrackId: Long? = null,
)

/** The four counts Home shows; grouped so the combine stays readable. */
private data class LibraryCounts(
    val total: Int,
    val favorites: Int,
    val recent: Int,
    val downloads: Int,
)

class HomeViewModel(
    private val repository: MusicRepository,
    private val playback: PlayerConnection,
) : ViewModel() {

    private val counts = combine(
        repository.trackCount,
        repository.favoritesCount,
        repository.recentlyPlayedCount,
        repository.downloadsCount,
    ) { total, favorites, recent, downloads ->
        LibraryCounts(total, favorites, recent, downloads)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        repository.lastPlayedAlbum,
        counts,
        repository.observePlaylists(),
        playback.state.map { it.mediaId }.distinctUntilChanged(),
    ) { album, counts, playlists, currentTrackId ->
        HomeUiState(
            lastPlayedAlbum = album,
            favoritesCount = counts.favorites,
            recentlyPlayedCount = counts.recent,
            downloadsCount = counts.downloads,
            trackCount = counts.total,
            playlists = playlists.take(PLAYLIST_LIMIT),
            currentTrackId = currentTrackId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = HomeUiState(),
    )

    fun playAlbum(albumId: Long) {
        viewModelScope.launch {
            val tracks = repository.observeAlbumTracks(albumId).first()
            if (tracks.isNotEmpty()) playback.playQueue(tracks, startIndex = 0)
        }
    }

    fun playPlaylist(playlistId: Long) {
        viewModelScope.launch {
            val tracks = repository.observePlaylistTracks(playlistId).first()
            if (tracks.isNotEmpty()) playback.playQueue(tracks, startIndex = 0)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    companion object {
        private const val PLAYLIST_LIMIT = 8
        private const val STOP_TIMEOUT_MS = 5_000L

        val Factory = viewModelFactory {
            initializer {
                val container = this.appContainer
                HomeViewModel(container.repository, container.playback)
            }
        }
    }
}
