/*
 * Luctify — Music Streaming & Karaoke
 *
 * Author: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña
 *
 * Original implementation for Luctify.
 */

package com.luctify.android.ui.screens

import com.luctify.android.playback.SingingEvent
import com.luctify.shared.model.SongItem
import androidx.lifecycle.ViewModel
import com.luctify.android.playback.SingingLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

internal data class SingingRange(val start: LocalDate?, val end: LocalDate) {
    fun startMs(zone: ZoneId) = start?.atStartOfDay(zone)?.toInstant()?.toEpochMilli() ?: 0L
    fun endMs(zone: ZoneId) = end.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
}

internal fun singingRange(key: String, today: LocalDate): SingingRange = when (key) {
    "30" -> SingingRange(today.minusDays(29), today)
    "90" -> SingingRange(today.minusMonths(3).plusDays(1), today)
    "all" -> SingingRange(null, today)
    else -> runCatching {
        SingingRange(LocalDate.parse(key.substringBefore('/')), LocalDate.parse(key.substringAfter('/')))
    }.getOrElse { SingingRange(today.minusDays(6), today) }
}

internal data class PerformanceRank(val song: SongItem, val count: Int, val elapsed: Long, val latest: Long)
internal data class SingingBar(val start: LocalDate, val end: LocalDate, val unique: Int, val count: Int, val elapsed: Long) {
    fun value(metric: Int): Long = when (metric) {
        1 -> elapsed
        2 -> count.toLong()
        else -> unique.toLong()
    }
}

internal class SingingReport(input: List<SingingEvent>, range: SingingRange, private val zone: ZoneId, today: LocalDate) {
    private fun local(e: SingingEvent) = Instant.ofEpochMilli(e.started).atZone(zone)
    private val events = input.filter { it.song.karaokeTurn != null && local(it).toLocalDate().let { day ->
        (range.start == null || day >= range.start) && day <= range.end
    } }.distinctBy { it.song.karaokeTurn?.id }
    private val completed = events.filter { it.completed > 0 }
    val attempts = events.size
    val count = completed.size
    val elapsed = events.sumOf { it.elapsed }
    // A new session begins after thirty minutes without recorded karaoke playback.
    val sessions = if (events.isEmpty()) 0 else 1 + events.sortedBy { it.started }.zipWithNext().count { (a,b) ->
        b.started - (a.started + a.elapsed) >= 30 * 60_000L
    }
    val ranked = completed.groupBy { it.song.id }.values.map { group ->
        val latest = group.maxBy { it.started }
        PerformanceRank(latest.song.asSongbookVersion(), group.size, group.sumOf { it.elapsed }, latest.started)
    }.sortedWith(compareByDescending<PerformanceRank> { it.count }.thenByDescending { it.latest })
    val artists = ranked.groupBy { karaokeDisplay(it.song).artist }.filterKeys { it.isNotBlank() }
        .mapValues { (_, songs) -> songs.sumOf { it.count } }.entries.sortedByDescending { it.value }
    val hour = completed.groupingBy { local(it).hour }.eachCount().maxByOrNull { it.value }?.key
    val weekday = completed.groupingBy { local(it).dayOfWeek }.eachCount().maxByOrNull { it.value }?.key
    private val dates = completed.map { local(it).toLocalDate() }.toSortedSet()
    val activeDays = dates.size
    val longest: Int
    val streak: Int
    val bars: List<SingingBar>
    val daily: List<SingingBar>
    init {
        var last: LocalDate? = null
        var run = 0
        var best = 0
        for (day in dates) {
            run = if (last?.plusDays(1) == day) run + 1 else 1
            best = maxOf(best, run)
            last = day
        }
        longest = best
        streak = if (last == today || last == today.minusDays(1)) run else 0
        val first = range.start ?: events.minOfOrNull { local(it).toLocalDate() } ?: range.end
        val days = ChronoUnit.DAYS.between(first, range.end) + 1
        fun bucket(start: LocalDate, end: LocalDate, rows: List<SingingEvent>): SingingBar {
            val valid = rows.filter { it.completed > 0 }
            return SingingBar(start, end, valid.distinctBy { it.song.id }.size, valid.size, rows.sumOf { it.elapsed })
        }
        daily = events.groupBy { local(it).toLocalDate() }.toSortedMap().map { (d, rows) -> bucket(d, d, rows) }
        val monthly = days > 100 || range.start == null
        val yearly = monthly && days > 365
        val step = when {
            yearly -> ((range.end.year - first.year) / 12 + 1).toLong()
            days > 49 -> 14L
            days > 10 -> 7L
            else -> 1L
        }
        fun floor(date: LocalDate) = when {
            yearly -> LocalDate.of(first.year + ((date.year - first.year) / step * step).toInt(), 1, 1)
            monthly -> date.withDayOfMonth(1)
            else -> first.plusDays(ChronoUnit.DAYS.between(first, date) / step * step)
        }
        val groups = events.groupBy { floor(local(it).toLocalDate()) }
        bars = buildList {
            var d = floor(first)
            while (d <= range.end) {
                val next = when {
                    yearly -> d.plusYears(step)
                    monthly -> d.plusMonths(1)
                    else -> d.plusDays(step)
                }
                add(bucket(maxOf(d, first), minOf(next.minusDays(1), range.end), groups[d].orEmpty()))
                d = next
            }
        }
    }
}

internal class SingingStatsViewModel(private val log: SingingLog) : ViewModel() {
    val revision: kotlinx.coroutines.flow.StateFlow<Long> = log.revision
    suspend fun report(range: SingingRange, zone: ZoneId, singerId: String, today: LocalDate) =
        withContext(Dispatchers.IO) {
            SingingReport(log.events(range.startMs(zone), range.endMs(zone), singerId), range, zone, today)
        }
}
