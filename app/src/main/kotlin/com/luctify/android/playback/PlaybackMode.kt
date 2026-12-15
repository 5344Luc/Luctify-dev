package com.luctify.android.playback

import com.luctify.android.models.PersistPlayerState
import com.luctify.android.models.PlaybackPersistenceWriter
import com.luctify.android.models.decodePersistPlayerState
import com.luctify.shared.model.SongItem
import com.luctify.shared.settings.Settings
import timber.log.Timber

internal enum class PlaybackMode {
    MUSIC, KARAOKE;

    val karaoke get() = this == KARAOKE

    fun accepts(song: SongItem) = (song.karaokeTurn != null) == karaoke

    // Writer revisions and position checkpoints belong to the same queue namespace.
    val writer = PlaybackPersistenceWriter(
        writePosition = { position ->
            if (karaoke) Settings.shared.karaokePlaybackPosition = position
            else Settings.shared.persistentPlaybackPosition = position
        },
        writeStoredValue = { state ->
            if (karaoke) Settings.shared.karaokePlaybackState = state
            else Settings.shared.persistentPlaybackState = state
        },
    )

    fun read(): PersistPlayerState? {
        val prefs = Settings.shared
        val raw = if (karaoke) prefs.karaokePlaybackState else prefs.persistentPlaybackState
        if (raw.isBlank()) return null
        return decodePersistPlayerState(raw, if (karaoke) prefs.karaokePlaybackPosition else prefs.persistentPlaybackPosition)
    }

    companion object {
        fun selected() = if (Settings.shared.restoreKaraoke) KARAOKE else MUSIC
    }
}

// Only the turn marker establishes provenance. A title or shared video ID cannot migrate a user's music.
internal fun PersistPlayerState.forMode(mode: PlaybackMode): PersistPlayerState? {
    val songs = queueSnapshot?.displayedItems?.takeIf { it.isNotEmpty() } ?: queueSongs
    if (songs.none(mode::accepts)) return null
    val mixed = songs.any { !mode.accepts(it) }
    val (state, queue) = restoredPlaybackState(true) { !mode.accepts(it) }
    if (queue.displayedItems.isEmpty()) return null
    val clean = state.copy(
        playWhenReady = false,
        queueSnapshot = queue,
        queueSongs = emptyList(),
        currentMediaItemIndex = queue.currentIndex,
        queueSessionId = null,
    )
    if (!mixed && !mode.karaoke) return clean
    return clean.copy(
        queueTitle = if (mixed) null else queueTitle,
        radioQueueSeedSongId = null,
        radioQueueFinite = true,
        radioQueue = false,
        explicitRadioQueue = false,
        radioQueueBootstrapPending = false,
        radioQueueChips = emptyList(),
        radioQueueSelectedChipId = null,
        radioQueueContinuation = null,
        radioQueuePlaylistId = null,
        radioQueueParams = null,
        radioQueueExplicitFeed = null,
        recommendationLocked = mode.karaoke,
    )
}

internal fun readPlaybackSessions(): Map<PlaybackMode, PersistPlayerState?> {
    fun read(mode: PlaybackMode) = runCatching { mode.read() }
        .onFailure { Timber.e(it, "Could not decode %s session", mode) }.getOrNull()
    val legacy = read(PlaybackMode.MUSIC)
    val music = legacy?.forMode(PlaybackMode.MUSIC)
    val savedKaraoke = read(PlaybackMode.KARAOKE)
    val karaoke = savedKaraoke?.forMode(PlaybackMode.KARAOKE) ?: legacy?.forMode(PlaybackMode.KARAOKE)
    // Commit the recovered turns before removing them from the legacy checkpoint.
    if (legacy != null && (legacy.queueSnapshot?.displayedItems ?: legacy.queueSongs).any { it.karaokeTurn != null }) {
        if (savedKaraoke == null && karaoke != null) {
            val writer = PlaybackMode.KARAOKE.writer
            writer.write(writer.request(karaoke))
        }
        val writer = PlaybackMode.MUSIC.writer
        writer.write(if (music == null) writer.requestClear() else writer.request(music))
    }
    return mapOf(PlaybackMode.MUSIC to music, PlaybackMode.KARAOKE to karaoke)
}
