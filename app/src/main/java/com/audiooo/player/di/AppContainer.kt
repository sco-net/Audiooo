package com.audiooo.player.di

import android.content.Context
import com.audiooo.player.data.database.AudioooDatabase
import com.audiooo.player.data.library.MediaStoreScanner
import com.audiooo.player.data.repository.MusicRepository
import com.audiooo.player.playback.PlayerConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Manual dependency graph; small enough that a DI framework would be overhead. */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    internal val database = AudioooDatabase.create(appContext)

    val repository = MusicRepository(
        database = database,
        trackDao = database.trackDao(),
        playlistDao = database.playlistDao(),
        scanner = MediaStoreScanner(appContext),
    )

    val playback = PlayerConnection(appContext, repository, applicationScope)

    fun start(connectPlayback: Boolean = true) {
        if (connectPlayback) playback.connect()
        refreshLibrary()
    }

    fun refreshLibrary() {
        applicationScope.launch { repository.refreshLibrary() }
    }
}
