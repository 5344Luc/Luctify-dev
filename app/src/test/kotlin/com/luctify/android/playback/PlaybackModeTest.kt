package com.luctify.android.playback

import com.luctify.android.models.PersistPlayerState
import com.luctify.android.models.PlaybackPersistenceWriter
import com.luctify.android.models.decodePersistPlayerState
import com.luctify.shared.model.KaraokeTurn
import com.luctify.shared.model.SongItem
import com.luctify.shared.model.buildRadioQueueRecommendations
import com.luctify.shared.settings.Settings
import com.russhwolf.settings.MapSettings
import org.junit.Assert.*
import org.junit.Test

class PlaybackModeTest {
    private val music = SongItem("same", "Live instrumental cover", null, emptyList(), null)
    private val performance = music.copy(karaokeTurn = KaraokeTurn("turn", "one", "Singer"))

    private fun snapshot(vararg songs: SongItem, index: Int = 0, position: Long = 90000L) =
        PersistPlayerState(
            playWhenReady = true, repeatMode = 2, shuffleModeEnabled = false,
            volume = 1f, currentPosition = position, currentMediaItemIndex = index,
            playbackState = 3, queueSongs = songs.toList(), radioQueueSeedSongId = "seed",
            radioQueueContinuation = "cursor",
        )

    @Test
    fun collapsingAndReopeningKeepsOnlyKaraokeVideoWarm() {
        for (attached in listOf(true, false, true, false, true)) {
            assertTrue(shouldKeepVideoActive(attached, performance, true))
            assertEquals(attached, shouldKeepVideoActive(attached, music, true))
        }
        assertFalse(shouldKeepVideoActive(false, null, true))
        assertFalse(shouldKeepVideoActive(false, performance, false))
    }

    @Test
    fun karaokeRequiresVideoEvenForRestoredAudioOnlyTurns() {
        val restored = performance.copy(karaokeTurn = performance.karaokeTurn!!.copy(audioOnly = true))
        for (song in listOf(performance, restored)) {
            assertFalse(song.acceptsPlaybackTracks(false))
            assertTrue(song.acceptsPlaybackTracks(true))
            assertTrue(isQueuePlaybackModeCurrent(song, true, false, videoPlaybackEnabled = false))
            assertFalse(isQueuePlaybackModeCurrent(song, false, true))
        }
        assertTrue(music.acceptsPlaybackTracks(false))
        assertTrue(isQueuePlaybackModeCurrent(music, false, false))
    }

    @Test
    fun mixedLegacyQueueKeepsOnlyTheCorrectPositionAndDropsRadio() {
        val legacy = snapshot(music, performance, index = 1, position = 135000L)
        val normal = requireNotNull(legacy.forMode(PlaybackMode.MUSIC))
        val karaoke = requireNotNull(legacy.forMode(PlaybackMode.KARAOKE))
        assertEquals(listOf(music), normal.queueSnapshot?.displayedItems)
        assertEquals(listOf(performance), karaoke.queueSnapshot?.displayedItems)
        assertEquals(0L, normal.currentPosition)
        assertEquals(135000L, karaoke.currentPosition)
        assertNull(normal.radioQueueSeedSongId)
        assertNull(karaoke.radioQueueContinuation)
        assertFalse(karaoke.playWhenReady)
        assertFalse(normal.playWhenReady)
        assertNull(normal.forMode(PlaybackMode.KARAOKE))
        assertNull(karaoke.forMode(PlaybackMode.MUSIC))
    }

    @Test
    fun checkpointRoundTripPreservesBothPositionsAndRejectsDelayedWrites() {
        class Store {
            var state = ""
            var position = ""
            val writer = PlaybackPersistenceWriter({ position = it }, { state = it })
            fun read() = decodePersistPlayerState(state, position)
        }
        val a = Store()
        val b = Store()
        val stale = a.writer.request(snapshot(music, position = 1000L))
        a.writer.write(a.writer.request(snapshot(music).forMode(PlaybackMode.MUSIC)))
        b.writer.write(b.writer.request(snapshot(performance, position = 135000L).forMode(PlaybackMode.KARAOKE)))
        a.writer.write(stale)
        assertEquals(90000L, a.read().currentPosition)
        assertEquals(135000L, b.read().currentPosition)
        assertEquals("cursor", a.read().radioQueueContinuation)
        assertEquals("turn", b.read().queueSnapshot?.displayedItems?.single()?.karaokeTurn?.id)
        assertNull(b.read().forMode(PlaybackMode.MUSIC))
    }

    @Test
    fun legacyMigrationSurvivesRestartAndClearingOnlyOneMode() {
        val previous = Settings.sharedOverrideForTest()
        val store = MapSettings()
        try {
            Settings.replaceSharedForTest(Settings(store))
            val a = PlaybackMode.MUSIC.writer
            val b = PlaybackMode.KARAOKE.writer
            a.write(a.request(snapshot(music, performance, index = 1, position = 135000L)))
            readPlaybackSessions()
            a.write(a.request(snapshot(music)))
            repeat(8) { index ->
                Settings.shared.restoreKaraoke = index % 2 == 0
                Settings.replaceSharedForTest(Settings(store))
                val mode = PlaybackMode.selected()
                val saved = requireNotNull(readPlaybackSessions()[mode])
                assertEquals(if (mode.karaoke) 135000L else 90000L, saved.currentPosition)
                assertTrue(saved.queueSnapshot!!.displayedItems.all(mode::accepts))
                assertFalse(saved.playWhenReady)
            }
            b.write(b.requestClear())
            assertNull(PlaybackMode.KARAOKE.read())
            assertEquals(90000L, PlaybackMode.MUSIC.read()?.currentPosition)
            a.write(a.requestClear())
        } finally {
            Settings.replaceSharedForTest(previous)
        }
    }

    @Test
    fun pulseAndRadioFilterBeforeDeduplicatingAndRespectBlocks() {
        val songs = listOf(performance, music, music, music.copy(id = "b", title = "Artist (Videoke)"),
            music.copy(id = "c", title = "Karaoke version"), music.copy(id = "blocked"))
        assertEquals(listOf(music), musicCandidates(songs) { it.id != "blocked" })
        assertEquals(listOf("same"),
            buildRadioQueueRecommendations(songs, emptySet(), "Radio", { it.id == "blocked" }).map { it.id })
        assertTrue(musicCandidates(listOf(performance)) { true }.isEmpty())
    }
}
