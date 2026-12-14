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

package com.luctify.shared.playlist

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object PlaylistChanges {
    private val changes = MutableSharedFlow<String>(extraBufferCapacity = 64)
    val flow = changes.asSharedFlow()

    suspend fun notifyChanged(id: String) {
        changes.emit(id.removePrefix("VL"))
    }
}
