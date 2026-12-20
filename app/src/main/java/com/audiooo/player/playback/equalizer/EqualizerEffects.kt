package com.audiooo.player.playback.equalizer

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer

/**
 * Narrow view of the platform equalizer so the controller logic can be tested
 * without audio hardware.
 */
interface EqualizerEffect {
    val bandCount: Int
    val levelRangeMb: IntRange
    val presetNames: List<String>
    val currentPreset: Int
    var enabled: Boolean

    fun frequencyHz(band: Int): Int
    fun bandLevel(band: Int): Int
    fun setBandLevel(band: Int, levelMb: Int)
    fun usePreset(index: Int)
    fun release()
}

interface BassBoostEffect {
    val strengthSupported: Boolean
    var enabled: Boolean
    var strength: Int
    fun release()
}

/** Thin adapter over [Equalizer]; the constructor itself may throw on unsupported devices. */
internal class PlatformEqualizerEffect(sessionId: Int) : EqualizerEffect {

    private val effect = Equalizer(0, sessionId)

    override val bandCount: Int get() = effect.numberOfBands.toInt()

    override val levelRangeMb: IntRange
        get() = effect.bandLevelRange.let { range -> range[0].toInt()..range[1].toInt() }

    override val presetNames: List<String>
        get() = (0 until effect.numberOfPresets.toInt()).map { effect.getPresetName(it.toShort()) }

    override val currentPreset: Int get() = effect.currentPreset.toInt()

    override var enabled: Boolean
        get() = effect.enabled
        set(value) {
            effect.enabled = value
        }

    override fun frequencyHz(band: Int): Int = effect.getCenterFreq(band.toShort()) / 1_000

    override fun bandLevel(band: Int): Int = effect.getBandLevel(band.toShort()).toInt()

    override fun setBandLevel(band: Int, levelMb: Int) {
        effect.setBandLevel(band.toShort(), levelMb.toShort())
    }

    override fun usePreset(index: Int) {
        effect.usePreset(index.toShort())
    }

    override fun release() = effect.release()
}

/** Thin adapter over [BassBoost]; unsupported devices throw on construction. */
internal class PlatformBassBoostEffect(sessionId: Int) : BassBoostEffect {

    private val effect = BassBoost(0, sessionId)

    override val strengthSupported: Boolean get() = effect.strengthSupported

    override var enabled: Boolean
        get() = effect.enabled
        set(value) {
            effect.enabled = value
        }

    override var strength: Int
        get() = effect.roundedStrength.toInt()
        set(value) {
            effect.setStrength(value.coerceIn(0, EqualizerState.MAX_BASS_STRENGTH).toShort())
        }

    override fun release() = effect.release()
}
