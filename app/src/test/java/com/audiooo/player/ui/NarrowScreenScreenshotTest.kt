package com.audiooo.player.ui

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.audiooo.player.TestAudioooApplication
import com.audiooo.player.data.model.Album
import com.audiooo.player.data.model.Playlist
import com.audiooo.player.data.model.Track
import com.audiooo.player.ui.screens.collection.CollectionKind
import com.audiooo.player.ui.screens.collection.CollectionScreen
import com.audiooo.player.ui.screens.home.HomeActions
import com.audiooo.player.ui.screens.home.HomeScreen
import com.audiooo.player.ui.screens.search.SearchScreen
import com.audiooo.player.ui.screens.settings.SettingsScreen
import com.audiooo.player.ui.viewmodel.CollectionUiState
import com.audiooo.player.ui.viewmodel.HomeUiState
import com.audiooo.player.ui.viewmodel.SearchUiState
import com.audiooo.player.ui.viewmodel.SettingsUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the new screens on a 320dp wide device, the narrowest common Android
 * width, so text overflow and the two-column grid can be reviewed.
 */
@RunWith(AndroidJUnit4::class)
@Config(
    sdk = [35],
    qualifiers = "w320dp-h640dp-xhdpi",
    application = TestAudioooApplication::class,
)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NarrowScreenScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeNarrow() = composeRule.captureScreen("home-narrow") {
        HomeScreen(
            state = HomeUiState(
                lastPlayedAlbum = Album(1, "After Hours", "Neon Coast", 11),
                favoritesCount = 34,
                recentlyPlayedCount = 18,
                downloadsCount = 6,
                trackCount = 128,
                playlists = listOf(
                    Playlist(1, "Late Night", 12),
                    Playlist(2, "Focus", 34),
                ),
                currentTrackId = 2L,
            ),
            greeting = "Good morning",
            actions = HomeActions(),
        )
    }

    @Test
    fun searchNarrow() = composeRule.captureScreen("search-narrow") {
        SearchScreen(
            state = SearchUiState(
                query = "after hours",
                songs = listOf(
                    Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000),
                    Track(3, "Static Bloom", "Neon Coast", "After Hours", 1, 243_000),
                ),
                albums = listOf(Album(1, "After Hours", "Neon Coast", 11)),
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
    fun settingsNarrow() = composeRule.captureScreen("settings-narrow") {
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
    fun collectionNarrow() = composeRule.captureScreen("collection-narrow") {
        CollectionScreen(
            state = CollectionUiState(
                kind = CollectionKind.Recent,
                tracks = listOf(
                    Track(1, "Midnight Drive", "Neon Coast", "After Hours", 1, 214_000),
                    Track(2, "Paper Planes", "Lumen", "Slow Light", 2, 187_000),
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
