package com.audiooo.player.playback

import com.audiooo.player.playback.equalizer.BassBoostEffect
import com.audiooo.player.playback.equalizer.EqualizerBand
import com.audiooo.player.playback.equalizer.EqualizerController
import com.audiooo.player.playback.equalizer.EqualizerEffect
import com.audiooo.player.playback.equalizer.EqualizerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EqualizerControllerTest {

    @Test
    fun deviceWithoutEffectsReportsUnavailableInsteadOfCrashing() {
        val controller = EqualizerController(
            sessionId = 1,
            createEqualizer = { null },
            createBassBoost = { null },
        )

        val state = controller.initialize()

        assertFalse(state.available)
        assertNotNull(state.unavailableReason)
        assertTrue(state.bands.isEmpty())
        // Commands on an unavailable equalizer are ignored, not thrown.
        assertEquals(state, controller.setEnabled(true))
        assertEquals(state, controller.setBandLevel(0, 300))
        assertEquals(state, controller.setPreset(0))
        assertEquals(state, controller.setBassStrength(500))
    }

    @Test
    fun enablingAndAdjustingBandsUpdatesTheState() {
        val effect = FakeEqualizerEffect()
        val controller = EqualizerController(1, { effect }, { null })
        controller.initialize()

        val enabled = controller.setEnabled(true)
        assertTrue(enabled.enabled)
        assertTrue(effect.enabled)

        val adjusted = controller.setBandLevel(band = 2, levelMb = 350)
        assertEquals(350, adjusted.bands.first { it.index == 2 }.levelMb)
        assertEquals(350, effect.levelOf(2))
        assertEquals(EqualizerState.NO_PRESET, adjusted.currentPreset)
    }

    @Test
    fun bandLevelsAreClampedToTheDeviceRange() {
        val effect = FakeEqualizerEffect(levelRangeMb = -1200..1200)
        val controller = EqualizerController(1, { effect }, { null })
        controller.initialize()

        val tooHigh = controller.setBandLevel(0, 9_000)
        val tooLow = controller.setBandLevel(1, -9_000)

        assertEquals(1200, tooHigh.bands.first { it.index == 0 }.levelMb)
        assertEquals(-1200, tooLow.bands.first { it.index == 1 }.levelMb)
    }

    @Test
    fun presetSelectionRereadsTheBandLevels() {
        val effect = FakeEqualizerEffect()
        val controller = EqualizerController(1, { effect }, { null })
        controller.initialize()

        val state = controller.setPreset(1)

        assertEquals(1, state.currentPreset)
        assertEquals(1, effect.currentPreset)
        assertEquals(listOf(400, 400, 400, 400, 400), state.bands.map { it.levelMb })
    }

    @Test
    fun unknownPresetIsIgnored() {
        val effect = FakeEqualizerEffect()
        val controller = EqualizerController(1, { effect }, { null })
        controller.initialize()

        val state = controller.setPreset(7)

        assertEquals(EqualizerState.NO_PRESET, state.currentPreset)
    }

    @Test
    fun bassBoostIsOnlyExposedWhenTheDeviceSupportsIt() {
        val supported = FakeBassBoostEffect(strengthSupported = true)
        val controller = EqualizerController(1, { FakeEqualizerEffect() }, { supported })
        val state = controller.initialize()

        assertTrue(state.bassBoostSupported)
        val adjusted = controller.setBassStrength(4_000)
        assertEquals(EqualizerState.MAX_BASS_STRENGTH, adjusted.bassBoostStrength)
        assertEquals(EqualizerState.MAX_BASS_STRENGTH, supported.strength)

        val unsupported = EqualizerController(
            1,
            { FakeEqualizerEffect() },
            { FakeBassBoostEffect(strengthSupported = false) },
        )
        val unsupportedState = unsupported.initialize()
        assertFalse(unsupportedState.bassBoostSupported)
        assertEquals(unsupportedState, unsupported.setBassStrength(500))
    }

    @Test
    fun enablingAlsoEnablesTheBassBoost() {
        val bass = FakeBassBoostEffect(strengthSupported = true)
        val controller = EqualizerController(1, { FakeEqualizerEffect() }, { bass })
        controller.initialize()

        controller.setEnabled(true)

        assertTrue(bass.enabled)
    }

    @Test
    fun releaseReleasesBothEffects() {
        val effect = FakeEqualizerEffect()
        val bass = FakeBassBoostEffect(strengthSupported = true)
        val controller = EqualizerController(1, { effect }, { bass })
        controller.initialize()

        controller.release()

        assertTrue(effect.released)
        assertTrue(bass.released)
    }

    @Test
    fun throwingEffectsFallBackToUnavailable() {
        val controller = EqualizerController(
            sessionId = 1,
            createEqualizer = { error("no equalizer on this device") },
            createBassBoost = { null },
        )
        val state = controller.initialize()
        assertFalse(state.available)
        assertNotNull(state.unavailableReason)
    }

    private class FakeEqualizerEffect(
        override val levelRangeMb: IntRange = -1500..1500,
    ) : EqualizerEffect {

        override val bandCount: Int = 5
        override val presetNames: List<String> = listOf("Normal", "Bass")
        override var currentPreset: Int = EqualizerState.NO_PRESET
        override var enabled: Boolean = false
        var released: Boolean = false
            private set

        private val levels = MutableList(bandCount) { 0 }

        fun levelOf(band: Int): Int = levels[band]

        override fun frequencyHz(band: Int): Int = 60 * (band + 1)

        override fun bandLevel(band: Int): Int = levels[band]

        override fun setBandLevel(band: Int, levelMb: Int) {
            levels[band] = levelMb
        }

        override fun usePreset(index: Int) {
            currentPreset = index
            levels.fill(400)
        }

        override fun release() {
            released = true
        }
    }

    private class FakeBassBoostEffect(
        override val strengthSupported: Boolean,
    ) : BassBoostEffect {

        override var enabled: Boolean = false
        override var strength: Int = 0
        var released: Boolean = false
            private set

        override fun release() {
            released = true
        }
    }
}
