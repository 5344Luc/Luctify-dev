package com.luctify.shared.ui.settings

import com.luctify.shared.settings.Settings
import com.luctify.shared.ui.icons.LuctifyIcons
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PersonalizationTest {
    @Test
    fun modePreferencesSurviveReloadIndependently() {
        val store = MapSettings()
        val first = Settings(store)
        first.personalizeRecent = false
        first.personalizeRestart = true
        first.personalizeLocal = false
        val restored = Settings(store)
        assertFalse(restored.personalizeRecent)
        assertTrue(restored.personalizeRestart)
        assertFalse(restored.personalizeLocal)
        assertFalse(restored.hideRecentSearches)
        assertTrue(restored.expressiveMiniPlayerCookieArtwork)
    }

    @Test
    fun searchOpensNestedPageOnceAndKeepsLeafHighlight() {
        val parent = SettingsPageId.APPEARANCE
        val child = SettingsPageId.KARAOKE_QUEUE
        fun page(id: SettingsPageId, title: String, row: SettingsItemRegistration) =
            SettingsPageRegistration(id, title, icon = LuctifyIcons.Outlined.Palette, tone = SettingsTone.BLUE,
                groups = listOf(SettingsGroupRegistration("group", "", items = listOf(row))))
        val registry = SettingsUiRegistry(
            listOf(
                page(parent, "Personalization", SettingsItemRegistration("link", "Queue",
                    control = SettingsControl.NAVIGATION, destination = child)),
                page(child, "Queue", SettingsItemRegistration("art", "Artwork", control = SettingsControl.SWITCH)),
            ),
            listOf(SettingsRootGroupRegistration("Look & feel", listOf(parent))),
        )
        assertEquals(child, settingsSearchResults(registry, "queue", false).single().page.id)
        val leaf = settingsSearchResults(registry, "artwork", false).single()
        assertEquals("art", leaf.item?.id)
        assertEquals("Personalization › Queue", leaf.breadcrumb)
    }
}
