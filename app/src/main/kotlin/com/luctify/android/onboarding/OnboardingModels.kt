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

package com.luctify.android.onboarding

import androidx.compose.ui.graphics.vector.ImageVector

internal enum class OnboardingDestination {
    HOME,
    LOGIN,
    BACKUP_RESTORE,
}

internal data class OnboardingAccount(
    val service: String,
    val displayName: String,
    val imageUrl: String?,
    val fallbackIcon: ImageVector,
    val fetchGoogleImage: Boolean = false,
    val fetchLastFmImage: Boolean = false,
)
