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

package com.luctify.shared.model

data class LyricsTranslationProgress(
    val lines: Set<Int> = emptySet(),
    val backgroundLines: Set<Int> = emptySet(),
) {
    val isTranslating: Boolean get() = lines.isNotEmpty() || backgroundLines.isNotEmpty()
}
