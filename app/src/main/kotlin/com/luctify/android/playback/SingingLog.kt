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

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.SystemClock
import androidx.core.database.sqlite.transaction
import com.luctify.shared.model.SongItem
import com.luctify.shared.model.isLive
import com.luctify.shared.settings.Settings
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal data class SingingEvent(val song: SongItem, val started: Long, val elapsed: Long, val completed: Long)

internal class MediaCoverage(raw: String = "") {
    private val spans = java.util.TreeMap<Long, Long>()
    init {
        if (raw.isNotEmpty()) raw.split(',').forEach {
            spans[it.substringBefore(':').toLong()] = it.substringAfter(':').toLong()
        }
    }
    fun add(from: Long, to: Long) {
        if (from < 0 || to <= from) return
        var start = from
        var end = to
        spans.floorEntry(from)?.takeIf { it.value >= from }?.let { start = it.key }
        while (true) {
            val next = spans.ceilingEntry(start) ?: break
            if (next.key > end) break
            end = maxOf(end, next.value)
            spans.remove(next.key)
        }
        spans[start] = end
    }
    fun qualifies(duration: Long) = duration > 0 && spans.entries.sumOf {
        (minOf(it.value, duration) - it.key).coerceAtLeast(0)
    } * 5 >= duration * 4
    override fun toString() = spans.entries.joinToString(",") { it.key.toString() + ":" + it.value }
}

internal data class SingingSample(val id: String, val pos: Long, val clock: Long, val speed: Float) {
    fun elapsedTo(next: SingingSample): Long {
        val elapsed = next.clock - clock
        val delta = next.pos - pos
        if (id != next.id || elapsed <= 0 || delta <= 0 || speed <= 0 || delta > elapsed * speed + 250) return 0
        // Count wall time between advancing samples. Position jitter must not shave time off every sample.
        return elapsed
    }
}

internal class SingingTracker(private val context: Context) {
    private var previous: SingingSample? = null
    fun sample(song: SongItem?, position: Long, duration: Long, playing: Boolean, speed: Float) {
        val before = previous
        previous = null
        val turn = song?.karaokeTurn ?: return
        if (song.isLive || turn.id.isBlank() || Settings.shared.pauseSingingStats) return
        val now = SingingSample(turn.id, position.coerceAtLeast(0), SystemClock.elapsedRealtime(), speed)
        if (playing) previous = now
        if (before == null) return
        val elapsed = before.elapsedTo(now)
        if (elapsed > 0) SingingLog.get(context).append(song, before.pos, now.pos, duration, elapsed, !playing)
    }
}

internal class SingingLog private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "karaoke-performances.db", null, 1) {
    companion object {
        @Volatile private var instance: SingingLog? = null
        fun get(context: Context) = instance ?: synchronized(this) {
            instance ?: SingingLog(context).also { instance = it }
        }
    }
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE attempts(id TEXT PRIMARY KEY, song TEXT NOT NULL, started INTEGER NOT NULL, elapsed INTEGER NOT NULL, duration INTEGER NOT NULL, spans TEXT NOT NULL, completed INTEGER NOT NULL)")
        db.execSQL("CREATE INDEX singing_dates ON attempts(started)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    private val json = Json { ignoreUnknownKeys = true }
    val revision = MutableStateFlow(0L)
    private val writes = Channel<() -> Unit>(Channel.UNLIMITED)
    private var notified = 0L
    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            for (write in writes) {
                try { write() } catch (e: Exception) {
                    timber.log.Timber.w(e, "Could not persist karaoke interval")
                }
            }
        }
    }
    fun append(song: SongItem, from: Long, to: Long, duration: Long, elapsed: Long, stopped: Boolean) {
        val turn = song.karaokeTurn ?: return
        val time = System.currentTimeMillis()
        writes.trySend {
            val db = writableDatabase
            var first = false
            var qualified = false
            db.transaction {
                db.rawQuery("SELECT spans, completed FROM attempts WHERE id=?", arrayOf(turn.id)).use { cursor ->
                    first = !cursor.moveToFirst()
                    val spans = MediaCoverage(if (first) "" else cursor.getString(0))
                    spans.add(from, to)
                    val done = if (first) 0L else cursor.getLong(1)
                    qualified = done == 0L && spans.qualifies(duration)
                    if (first) db.execSQL("INSERT INTO attempts VALUES(?,?,?,0,0,'',0)",
                        arrayOf<Any>(turn.id, json.encodeToString(song), time - elapsed))
                    db.execSQL("UPDATE attempts SET elapsed=elapsed+?, duration=CASE WHEN ?>0 THEN ? ELSE duration END, spans=?, completed=? WHERE id=?",
                        arrayOf<Any>(elapsed, duration, duration, spans.toString(), if (qualified) time else done, turn.id))
                }
            }
            if (first) recordKaraokePerformance(turn)
            if (qualified) recordKaraokePerformance(turn, finished = true)
            if (first || qualified || stopped || time - notified >= 5000) {
                notified = time
                revision.value++
            }
        }
    }
    fun events(start: Long, endExclusive: Long, singer: String): List<SingingEvent> = buildList {
        readableDatabase.rawQuery("SELECT song, started, elapsed, completed FROM attempts WHERE started>=? AND started<? ORDER BY started DESC",
            arrayOf(start.toString(), endExclusive.toString())).use { cursor ->
            while (cursor.moveToNext()) {
                val song = json.decodeFromString<SongItem>(cursor.getString(0))
                val turn = song.karaokeTurn ?: continue
                if (turn.singerId == singer || turn.partnerId == singer)
                    add(SingingEvent(song, cursor.getLong(1), cursor.getLong(2), cursor.getLong(3)))
            }
        }
    }
}
