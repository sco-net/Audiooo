package com.audiooo.player.playback.equalizer

/**
 * Owns the device audio effects for one audio session and exposes a single
 * immutable [EqualizerState]. Every platform call is guarded so a device that
 * refuses an effect degrades to "not available" instead of crashing.
 */
class EqualizerController(
    private val sessionId: Int,
    private val createEqualizer: (Int) -> EqualizerEffect? = { id ->
        runCatching { PlatformEqualizerEffect(id) }.getOrNull()
    },
    private val createBassBoost: (Int) -> BassBoostEffect? = { id ->
        runCatching { PlatformBassBoostEffect(id) }.getOrNull()
    },
) {

    private var equalizer: EqualizerEffect? = null
    private var bassBoost: BassBoostEffect? = null
    private var initialized = false

    private var _state = EqualizerState(unavailableReason = REASON_NOT_INITIALIZED)
    val state: EqualizerState get() = _state

    fun initialize(): EqualizerState {
        if (initialized) return _state
        initialized = true
        val effect = runCatching { createEqualizer(sessionId) }.getOrNull()
        if (effect == null) {
            _state = EqualizerState(available = false, unavailableReason = REASON_UNSUPPORTED)
            return _state
        }
        equalizer = effect
        bassBoost = runCatching { createBassBoost(sessionId) }.getOrNull()
        val range = runCatching { effect.levelRangeMb }.getOrDefault(0..0)
        _state = EqualizerState(
            available = true,
            enabled = runCatching { effect.enabled }.getOrDefault(false),
            bands = readBands(effect),
            levelRangeMb = range,
            presets = runCatching { effect.presetNames }.getOrDefault(emptyList()),
            currentPreset = runCatching { effect.currentPreset }
                .getOrDefault(EqualizerState.NO_PRESET),
            bassBoostSupported = bassBoost
                ?.let { boost -> runCatching { boost.strengthSupported }.getOrDefault(false) }
                ?: false,
            bassBoostStrength = bassBoost
                ?.let { boost -> runCatching { boost.strength }.getOrDefault(0) }
                ?: 0,
        )
        return _state
    }

    fun setEnabled(enabled: Boolean): EqualizerState {
        val effect = equalizer ?: return _state
        runCatching { effect.enabled = enabled }
        bassBoost?.takeIf { _state.bassBoostSupported }?.let { runCatching { it.enabled = enabled } }
        _state = _state.copy(enabled = enabled)
        return _state
    }

    fun setBandLevel(band: Int, levelMb: Int): EqualizerState {
        val effect = equalizer ?: return _state
        if (_state.bands.none { it.index == band }) return _state
        val level = levelMb.coerceInRange(_state.levelRangeMb)
        runCatching { effect.setBandLevel(band, level) }
        _state = _state.copy(
            bands = _state.bands.map { if (it.index == band) it.copy(levelMb = level) else it },
            currentPreset = EqualizerState.NO_PRESET,
        )
        return _state
    }

    fun setPreset(index: Int): EqualizerState {
        val effect = equalizer ?: return _state
        if (index !in _state.presets.indices) return _state
        runCatching { effect.usePreset(index) }
        _state = _state.copy(
            currentPreset = index,
            bands = readBands(effect),
        )
        return _state
    }

    fun setBassStrength(strength: Int): EqualizerState {
        val boost = bassBoost?.takeIf { _state.bassBoostSupported } ?: return _state
        val clamped = strength.coerceIn(0, EqualizerState.MAX_BASS_STRENGTH)
        runCatching { boost.strength = clamped }
        _state = _state.copy(bassBoostStrength = clamped)
        return _state
    }

    fun release() {
        runCatching { bassBoost?.release() }
        runCatching { equalizer?.release() }
        bassBoost = null
        equalizer = null
    }

    private fun readBands(effect: EqualizerEffect): List<EqualizerBand> {
        val count = runCatching { effect.bandCount }.getOrDefault(0)
        return (0 until count).mapNotNull { index ->
            runCatching {
                EqualizerBand(
                    index = index,
                    frequencyHz = effect.frequencyHz(index),
                    levelMb = effect.bandLevel(index),
                )
            }.getOrNull()
        }
    }

    private fun Int.coerceInRange(range: IntRange): Int =
        if (range.first == 0 && range.last == 0) this else coerceIn(range.first, range.last)

    private companion object {
        const val REASON_NOT_INITIALIZED = "Equalizer is starting"
        const val REASON_UNSUPPORTED = "This device does not expose a system equalizer"
    }
}
