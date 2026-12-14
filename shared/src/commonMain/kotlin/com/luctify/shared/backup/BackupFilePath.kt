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

package com.luctify.shared.backup

internal fun normalizeAbsoluteBackupPath(path: String): String {
    require(path.startsWith('/') && '\u0000' !in path) { "Backup path is invalid" }
    return path
        .split('/')
        .fold(mutableListOf<String>()) { parts, segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> if (parts.isNotEmpty()) parts.removeAt(parts.lastIndex)
                else -> parts.add(segment)
            }
            parts
        }.joinToString("/", prefix = "/")
}
