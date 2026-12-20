package com.audiooo.player.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.media3.common.Player
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.audiooo.player.TestAudioooApplication
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Artist
import com.audiooo.player.data.model.Playlist
import com.audiooo.player.data.model.Track
import com.audiooo.player.playback.PlaybackUiState
import com.audiooo.player.playback.QueueItem
import com.audiooo.player.playback.QueueState
import com.audiooo.player.playback.equalizer.EqualizerBand
import com.audiooo.player.playback.equalizer.EqualizerState
import com.audiooo.player.ui.navigation.AudioooBottomNavigation
import com.audiooo.player.ui.components.AudioooMiniPlayer
import com.audiooo.player.ui.screens.album.AlbumDetailScreen
import com.audiooo.player.ui.screens.artist.ArtistDetailScreen
import com.audiooo.player.ui.screens.equalizer.EqualizerScreen
import com.audiooo.player.ui.screens.collection.CollectionKind
import com.audiooo.player.ui.screens.collection.CollectionScreen
import com.audiooo.player.ui.screens.home.HomeActions
import com.audiooo.player.ui.screens.home.HomeScreen
import com.audiooo.player.ui.screens.library.LibraryScreen
import com.audiooo.player.ui.screens.nowplaying.NowPlayingScreen
import com.audiooo.player.ui.screens.playlist.PlaylistDetailScreen
import com.audiooo.player.ui.screens.playlists.PlaylistsScreen
import com.audiooo.player.ui.screens.queue.QueueScreen
import com.audiooo.player.ui.screens.search.SearchScreen
import com.audiooo.player.ui.screens.settings.SettingsScreen
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.viewmodel.AlbumDetailUiState
import com.audiooo.player.ui.viewmodel.CollectionUiState
import com.audiooo.player.ui.viewmodel.ArtistDetailUiState
import com.audiooo.player.ui.viewmodel.HomeUiState
import com.audiooo.player.ui.viewmodel.LibraryTab
import com.audiooo.player.ui.viewmodel.LibraryUiState
import com.audiooo.player.ui.viewmodel.NowPlayingUiState
import com.audiooo.player.ui.viewmodel.PlaylistDetailUiState
import com.audiooo.player.ui.viewmodel.SearchUiState
import com.audiooo.player.ui.viewmodel.SettingsUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders every populated screen to app/build/screenshots so layout changes can
 * be reviewed without a device or emulator.
 */
@RunWith(AndroidJUnit4::class)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = TestAudioooApplication::class,
)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeWithContent() = capture("home-with-content") {
        HomeScreen(
            state = HomeUiState(
                lastPlayedAlbum = albums.first(),
                favoritesCount = 34,
                recentlyPlayedCount = 18,
                downloadsCount = 6,
                trackCount = 128,
                playlists = listOf(
                    Playlist(1, "Late Night", 12),
                    Playlist(2, "Focus", 34),
                    Playlist(3, "Weekend", 8),
                ),
                currentTrackId = 2L,
            ),
            greeting = "Good morning",
            actions = HomeActions(),
        )
    }

    @Test
    fun homeEmpty() = capture("home-empty") {
        HomeScreen(
            state = HomeUiState(),
            greeting = "Good morning",
            actions = HomeActions(),
        )
    }

    @Test
    fun homeFirstRunWithLibrary() = capture("home-first-run") {
        HomeScreen(
            state = HomeUiState(trackCount = 128),
            greeting = "Good evening",
            actions = HomeActions(),
        )
    }

    @Test
    fun searchResults() = capture("search") {
        SearchScreen(
            state = SearchUiState(
                query = "a",
                songs = tracks.take(3),
                albums = albums.take(2),
                artists = artists.take(2),
                currentTrackId = 1L,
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

    @Test
    fun settings() = capture("settings") {
        SettingsScreen(
            state = SettingsUiState(trackCount = 128, albumCount = 14, downloadsCount = 6),
            versionName = "1.4.0",
            onBack = {},
            onRescan = {},
            onOpenEqualizer = {},
            onOpenDownloads = {},
        )
    }

    @Test
    fun collectionFavorites() = capture("collection-favorites") {
        CollectionScreen(
            state = CollectionUiState(
                kind = CollectionKind.Favorites,
                tracks = tracks,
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

    @Test
    fun miniPlayer() = capture("mini-player") {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.weight(1f))
                AudioooMiniPlayer(
                    state = PlaybackUiState(
                        mediaId = 2,
                        title = "Paper Planes",
                        artist = "Lumen",
                        albumId = 2,
                        isPlaying = true,
                        durationMs = 187_000,
                        hasNext = true,
                        hasPrevious = true,
                    ),
                    progress = 0.4f,
                    onPlayPause = {},
                    onPrevious = {},
                    onNext = {},
                    onOpen = {},
                )
                AudioooBottomNavigation(
                    currentRoute = "home",
                    onDestinationSelected = {},
                )
            }
        }
    }

    @Test
    fun librarySongs() = capture("library-songs") {
        LibraryScreen(
            state = libraryState(LibraryTab.SONGS),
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

    @Test
    fun libraryAlbums() = capture("library-albums") {
        LibraryScreen(
            state = libraryState(LibraryTab.ALBUMS),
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

    @Test
    fun libraryArtists() = capture("library-artists") {
        LibraryScreen(
            state = libraryState(LibraryTab.ARTISTS),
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

    @Test
    fun albumDetail() = capture("album-detail") {
        AlbumDetailScreen(
            state = AlbumDetailUiState(
                albumId = 1,
                name = "After Hours",
                artist = "Neon Coast",
                tracks = tracks.take(3),
                totalDurationMs = 644_000,
                currentTrackId = 2L,
            ),
            onBack = {},
            onPlayAll = {},
            onPlayTrack = {},
            onToggleFavorite = {},
            onAddToPlaylist = {},
            onOpenArtist = {},
        )
    }

    @Test
    fun artistDetail() = capture("artist-detail") {
        ArtistDetailScreen(
            state = ArtistDetailUiState(
                name = "Neon Coast",
                albums = albums,
                tracks = tracks.take(3),
                currentTrackId = 1L,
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

    @Test
    fun queueWithContent() = capture("queue") {
        QueueScreen(
            queue = QueueState(
                items = listOf(
                    QueueItem(0, 1, "Midnight Drive", "Neon Coast", 1, 214_000),
                    QueueItem(1, 2, "Paper Planes", "Lumen", 2, 187_000),
                    QueueItem(2, 3, "Static Bloom", "Neon Coast", 1, 243_000),
                    QueueItem(3, 4, "Harbour Lights", "Vela", 3, 198_000),
                ),
                currentIndex = 1,
            ),
            onBack = {},
            onPlayItem = {},
            onRemove = {},
            onMove = { _, _ -> },
            onClearRequest = {},
        )
    }

    @Test
    fun equalizerWithContent() = capture("equalizer") {
        EqualizerScreen(
            state = EqualizerState(
                available = true,
                enabled = true,
                bands = listOf(
                    EqualizerBand(0, 60, 300),
                    EqualizerBand(1, 230, 100),
                    EqualizerBand(2, 910, 0),
                    EqualizerBand(3, 3600, -100),
                    EqualizerBand(4, 14000, 200),
                ),
                levelRangeMb = -1500..1500,
                presets = listOf("Normal", "Bass"),
                currentPreset = 1,
                bassBoostSupported = true,
                bassBoostStrength = 400,
            ),
            onBack = {},
            onEnabledChange = {},
            onBandChange = { _, _ -> },
            onPresetSelected = {},
            onBassChange = {},
            onRetry = {},
        )
    }

    @Test
    fun equalizerUnavailable() = capture("equalizer-unavailable") {
        EqualizerScreen(
            state = EqualizerState(
                available = false,
                unavailableReason = "This device does not expose a system equalizer",
            ),
            onBack = {},
            onEnabledChange = {},
            onBandChange = { _, _ -> },
            onPresetSelected = {},
            onBassChange = {},
            onRetry = {},
        )
    }

    @Test
    fun playlistsWithContent() = capture("playlists-with-content") {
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

    @Test
    fun playlistDetailWithContent() = capture("playlist-detail") {
        PlaylistDetailScreen(
            state = PlaylistDetailUiState(
                playlistId = 1,
                name = "Late Night",
                tracks = tracks.take(4),
                currentTrackId = 3L,
            ),
            onBack = {},
            onPlayAll = {},
            onPlayTrack = {},
            onRemoveTrack = {},
            onToggleFavorite = {},
            onAddToPlaylist = {},
        )
    }

    @Test
    fun nowPlayingWithContent() = capture("now-playing") {
        NowPlayingScreen(
            state = NowPlayingUiState(
                playback = PlaybackUiState(
                    mediaId = 2,
                    title = "Paper Planes",
                    artist = "Lumen",
                    albumId = 2,
                    isPlaying = true,
                    durationMs = 187_000,
                    shuffleEnabled = true,
                    repeatMode = Player.REPEAT_MODE_ALL,
                    hasNext = true,
                    hasPrevious = true,
                ),
                isFavorite = true,
                queueSize = 5,
            ),
            positionMs = { 74_000 },
            onBack = {},
            onPlayPause = {},
            onNext = {},
            onPrevious = {},
            onSeek = {},
            onToggleShuffle = {},
            onCycleRepeat = {},
            onToggleFavorite = {},
            onOpenQueue = {},
            onOpenEqualizer = {},
        )
    }

    private fun libraryState(tab: LibraryTab) = LibraryUiState(
        tab = tab,
        tracks = tracks,
        albums = albums,
        artists = artists,
        totalCount = when (tab) {
            LibraryTab.SONGS -> tracks.size
            LibraryTab.ALBUMS -> albums.size
            LibraryTab.ARTISTS -> artists.size
        },
        currentTrackId = 1L,
    )

    private fun capture(name: String, content: @Composable () -> Unit) =
        composeRule.captureScreen(name, content)

    private val tracks = listOf(
        Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000, isFavorite = true),
        Track(2, "Paper Planes", "Lumen", "Slow Light", 2, 187_000),
        Track(3, "Static Bloom", "Neon Coast", "After Hours", 1, 243_000, isFavorite = true),
        Track(4, "Harbour Lights", "Vela", "Tidewater", 3, 198_000),
        Track(5, "Slow Motion", "Lumen", "Slow Light", 2, 226_000),
    )

    private val albums = listOf(
        Album(1, "After Hours", "Neon Coast", 2),
        Album(2, "Slow Light", "Lumen", 2),
        Album(3, "Tidewater", "Vela", 1),
    )

    private val artists = listOf(
        Artist("Lumen", trackCount = 2, albumCount = 1, coverAlbumId = 2),
        Artist("Neon Coast", trackCount = 2, albumCount = 1, coverAlbumId = 1),
        Artist("Vela", trackCount = 1, albumCount = 1, coverAlbumId = 3),
    )
}
