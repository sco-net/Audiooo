package com.audiooo.player.playback.equalizer

import android.os.Bundle

/** Actions and Bundle encoding for the equalizer commands exchanged over the media session. */
object EqualizerProtocol {

    const val ACTION_GET_STATE = "com.audiooo.player.equalizer.GET_STATE"
    const val ACTION_SET_ENABLED = "com.audiooo.player.equalizer.SET_ENABLED"
    const val ACTION_SET_BAND = "com.audiooo.player.equalizer.SET_BAND"
    const val ACTION_SET_PRESET = "com.audiooo.player.equalizer.SET_PRESET"
    const val ACTION_SET_BASS = "com.audiooo.player.equalizer.SET_BASS"
    const val ACTION_STATE_CHANGED = "com.audiooo.player.equalizer.STATE_CHANGED"

    const val KEY_ENABLED = "enabled"
    const val KEY_BAND_INDEX = "bandIndex"
    const val KEY_BAND_LEVEL = "bandLevel"
    const val KEY_PRESET = "preset"
    const val KEY_BASS_STRENGTH = "bassStrength"

    private const val KEY_AVAILABLE = "available"
    private const val KEY_LEVEL_MIN = "levelMin"
    private const val KEY_LEVEL_MAX = "levelMax"
    private const val KEY_BAND_COUNT = "bandCount"
    private const val KEY_BAND_FREQS = "bandFreqs"
    private const val KEY_BAND_LEVELS = "bandLevels"
    private const val KEY_PRESETS = "presets"
    private const val KEY_CURRENT_PRESET = "currentPreset"
    private const val KEY_BASS_SUPPORTED = "bassSupported"
    private const val KEY_BASS = "bass"
    private const val KEY_REASON = "reason"

    fun toBundle(state: EqualizerState): Bundle = Bundle().apply {
        putBoolean(KEY_AVAILABLE, state.available)
        putBoolean(KEY_ENABLED, state.enabled)
        putInt(KEY_LEVEL_MIN, state.levelRangeMb.first)
        putInt(KEY_LEVEL_MAX, state.levelRangeMb.last)
        putInt(KEY_BAND_COUNT, state.bands.size)
        putIntArray(KEY_BAND_FREQS, state.bands.map { it.frequencyHz }.toIntArray())
        putIntArray(KEY_BAND_LEVELS, state.bands.map { it.levelMb }.toIntArray())
        putStringArrayList(KEY_PRESETS, ArrayList(state.presets))
        putInt(KEY_CURRENT_PRESET, state.currentPreset)
        putBoolean(KEY_BASS_SUPPORTED, state.bassBoostSupported)
        putInt(KEY_BASS, state.bassBoostStrength)
        putString(KEY_REASON, state.unavailableReason)
    }

    fun fromBundle(bundle: Bundle): EqualizerState {
        val frequencies = bundle.getIntArray(KEY_BAND_FREQS) ?: IntArray(0)
        val levels = bundle.getIntArray(KEY_BAND_LEVELS) ?: IntArray(0)
        val bands = frequencies.indices.map { index ->
            EqualizerBand(
                index = index,
                frequencyHz = frequencies[index],
                levelMb = levels.getOrElse(index) { 0 },
            )
        }
        return EqualizerState(
            available = bundle.getBoolean(KEY_AVAILABLE, false),
            enabled = bundle.getBoolean(KEY_ENABLED, false),
            bands = bands,
            levelRangeMb = bundle.getInt(KEY_LEVEL_MIN, 0)..bundle.getInt(KEY_LEVEL_MAX, 0),
            presets = bundle.getStringArrayList(KEY_PRESETS).orEmpty(),
            currentPreset = bundle.getInt(KEY_CURRENT_PRESET, EqualizerState.NO_PRESET),
            bassBoostSupported = bundle.getBoolean(KEY_BASS_SUPPORTED, false),
            bassBoostStrength = bundle.getInt(KEY_BASS, 0),
            unavailableReason = bundle.getString(KEY_REASON),
        )
    }
}
