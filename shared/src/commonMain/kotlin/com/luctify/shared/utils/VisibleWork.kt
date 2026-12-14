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

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

suspend fun <T> Flow<T>.collectLatestWhileVisible(
    visible: Flow<Boolean>,
    action: suspend (T) -> Unit,
) {
    visible.distinctUntilChanged().collectLatest { active ->
        if (active) collectLatest(action)
    }
}
