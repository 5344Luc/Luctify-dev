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

package com.luctify.shared.discord

data class DiscordPlaybackTimestamps(
    val start: Long,
    val end: Long?,
)

fun discordPlaybackTimestamps(
    now: Long,
    positionMs: Long,
    durationMs: Long,
    speed: Float,
    playing: Boolean,
): DiscordPlaybackTimestamps {
    if (!playing || !speed.isFinite() || speed <= 0f) return DiscordPlaybackTimestamps(0, null)
    val start = now - (positionMs.coerceAtLeast(0) / speed.toDouble()).toLong()
    val end = durationMs.takeIf { it > 0 }?.let { now + ((it - positionMs).coerceAtLeast(0) / speed.toDouble()).toLong() }
    return DiscordPlaybackTimestamps(start, end)
}
