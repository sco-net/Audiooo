package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Artist
import com.audiooo.player.data.model.Track
import com.audiooo.player.data.repository.MusicRepository
import com.audiooo.player.playback.PlayerConnection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val songs: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val currentTrackId: Long? = null,
) {
    val hasQuery: Boolean get() = query.isNotBlank()

    val hasResults: Boolean
        get() = songs.isNotEmpty() || albums.isNotEmpty() || artists.isNotEmpty()
}

/** Filters the local library in memory; nothing leaves the device. */
class SearchViewModel(
    private val repository: MusicRepository,
    private val playback: PlayerConnection,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(
        repository.tracks,
        repository.observeAlbums(),
        repository.observeArtists(),
        query,
        playback.state.map { it.mediaId }.distinctUntilChanged(),
    ) { tracks, albums, artists, text, currentTrackId ->
        val needle = text.trim()
        SearchUiState(
            query = text,
            songs = if (needle.isEmpty()) {
                emptyList()
            } else {
                tracks.filter { it.matches(needle) }.take(SONG_LIMIT)
            },
            albums = if (needle.isEmpty()) {
                emptyList()
            } else {
                albums.filter { it.matches(needle) }.take(ALBUM_LIMIT)
            },
            artists = if (needle.isEmpty()) {
                emptyList()
            } else {
                artists.filter { it.name.contains(needle, ignoreCase = true) }.take(ARTIST_LIMIT)
            },
            currentTrackId = currentTrackId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun play(track: Track) {
        val queue = uiState.value.songs
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playback.playQueue(queue.ifEmpty { listOf(track) }, index)
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { repository.setFavorite(track.id, !track.isFavorite) }
    }

    private fun Track.matches(text: String): Boolean =
        title.contains(text, ignoreCase = true) ||
            artist.contains(text, ignoreCase = true) ||
            album.contains(text, ignoreCase = true)

    private fun Album.matches(text: String): Boolean =
        name.contains(text, ignoreCase = true) || artist.contains(text, ignoreCase = true)

    companion object {
        private const val SONG_LIMIT = 40
        private const val ALBUM_LIMIT = 6
        private const val ARTIST_LIMIT = 6
        private const val STOP_TIMEOUT_MS = 5_000L

        val Factory = viewModelFactory {
            initializer {
                val container = this.appContainer
                SearchViewModel(container.repository, container.playback)
            }
        }
    }
}
