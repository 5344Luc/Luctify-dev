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

import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import coil3.request.ImageResult

suspend fun Interceptor.Chain.withVideoArtworkFallback(result: ImageResult): ImageResult {
    if (result !is ErrorResult) return result
    val url = request.data as? String ?: return result
    val fallback = videoArtworkFallbackUrl(url) ?: return result
    return withRequest(
        request
            .newBuilder()
            .data(fallback)
            .memoryCacheKey(fallback)
            .diskCacheKey(fallback)
            .build(),
    ).proceed()
}
