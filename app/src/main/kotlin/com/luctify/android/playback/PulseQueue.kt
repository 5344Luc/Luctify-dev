package com.luctify.android.playback

import com.luctify.android.data.PlayHistoryRepository
import com.luctify.shared.db.MusicDatabase
import com.luctify.shared.db.entities.toSongItem
import com.luctify.shared.model.SongItem
import com.luctify.shared.model.isMusicRecommendation
import com.luctify.shared.settings.BlockedContent
import com.luctify.shared.settings.Settings
import com.luctify.shared.state.GlobalYouTubeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber

internal fun musicCandidates(
    songs: List<SongItem>,
    eligible: (SongItem) -> Boolean,
): List<SongItem> = songs.filter { it.isMusicRecommendation() && eligible(it) }.distinctBy { it.id }

internal suspend fun pulseQueue(
    database: MusicDatabase,
    history: PlayHistoryRepository,
    home: List<SongItem>,
    offline: Boolean,
    available: (SongItem) -> Boolean,
): List<SongItem> = withContext(Dispatchers.IO) {
    val dao = database.dao()
    val blocked = BlockedContent.snapshot()
    fun eligible(songs: List<SongItem>) = musicCandidates(songs) {
        available(it) && !blocked.isBlocked(it) &&
            (!Settings.shared.hideExplicit || !it.isExplicit) &&
            (!Settings.shared.explicitOnly || it.isExplicit)
    }
    suspend fun source(load: suspend () -> List<SongItem>): List<SongItem> =
        try {
            eligible(load())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Timber.w(error, "Pulse source unavailable")
            emptyList()
        }

    val recent = source {
        val ids = history.getRecentHistory(limit = 100).map { it.songId }.distinct()
        val byId = dao.getSongsByIds(ids).associateBy { it.song.id }
        ids.mapNotNull { byId[it]?.toSongItem() }
    }
    val seeds = recent.ifEmpty {
        source { dao.likedSongsByCreateDateAsc().first().asReversed().take(100).map { it.toSongItem() } }
    }.ifEmpty {
        source { dao.mostPlayedSongs(0L, limit = 100).first().map { it.toSongItem() } }
    }
    val discovery = eligible(home)
    val remote = mutableListOf<SongItem>()
    if (!offline) {
        val candidates = (seeds + discovery).filterNot { it.isLocal || it.isUploaded }.distinctBy { it.id }
        for (seed in candidates.take(2)) {
            remote += source {
                withTimeoutOrNull(4500L) { GlobalYouTubeRepository.instance.startRadioQueue(seed.id).songs }.orEmpty()
            }
            if (remote.size >= 5) break
        }
    }
    (remote + seeds.take(12) + discovery).distinctBy { it.id }.take(60)
}
