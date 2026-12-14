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

fun String.isSyncablePlaylistId(): Boolean {
    val id = removePrefix("VL")
    return !id.startsWith("auto:") && (id.isEditablePlaylistId() || id.startsWith("OLAK") || id.startsWith("RDCL"))
}
