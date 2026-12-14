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

package com.luctify.shared.listentogether.network

private val WEB_SOCKET_URL =
    Regex(
        pattern = "^(wss?)://(\\[[^]]+]|[^/:?#]+)(?::([0-9]{1,5}))?(?:[/?#].*)?$",
        option = RegexOption.IGNORE_CASE,
    )

fun isAllowedListenTogetherServerUrl(url: String): Boolean {
    val match = WEB_SOCKET_URL.matchEntire(url.trim()) ?: return false
    if (!match.groupValues[1].equals("wss", ignoreCase = true)) return false
    return match.groupValues[3].toIntOrNull()?.let { it in 1..65535 } != false
}
