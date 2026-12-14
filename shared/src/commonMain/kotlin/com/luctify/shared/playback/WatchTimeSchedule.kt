/*
 * Luctify — Music Streaming & Karaoke
 *
 * Based on Metrolist.
 * Modified by: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña (modifications)
 *
 * Modifications include Luctify-specific features,
 * interface redesigns, and functionality enhancements.
 */

package com.luctify.shared.playback

internal class WatchTimeSchedule(
    scheduledSeconds: List<Int>?,
    defaultIntervalSeconds: Int?,
) {
    private val scheduledOffsetsMs =
        scheduledSeconds
            .orEmpty()
            .asSequence()
            .filter { it > 0 }
            .distinct()
            .sorted()
            .map { it.toLong() * 1000L }
            .toList()
    private val defaultIntervalMs = defaultIntervalSeconds?.takeIf { it > 0 }?.toLong()?.times(1000L)

    fun flushOffsetMs(index: Int): Long? {
        require(index >= 0) { "Flush index cannot be negative" }
        if (index < scheduledOffsetsMs.size) return scheduledOffsetsMs[index]
        val interval = defaultIntervalMs ?: return null
        val base = scheduledOffsetsMs.lastOrNull() ?: 0L
        return base + (index - scheduledOffsetsMs.size + 1L) * interval
    }
}
