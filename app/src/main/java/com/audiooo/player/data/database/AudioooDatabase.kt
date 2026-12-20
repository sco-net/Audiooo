package com.audiooo.player.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AudioooDatabase : RoomDatabase() {

    abstract fun trackDao(): TrackDao

    abstract fun playlistDao(): PlaylistDao

    companion object {
        /** Adds the folder column used by the Downloads collection. */
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tracks ADD COLUMN relativePath TEXT NOT NULL DEFAULT ''",
                )
            }
        }

        fun create(context: Context): AudioooDatabase =
            Room.databaseBuilder(context, AudioooDatabase::class.java, "audiooo.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
