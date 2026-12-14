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

fun playlistTotalDuration(
    songs: List<SongItem>,
    hasMoreSongs: Boolean,
    loadedSongCount: Int = songs.size,
): Long? =
    songs
        .takeIf { !hasMoreSongs && it.isNotEmpty() && it.size == loadedSongCount }
        ?.takeIf { it.all { song -> song.duration != null && song.duration > 0 } }
        ?.sumOf { requireNotNull(it.duration) }
