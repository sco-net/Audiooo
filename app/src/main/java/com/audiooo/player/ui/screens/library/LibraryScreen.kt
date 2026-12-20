package com.audiooo.player.ui.screens.library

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Artist
import com.audiooo.player.data.model.Track
import com.audiooo.player.ui.components.AddToPlaylistHost
import com.audiooo.player.ui.components.AudioooAlbumCard
import com.audiooo.player.ui.components.AudioooArtistRow
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooFilterChip
import com.audiooo.player.ui.components.AudioooIconButton
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooScreenTitle
import com.audiooo.player.ui.components.AudioooSearchBar
import com.audiooo.player.ui.components.AudioooSegmentedTab
import com.audiooo.player.ui.components.AudioooSegmentedTabs
import com.audiooo.player.ui.components.AudioooTrackRow
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.viewmodel.LibraryTab
import com.audiooo.player.ui.viewmodel.LibraryUiState
import com.audiooo.player.ui.viewmodel.LibraryViewModel

@Composable
fun LibraryRoute(
    onOpenAlbum: (Long) -> Unit,
    onOpenArtist: (String) -> Unit,
    viewModel: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var trackForPlaylist by remember { mutableStateOf<Track?>(null) }

    LibraryScreen(
        state = state,
        onSelectTab = viewModel::selectTab,
        onQueryChange = viewModel::onQueryChange,
        onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
        onRefresh = viewModel::refresh,
        onPlay = viewModel::play,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToPlaylist = { trackForPlaylist = it },
        onOpenAlbum = onOpenAlbum,
        onOpenArtist = onOpenArtist,
    )

    AddToPlaylistHost(track = trackForPlaylist, onDismiss = { trackForPlaylist = null })
}

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onSelectTab: (LibraryTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onRefresh: () -> Unit,
    onPlay: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onOpenAlbum: (Long) -> Unit,
    onOpenArtist: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(
                start = AudioooSpacing.screenHorizontal,
                end = AudioooSpacing.screenHorizontal,
                top = AudioooSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(AudioooSpacing.lg),
        ) {
            AudioooScreenTitle(
                title = stringResource(R.string.nav_library),
                subtitle = stringResource(R.string.library_subtitle),
                trailing = {
                    AudioooIconButton(
                        icon = AudioooIcons.Refresh,
                        contentDescription = stringResource(R.string.library_refresh),
                        onClick = onRefresh,
                        enabled = !state.isRefreshing,
                        tint = if (state.isRefreshing) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                },
            )

            AudioooSearchBar(
                value = state.query,
                onValueChange = onQueryChange,
                hint = stringResource(R.string.library_search_hint),
                clearDescription = stringResource(R.string.action_close),
            )

            AudioooSegmentedTabs {
                LibraryTab.entries.forEach { tab ->
                    AudioooSegmentedTab(
                        label = tab.label(),
                        selected = state.tab == tab,
                        onClick = { onSelectTab(tab) },
                    )
                }
            }
        }

        when {
            state.isLoading -> LoadingState()
            state.tab == LibraryTab.SONGS -> SongsTab(
                state = state,
                onToggleFavoritesFilter = onToggleFavoritesFilter,
                onPlay = onPlay,
                onToggleFavorite = onToggleFavorite,
                onAddToPlaylist = onAddToPlaylist,
            )
            state.tab == LibraryTab.ALBUMS -> AlbumsTab(
                albums = state.albums,
                query = state.query,
                onOpenAlbum = onOpenAlbum,
            )
            else -> ArtistsTab(
                artists = state.artists,
                query = state.query,
                onOpenArtist = onOpenArtist,
            )
        }
    }
}

@Composable
private fun SongsTab(
    state: LibraryUiState,
    onToggleFavoritesFilter: () -> Unit,
    onPlay: (Track) -> Unit,
    onToggleFavorite: (Track) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(
                horizontal = AudioooSpacing.screenHorizontal,
                vertical = AudioooSpacing.md,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.sm),
        ) {
            AudioooFilterChip(
                label = stringResource(R.string.library_filter_all),
                selected = !state.favoritesOnly,
                onClick = { if (state.favoritesOnly) onToggleFavoritesFilter() },
            )
            AudioooFilterChip(
                label = stringResource(R.string.library_filter_favorites),
                selected = state.favoritesOnly,
                onClick = { if (!state.favoritesOnly) onToggleFavoritesFilter() },
            )
            Text(
                text = pluralStringResource(
                    R.plurals.track_count,
                    state.tracks.size,
                    state.tracks.size,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = AudioooSpacing.screenHorizontal,
                end = AudioooSpacing.screenHorizontal,
                bottom = AudioooSpacing.xxxl,
            ),
            verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xxs),
        ) {
            if (state.tracks.isEmpty()) {
                item {
                    AudioooEmptyState(
                        icon = when {
                            state.query.isNotBlank() -> AudioooIcons.Search
                            state.favoritesOnly -> AudioooIcons.FavoriteBorder
                            else -> AudioooIcons.Library
                        },
                        title = when {
                            state.query.isNotBlank() -> stringResource(R.string.library_no_results_title)
                            state.favoritesOnly -> stringResource(R.string.library_favorites_empty_title)
                            else -> stringResource(R.string.library_empty_title)
                        },
                        message = when {
                            state.query.isNotBlank() -> stringResource(R.string.library_no_results_body)
                            state.favoritesOnly -> stringResource(R.string.library_favorites_empty_body)
                            else -> stringResource(R.string.library_empty_body)
                        },
                    )
                }
            } else {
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
}

@Composable
private fun AlbumsTab(
    albums: List<Album>,
    query: String,
    onOpenAlbum: (Long) -> Unit,
) {
    if (albums.isEmpty()) {
        Box(
            modifier = Modifier.padding(
                horizontal = AudioooSpacing.screenHorizontal,
                vertical = AudioooSpacing.sm,
            ),
        ) {
            AudioooEmptyState(
                icon = AudioooIcons.Album,
                title = stringResource(R.string.albums_empty_title),
                message = if (query.isBlank()) {
                    stringResource(R.string.albums_empty_body)
                } else {
                    stringResource(R.string.library_no_results_body)
                },
            )
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AudioooSpacing.screenHorizontal,
            end = AudioooSpacing.screenHorizontal,
            top = AudioooSpacing.md,
            bottom = AudioooSpacing.xxxl,
        ),
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xl),
    ) {
        items(albums, key = { it.id }) { album ->
            AudioooAlbumCard(album = album, onClick = { onOpenAlbum(album.id) })
        }
    }
}

@Composable
private fun ArtistsTab(
    artists: List<Artist>,
    query: String,
    onOpenArtist: (String) -> Unit,
) {
    if (artists.isEmpty()) {
        Box(
            modifier = Modifier.padding(
                horizontal = AudioooSpacing.screenHorizontal,
                vertical = AudioooSpacing.sm,
            ),
        ) {
            AudioooEmptyState(
                icon = AudioooIcons.Person,
                title = stringResource(R.string.artists_empty_title),
                message = if (query.isBlank()) {
                    stringResource(R.string.artists_empty_body)
                } else {
                    stringResource(R.string.library_no_results_body)
                },
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AudioooSpacing.md,
            end = AudioooSpacing.md,
            top = AudioooSpacing.sm,
            bottom = AudioooSpacing.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xxs),
    ) {
        items(artists, key = { it.name }) { artist ->
            AudioooArtistRow(artist = artist, onClick = { onOpenArtist(artist.name) })
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = AudioooSpacing.xxxl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AudioooSpacing.lg),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.5.dp,
                trackColor = MaterialTheme.colorScheme.outline,
            )
            Text(
                text = stringResource(R.string.library_scanning),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LibraryTab.label(): String = when (this) {
    LibraryTab.SONGS -> stringResource(R.string.library_tab_songs)
    LibraryTab.ALBUMS -> stringResource(R.string.library_tab_albums)
    LibraryTab.ARTISTS -> stringResource(R.string.library_tab_artists)
}

@Preview(showBackground = true, backgroundColor = 0xFF080A09)
@Composable
private fun LibraryScreenPreview() {
    val tracks = listOf(
        Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000, isFavorite = true),
        Track(2, "Paper Planes", "Lumen", "Slow Light", 2, 187_000),
        Track(3, "Static Bloom", "Neon Coast", "After Hours", 1, 243_000),
    )
    AudioooTheme {
        LibraryScreen(
            state = LibraryUiState(tracks = tracks, totalCount = tracks.size, currentTrackId = 1),
            onSelectTab = {},
            onQueryChange = {},
            onToggleFavoritesFilter = {},
            onRefresh = {},
            onPlay = {},
            onToggleFavorite = {},
            onAddToPlaylist = {},
            onOpenAlbum = {},
            onOpenArtist = {},
        )
    }
}
