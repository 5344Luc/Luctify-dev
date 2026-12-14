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

package com.luctify.shared.listentogether

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

internal suspend fun observeHostPlayback(
    changes: Flow<Boolean>,
    intervalMs: Long,
    publish: suspend () -> Unit,
) {
    changes.collectLatest { playing ->
        publish()
        while (playing) {
            delay(intervalMs)
            publish()
        }
    }
}
