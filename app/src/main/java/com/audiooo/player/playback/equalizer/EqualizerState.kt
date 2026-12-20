package com.audiooo.player.playback.equalizer

/** One adjustable equalizer band. Levels are in millibels, as Android defines them. */
data class EqualizerBand(
    val index: Int,
    val frequencyHz: Int,
    val levelMb: Int,
)

/**
 * Snapshot of the device equalizer. [available] is false when the platform
 * refuses to create the effects; the reason is then shown instead of controls.
 */
data class EqualizerState(
    val available: Boolean = false,
    val enabled: Boolean = false,
    val bands: List<EqualizerBand> = emptyList(),
    val levelRangeMb: IntRange = 0..0,
    val presets: List<String> = emptyList(),
    val currentPreset: Int = NO_PRESET,
    val bassBoostSupported: Boolean = false,
    val bassBoostStrength: Int = 0,
    val unavailableReason: String? = null,
) {
    companion object {
        const val NO_PRESET = -1
        const val MAX_BASS_STRENGTH = 1000
    }
}
