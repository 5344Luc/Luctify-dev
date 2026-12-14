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

package com.luctify.shared.playback

import com.metrolist.innertubex.sabr.findSabrProtocolException
import java.io.IOException

fun Throwable.isMediaTransportFailure(): Boolean {
    if (findSabrProtocolException() != null) return true
    val visited = mutableSetOf<Throwable>()
    var current: Throwable? = this
    while (current != null && visited.add(current)) {
        if (current is IOException) return true
        current = current.cause
    }
    return false
}
