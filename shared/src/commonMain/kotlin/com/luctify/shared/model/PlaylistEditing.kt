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

fun String.isEditablePlaylistId(): Boolean {
    val id = removePrefix("VL")
    return id.isNotBlank() &&
        id !in setOf("LM", "SE", "liked", "downloaded") &&
        listOf("VL", "MPRE", "OLAK", "RD", "FE", "MPSP", "LP", "LM:").none { id.startsWith(it) }
}

val PlaylistItem.canEdit: Boolean
    get() = isEditable && (isLocal || id.isEditablePlaylistId())
