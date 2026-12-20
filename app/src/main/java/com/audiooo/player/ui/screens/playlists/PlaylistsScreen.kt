package com.audiooo.player.ui.screens.playlists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.data.model.Playlist
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIconButton
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooPlaceholderArtwork
import com.audiooo.player.ui.components.AudioooScreenTitle
import com.audiooo.player.ui.components.AudioooSecondaryButton
import com.audiooo.player.ui.components.CreatePlaylistDialog
import com.audiooo.player.ui.components.trackCountLabel
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.viewmodel.PlaylistsViewModel

@Composable
fun PlaylistsRoute(
    onOpenPlaylist: (Long) -> Unit,
    viewModel: PlaylistsViewModel = viewModel(factory = PlaylistsViewModel.Factory),
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var playlistToDelete by remember { mutableStateOf<Playlist?>(null) }

    PlaylistsScreen(
        playlists = playlists,
        onOpenPlaylist = onOpenPlaylist,
        onCreatePlaylist = { showCreateDialog = true },
        onDeletePlaylist = { playlistToDelete = it },
    )

    if (showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name ->
                viewModel.createPlaylist(name)
                showCreateDialog = false
            },
        )
    }

    val pending = playlistToDelete
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text(stringResource(R.string.dialog_delete_playlist_title)) },
            text = { Text(stringResource(R.string.dialog_delete_playlist_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePlaylist(pending.id)
                        playlistToDelete = null
                    },
                ) {
                    Text(
                        text = stringResource(R.string.dialog_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistToDelete = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

@Composable
fun PlaylistsScreen(
    playlists: List<Playlist>,
    onOpenPlaylist: (Long) -> Unit,
    onCreatePlaylist: () -> Unit,
    onDeletePlaylist: (Playlist) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AudioooSpacing.screenHorizontal,
            end = AudioooSpacing.screenHorizontal,
            top = AudioooSpacing.xl,
            bottom = AudioooSpacing.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xs),
    ) {
        item(key = "header") {
            AudioooScreenTitle(
                title = stringResource(R.string.nav_playlists),
                subtitle = stringResource(R.string.playlists_subtitle),
                modifier = Modifier.padding(bottom = AudioooSpacing.md),
            )
        }
        item(key = "create") {
            AudioooSecondaryButton(
                text = stringResource(R.string.playlists_new),
                icon = AudioooIcons.Add,
                onClick = onCreatePlaylist,
                modifier = Modifier.padding(bottom = AudioooSpacing.sm),
            )
        }
        if (playlists.isEmpty()) {
            item(key = "empty") {
                AudioooEmptyState(
                    icon = AudioooIcons.Playlists,
                    title = stringResource(R.string.playlists_empty_title),
                    message = stringResource(R.string.playlists_empty_body),
                )
            }
        } else {
            items(playlists, key = { it.id }) { playlist ->
                PlaylistRow(
                    playlist = playlist,
                    onClick = { onOpenPlaylist(playlist.id) },
                    onDelete = { onDeletePlaylist(playlist) },
                )
            }
        }
    }
}

@Composable
private fun PlaylistRow(
    playlist: Playlist,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = AudioooSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
    ) {
        AudioooPlaceholderArtwork(
            seed = playlist.id,
            modifier = Modifier.size(52.dp),
            cornerRadius = 12.dp,
            iconSize = 20.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = trackCountLabel(playlist.trackCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box {
            AudioooIconButton(
                icon = AudioooIcons.MoreVert,
                contentDescription = stringResource(R.string.action_more_options),
                onClick = { menuExpanded = true },
                iconSize = 18.dp,
                modifier = Modifier.size(32.dp),
            )
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.medium,
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.playlists_delete),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = AudioooIcons.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF080A09)
@Composable
private fun PlaylistsScreenPreview() {
    AudioooTheme {
        PlaylistsScreen(
            playlists = listOf(
                Playlist(1, "Late Night", 12),
                Playlist(2, "Focus", 34),
                Playlist(3, "Weekend", 0),
            ),
            onOpenPlaylist = {},
            onCreatePlaylist = {},
            onDeletePlaylist = {},
        )
    }
}
