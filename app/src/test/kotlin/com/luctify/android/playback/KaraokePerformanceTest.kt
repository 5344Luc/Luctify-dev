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
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class KaraokePerformanceTest {
    private val turn = KaraokeTurn("first", "a", "Singer")

    @Test
    fun resumeRestoreAndDuplicateEndCountOnce() {
        val started = KaraokePerformance().record(turn, false)
        val restored = readPerformance(Json.encodeToString(started)).record(turn, false)
        assertEquals(SingingTotals(1, 0), restored.totals)
        assertEquals(SingingTotals(1, 1), restored.record(turn, true).record(turn, true).totals)
    }

    @Test
    fun skippedAndUnstartedTurnsAreNotCompleted() {
        val second = turn.copy(id = "second")
        val stats = KaraokePerformance().record(turn, false).record(second, true).record(second, false)
        assertEquals(SingingTotals(2, 0), stats.totals)
    }

    @Test
    fun duetCreditsBothSingersOnce() {
        val duet = turn.copy(partnerId = "b")
        val stats = KaraokePerformance().record(duet, false).record(duet, true)
        assertEquals(SingingTotals(1, 1), stats.totals)
        assertEquals(stats.totals, stats.bySinger["a"])
        assertEquals(stats.totals, stats.bySinger["b"])
    }
}
