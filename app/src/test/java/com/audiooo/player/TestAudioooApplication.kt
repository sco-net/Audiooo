package com.audiooo.player

/** Skips the media session connection: Robolectric cannot host the real service. */
class TestAudioooApplication : AudioooApplication() {
    override val connectPlaybackOnStart: Boolean = false
}
