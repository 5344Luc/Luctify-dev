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

package com.luctify.shared.db.entities

import androidx.room3.Entity

@Entity(tableName = "history_stat_exclusion", primaryKeys = ["kind", "value"])
data class HistoryStatExclusion(
    val kind: String,
    val value: String,
    val encodedValue: String = value,
)
