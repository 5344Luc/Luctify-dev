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

package com.luctify.shared.youtube.benchmark

import com.luctify.shared.youtube.playback.PlaybackResource
import io.ktor.client.HttpClient

interface PlaybackBenchmarkPlayer {
    val failure: Throwable?

    suspend fun prepare(
        resource: PlaybackResource,
        httpClient: HttpClient,
        onResponseStatus: (Int) -> Unit,
    ): Boolean

    suspend fun play()

    suspend fun seekTo(positionMs: Long)

    suspend fun currentPosition(): Long

    suspend fun duration(): Long

    suspend fun isPlaying(): Boolean

    suspend fun wantsPlayback(): Boolean

    suspend fun close()
}
