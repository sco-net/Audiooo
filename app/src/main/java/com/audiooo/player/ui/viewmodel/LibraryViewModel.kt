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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibraryTab { SONGS, ALBUMS, ARTISTS }

data class LibraryUiState(
    val tab: LibraryTab = LibraryTab.SONGS,
    val tracks: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val query: String = "",
    val favoritesOnly: Boolean = false,
    val isRefreshing: Boolean = false,
    val currentTrackId: Long? = null,
    val totalCount: Int = 0,
) {
    val isLoading: Boolean get() = isRefreshing && totalCount == 0

    val isEmpty: Boolean
        get() = when (tab) {
            LibraryTab.SONGS -> tracks.isEmpty()
            LibraryTab.ALBUMS -> albums.isEmpty()
            LibraryTab.ARTISTS -> artists.isEmpty()
        }
}

private data class LibraryContent(
    val tracks: List<Track>,
    val albums: List<Album>,
    val artists: List<Artist>,
    val scanning: Boolean,
)

class LibraryViewModel(
    private val repository: MusicRepository,
    private val playback: PlayerConnection,
) : ViewModel() {

    private val tab = MutableStateFlow(LibraryTab.SONGS)
    private val query = MutableStateFlow("")
    private val favoritesOnly = MutableStateFlow(false)

    private val content = combine(
        repository.tracks,
        repository.observeAlbums(),
        repository.observeArtists(),
        repository.isScanning,
    ) { tracks, albums, artists, scanning -> LibraryContent(tracks, albums, artists, scanning) }

    val uiState: StateFlow<LibraryUiState> = combine(
        content,
        tab,
        query,
        favoritesOnly,
        playback.state.map { it.mediaId }.distinctUntilChanged(),
    ) { content, currentTab, searchQuery, favoritesFilter, currentTrackId ->
        val queryText = searchQuery.trim()
        val tracks = content.tracks
            .filter { !favoritesFilter || it.isFavorite }
            .filter { queryText.isBlank() || it.matches(queryText) }
        val albums = content.albums.filter { queryText.isBlank() || it.matches(queryText) }
        val artists = content.artists.filter { queryText.isBlank() || it.matches(queryText) }

        LibraryUiState(
            tab = currentTab,
            tracks = tracks,
            albums = albums,
            artists = artists,
            query = searchQuery,
            favoritesOnly = favoritesFilter,
            isRefreshing = content.scanning,
            currentTrackId = currentTrackId,
            totalCount = when (currentTab) {
                LibraryTab.SONGS -> tracks.size
                LibraryTab.ALBUMS -> albums.size
                LibraryTab.ARTISTS -> artists.size
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = LibraryUiState(),
    )

    fun selectTab(value: LibraryTab) {
        tab.value = value
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun toggleFavoritesFilter() {
        favoritesOnly.value = !favoritesOnly.value
    }

    fun refresh() {
        viewModelScope.launch { repository.refreshLibrary() }
    }

    fun play(track: Track) {
        val queue = uiState.value.tracks
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playback.playQueue(queue.ifEmpty { listOf(track) }, index)
    }

    fun playAlbum(album: Album) {
        viewModelScope.launch {
            val tracks = repository.observeAlbumTracks(album.id).first()
            playback.playQueue(tracks, 0)
        }
    }

    fun playArtist(artist: Artist) {
        viewModelScope.launch {
            val tracks = repository.observeArtistTracks(artist.name).first()
            playback.playQueue(tracks, 0)
        }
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

    private fun Artist.matches(text: String): Boolean = name.contains(text, ignoreCase = true)

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        val Factory = viewModelFactory {
            initializer {
                val container = this.appContainer
                LibraryViewModel(container.repository, container.playback)
            }
        }
    }
}
