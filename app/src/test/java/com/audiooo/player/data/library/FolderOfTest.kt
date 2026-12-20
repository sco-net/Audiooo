package com.audiooo.player.data.library

import org.junit.Assert.assertEquals
import org.junit.Test

/** Folder normalisation shared by the API 29+ and legacy MediaStore paths. */
class FolderOfTest {

    @Test
    fun keepsRelativeFolder() {
        assertEquals("Music/Albums/", folderOf("Music/Albums/", isRelative = true))
    }

    @Test
    fun addsMissingTrailingSlash() {
        assertEquals("Music/", folderOf("Music", isRelative = true))
    }

    @Test
    fun trimsSurroundingSlashes() {
        assertEquals("Podcasts/", folderOf("/Podcasts/", isRelative = true))
    }

    @Test
    fun stripsVolumeFromLegacyAbsolutePath() {
        assertEquals(
            "Download/Music/",
            folderOf("/storage/emulated/0/Download/Music/song.mp3", isRelative = false),
        )
    }

    @Test
    fun handlesSecondaryVolume() {
        assertEquals(
            "Music/",
            folderOf("/storage/emulated/1/Music/x.flac", isRelative = false),
        )
    }

    @Test
    fun rootFolderHasNoRelativePath() {
        assertEquals("", folderOf("/storage/emulated/0/song.mp3", isRelative = false))
    }

    @Test
    fun blankValuesStayEmpty() {
        assertEquals("", folderOf(null, isRelative = true))
        assertEquals("", folderOf("   ", isRelative = false))
        assertEquals("", folderOf("", isRelative = true))
    }
}
