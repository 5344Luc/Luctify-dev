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

package com.luctify.android.listentogether

internal class ApprovalNotificationAlerts {
    private var seen = emptySet<String>()
    private var lastAlertAt: Long? = null

    fun shouldAlert(
        pending: Set<String>,
        screenVisible: Boolean,
        now: Long,
    ): Boolean {
        val hasNew = (pending - seen).isNotEmpty()
        seen = pending.toSet()
        val alert = !screenVisible && hasNew && (lastAlertAt?.let { now - it >= 10_000L } != false)
        if (alert) lastAlertAt = now
        return alert
    }
}
