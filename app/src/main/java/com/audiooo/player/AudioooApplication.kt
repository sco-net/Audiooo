package com.audiooo.player

import android.app.Application
import com.audiooo.player.di.AppContainer

open class AudioooApplication : Application() {

    lateinit var container: AppContainer
        private set

    /** Test applications disable this because no media session host exists there. */
    protected open val connectPlaybackOnStart: Boolean = true

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this).also { it.start(connectPlaybackOnStart) }
    }
}
