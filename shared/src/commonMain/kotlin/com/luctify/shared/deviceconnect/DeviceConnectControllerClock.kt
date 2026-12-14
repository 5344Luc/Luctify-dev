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

package com.luctify.shared.deviceconnect

import kotlin.time.TimeSource

class DeviceConnectControllerClock(
    val playback: DcLocalPlaybackState,
) {
    private val anchor = TimeSource.Monotonic.markNow()

    fun positionMs(): Long {
        val elapsed = if (playback.playing && playback.ready) anchor.elapsedNow().inWholeMilliseconds else 0L
        return (playback.positionMs + (elapsed * playback.speed).toLong()).coerceIn(
            0L,
            playback.durationMs.takeIf { it > 0L } ?: Long.MAX_VALUE,
        )
    }
}
