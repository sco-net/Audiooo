package com.audiooo.player.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audiooo.player.R
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Playlist
import com.audiooo.player.ui.components.AlbumArtwork
import com.audiooo.player.ui.components.AudioooIconButton
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooInlineNote
import com.audiooo.player.ui.components.AudioooPlaceholderArtwork
import com.audiooo.player.ui.components.AudioooSectionAction
import com.audiooo.player.ui.components.AudioooSectionChevron
import com.audiooo.player.ui.components.AudioooSectionHeader
import com.audiooo.player.ui.screens.collection.CollectionKind
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.viewmodel.HomeUiState

private val CardShape = RoundedCornerShape(14.dp)
private val ArtworkShape = RoundedCornerShape(12.dp)

/** Brand mark on the left, search and settings on the right. */
@Composable
internal fun HomeTopBar(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AudioooIcons.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        AudioooIconButton(
            icon = AudioooIcons.Search,
            contentDescription = stringResource(R.string.action_search),
            onClick = onOpenSearch,
            tint = MaterialTheme.colorScheme.onBackground,
            iconSize = 21.dp,
        )
        AudioooIconButton(
            icon = AudioooIcons.Settings,
            contentDescription = stringResource(R.string.action_settings),
            onClick = onOpenSettings,
            tint = MaterialTheme.colorScheme.onBackground,
            iconSize = 21.dp,
        )
    }
}

/** One wide card for the album played last, with a play action on the right. */
@Composable
internal fun RecentlyPlayedSection(
    album: Album?,
    onOpenAlbum: (Long) -> Unit,
    onPlayAlbum: (Long) -> Unit,
    onSeeAll: () -> Unit,
) {
    Column {
        AudioooSectionHeader(
            title = stringResource(R.string.home_recent_title),
            trailing = {
                AudioooSectionAction(
                    text = stringResource(R.string.home_see_all),
                    onClick = onSeeAll,
                )
            },
        )
        if (album == null) {
            AudioooInlineNote(text = stringResource(R.string.home_recent_empty_body))
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(role = Role.Button) { onOpenAlbum(album.id) }
                    .padding(AudioooSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
            ) {
                AlbumArtwork(
                    albumId = album.coverAlbumId,
                    modifier = Modifier.size(56.dp),
                    cornerRadius = 12.dp,
                    iconSize = 20.dp,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = album.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = pluralStringResource(
                            R.plurals.home_recent_subtitle,
                            album.trackCount,
                            album.artist,
                            album.trackCount,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                PlayCircleButton(onClick = { onPlayAlbum(album.id) })
            }
        }
    }
}

/** Four compact cards, two per row, each opening its own list. */
@Composable
internal fun LibrarySection(
    state: HomeUiState,
    onOpenCollection: (CollectionKind) -> Unit,
    onOpenLocalFiles: () -> Unit,
) {
    Column {
        AudioooSectionHeader(
            title = stringResource(R.string.home_library_title),
            trailing = {
                AudioooSectionChevron(
                    contentDescription = stringResource(R.string.action_open),
                    onClick = onOpenLocalFiles,
                )
            },
        )
        Column(verticalArrangement = Arrangement.spacedBy(AudioooSpacing.md)) {
            Row(horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md)) {
                LibraryCard(
                    icon = AudioooIcons.Favorite,
                    title = stringResource(R.string.home_liked_songs),
                    count = state.favoritesCount,
                    onClick = { onOpenCollection(CollectionKind.Favorites) },
                    modifier = Modifier.weight(1f),
                )
                LibraryCard(
                    icon = AudioooIcons.History,
                    title = stringResource(R.string.home_recent_short),
                    count = state.recentlyPlayedCount,
                    onClick = { onOpenCollection(CollectionKind.Recent) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md)) {
                LibraryCard(
                    icon = AudioooIcons.Download,
                    title = stringResource(R.string.home_downloads),
                    count = state.downloadsCount,
                    onClick = { onOpenCollection(CollectionKind.Downloads) },
                    modifier = Modifier.weight(1f),
                )
                LibraryCard(
                    icon = AudioooIcons.Folder,
                    title = stringResource(R.string.home_local_files),
                    count = state.trackCount,
                    onClick = onOpenLocalFiles,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Horizontal playlist rail with a per-playlist overflow menu. */
@Composable
internal fun PlaylistsSection(
    playlists: List<Playlist>,
    onOpenPlaylist: (Long) -> Unit,
    onPlayPlaylist: (Long) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onSeeAll: () -> Unit,
) {
    Column {
        AudioooSectionHeader(
            title = stringResource(R.string.home_playlists_title),
            trailing = {
                AudioooSectionAction(
                    text = stringResource(R.string.home_see_all),
                    onClick = onSeeAll,
                )
            },
        )
        if (playlists.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(role = Role.Button, onClick = onSeeAll)
                    .padding(AudioooSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = AudioooIcons.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_playlists_empty),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.home_playlists_empty_action),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
                contentPadding = PaddingValues(end = AudioooSpacing.xs),
            ) {
                items(playlists, key = { it.id }) { playlist ->
                    PlaylistCard(
                        playlist = playlist,
                        onOpen = { onOpenPlaylist(playlist.id) },
                        onPlay = { onPlayPlaylist(playlist.id) },
                        onDelete = { onDeletePlaylist(playlist.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistCard(
    playlist: Playlist,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.width(128.dp)) {
        AudioooPlaceholderArtwork(
            seed = playlist.id,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(ArtworkShape)
                .clickable(role = Role.Button, onClick = onOpen),
            cornerRadius = 12.dp,
            iconSize = 30.dp,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AudioooSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.song_count,
                        playlist.trackCount,
                        playlist.trackCount,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Box {
                AudioooIconButton(
                    icon = AudioooIcons.MoreVert,
                    contentDescription = stringResource(R.string.action_more_options),
                    onClick = { menuExpanded = true },
                    iconSize = 16.dp,
                    modifier = Modifier.size(28.dp),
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
                                text = stringResource(R.string.collection_play_all),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = AudioooIcons.Play,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onPlay()
                        },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.playlists_delete),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error,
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
}

@Composable
private fun LibraryCard(
    icon: ImageVector,
    title: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = 74.dp)
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AudioooSpacing.md, vertical = AudioooSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.sm),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(20.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pluralStringResource(R.plurals.song_count, count, count),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PlayCircleButton(
    onClick: () -> Unit,
    size: Dp = 44.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = AudioooIcons.Play,
            contentDescription = stringResource(R.string.action_play),
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}
