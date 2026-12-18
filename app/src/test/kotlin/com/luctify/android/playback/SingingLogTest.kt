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

import com.luctify.android.ui.screens.*
import com.luctify.shared.model.KaraokeTurn
import com.luctify.shared.model.SongItem
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Test

class SingingLogTest {
    @Test fun coverageIsAUnionAndSurvivesRestore() {
        val first = MediaCoverage()
        repeat(10) { first.add(0, 20000) }
        first.add(10000, 30000)
        first.add(80000, 100000)
        val restored = MediaCoverage(first.toString())
        assertFalse(restored.qualifies(100000))
        restored.add(30000, 59999)
        assertFalse(restored.qualifies(100000))
        restored.add(59999, 60000)
        assertTrue(restored.qualifies(100000))
        assertFalse(restored.qualifies(-1))
    }

    @Test fun skipPauseAndSwitchDoNotEarnCoverage() {
        val a = SingingSample("turn",0,0,1f)
        assertEquals(0L,a.elapsedTo(a.copy(pos=99999, clock=100)))
        assertEquals(0L,a.elapsedTo(a.copy(clock=5000)))
        assertEquals(0L,a.elapsedTo(a.copy(id="other", pos=1000, clock=1000)))
        assertEquals(1000L,a.copy(speed=2f).elapsedTo(a.copy(pos=2000, clock=1000)))
        assertEquals(1000L,a.copy(speed=.5f).elapsedTo(a.copy(pos=500, clock=1000)))
    }

    private val zone = ZoneId.of("Asia/Manila")
    private val day = LocalDate.of(2026,12,18)
    private fun event(id: String?, daysAgo: Long, complete: Boolean = true): SingingEvent {
        val song = SongItem("track","title",null,emptyList(),null,
            karaokeTurn = id?.let { KaraokeTurn(it,"a","Singer") })
        val time = day.minusDays(daysAgo).atStartOfDay(zone).toInstant().toEpochMilli()
        return SingingEvent(song,time,8000,if (complete) time+8000 else 0)
    }

    @Test fun distinctTurnsForTheSameSongRankTogether() {
        val r = SingingReport(listOf(event("a",0),event("b",1),event("c",2),event("d",3,false)),
            singingRange("7",day),zone,day)
        assertEquals(3,r.count)
        assertEquals(3,r.streak)
        assertEquals(3,r.ranked.single().count)
        assertEquals(7,r.bars.size)
        assertEquals(3,r.bars.sumOf { it.count })
        assertEquals(32000L,r.elapsed)
    }

    @Test fun musicDoesNotProduceKaraokeRankings() {
        val r = SingingReport(listOf(event(null,0)),singingRange("7",day),zone,day)
        assertTrue(r.ranked.isEmpty())
        assertEquals(0,r.count)
        assertEquals(0,r.elapsed)
        assertEquals(0,r.bars.sumOf { it.count })
    }

    @Test fun onlyUniqueAttemptsInsideTheChosenDatesContribute() {
        val rows = listOf(event("repeat",0),event("repeat",0),event("month",9),event("older",60),event("lastyear",365))
        fun report(filter: String) = SingingReport(rows,singingRange(filter,day),zone,day)
        assertEquals(1,report("7").count)
        assertEquals(2,report("30").count)
        assertEquals(3,report("90").count)
        assertEquals(4,report("all").count)
        assertEquals(1,report("2026-12-09/2026-12-09").count)
        assertEquals(4,report("all").sessions)
        assertTrue(report("all").bars.size <= 13)
    }

    @Test fun customRangeUsesLocalMidnightsAndIncludesLastDay() {
        val r = singingRange("2026-12-16/2026-12-18",day)
        assertEquals(event("first",2).started,r.startMs(zone))
        assertEquals(event("end",-1).started,r.endMs(zone))
        assertEquals(day.minusDays(29),singingRange("30",day).start)
        assertEquals(LocalDate.of(2026,9,19),singingRange("90",day).start)
        assertNull(singingRange("all",day).start)
    }
}
