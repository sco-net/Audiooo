package com.audiooo.player.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.data.model.Track
import com.audiooo.player.ui.viewmodel.PlaylistsViewModel

/** Renders the "add to playlist" dialog for [track], if one is selected. */
@Composable
fun AddToPlaylistHost(
    track: Track?,
    onDismiss: () -> Unit,
    viewModel: PlaylistsViewModel = viewModel(factory = PlaylistsViewModel.Factory),
) {
    if (track == null) return
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    AddToPlaylistDialog(
        trackTitle = track.title,
        playlists = playlists,
        onDismiss = onDismiss,
        onSelectPlaylist = { playlistId ->
            viewModel.addTrackToPlaylist(playlistId, track.id)
            onDismiss()
        },
        onCreatePlaylist = { name ->
            viewModel.createPlaylistAndAdd(name, track.id)
            onDismiss()
        },
    )
}
