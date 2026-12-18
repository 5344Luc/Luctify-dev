/*
 * Luctify — Music Streaming & Karaoke
 *
 * Author: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña
 *
 * Original implementation for Luctify.
 */

package com.luctify.android.playback

import com.luctify.shared.model.KaraokeTurn
import com.luctify.shared.settings.Settings
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
internal data class SingingTotals(val started: Long = 0, val completed: Long = 0)

@Serializable
internal data class KaraokePerformance(
    val totals: SingingTotals = SingingTotals(),
    val bySinger: Map<String, SingingTotals> = emptyMap(),
    val recentTurns: Map<String, Boolean> = emptyMap(),
) {
    fun record(turn: KaraokeTurn, finished: Boolean): KaraokePerformance {
        val previous = recentTurns[turn.id]
        if (turn.id.isBlank() || previous == true || previous == finished || (finished && previous == null)) return this
        fun SingingTotals.increment() = if (finished) copy(completed = completed + 1) else copy(started = started + 1)
        val singers = bySinger.toMutableMap()
        for (id in setOfNotNull(turn.singerId, turn.partnerId)) {
            singers[id] = (singers[id] ?: SingingTotals()).increment()
        }
        // Retain recent turn identities across pause, retry and process restoration.
        val turns = recentTurns.toMutableMap()
        turns[turn.id] = finished
        if (turns.size > 256) turns.remove(turns.keys.first())
        return KaraokePerformance(totals.increment(), singers, turns)
    }
}

private val performanceJson = Json { ignoreUnknownKeys = true }

internal fun readPerformance(raw: String): KaraokePerformance =
    if (raw.isBlank()) KaraokePerformance() else performanceJson.decodeFromString<KaraokePerformance>(raw)

internal fun recordKaraokePerformance(turn: KaraokeTurn?, finished: Boolean = false) {
    if (turn == null) return
    // Statistics must never interrupt playback or overwrite unreadable older data.
    runCatching {
        val settings = Settings.shared
        val current = readPerformance(settings.karaokePerformanceCounts)
        val updated = current.record(turn, finished)
        if (updated !== current) settings.karaokePerformanceCounts = performanceJson.encodeToString(updated)
    }
}
