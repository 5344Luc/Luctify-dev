package com.luctify.android

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupPresentationTest {
    private val startup = StartupPresentation(0L)
    private fun keep(time: Long, ready: Boolean = true) =
        startup.keepSplash(time, ready, recovering = false, restoringBackup = false)

    @Test
    fun restoredKaraokeOverHomeReleasesSplashWithoutMusicLayout() {
        startup.setDestination(homeRoute = true, showingKaraoke = true)
        startup.contentLaidOut = true
        assertFalse(keep(100))
    }

    @Test
    fun musicHomeWaitsForLayoutAndCacheWithinStartupBudget() {
        startup.setDestination(homeRoute = true, showingKaraoke = false)
        startup.contentLaidOut = true
        assertTrue(keep(100))
        startup.homeLaidOut = true
        assertTrue(keep(200))
        startup.homeCacheReady = true
        assertFalse(keep(300))
    }

    @Test
    fun absentHomeCannotBlockReadyContentIndefinitely() {
        startup.setDestination(homeRoute = true, showingKaraoke = false)
        assertTrue(keep(2000))
        startup.contentLaidOut = true
        assertTrue(keep(2000, ready = false))
        assertFalse(keep(2000))
    }
}
