package com.luctify.android.ui.screens

import com.luctify.shared.model.PlaylistItem
import com.luctify.shared.model.PodcastItem
import org.junit.Assert.assertEquals
import org.junit.Test

class MusicLibraryOverviewTest {
    @Test fun playlistMotionIsSymmetricAndClamped() {
        assertEquals(0f, playlistEdgeProgress(100, 100, 300), .001f)
        assertEquals(playlistEdgeProgress(0, 100, 300), playlistEdgeProgress(200, 100, 300), .001f)
        assertEquals(1f, playlistEdgeProgress(-200, 100, 300), .001f)
        assertEquals(0f, playlistEdgeProgress(0, 0, 0), .001f)
    }

    @Test fun shortcutGridBalancesTabletRowsAndAccommodatesLargeText() {
        assertEquals(2, shortcutColumns(360f, 1f, 6))
        assertEquals(1, shortcutColumns(360f, 1.4f, 6))
        assertEquals(3, shortcutColumns(820f, 1f, 6))
        assertEquals(6, shortcutColumns(1100f, 1f, 6))
    }

    @Test fun shortcutsKeepHiddenPositionsAndRecoverMissingDefaults() {
        val defaults = listOf("liked", "cached", "pinned")
        assertEquals(defaults, shortcutOrder("", defaults))
        assertEquals(listOf("-pinned", "liked", "cached"), shortcutOrder("-pinned,pinned,obsolete,liked", defaults))
    }

    @Test fun pinIdentityNormalizesPlaylistsAndSeparatesTypes() {
        val playlist = PlaylistItem("VLabc", "List", null)
        val normalized = playlist.copy(id = "abc")
        val show = PodcastItem("abc", "Show", null)
        assertEquals(libraryKey(playlist), libraryKey(normalized))
        val keys = listOf(playlist, normalized, show).joinToString("\n", transform = ::libraryKey)
        assertEquals(2, pinKeys(keys).size)
        assertEquals(emptySet<String>(), pinKeys(""))
    }

    @Test fun recentUsesAdditionTimeAndIgnoresUndatedOrDuplicateItems() {
        val old = PlaylistItem("one", "Old", null, libraryAddedAt = 1, libraryUpdatedAt = 99)
        val newer = old.copy(id = "two", libraryAddedAt = 2)
        val undated = old.copy(id = "three", libraryAddedAt = null)
        assertEquals(listOf(newer, old), recentLibraryItems(listOf(old, undated, newer, newer)))
    }
}
