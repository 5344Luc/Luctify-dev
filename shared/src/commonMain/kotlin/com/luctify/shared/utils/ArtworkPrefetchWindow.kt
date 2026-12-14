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

class ArtworkPrefetchWindow<T>(
    private val enqueue: (String) -> T,
    private val dispose: (T) -> Unit,
) {
    private val requests = mutableMapOf<String, T>()

    fun update(urls: List<String>) {
        val wanted = urls.toSet()
        val departing = requests.keys.filterNot { it in wanted }
        departing.forEach { requests.remove(it)?.let(dispose) }
        urls.forEach { url -> requests.getOrPut(url) { enqueue(url) } }
    }

    fun clear() {
        requests.values.forEach(dispose)
        requests.clear()
    }
}
