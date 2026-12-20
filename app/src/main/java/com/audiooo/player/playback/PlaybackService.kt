@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.audiooo.player.playback

import android.app.PendingIntent
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.audiooo.player.MainActivity
import com.audiooo.player.playback.equalizer.EqualizerController
import com.audiooo.player.playback.equalizer.EqualizerProtocol
import com.audiooo.player.playback.equalizer.EqualizerState
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

/**
 * Background playback host. Media3 owns the notification and the media session,
 * so playback continues when the app is in the background.
 *
 * The service also owns the device equalizer: the effects are bound to the
 * player's audio session and reached from the UI through session commands.
 */
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var equalizer: EqualizerController? = null

    override fun onCreate() {
        super.onCreate()

        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        val sessionId = audioManager.generateAudioSessionId()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
        player.setAudioSessionId(sessionId)

        val equalizerController = EqualizerController(sessionId).also { it.initialize() }
        equalizer = equalizerController

        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivity)
            .setCallback(EqualizerCallback(equalizerController))
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        equalizer?.release()
        equalizer = null
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    /** Routes equalizer commands from the app to the controller and echoes new state back. */
    private class EqualizerCallback(
        private val equalizer: EqualizerController,
    ) : MediaSession.Callback {

        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            val commands = MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
                .buildUpon()
                .addSessionCommands(
                    listOf(
                        SessionCommand(EqualizerProtocol.ACTION_GET_STATE, Bundle.EMPTY),
                        SessionCommand(EqualizerProtocol.ACTION_SET_ENABLED, Bundle.EMPTY),
                        SessionCommand(EqualizerProtocol.ACTION_SET_BAND, Bundle.EMPTY),
                        SessionCommand(EqualizerProtocol.ACTION_SET_PRESET, Bundle.EMPTY),
                        SessionCommand(EqualizerProtocol.ACTION_SET_BASS, Bundle.EMPTY),
                    ),
                )
                .build()
            // Only constructor available in Media3 1.11; superseded in newer versions.
            @Suppress("DEPRECATION")
            val builder = MediaSession.ConnectionResult.AcceptedResultBuilder(session)
            return builder
                .setAvailableSessionCommands(commands)
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            val state: EqualizerState = when (customCommand.customAction) {
                EqualizerProtocol.ACTION_GET_STATE -> equalizer.state
                EqualizerProtocol.ACTION_SET_ENABLED ->
                    equalizer.setEnabled(args.getBoolean(EqualizerProtocol.KEY_ENABLED))
                EqualizerProtocol.ACTION_SET_BAND -> equalizer.setBandLevel(
                    args.getInt(EqualizerProtocol.KEY_BAND_INDEX),
                    args.getInt(EqualizerProtocol.KEY_BAND_LEVEL),
                )
                EqualizerProtocol.ACTION_SET_PRESET ->
                    equalizer.setPreset(args.getInt(EqualizerProtocol.KEY_PRESET))
                EqualizerProtocol.ACTION_SET_BASS -> equalizer.setBassStrength(
                    args.getInt(EqualizerProtocol.KEY_BASS_STRENGTH),
                )
                else -> return Futures.immediateFuture(
                    SessionResult(SessionError.ERROR_NOT_SUPPORTED),
                )
            }
            val bundle = EqualizerProtocol.toBundle(state)
            session.connectedControllers.forEach { info ->
                session.sendCustomCommand(
                    info,
                    SessionCommand(EqualizerProtocol.ACTION_STATE_CHANGED, Bundle.EMPTY),
                    bundle,
                )
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS, bundle))
        }
    }
}
