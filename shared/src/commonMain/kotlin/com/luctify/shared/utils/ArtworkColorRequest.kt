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

import coil3.request.ImageRequest
import coil3.size.Precision

fun ImageRequest.Builder.artworkColors(url: String): ImageRequest.Builder {
    val source = artworkColorSourceUrl(url)
    // Palette sampling must not depend on which display sizes the image loader has already cached.
    return data(source)
        .size(128, 128)
        .precision(Precision.EXACT)
        .memoryCacheKey("artwork-colors:$source")
        .diskCacheKey(source)
}
