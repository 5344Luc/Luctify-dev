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

package com.luctify.shared.playlistimport

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

suspend fun <T : Any> awaitProviderCredentials(extract: suspend () -> T?): T {
    while (true) {
        currentCoroutineContext().ensureActive()
        val credentials = extract()
        if (credentials != null) return credentials
        delay(1_000)
    }
}
