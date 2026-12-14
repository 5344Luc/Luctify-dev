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

package com.luctify.shared.settings

const val HINGLISH_LANGUAGE_TAG = "hi-Latn"

fun canonicalAppLanguageTag(tag: String): String = if (tag.equals("hin", ignoreCase = true)) HINGLISH_LANGUAGE_TAG else tag
