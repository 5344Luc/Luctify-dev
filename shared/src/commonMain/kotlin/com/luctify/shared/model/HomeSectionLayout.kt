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

enum class HomeSectionLayout {
    GRID,
    VIDEOS,
    LIST,
}

fun List<YTItem>.homeSectionLayout(): HomeSectionLayout =
    when {
        isVideoShelf() -> HomeSectionLayout.VIDEOS
        isNotEmpty() && all { it is PlaylistItem || it is AlbumItem || it is PodcastItem || it is ArtistItem } -> HomeSectionLayout.GRID
        else -> HomeSectionLayout.LIST
    }
