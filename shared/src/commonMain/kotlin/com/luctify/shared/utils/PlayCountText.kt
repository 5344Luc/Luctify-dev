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

private val playbackCountLabel = Regex("[\\s\u00a0\u202f]+(?:views?|plays?)\\s*$", RegexOption.IGNORE_CASE)

fun String.withoutPlaybackCountLabel(): String = replace(playbackCountLabel, "").trim()
