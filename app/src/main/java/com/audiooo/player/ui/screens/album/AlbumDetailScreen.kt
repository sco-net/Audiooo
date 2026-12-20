package com.audiooo.player.ui.screens.album

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.data.model.Track
import com.audiooo.player.ui.components.AddToPlaylistHost
import com.audiooo.player.ui.components.AlbumArtwork
import com.audiooo.player.ui.components.AudioooDetailHero
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooPrimaryButton
import com.audiooo.player.ui.components.AudioooTopBar
import com.audiooo.player.ui.components.AudioooTrackRow
import com.audiooo.player.ui.theme.AudioooDimens
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.util.formatTotalDuration
import com.audiooo.player.ui.viewmodel.AlbumDetailUiState
import com.audiooo.player.ui.viewmodel.AlbumDetailViewModel

@Composable
fun AlbumDetailRoute(
    albumId: Long,
    onBack: () -> Unit,
    onOpenArtist: (String) -> Unit,
) {
    val viewModel: AlbumDetailViewModel = viewModel(
        factory = AlbumDetailViewModel.factory(albumId),
        key = "album-$albumId",
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var trackForPlaylist by remember { mutableStateOf<Track?>(null) }

    AlbumDetailScreen(
        state = state,
        onBack = onBack,
        onPlayAll = viewModel::playAll,
        onPlayTrack = viewModel::play,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToPlaylist = { trackForPlaylist = it },
        onOpenArtist = onOpenArtist,
    )

    AddToPlaylistHost(track = trackForPlaylist, onDismiss = { trackForPlaylist = null })
}

@Composable
fun AlbumDetailScreen(
    state: AlbumDetailUiState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onOpenArtist: (String) -> Unit,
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
                title = state.name.ifBlank { stringResource(R.string.album_unknown) },
                meta = pluralStringResource(
                    R.plurals.track_count,
                    state.tracks.size,
                    state.tracks.size,
                ) + " · " + formatTotalDuration(state.totalDurationMs),
                artwork = {
                    AlbumArtwork(
                        albumId = state.albumId,
                        modifier = Modifier.size(AudioooDimens.heroArtwork),
                        cornerRadius = 16.dp,
                        iconSize = 44.dp,
                    )
                },
                subtitle = {
                    Text(
                        text = state.artist.ifBlank { stringResource(R.string.artist_unknown) },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(enabled = state.artist.isNotBlank()) {
                            onOpenArtist(state.artist)
                        },
                    )
                },
                action = {
                    AudioooPrimaryButton(
                        text = stringResource(R.string.album_play_all),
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
                    icon = AudioooIcons.Album,
                    title = stringResource(R.string.albums_empty_title),
                    message = stringResource(R.string.albums_empty_body),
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
                    trackNumber = track.trackNumber.takeIf { it > 0 },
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
private fun AlbumDetailScreenPreview() {
    AudioooTheme {
        AlbumDetailScreen(
            state = AlbumDetailUiState(
                albumId = 1,
                name = "After Hours",
                artist = "Neon Coast",
                tracks = listOf(
                    Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000, trackNumber = 1),
                    Track(2, "Static Bloom", "Neon Coast", "After Hours", 1, 243_000, trackNumber = 2),
                ),
                totalDurationMs = 457_000,
                currentTrackId = 1,
            ),
            onBack = {},
            onPlayAll = {},
            onPlayTrack = {},
            onToggleFavorite = {},
            onAddToPlaylist = {},
            onOpenArtist = {},
        )
    }
}
