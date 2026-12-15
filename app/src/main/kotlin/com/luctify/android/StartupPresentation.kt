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

package com.luctify.android

import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalStartupPresentation = staticCompositionLocalOf<StartupPresentation?> { null }

internal class StartupPresentation(
    private val startedAtMs: Long,
) {
    var contentLaidOut = false
    var homeRequired = false
        private set
    var homeLaidOut = false
    var homeCacheReady = false
    var avatarReady = true

    fun setDestination(homeRoute: Boolean, showingKaraoke: Boolean) {
        // Karaoke replaces the navigation host while Home can still be its top route.
        homeRequired = homeRoute && !showingKaraoke
    }

    fun keepSplash(
        nowMs: Long,
        startupReady: Boolean,
        recovering: Boolean,
        restoringBackup: Boolean,
    ): Boolean {
        if (recovering || restoringBackup) return false
        if (!startupReady || !contentLaidOut) return true
        val waitingForHome = homeRequired && (!homeLaidOut || !homeCacheReady)
        return nowMs - startedAtMs < 1_200L && (!avatarReady || waitingForHome)
    }
}
