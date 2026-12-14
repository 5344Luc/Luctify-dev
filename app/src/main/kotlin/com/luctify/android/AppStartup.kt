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

package com.luctify.android

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred

internal class AppStartup {
    private val completion = CompletableDeferred<Unit>()
    val isReady: Boolean get() = completion.isCompleted && !completion.isCancelled

    suspend fun await() = completion.await()

    suspend fun initialize(
        restore: suspend () -> Unit,
        start: suspend () -> Unit,
    ) {
        try {
            restore()
            start()
            completion.complete(Unit)
        } catch (error: Throwable) {
            completion.cancel(CancellationException("Application startup failed", error))
            throw error
        }
    }
}
