package com.audiooo.player.ui.screens.playlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.data.model.Track
import com.audiooo.player.ui.components.AddToPlaylistHost
import com.audiooo.player.ui.components.AudioooDetailHero
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooPlaceholderArtwork
import com.audiooo.player.ui.components.AudioooPrimaryButton
import com.audiooo.player.ui.components.AudioooTopBar
import com.audiooo.player.ui.components.AudioooTrackRow
import com.audiooo.player.ui.components.trackCountLabel
import com.audiooo.player.ui.theme.AudioooDimens
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.viewmodel.PlaylistDetailUiState
import com.audiooo.player.ui.viewmodel.PlaylistDetailViewModel

@Composable
fun PlaylistDetailRoute(
    playlistId: Long,
    onBack: () -> Unit,
) {
    val viewModel: PlaylistDetailViewModel = viewModel(
        factory = PlaylistDetailViewModel.factory(playlistId),
        key = "playlist-$playlistId",
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var trackForPlaylist by remember { mutableStateOf<Track?>(null) }

    PlaylistDetailScreen(
        state = state,
        onBack = onBack,
        onPlayAll = viewModel::playAll,
        onPlayTrack = viewModel::play,
        onRemoveTrack = viewModel::removeTrack,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToPlaylist = { trackForPlaylist = it },
    )

    AddToPlaylistHost(track = trackForPlaylist, onDismiss = { trackForPlaylist = null })
}

@Composable
fun PlaylistDetailScreen(
    state: PlaylistDetailUiState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    onRemoveTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = AudioooSpacing.xxxl),
        verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xxs),
    ) {
        item(key = "top-bar") {
            AudioooTopBar(
                onBack = onBack,
                backDescription = stringResource(R.string.action_back),
                modifier = Modifier.padding(start = AudioooSpacing.xs, end = AudioooSpacing.sm),
            )
        }
        item(key = "hero") {
            AudioooDetailHero(
                title = state.name,
                meta = trackCountLabel(state.tracks.size),
                artwork = {
                    AudioooPlaceholderArtwork(
                        seed = state.playlistId,
                        modifier = Modifier.size(AudioooDimens.playlistHeroArtwork),
                        cornerRadius = 16.dp,
                        iconSize = 40.dp,
                    )
                },
                action = {
                    AudioooPrimaryButton(
                        text = stringResource(R.string.playlist_play_all),
                        icon = AudioooIcons.Play,
                        onClick = onPlayAll,
                        enabled = state.tracks.isNotEmpty(),
                        modifier = Modifier.padding(top = AudioooSpacing.sm),
                    )
                },
            )
        }
        item(key = "list-spacer") {
            Spacer(modifier = Modifier.height(AudioooSpacing.lg))
        }
        if (state.tracks.isEmpty()) {
            item(key = "empty") {
                AudioooEmptyState(
                    icon = AudioooIcons.PlaylistAdd,
                    title = stringResource(R.string.playlists_empty_title),
                    message = stringResource(R.string.playlist_empty_body),
                    modifier = Modifier.padding(horizontal = AudioooSpacing.screenHorizontal),
                )
            }
        } else {
            items(state.tracks, key = { it.id }) { track ->
                AudioooTrackRow(
                    track = track,
                    onClick = { onPlayTrack(track) },
                    onToggleFavorite = { onToggleFavorite(track) },
                    onAddToPlaylist = { onAddToPlaylist(track) },
                    isCurrent = track.id == state.currentTrackId,
                    onRemoveFromPlaylist = { onRemoveTrack(track) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AudioooSpacing.md),
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF080A09)
@Composable
private fun PlaylistDetailScreenPreview() {
    AudioooTheme {
        PlaylistDetailScreen(
            state = PlaylistDetailUiState(
                playlistId = 1,
                name = "Late Night",
                tracks = listOf(
                    Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000),
                    Track(2, "Paper Planes", "Lumen", "Slow Light", 2, 187_000),
                ),
                currentTrackId = 2,
            ),
            onBack = {},
            onPlayAll = {},
            onPlayTrack = {},
            onRemoveTrack = {},
            onToggleFavorite = {},
            onAddToPlaylist = {},
        )
    }
}
