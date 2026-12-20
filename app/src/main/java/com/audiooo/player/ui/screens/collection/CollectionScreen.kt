package com.audiooo.player.ui.screens.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.data.model.Track
import com.audiooo.player.ui.components.AddToPlaylistHost
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooPrimaryButton
import com.audiooo.player.ui.components.AudioooSecondaryButton
import com.audiooo.player.ui.components.AudioooTopBar
import com.audiooo.player.ui.components.AudioooTrackRow
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.viewmodel.CollectionUiState
import com.audiooo.player.ui.viewmodel.CollectionViewModel

@Composable
fun CollectionRoute(
    kind: CollectionKind,
    onBack: () -> Unit,
    viewModel: CollectionViewModel = viewModel(factory = CollectionViewModel.factory(kind)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var trackForPlaylist by remember { mutableStateOf<Track?>(null) }

    CollectionScreen(
        state = state,
        onBack = onBack,
        onPlay = viewModel::play,
        onPlayAll = viewModel::playAll,
        onShuffle = viewModel::shuffleAll,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToPlaylist = { trackForPlaylist = it },
    )

    AddToPlaylistHost(track = trackForPlaylist, onDismiss = { trackForPlaylist = null })
}

@Composable
fun CollectionScreen(
    state: CollectionUiState,
    onBack: () -> Unit,
    onPlay: (Track) -> Unit,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    val count = state.tracks.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AudioooSpacing.screenHorizontal,
            end = AudioooSpacing.screenHorizontal,
            top = AudioooSpacing.sm,
            bottom = AudioooSpacing.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xs),
    ) {
        item(key = "top-bar") {
            AudioooTopBar(
                title = stringResource(state.kind.titleRes),
                subtitle = pluralStringResource(R.plurals.song_count, count, count),
                onBack = onBack,
                backDescription = stringResource(R.string.action_back),
            )
        }

        if (count == 0) {
            item(key = "empty") {
                AudioooEmptyState(
                    icon = state.kind.icon,
                    title = stringResource(state.kind.titleRes),
                    message = stringResource(state.kind.emptyRes),
                )
            }
        } else {
            item(key = "actions") {
                Row(
                    modifier = Modifier.padding(
                        top = AudioooSpacing.md,
                        bottom = AudioooSpacing.md,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
                ) {
                    AudioooPrimaryButton(
                        text = stringResource(R.string.collection_play_all),
                        icon = AudioooIcons.Play,
                        onClick = onPlayAll,
                        fillWidth = false,
                        modifier = Modifier.weight(1f),
                    )
                    AudioooSecondaryButton(
                        text = stringResource(R.string.collection_shuffle),
                        icon = AudioooIcons.Shuffle,
                        onClick = onShuffle,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            items(state.tracks, key = { it.id }) { track ->
                AudioooTrackRow(
                    track = track,
                    onClick = { onPlay(track) },
                    onToggleFavorite = { onToggleFavorite(track) },
                    onAddToPlaylist = { onAddToPlaylist(track) },
                    isCurrent = track.id == state.currentTrackId,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 800)
@Composable
private fun CollectionScreenPreview() {
    AudioooTheme {
        CollectionScreen(
            state = CollectionUiState(
                kind = CollectionKind.Favorites,
                tracks = listOf(
                    Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000, isFavorite = true),
                    Track(2, "Paper Planes", "Lumen", "Slow Light", 2, 187_000, isFavorite = true),
                ),
                currentTrackId = 2L,
            ),
            onBack = {},
            onPlay = {},
            onPlayAll = {},
            onShuffle = {},
            onToggleFavorite = {},
            onAddToPlaylist = {},
        )
    }
}
