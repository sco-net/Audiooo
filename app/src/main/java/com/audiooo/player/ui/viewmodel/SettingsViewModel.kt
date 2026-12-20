package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.data.repository.MusicRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val trackCount: Int = 0,
    val albumCount: Int = 0,
    val downloadsCount: Int = 0,
    val isScanning: Boolean = false,
)

class SettingsViewModel(private val repository: MusicRepository) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.trackCount,
        repository.observeAlbums().map { albums -> albums.size },
        repository.downloadsCount,
        repository.isScanning,
    ) { tracks, albums, downloads, scanning ->
        SettingsUiState(
            trackCount = tracks,
            albumCount = albums,
            downloadsCount = downloads,
            isScanning = scanning,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = SettingsUiState(),
    )

    fun rescan() {
        viewModelScope.launch { repository.refreshLibrary() }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        val Factory = viewModelFactory {
            initializer {
                SettingsViewModel(this.appContainer.repository)
            }
        }
    }
}
