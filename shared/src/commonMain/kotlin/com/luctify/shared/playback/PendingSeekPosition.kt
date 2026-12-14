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

data class PendingSeekPosition(
    val targetMs: Long,
    val previousPositionMs: Long,
) {
    fun isAcknowledged(
        positionMs: Long,
        renderedPositionMs: Long,
    ): Boolean {
        if (targetMs == previousPositionMs) return true
        return abs(positionMs - targetMs) < abs(positionMs - previousPositionMs) &&
            abs(renderedPositionMs - targetMs) < abs(renderedPositionMs - previousPositionMs)
    }
}
