package com.audiooo.player.ui.screens.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Playlist
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.screens.collection.CollectionKind
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.util.currentGreeting
import com.audiooo.player.ui.viewmodel.HomeUiState
import com.audiooo.player.ui.viewmodel.HomeViewModel

/** Everything Home can trigger, grouped so the screen signature stays readable. */
data class HomeActions(
    val onOpenSearch: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onOpenAlbum: (Long) -> Unit = {},
    val onPlayAlbum: (Long) -> Unit = {},
    val onOpenCollection: (CollectionKind) -> Unit = {},
    val onOpenLocalFiles: () -> Unit = {},
    val onOpenPlaylist: (Long) -> Unit = {},
    val onPlayPlaylist: (Long) -> Unit = {},
    val onDeletePlaylist: (Long) -> Unit = {},
    val onOpenPlaylists: () -> Unit = {},
)

@Composable
fun HomeRoute(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAlbum: (Long) -> Unit,
    onOpenCollection: (CollectionKind) -> Unit,
    onOpenLocalFiles: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onOpenPlaylists: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        greeting = currentGreeting(),
        actions = HomeActions(
            onOpenSearch = onOpenSearch,
            onOpenSettings = onOpenSettings,
            onOpenAlbum = onOpenAlbum,
            onPlayAlbum = viewModel::playAlbum,
            onOpenCollection = onOpenCollection,
            onOpenLocalFiles = onOpenLocalFiles,
            onOpenPlaylist = onOpenPlaylist,
            onPlayPlaylist = viewModel::playPlaylist,
            onDeletePlaylist = viewModel::deletePlaylist,
            onOpenPlaylists = onOpenPlaylists,
        ),
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    greeting: String,
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AudioooSpacing.screenHorizontal,
            end = AudioooSpacing.screenHorizontal,
            top = AudioooSpacing.sm,
            bottom = AudioooSpacing.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xxl),
    ) {
        item(key = "header") {
            HomeHeader(greeting = greeting, actions = actions)
        }

        if (state.trackCount == 0) {
            item(key = "offline-note") { OfflineNote() }
            item(key = "empty") {
                Box(
                    modifier = Modifier
                        .fillParentMaxHeight(0.5f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    AudioooEmptyState(
                        icon = AudioooIcons.Library,
                        title = stringResource(R.string.home_library_empty_title),
                        message = stringResource(R.string.home_library_empty_body),
                    )
                }
            }
        } else {
            item(key = "recent") {
                RecentlyPlayedSection(
                    album = state.lastPlayedAlbum,
                    onOpenAlbum = actions.onOpenAlbum,
                    onPlayAlbum = actions.onPlayAlbum,
                    onSeeAll = { actions.onOpenCollection(CollectionKind.Recent) },
                )
            }
            item(key = "library") {
                LibrarySection(
                    state = state,
                    onOpenCollection = actions.onOpenCollection,
                    onOpenLocalFiles = actions.onOpenLocalFiles,
                )
            }
            item(key = "playlists") {
                PlaylistsSection(
                    playlists = state.playlists,
                    onOpenPlaylist = actions.onOpenPlaylist,
                    onPlayPlaylist = actions.onPlayPlaylist,
                    onDeletePlaylist = actions.onDeletePlaylist,
                    onSeeAll = actions.onOpenPlaylists,
                )
            }
        }
    }
}

/** Brand mark and the two header actions, then the greeting block. */
@Composable
private fun HomeHeader(
    greeting: String,
    actions: HomeActions,
) {
    Column {
        HomeTopBar(
            onOpenSearch = actions.onOpenSearch,
            onOpenSettings = actions.onOpenSettings,
        )
        Text(
            text = greeting,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = AudioooSpacing.xl)
                .semantics { heading() },
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = AudioooSpacing.xs),
        )
    }
}

/** Quiet reminder of what Audiooo is, shown when the library is empty. */
@Composable
private fun OfflineNote() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AudioooIcons.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xxs),
        ) {
            Text(
                text = stringResource(R.string.home_hero_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.home_hero_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 900)
@Composable
private fun HomeScreenPreview() {
    AudioooTheme {
        HomeScreen(
            state = HomeUiState(
                lastPlayedAlbum = Album(1, "After Hours", "Neon Coast", 11),
                favoritesCount = 34,
                recentlyPlayedCount = 18,
                downloadsCount = 6,
                trackCount = 128,
                playlists = listOf(
                    Playlist(1, "Late night", 24),
                    Playlist(2, "Focus", 12),
                    Playlist(3, "Weekend", 8),
                ),
                currentTrackId = 2L,
            ),
            greeting = "Good morning",
            actions = HomeActions(),
        )
    }
}
