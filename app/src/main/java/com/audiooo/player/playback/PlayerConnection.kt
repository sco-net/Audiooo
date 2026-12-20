package com.audiooo.player.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import com.audiooo.player.data.model.Track
import com.audiooo.player.data.repository.MusicRepository
import com.audiooo.player.playback.equalizer.EqualizerProtocol
import com.audiooo.player.playback.equalizer.EqualizerState
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Thin layer between the UI and the playback service. It owns a
 * [MediaController] and republishes player events as flows.
 *
 * Position is published separately from [state] so screens that only care about
 * metadata are not recomposed on every playback tick.
 */
class PlayerConnection(
    private val context: Context,
    private val repository: MusicRepository,
    private val scope: CoroutineScope,
) {

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _queue = MutableStateFlow(QueueState())
    val queue: StateFlow<QueueState> = _queue.asStateFlow()

    private val _equalizerState = MutableStateFlow(
        EqualizerState(unavailableReason = "Equalizer is starting"),
    )
    val equalizerState: StateFlow<EqualizerState> = _equalizerState.asStateFlow()

    private var controller: MediaController? = null
    private var ticker: Job? = null
    private var lastMarkedTrackId: Long? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publish(player)
            if (events.containsAny(
                    Player.EVENT_TIMELINE_CHANGED,
                    Player.EVENT_MEDIA_ITEM_TRANSITION,
                )
            ) {
                publishQueue(player)
            }
        }
    }

    private val controllerListener = object : MediaController.Listener {
        override fun onCustomCommand(
            controller: MediaController,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            if (customCommand.customAction == EqualizerProtocol.ACTION_STATE_CHANGED) {
                _equalizerState.value = EqualizerProtocol.fromBundle(args)
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }

    fun connect() {
        if (controller != null) return
        // Fails gracefully where no media session host exists (previews, tests).
        runCatching {
            val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
            val future = MediaController.Builder(context, token)
                .setListener(controllerListener)
                .buildAsync()
            future.addListener(
                {
                    runCatching { future.get() }
                        .onSuccess { connected ->
                            controller = connected
                            connected.addListener(listener)
                            publish(connected)
                            publishQueue(connected)
                            startTicker()
                            requestEqualizerState()
                        }
                },
                ContextCompat.getMainExecutor(context),
            )
        }
    }

    /** Replaces the queue with [tracks] and starts at [startIndex]. */
    fun playQueue(tracks: List<Track>, startIndex: Int = 0, shuffle: Boolean = false) {
        val player = controller ?: return
        if (tracks.isEmpty()) return
        val items = tracks.map { it.toMediaItem() }
        val index = startIndex.coerceIn(0, items.lastIndex)
        player.shuffleModeEnabled = shuffle
        player.setMediaItems(items, index, 0L)
        player.prepare()
        player.play()
    }

    fun togglePlayPause() {
        val player = controller ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            player.play()
        }
    }

    fun skipToNext() {
        controller?.takeIf { it.hasNextMediaItem() }?.seekToNextMediaItem()
    }

    fun skipToPrevious() {
        val player = controller ?: return
        if (player.currentPosition > RESTART_THRESHOLD_MS) {
            player.seekTo(0L)
        } else if (player.hasPreviousMediaItem()) {
            player.seekToPreviousMediaItem()
        } else {
            player.seekTo(0L)
        }
    }

    fun seekTo(positionMs: Long) {
        val player = controller ?: return
        player.seekTo(positionMs.coerceAtLeast(0L))
        _positionMs.value = player.currentPosition.coerceAtLeast(0L)
    }

    fun toggleShuffle() {
        val player = controller ?: return
        player.shuffleModeEnabled = !player.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val player = controller ?: return
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    // ---- Queue ----

    fun moveQueueItem(from: Int, to: Int) {
        val player = controller ?: return
        if (from !in 0 until player.mediaItemCount) return
        if (to !in 0 until player.mediaItemCount) return
        player.moveMediaItem(from, to)
        _queue.value = _queue.value.moved(from, to)
    }

    fun removeQueueItem(index: Int) {
        val player = controller ?: return
        if (index !in 0 until player.mediaItemCount) return
        player.removeMediaItem(index)
        _queue.value = _queue.value.without(index)
    }

    fun clearQueue() {
        controller?.clearMediaItems()
        _queue.value = _queue.value.cleared()
    }

    fun playQueueItem(index: Int) {
        val player = controller ?: return
        if (index !in 0 until player.mediaItemCount) return
        player.seekTo(index, 0L)
        player.play()
    }

    // ---- Equalizer ----

    fun requestEqualizerState() = sendEqualizerCommand(EqualizerProtocol.ACTION_GET_STATE)

    fun setEqualizerEnabled(enabled: Boolean) = sendEqualizerCommand(
        EqualizerProtocol.ACTION_SET_ENABLED,
        Bundle().apply { putBoolean(EqualizerProtocol.KEY_ENABLED, enabled) },
    )

    fun setEqualizerBandLevel(band: Int, levelMb: Int) = sendEqualizerCommand(
        EqualizerProtocol.ACTION_SET_BAND,
        Bundle().apply {
            putInt(EqualizerProtocol.KEY_BAND_INDEX, band)
            putInt(EqualizerProtocol.KEY_BAND_LEVEL, levelMb)
        },
    )

    fun setEqualizerPreset(index: Int) = sendEqualizerCommand(
        EqualizerProtocol.ACTION_SET_PRESET,
        Bundle().apply { putInt(EqualizerProtocol.KEY_PRESET, index) },
    )

    fun setEqualizerBassStrength(strength: Int) = sendEqualizerCommand(
        EqualizerProtocol.ACTION_SET_BASS,
        Bundle().apply { putInt(EqualizerProtocol.KEY_BASS_STRENGTH, strength) },
    )

    private fun sendEqualizerCommand(action: String, args: Bundle = Bundle.EMPTY) {
        val player = controller ?: return
        runCatching {
            val future = player.sendCustomCommand(SessionCommand(action, Bundle.EMPTY), args)
            future.addListener(
                {
                    runCatching { future.get() }.getOrNull()?.let { result ->
                        _equalizerState.value = EqualizerProtocol.fromBundle(result.extras)
                    }
                },
                ContextCompat.getMainExecutor(context),
            )
        }
    }

    fun release() {
        ticker?.cancel()
        controller?.removeListener(listener)
        controller?.release()
        controller = null
        _state.value = PlaybackUiState()
        _positionMs.value = 0L
        _queue.value = QueueState()
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = scope.launch {
            while (isActive) {
                val player = controller
                if (player != null && player.isPlaying) {
                    _positionMs.value = player.currentPosition.coerceAtLeast(0L)
                }
                delay(POSITION_TICK_MS)
            }
        }
    }

    private fun publish(player: Player) {
        val item = player.currentMediaItem
        val trackId = item?.mediaId?.toLongOrNull()
        _state.value = PlaybackUiState(
            mediaId = trackId,
            title = item?.mediaMetadata?.title?.toString().orEmpty(),
            artist = item?.mediaMetadata?.artist?.toString().orEmpty(),
            albumId = item?.mediaMetadata?.extras?.getLong(EXTRA_ALBUM_ID) ?: 0L,
            isPlaying = player.isPlaying,
            isBuffering = player.playbackState == Player.STATE_BUFFERING,
            durationMs = player.durationOrZero(0L),
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode,
            hasNext = player.hasNextMediaItem(),
            hasPrevious = player.hasPreviousMediaItem(),
        )
        _positionMs.value = player.currentPosition.coerceAtLeast(0L)
        if (trackId != null && trackId != lastMarkedTrackId) {
            lastMarkedTrackId = trackId
            scope.launch { repository.markPlayed(trackId) }
        }
    }

    private fun publishQueue(player: Player) {
        val count = player.mediaItemCount
        val items = ArrayList<QueueItem>(count)
        for (index in 0 until count) {
            items += player.getMediaItemAt(index).toQueueItem(index)
        }
        _queue.value = QueueState(items = items, currentIndex = player.currentMediaItemIndex)
    }

    private fun Player.durationOrZero(fallback: Long): Long =
        duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: fallback

    private companion object {
        const val POSITION_TICK_MS = 500L
        const val RESTART_THRESHOLD_MS = 3_000L
    }
}
