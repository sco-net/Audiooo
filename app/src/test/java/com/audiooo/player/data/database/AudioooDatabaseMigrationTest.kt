package com.audiooo.player.data.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.audiooo.player.TestAudioooApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Opens a database created with the version 1 schema and checks the upgrade to
 * version 2 keeps user data and adds the folder column.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], application = TestAudioooApplication::class)
class AudioooDatabaseMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun clearDatabase() {
        context.deleteDatabase(DB_NAME)
    }

    @After
    fun deleteDatabase() {
        context.deleteDatabase(DB_NAME)
    }

    @Test
    fun upgradeKeepsTracksAndAddsFolderColumn() {
        val file = context.getDatabasePath(DB_NAME)
        file.parentFile?.mkdirs()

        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            V1_SCHEMA.forEach(db::execSQL)
            db.execSQL(
                "INSERT INTO tracks (id, title, artist, album, albumId, durationMs, " +
                    "trackNumber, year, dateAddedSec, isFavorite, lastPlayedAt, playCount) " +
                    "VALUES (7, 'Midnight Drive', 'Neon Coast', 'After Hours', 3, 214000, " +
                    "1, 2021, 1600000000, 1, 1700000000, 4)",
            )
            db.version = 1
        }

        val database = Room.databaseBuilder(context, AudioooDatabase::class.java, DB_NAME)
            .addMigrations(AudioooDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        try {
            runBlocking {
                val tracks = database.trackDao().getAllOnce()
                assertEquals(1, tracks.size)
                assertEquals("Midnight Drive", tracks.single().title)
                assertEquals("", tracks.single().relativePath)
                assertTrue(tracks.single().isFavorite)

                database.trackDao().markPlayed(7, 1_800_000_000)
                assertEquals(1, database.trackDao().observeRecentlyPlayedCount().first())
                assertEquals(0, database.trackDao().observeDownloadsCount().first())
            }
        } finally {
            database.close()
        }
    }

    private companion object {
        const val DB_NAME = "audiooo-migration-test.db"

        /** Exact statements Room generated for version 1. */
        val V1_SCHEMA = listOf(
            "CREATE TABLE IF NOT EXISTS `tracks` (`id` INTEGER NOT NULL, `title` TEXT NOT NULL, " +
                "`artist` TEXT NOT NULL, `album` TEXT NOT NULL, `albumId` INTEGER NOT NULL, " +
                "`durationMs` INTEGER NOT NULL, `trackNumber` INTEGER NOT NULL, " +
                "`year` INTEGER NOT NULL, `dateAddedSec` INTEGER NOT NULL, " +
                "`isFavorite` INTEGER NOT NULL, `lastPlayedAt` INTEGER NOT NULL, " +
                "`playCount` INTEGER NOT NULL, PRIMARY KEY(`id`))",
            "CREATE TABLE IF NOT EXISTS `playlists` " +
                "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, " +
                "`createdAt` INTEGER NOT NULL)",
            "CREATE TABLE IF NOT EXISTS `playlist_tracks` (`playlistId` INTEGER NOT NULL, " +
                "`trackId` INTEGER NOT NULL, `position` INTEGER NOT NULL, " +
                "PRIMARY KEY(`playlistId`, `trackId`), " +
                "FOREIGN KEY(`playlistId`) REFERENCES `playlists`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`trackId`) REFERENCES `tracks`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE INDEX IF NOT EXISTS `index_playlist_tracks_playlistId` " +
                "ON `playlist_tracks` (`playlistId`)",
            "CREATE INDEX IF NOT EXISTS `index_playlist_tracks_trackId` " +
                "ON `playlist_tracks` (`trackId`)",
            "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
            "INSERT OR REPLACE INTO room_master_table (id,identity_hash) " +
                "VALUES(42, '50c46e4048aeb2a1f354c49fe21e4503')",
        )
    }
}
