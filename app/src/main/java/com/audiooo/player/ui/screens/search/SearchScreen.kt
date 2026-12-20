package com.audiooo.player.ui.screens.search

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Artist
import com.audiooo.player.data.model.Track
import com.audiooo.player.ui.components.AddToPlaylistHost
import com.audiooo.player.ui.components.AlbumArtwork
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIconButton
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooSearchBar
import com.audiooo.player.ui.components.AudioooSectionHeader
import com.audiooo.player.ui.components.AudioooTrackRow
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.viewmodel.SearchUiState
import com.audiooo.player.ui.viewmodel.SearchViewModel

@Composable
fun SearchRoute(
    onBack: () -> Unit,
    onOpenAlbum: (Long) -> Unit,
    onOpenArtist: (String) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var trackForPlaylist by remember { mutableStateOf<Track?>(null) }

    SearchScreen(
        state = state,
        onBack = onBack,
        onQueryChange = viewModel::onQueryChange,
        onPlay = viewModel::play,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToPlaylist = { trackForPlaylist = it },
        onOpenAlbum = onOpenAlbum,
        onOpenArtist = onOpenArtist,
    )

    AddToPlaylistHost(track = trackForPlaylist, onDismiss = { trackForPlaylist = null })
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onPlay: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onOpenAlbum: (Long) -> Unit,
    onOpenArtist: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AudioooSpacing.sm,
                    end = AudioooSpacing.screenHorizontal,
                    top = AudioooSpacing.sm,
                    bottom = AudioooSpacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.xs),
        ) {
            AudioooIconButton(
                icon = AudioooIcons.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                onClick = onBack,
                tint = MaterialTheme.colorScheme.onBackground,
            )
            AudioooSearchBar(
                value = state.query,
                onValueChange = onQueryChange,
                hint = stringResource(R.string.search_hint),
                clearDescription = stringResource(R.string.action_close),
                focusRequester = focusRequester,
                modifier = Modifier.weight(1f),
            )
        }

        when {
            !state.hasQuery -> SearchPrompt()
            !state.hasResults -> AudioooEmptyState(
                icon = AudioooIcons.Search,
                title = stringResource(R.string.library_no_results_title),
                message = stringResource(R.string.library_no_results_body),
                modifier = Modifier.padding(top = AudioooSpacing.xxl),
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = AudioooSpacing.screenHorizontal,
                    end = AudioooSpacing.screenHorizontal,
                    top = AudioooSpacing.sm,
                    bottom = AudioooSpacing.xxxl,
                ),
                verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xs),
            ) {
                if (state.songs.isNotEmpty()) {
                    item(key = "songs-title") {
                        AudioooSectionHeader(
                            title = stringResource(R.string.search_songs),
                            modifier = Modifier.padding(bottom = AudioooSpacing.xs),
                        )
                    }
                    items(state.songs, key = { "song-${it.id}" }) { track ->
                        AudioooTrackRow(
                            track = track,
                            onClick = { onPlay(track) },
                            onToggleFavorite = { onToggleFavorite(track) },
                            onAddToPlaylist = { onAddToPlaylist(track) },
                            isCurrent = track.id == state.currentTrackId,
                        )
                    }
                }
                if (state.albums.isNotEmpty()) {
                    item(key = "albums-title") {
                        AudioooSectionHeader(
                            title = stringResource(R.string.search_albums),
                            modifier = Modifier.padding(top = AudioooSpacing.md),
                        )
                    }
                    items(state.albums, key = { "album-${it.id}" }) { album ->
                        AlbumResultRow(album = album, onClick = { onOpenAlbum(album.id) })
                    }
                }
                if (state.artists.isNotEmpty()) {
                    item(key = "artists-title") {
                        AudioooSectionHeader(
                            title = stringResource(R.string.search_artists),
                            modifier = Modifier.padding(top = AudioooSpacing.md),
                        )
                    }
                    items(state.artists, key = { "artist-${it.name}" }) { artist ->
                        ArtistResultRow(artist = artist, onClick = { onOpenArtist(artist.name) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchPrompt() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = AudioooSpacing.screenHorizontal,
                end = AudioooSpacing.screenHorizontal,
                top = AudioooSpacing.xxxl,
            ),
        verticalArrangement = Arrangement.spacedBy(AudioooSpacing.sm),
    ) {
        Text(
            text = stringResource(R.string.search_prompt_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.search_prompt_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AlbumResultRow(
    album: Album,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = AudioooSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
    ) {
        AlbumArtwork(
            albumId = album.coverAlbumId,
            modifier = Modifier.size(44.dp),
            cornerRadius = 10.dp,
            iconSize = 18.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = album.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pluralStringResource(
                    R.plurals.song_count,
                    album.trackCount,
                    album.trackCount,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ArtistResultRow(
    artist: Artist,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = AudioooSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AudioooIcons.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = artist.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pluralStringResource(
                    R.plurals.album_count,
                    artist.albumCount,
                    artist.albumCount,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 800)
@Composable
private fun SearchScreenPreview() {
    AudioooTheme {
        SearchScreen(
            state = SearchUiState(
                query = "after",
                songs = listOf(
                    Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000),
                ),
                albums = listOf(Album(1, "After Hours", "Neon Coast", 11)),
                artists = listOf(Artist("Neon Coast", 22, 2, 1)),
            ),
            onBack = {},
            onQueryChange = {},
            onPlay = {},
            onToggleFavorite = {},
            onAddToPlaylist = {},
            onOpenAlbum = {},
            onOpenArtist = {},
        )
    }
}
