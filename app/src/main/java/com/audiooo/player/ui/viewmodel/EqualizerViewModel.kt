package com.audiooo.player.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.audiooo.player.playback.PlayerConnection
import com.audiooo.player.playback.equalizer.EqualizerState
import kotlinx.coroutines.flow.StateFlow

class EqualizerViewModel(private val playback: PlayerConnection) : ViewModel() {

    val state: StateFlow<EqualizerState> = playback.equalizerState

    init {
        playback.requestEqualizerState()
    }

    fun refresh() = playback.requestEqualizerState()

    fun setEnabled(enabled: Boolean) = playback.setEqualizerEnabled(enabled)

    fun setBandLevel(band: Int, levelMb: Int) = playback.setEqualizerBandLevel(band, levelMb)

    fun setPreset(index: Int) = playback.setEqualizerPreset(index)

    fun setBassStrength(strength: Int) = playback.setEqualizerBassStrength(strength)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = this.appContainer
                EqualizerViewModel(container.playback)
            }
        }
    }
}
