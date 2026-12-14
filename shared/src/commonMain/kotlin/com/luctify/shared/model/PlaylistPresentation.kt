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

package com.luctify.shared.model

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

data class PlaylistPresentationOptions(
    val sort: PlaylistSongSort = PlaylistSongSort.ORIGINAL,
    val direction: SortDirection = SortDirection.ASCENDING,
    val reorder: Boolean = false,
    val query: String = "",
    val listeningTimes: Map<String, Long> = emptyMap(),
)

data class PlaylistPresentation(
    val songs: List<SongItem> = emptyList(),
    val keys: List<String> = emptyList(),
    val indexByKey: Map<String, Int> = emptyMap(),
)

suspend fun preparePlaylistPresentation(
    songs: List<SongItem>,
    options: PlaylistPresentationOptions,
): PlaylistPresentation {
    val context = currentCoroutineContext()
    context.ensureActive()
    val ordered =
        if (options.reorder) {
            songs
        } else {
            songs.sortedForPlaylist(
                options.sort,
                options.direction,
                listeningTimes = options.listeningTimes,
            )
        }
    context.ensureActive()
    val displayed = ordered.filterForPlaylistSearch(options.query)
    context.ensureActive()
    val keys = displayed.playlistLazyItemKeys()
    context.ensureActive()
    return PlaylistPresentation(displayed, keys, keys.withIndex().associate { (index, key) -> key to index })
}
