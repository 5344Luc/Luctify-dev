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

package com.luctify.shared.ui.tv

internal data class TvReorderScrollTarget(
    val key: String,
    val previousIndex: Int,
) {
    fun listIndex(
        keys: List<String>,
        leadingItems: Int,
    ): Int? {
        val index = keys.indexOf(key)
        return index.takeIf { it >= 0 && it != previousIndex }?.plus(leadingItems)
    }
}
