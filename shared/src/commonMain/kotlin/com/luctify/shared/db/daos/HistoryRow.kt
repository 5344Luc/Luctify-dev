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

package com.luctify.shared.db.daos

import androidx.room3.Embedded
import com.luctify.shared.db.entities.Event

data class HistoryRow(
    @Embedded val event: Event,
    val title: String,
    val artists: String?,
    val album: String?,
    val duration: Long?,
    val thumbnailUrl: String?,
    val snapshotEventId: Long?,
    val snapshotTitle: String?,
    val snapshotArtists: String?,
    val snapshotAlbum: String?,
    val snapshotDuration: Long?,
    val snapshotThumbnailUrl: String?,
    val snapshotToken: String?,
    val snapshotArtistNamesJson: String?,
    val snapshotAlbumId: String?,
    val catalogAlbumId: String?,
)
