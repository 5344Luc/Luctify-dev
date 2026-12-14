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

package com.luctify.shared.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatHistoryMonth(
    playedAt: Long,
    locale: Locale = Locale.getDefault(),
): String =
    DateTimeFormatter
        .ofPattern(historyMonthPattern(locale), locale)
        .format(Instant.ofEpochMilli(playedAt).atZone(ZoneId.systemDefault()))

internal expect fun historyMonthPattern(locale: Locale): String
