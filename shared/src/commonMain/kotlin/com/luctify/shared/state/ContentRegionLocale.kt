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

package com.luctify.shared.state

internal expect val platformCountryCodes: Set<String>

internal expect val platformContentLanguageCodes: Set<String>

// Maps legacy codes such as iw to the tag the platform and bundled resources use.
internal expect fun canonicalLanguageTag(tag: String): String
