package com.audiooo.player.ui

import android.Manifest
import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.audiooo.player.TestAudioooApplication
import com.audiooo.player.data.database.TrackEntity
import com.audiooo.player.ui.theme.AudioooTheme
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(
    sdk = [35],
    qualifiers = "w411dp-h891dp-xhdpi",
    application = TestAudioooApplication::class,
)
class AudioooAppTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun grantAudioPermission() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(application).grantPermissions(Manifest.permission.READ_MEDIA_AUDIO)
    }

    @Test
    fun homeTabIsShownFirst() {
        composeRule.setContent { AudioooTheme { AudioooApp() } }

        composeRule.onNodeWithText("Enjoy your music").assertIsDisplayed()
        composeRule.onNodeWithText("No tracks yet").assertIsDisplayed()
    }

    @Test
    fun bottomBarSwitchesBetweenTabs() {
        composeRule.setContent { AudioooTheme { AudioooApp() } }

        composeRule.onNodeWithTag("tab_library").performClick()
        composeRule.onNodeWithText("Everything stored on your device").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_playlists").performClick()
        composeRule.onNodeWithText("Your own collections").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_home").performClick()
        composeRule.onNodeWithText("Enjoy your music").assertIsDisplayed()
    }

    @Test
    fun searchOpensFromHome() {
        composeRule.setContent { AudioooTheme { AudioooApp() } }

        composeRule.onNodeWithContentDescription("Search").performClick()
        composeRule.onNodeWithText("Search your library").assertIsDisplayed()
    }

    @Test
    fun settingsOpenFromHome() {
        composeRule.setContent { AudioooTheme { AudioooApp() } }

        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Rescan library").assertIsDisplayed()
    }

    @Test
    fun libraryCardOpensCollection() {
        val app = ApplicationProvider.getApplicationContext<TestAudioooApplication>()
        runBlocking {
            app.container.database.trackDao().insertAll(
                listOf(
                    TrackEntity(
                        id = 1,
                        title = "Midnight Drive",
                        artist = "Neon Coast",
                        album = "After Hours",
                        albumId = 1,
                        durationMs = 214_000,
                        trackNumber = 1,
                        year = 2021,
                        dateAddedSec = 0,
                        isFavorite = true,
                    ),
                ),
            )
        }
        composeRule.setContent { AudioooTheme { AudioooApp() } }

        composeRule.onNodeWithText("Liked songs").performClick()
        composeRule.onNodeWithText("Midnight Drive").assertIsDisplayed()
    }
}
