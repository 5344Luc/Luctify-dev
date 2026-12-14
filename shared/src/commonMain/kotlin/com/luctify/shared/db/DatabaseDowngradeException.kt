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

package com.luctify.shared.db

import com.luctify.shared.generated.resources.Res
import com.luctify.shared.generated.resources.database_downgrade
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString

class DatabaseDowngradeException(
    val databaseVersion: Int,
    val supportedVersion: Int,
) : IllegalStateException(runBlocking { getString(Res.string.database_downgrade) })

fun checkDatabaseVersion(version: Int) {
    if (version > DATABASE_VERSION) throw DatabaseDowngradeException(version, DATABASE_VERSION)
}
