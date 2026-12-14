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

package com.luctify.shared.storage

fun audioCacheBudget(
    configuredBytes: Long,
    cachedBytes: Long,
    usableBytes: Long,
    reserveBytes: Long,
    additionalTemporaryBytes: Long = 0L,
    completedTemporaryBytes: Long = 0L,
): Long =
    minOf(
        if (configuredBytes < 0L) Long.MAX_VALUE else configuredBytes,
        (cachedBytes + usableBytes + completedTemporaryBytes - reserveBytes - additionalTemporaryBytes).coerceAtLeast(0L),
    )
