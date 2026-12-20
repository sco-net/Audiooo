package com.audiooo.player.ui.screens.artist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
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
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Track
import com.audiooo.player.ui.components.AddToPlaylistHost
import com.audiooo.player.ui.components.AlbumArtwork
import com.audiooo.player.ui.components.AudioooAlbumCard
import com.audiooo.player.ui.components.AudioooDetailHero
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooPrimaryButton
import com.audiooo.player.ui.components.AudioooSectionHeader
import com.audiooo.player.ui.components.AudioooTopBar
import com.audiooo.player.ui.components.AudioooTrackRow
import com.audiooo.player.ui.theme.AudioooDimens
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.viewmodel.ArtistDetailUiState
import com.audiooo.player.ui.viewmodel.ArtistDetailViewModel

@Composable
fun ArtistDetailRoute(
    artistName: String,
    onBack: () -> Unit,
    onOpenAlbum: (Long) -> Unit,
) {
    val viewModel: ArtistDetailViewModel = viewModel(
        factory = ArtistDetailViewModel.factory(artistName),
        key = "artist-$artistName",
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var trackForPlaylist by remember { mutableStateOf<Track?>(null) }

    ArtistDetailScreen(
        state = state,
        onBack = onBack,
        onPlayAll = viewModel::playAll,
        onPlayTrack = viewModel::play,
        onPlayAlbum = viewModel::playAlbum,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToPlaylist = { trackForPlaylist = it },
        onOpenAlbum = onOpenAlbum,
    )

    AddToPlaylistHost(track = trackForPlaylist, onDismiss = { trackForPlaylist = null })
}

@Composable
fun ArtistDetailScreen(
    state: ArtistDetailUiState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    onPlayAlbum: (Album) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onOpenAlbum: (Long) -> Unit,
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
                title = state.name.ifBlank { stringResource(R.string.artist_unknown) },
                meta = pluralStringResource(
                    R.plurals.album_count,
                    state.albums.size,
                    state.albums.size,
                ) + " · " + pluralStringResource(
                    R.plurals.track_count,
                    state.tracks.size,
                    state.tracks.size,
                ),
                artwork = {
                    AlbumArtwork(
                        albumId = state.albums.firstOrNull()?.coverAlbumId,
                        modifier = Modifier.size(AudioooDimens.artistHeroArtwork),
                        cornerRadius = AudioooDimens.artistHeroArtwork / 2,
                        iconSize = 36.dp,
                    )
                },
                action = {
                    AudioooPrimaryButton(
                        text = stringResource(R.string.artist_play_all),
                        icon = AudioooIcons.Play,
                        onClick = onPlayAll,
                        enabled = state.tracks.isNotEmpty(),
                        modifier = Modifier.padding(top = AudioooSpacing.sm),
                    )
                },
            )
        }

        if (state.albums.isNotEmpty()) {
            item(key = "albums-header") {
                AudioooSectionHeader(
                    title = stringResource(R.string.artist_albums),
                    modifier = Modifier.padding(
                        start = AudioooSpacing.screenHorizontal,
                        end = AudioooSpacing.screenHorizontal,
                        top = AudioooSpacing.xxl,
                    ),
                )
            }
            item(key = "albums-rail") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = AudioooSpacing.screenHorizontal),
                    horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
                ) {
                    items(state.albums, key = { it.id }) { album ->
                        AudioooAlbumCard(
                            album = album,
                            onClick = { onOpenAlbum(album.id) },
                            modifier = Modifier.width(140.dp),
                        )
                    }
                }
            }
        }

        item(key = "songs-header") {
            AudioooSectionHeader(
                title = stringResource(R.string.artist_songs),
                modifier = Modifier.padding(
                    start = AudioooSpacing.screenHorizontal,
                    end = AudioooSpacing.screenHorizontal,
                    top = AudioooSpacing.xxl,
                    bottom = AudioooSpacing.sm,
                ),
            )
        }

        if (state.tracks.isEmpty()) {
            item(key = "empty") {
                AudioooEmptyState(
                    icon = AudioooIcons.Person,
                    title = stringResource(R.string.artists_empty_title),
                    message = stringResource(R.string.artists_empty_body),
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
private fun ArtistDetailScreenPreview() {
    AudioooTheme {
        ArtistDetailScreen(
            state = ArtistDetailUiState(
                name = "Neon Coast",
                albums = listOf(
                    Album(1, "After Hours", "Neon Coast", 2),
                    Album(2, "Night Shift", "Neon Coast", 1),
                ),
                tracks = listOf(
                    Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000),
                    Track(2, "Static Bloom", "Neon Coast", "After Hours", 1, 243_000),
                ),
                currentTrackId = 2,
            ),
            onBack = {},
            onPlayAll = {},
            onPlayTrack = {},
            onPlayAlbum = {},
            onToggleFavorite = {},
            onAddToPlaylist = {},
            onOpenAlbum = {},
        )
    }
}
