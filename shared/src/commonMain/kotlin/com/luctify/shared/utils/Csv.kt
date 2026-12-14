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

fun csvCell(value: String): String {
    val firstContent = value.indexOfFirst { !it.isWhitespace() }
    val dangerous =
        value.firstOrNull()?.let { it in "\t\r\n" } == true ||
            (firstContent >= 0 && value[firstContent] in "=+-@")
    val safeValue = if (dangerous) "'$value" else value
    return "\"${safeValue.replace("\"", "\"\"")}\""
}
