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

package com.luctify.shared.crash

import java.util.concurrent.atomic.AtomicBoolean

class FatalCrashHandler(
    private val fallback: Thread.UncaughtExceptionHandler?,
    private val handoff: (Thread, Throwable) -> Unit,
) : Thread.UncaughtExceptionHandler {
    private val handling = AtomicBoolean()

    override fun uncaughtException(
        thread: Thread,
        error: Throwable,
    ) {
        if (!handling.compareAndSet(false, true)) {
            fallback?.uncaughtException(thread, error)
            return
        }
        try {
            handoff(thread, error)
        } catch (failure: Throwable) {
            fallback?.uncaughtException(thread, failure)
        }
    }
}
