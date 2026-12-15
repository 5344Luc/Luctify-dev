package com.luctify.android.playback

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.test.platform.app.InstrumentationRegistry
import com.luctify.shared.model.KaraokeTurn
import com.luctify.shared.model.SongItem
import com.luctify.shared.settings.Settings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class PlaybackSwitchTest {
    @Test
    fun switchesPausedQueuesOnTheSameService() {
        // This test exercises real persistence. Opt in only on a disposable test installation.
        assumeTrue(InstrumentationRegistry.getArguments().getString("disposablePlaybackTest") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val app = context.applicationContext as com.luctify.android.App
        runBlocking { withTimeout(30000L) { app.startup.await() } }
        if (!app.onboardingManager.isComplete) {
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                app.completeOnboarding(sendCrashReports = false)
            }
        }
        val restart = InstrumentationRegistry.getArguments().getString("verifyRestart") == "true"
        if (!restart) {
            assumeTrue(Settings.shared.persistentPlaybackState.isEmpty() && Settings.shared.karaokePlaybackState.isEmpty())
        }
        val bound = CompletableDeferred<MusicService>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                bound.complete((service as MusicService.MusicBinder).getService())
            }
            override fun onServiceDisconnected(name: ComponentName) = Unit
        }
        val intent = Intent(context, MusicService::class.java).putExtra("internal_bind", true)
        assertTrue(context.bindService(intent, connection, Context.BIND_AUTO_CREATE))
        try {
            runBlocking {
                withTimeout(30000L) {
                    val service = bound.await()
                    service.awaitPlaybackRestore()
                    withContext(Dispatchers.Main) {
                        val player = service.player
                        val music = SongItem("sample", "Music", null, emptyList(), null, duration = 300)
                        val karaoke = music.copy(karaokeTurn = KaraokeTurn("turn", "singer", "Guest"))
                        fun switch(mode: PlaybackMode) {
                            Settings.shared.restoreKaraoke = mode.karaoke
                            service.switchPlaybackMode(mode)
                            assertFalse(player.isPlaying.value)
                            assertFalse(player.wantsPlayback)
                        }
                        if (restart) {
                            assertTrue(Settings.shared.restoreKaraoke)
                            assertFalse(player.wantsPlayback)
                            assertEquals(karaoke, player.currentSong.value)
                            assertEquals(135000L, player.currentPosition.value)
                            switch(PlaybackMode.MUSIC)
                            assertEquals(music, player.currentSong.value)
                            assertEquals(90000L, player.currentPosition.value)
                            return@withContext
                        }
                        switch(PlaybackMode.MUSIC)
                        player.setQueue(listOf(music), startPositionMs = 90000L)
                        switch(PlaybackMode.KARAOKE)
                        assertNull(player.currentSong.value)
                        assertTrue(player.songQueue.value.isEmpty())
                        player.setQueue(listOf(karaoke), startPositionMs = 135000L)
                        repeat(5) {
                            switch(PlaybackMode.MUSIC)
                            assertEquals(music, player.currentSong.value)
                            assertEquals(90000L, player.currentPosition.value)
                            switch(PlaybackMode.KARAOKE)
                            assertEquals(karaoke, player.currentSong.value)
                            assertEquals(135000L, player.currentPosition.value)
                        }
                    }
                }
            }
        } finally {
            context.unbindService(connection)
        }
    }
}
