package com.luctify.android.ui.components

import com.luctify.shared.settings.Settings
import com.russhwolf.settings.MapSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
@org.robolectric.annotation.Config(manifest = org.robolectric.annotation.Config.NONE, sdk = [33])
class DrawerPreferencesTest {
    @Test
    fun drawerResetPreservesModeProfileCollectionsAndPlayer() {
        val store = MapSettings()
        Settings(store).apply {
            restoreKaraoke = true
            localProfileName = "Louie"
            karaokeSongbooks = "saved books"
            expressiveMiniPlayerCookieArtwork = false
            drawerCompact = true
            drawerReverseKaraoke = true
            drawerActivity = false
            drawerIllustration = false
        }
        Settings(store).apply {
            assertTrue(drawerCompact)
            assertTrue(drawerReverseKaraoke)
            assertFalse(drawerReverseMusic)
            assertFalse(drawerActivity)
            resetDrawerPreferences()
        }
        Settings(store).apply {
            assertFalse(drawerCompact)
            assertFalse(drawerReverseKaraoke)
            assertTrue(drawerActivity)
            assertTrue(drawerIllustration)
            assertTrue(restoreKaraoke)
            assertEquals("Louie", localProfileName)
            assertEquals("saved books", karaokeSongbooks)
            assertFalse(expressiveMiniPlayerCookieArtwork)
        }
    }
}
