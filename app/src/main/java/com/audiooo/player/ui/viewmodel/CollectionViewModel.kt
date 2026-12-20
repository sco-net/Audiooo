package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.data.model.Track
import com.audiooo.player.data.repository.MusicRepository
import com.audiooo.player.playback.PlayerConnection
import com.audiooo.player.ui.screens.collection.CollectionKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CollectionUiState(
    val kind: CollectionKind = CollectionKind.Favorites,
    val tracks: List<Track> = emptyList(),
    val currentTrackId: Long? = null,
)

/** Backs the Liked songs, Recently played and Downloads lists. */
class CollectionViewModel(
    kind: CollectionKind,
    private val repository: MusicRepository,
    private val playback: PlayerConnection,
) : ViewModel() {

    private val source: Flow<List<Track>> = when (kind) {
        CollectionKind.Favorites -> repository.favorites
        CollectionKind.Recent -> repository.recentlyPlayed(limit = RECENT_LIMIT)
        CollectionKind.Downloads -> repository.downloads
    }

    val uiState: StateFlow<CollectionUiState> = combine(
        source,
        playback.state.map { it.mediaId }.distinctUntilChanged(),
    ) { tracks, currentTrackId ->
        CollectionUiState(kind = kind, tracks = tracks, currentTrackId = currentTrackId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = CollectionUiState(kind = kind),
    )

    fun play(track: Track) {
        val queue = uiState.value.tracks
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playback.playQueue(queue.ifEmpty { listOf(track) }, index)
    }

    fun playAll() {
        val tracks = uiState.value.tracks
        if (tracks.isNotEmpty()) playback.playQueue(tracks, startIndex = 0)
    }

    fun shuffleAll() {
        val tracks = uiState.value.tracks
        if (tracks.isNotEmpty()) playback.playQueue(tracks.shuffled(), startIndex = 0, shuffle = true)
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { repository.setFavorite(track.id, !track.isFavorite) }
    }

    companion object {
        private const val RECENT_LIMIT = 200
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(kind: CollectionKind) = viewModelFactory {
            initializer {
                val container = this.appContainer
                CollectionViewModel(kind, container.repository, container.playback)
            }
        }
    }
}
