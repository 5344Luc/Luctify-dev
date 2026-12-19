package com.luctify.android.playback

import android.graphics.ImageFormat
import android.media.ImageReader
import android.media.MediaRecorder
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.luctify.shared.youtube.playback.PlaybackResource
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.delay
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
        val surfaceTest = InstrumentationRegistry.getArguments().getString("verifyVideoSurface") == "true"
        val turnTest = InstrumentationRegistry.getArguments().getString("verifyQueueTurns") == "true"
        if (!restart && !surfaceTest && !turnTest) {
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
                withTimeout(if (surfaceTest) 120000L else 30000L) {
                    val service = bound.await()
                    service.awaitPlaybackRestore()
                    if (turnTest) {
                        withContext(Dispatchers.Main) { verifyQueueTurns(service) }
                        return@withTimeout
                    }
                    if (surfaceTest) {
                        verifyVideoSurface(context, service)
                        return@withTimeout
                    }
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

    private suspend fun verifyQueueTurns(service: MusicService) {
        Settings.shared.restoreKaraoke = true
        service.switchPlaybackMode(PlaybackMode.KARAOKE)
        val connection = org.koin.core.context.GlobalContext.get().get<PlayerConnection>()
        connection.awaitConnected()
        val player = service.player
        val song = SongItem("local_queue_test", "Queue test", null, emptyList(), null, duration = 60)
        val songs = listOf("First", "Second", "Third").map { name ->
            song.copy(karaokeTurn = KaraokeTurn("turn-$name", name, name))
        }
        player.setQueue(songs)
        try {
            val keys = player.queueState.value.entries.map { it.key }
            assertEquals(3, keys.distinct().size)
            connection.playNextQueueEntry(keys[2])
            assertEquals(listOf(keys[0], keys[2], keys[1]), player.queueState.value.entries.map { it.key })
            assertEquals(0, player.queueState.value.currentIndex)
            connection.skipToQueueEntry(keys[1])
            val updated = player.queueState.value
            assertEquals(keys, updated.entries.map { it.key })
            assertEquals("Second", updated.entries[updated.currentIndex].song.karaokeTurn?.singerName)
            assertEquals("Third", updated.entries.last().song.karaokeTurn?.singerName)
            assertNotNull(connection.removeQueueEntry(keys[2]))
            assertEquals(keys.take(2), player.queueState.value.entries.map { it.key })
        } finally {
            player.stop()
        }
    }

    // Opt-in only on a disposable installation. Generate a moving test clip without network access.
    @Suppress("DEPRECATION")
    private suspend fun verifyVideoSurface(context: Context, service: MusicService) {
        val clip = File.createTempFile("karaoke", ".mp4", context.cacheDir)
        val audio = File.createTempFile("karaoke", ".wav", context.cacheDir)
        try {
            // Use separate audio and video sources to exercise Media3's merged timeline.
            val bytes = 40 * 16000
            val wav = java.nio.ByteBuffer.allocate(bytes + 44).order(java.nio.ByteOrder.LITTLE_ENDIAN)
            wav.put("RIFF".toByteArray()).putInt(bytes + 36).put("WAVEfmt ".toByteArray())
                .putInt(16).putShort(1).putShort(1).putInt(8000).putInt(16000).putShort(2).putShort(16)
                .put("data".toByteArray()).putInt(bytes)
            audio.writeBytes(wav.array())
            val recorder = MediaRecorder()
            try {
                recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
                recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                recorder.setVideoSize(320, 240)
                recorder.setVideoFrameRate(10)
                recorder.setVideoEncodingBitRate(200000)
                recorder.setOutputFile(clip.absolutePath)
                recorder.prepare()
                val input = recorder.surface
                try {
                    recorder.start()
                    repeat(320) { frame ->
                        val canvas = input.lockCanvas(null)
                        canvas.drawRGB(frame % 256, 90, 180)
                        input.unlockCanvasAndPost(canvas)
                        delay(100)
                    }
                    recorder.stop()
                } finally {
                    input.release()
                }
            } finally {
                recorder.release()
            }
            withContext(Dispatchers.Main) {
                Settings.shared.restoreKaraoke = true
                service.switchPlaybackMode(PlaybackMode.KARAOKE)
                val player = service.player
                val song = SongItem("surface-test", "Video", null, emptyList(), null, duration = 32,
                    karaokeTurn = KaraokeTurn("surface-turn", "one", "Singer"))
                val uri = Uri.fromFile(clip).toString()
                val resource = PlaybackResource(song.id, Uri.fromFile(audio).toString(), emptyMap(), null, null,
                    mimeType = "audio/wav", videoUrl = uri, videoMimeType = "video/mp4")
                player.setQueue(listOf(song))
                try {
                    var instance: Long? = null
                    for (target in listOf(2000L, 21000L, 26000L)) {
                        val reader = ImageReader.newInstance(320, 240, ImageFormat.PRIVATE, 3)
                        val frames = AtomicInteger()
                        reader.setOnImageAvailableListener({
                            it.acquireLatestImage()?.use { frames.incrementAndGet() }
                        }, Handler(Looper.getMainLooper()))
                        val surface = reader.surface
                        try {
                            player.setVideoSurface(surface)
                            if (instance == null) {
                                assertTrue(player.prepareAndPlay(song, resource))
                                instance = player.currentPlaybackInstanceId
                            }
                            withTimeout(35000L) {
                                while (player.getRealtimePositionMs() < target || frames.get() < 3) delay(100)
                            }
                            assertEquals(instance, player.currentPlaybackInstanceId)
                            assertTrue(player.currentPlaybackResource.value?.hasVideo == true)
                        } finally {
                            player.clearVideoSurface(surface)
                            reader.close()
                        }
                        val position = player.getRealtimePositionMs()
                        delay(1200)
                        assertTrue("Playback stopped while minimized", player.getRealtimePositionMs() > position)
                    }
                } finally {
                    player.stop()
                }
            }
        } finally {
            clip.delete()
            audio.delete()
        }
    }
}
