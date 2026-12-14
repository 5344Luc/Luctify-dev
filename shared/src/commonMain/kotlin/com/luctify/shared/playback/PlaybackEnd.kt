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

import kotlin.math.abs

internal fun correctedNativeDurationMs(
    metadataDurationMs: Long,
    nativeDurationMs: Long,
): Long =
    if (metadataDurationMs in 1L..Long.MAX_VALUE / 2 && nativeDurationMs > 0L &&
        abs(nativeDurationMs - metadataDurationMs * 2) <= minOf(2_000L, metadataDurationMs / 100)
    ) {
        metadataDurationMs
    } else {
        nativeDurationMs
    }
