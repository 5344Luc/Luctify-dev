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

import timber.log.Timber

actual object Logger {
    actual fun d(
        tag: String,
        message: String,
    ) {
        Timber.tag(tag).d(message)
    }

    actual fun i(
        tag: String,
        message: String,
    ) {
        Timber.tag(tag).i(message)
    }

    actual fun w(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        Timber.tag(tag).w(throwable, message)
    }

    actual fun e(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        Timber.tag(tag).e(throwable, message)
    }
}
