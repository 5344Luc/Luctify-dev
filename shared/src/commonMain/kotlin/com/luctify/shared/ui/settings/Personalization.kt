package com.luctify.shared.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.luctify.shared.generated.resources.*
import com.luctify.shared.settings.*
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.settings.SettingsPageId.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun karaokeDisplayOptions(): List<SettingsItemRegistration> = with(Settings.shared) {
    listOf(
        toggle("sing", stringResource(Res.string.personalize_sing), personalizeSing) { personalizeSing = it },
        toggle("mixes", stringResource(Res.string.personalize_mixes), personalizeMixes) { personalizeMixes = it },
        toggle("art", stringResource(Res.string.personalize_art), personalizeArt) { personalizeArt = it },
        toggle("counts", stringResource(Res.string.personalize_counts), personalizeCounts) { personalizeCounts = it },
        toggle("recent", stringResource(Res.string.personalize_recent), personalizeRecent) { personalizeRecent = it },
        toggle("suggest", stringResource(Res.string.personalize_suggest), personalizeSuggest) { personalizeSuggest = it },
        toggle("restart", stringResource(Res.string.personalize_restart), personalizeRestart) { personalizeRestart = it },
    )
}

private fun toggle(id: String, label: String, value: Boolean, change: (Boolean) -> Unit) =
    SettingsItemRegistration(id, label, control = SettingsControl.SWITCH, checked = value, onCheckedChange = change)

private fun group(id: String, title: String, items: List<SettingsItemRegistration>) =
    SettingsGroupRegistration(id, title, items = items)

@Composable
internal fun SettingsUiRegistry.personalized(host: SharedSettingsHost): SettingsUiRegistry {
    val settings = Settings.shared
    val updated = pages.associateBy { it.id }.toMutableMap()
    val appearance = updated.getValue(APPEARANCE)
    fun rename(id: SettingsPageId, label: String) {
        updated[id]?.let { updated[id] = it.copy(title = label) }
    }
    rename(CONTENT, stringResource(Res.string.personalize_language))
    rename(PLAYER, stringResource(Res.string.personalize_player))
    rename(PRIVACY, stringResource(Res.string.personalize_privacy))
    rename(STORAGE, stringResource(Res.string.personalize_storage))
    rename(BACKUP_RESTORE, stringResource(Res.string.personalize_backup))
    rename(ABOUT, stringResource(Res.string.personalize_about))

    fun root(title: String, vararg ids: SettingsPageId) =
        SettingsRootGroupRegistration(title, ids.filter { id -> rootGroups.any { id in it.pages } })

    val roots = listOf(
        root(stringResource(Res.string.personalize_look), APPEARANCE, CONTENT),
        root(stringResource(Res.string.personalize_listen), PLAYER, LYRICS),
        root(stringResource(Res.string.personalize_data), PRIVACY, STORAGE, BACKUP_RESTORE),
        root(stringResource(Res.string.personalize_app), ANDROID_AUTO, SUPPORTED_LINKS, UPDATES, ABOUT, DEVTOOLS),
    )

    // Move the registered controls intact, including availability, callbacks and validation.
    fun take(page: SettingsPageId, vararg ids: String): List<SettingsGroupRegistration> {
        val source = updated[page] ?: return emptyList()
        val selected = mutableListOf<SettingsGroupRegistration>()
        updated[page] = source.copy(groups = source.groups.mapNotNull { g ->
            val (moved, rest) = g.items.partition { g.id in ids || it.id in ids }
            if (moved.isNotEmpty()) selected += g.copy(items = moved)
            if (rest.isEmpty()) null else g.copy(items = rest)
        })
        return selected
    }
    fun link(id: SettingsPageId, name: String? = null): SettingsItemRegistration? {
        val page = updated[id] ?: return null
        return SettingsItemRegistration("open:$id", name ?: page.title, control = SettingsControl.NAVIGATION, destination = id)
    }
    fun destination(id: SettingsPageId, title: String, icon: ImageVector, groups: List<SettingsGroupRegistration>): SettingsItemRegistration? {
        if (groups.isEmpty()) return null
        updated[id] = SettingsPageRegistration(id, title, icon = icon, tone = appearance.tone, groups = groups)
        return link(id)
    }
    val icons = LuctifyIcons.Outlined
    val density = take(APPEARANCE, "displayDensity").flatMap { it.items }
    val haptics = take(APPEARANCE_NAVIGATION, "haptics").flatMap { it.items }
    val dynamic = take(APPEARANCE, "materialYou").flatMap { it.items }
    val fonts = take(APPEARANCE, "fonts").flatMap { it.items }
    val library = take(APPEARANCE, "libraryGrid", "libraryGridColumns") + take(CONTENT_HOME, "autoPlaylists")
    val now = take(APPEARANCE, "playerAppearance").flatMap { it.items }
    val navigation = take(APPEARANCE, "subpages").flatMap { it.items }
    val search = take(PRIVACY, "hideRecentSearches") + take(APPEARANCE_NAVIGATION, "voiceSearch") +
        group("discovery", "", listOf(
            toggle("showIdentifyBanner", stringResource(Res.string.pref_show_identify_banner), settings.showIdentifyBanner) { settings.showIdentifyBanner = it },
            toggle("showMusicMoods", stringResource(Res.string.pref_show_music_moods), settings.showMusicMoods) { settings.showMusicMoods = it },
            toggle("showMusicGenres", stringResource(Res.string.pref_show_music_genres), settings.showMusicGenres) { settings.showMusicGenres = it },
        ))
    val history = take(PRIVACY, "historyPlaylists", "historyDuration") +
        group("weekly", "", listOf(toggle("showHistorySummary", stringResource(Res.string.pref_show_history_summary), settings.showHistorySummary) { settings.showHistorySummary = it }))
    take(CONTENT, "subpage:CONTENT_HOME")
    val home = updated.remove(CONTENT_HOME)?.groups.orEmpty() + take(PRIVACY, "hiddenHomeItems")
    val theme = destination(THEME_DETAILS, stringResource(Res.string.personalize_theme), icons.Palette,
        take(APPEARANCE, "theme"))
    updated[THEME_DETAILS]?.let {
        updated[THEME_DETAILS] = it.copy(searchTerms = listOf(
            stringResource(Res.string.theme_mode_dark), stringResource(Res.string.theme_mode_light),
            stringResource(Res.string.pure_black), stringResource(Res.string.settings_theme_color),
        ))
    }
    val appearanceRows = buildList {
        theme?.let { add(it.copy(valueLabel = when (settings.themeMode) {
            ThemeMode.AUTO -> stringResource(Res.string.audio_quality_auto)
            ThemeMode.DARK -> stringResource(Res.string.theme_mode_dark)
            ThemeMode.LIGHT -> stringResource(Res.string.theme_mode_light)
            ThemeMode.PURE_BLACK -> stringResource(Res.string.pure_black)
        })) }
        addAll(dynamic.map { it.copy(title = stringResource(Res.string.personalize_colors), description = null) })
        addAll(fonts.map { it.copy(description = null) })
    }
    val music = listOfNotNull(
        destination(CONTENT_HOME, stringResource(Res.string.personalize_home), icons.Home, home),
        destination(MUSIC_HISTORY, stringResource(Res.string.personalize_history), icons.History, history),
        destination(MUSIC_LIBRARY, stringResource(Res.string.personalize_library), icons.LibraryMusic, library),
        destination(MUSIC_LOCAL, stringResource(Res.string.personalize_files), icons.MusicNote,
            listOf(group("local", "", listOf(
                toggle("showLocalSummary", stringResource(Res.string.pref_show_local_summary), settings.showLocalSummary) { settings.showLocalSummary = it },
                toggle("local", stringResource(Res.string.personalize_local), settings.personalizeLocal) {
                settings.personalizeLocal = it
            })))),
        destination(MUSIC_SEARCH, stringResource(Res.string.personalize_search), icons.Search,
            search.mapIndexed { index, g -> g.copy(id = "search$index") }),
        destination(MUSIC_NOW, stringResource(Res.string.personalize_now), icons.PlayArrow,
            now.filterNot { it.destination == MINI_PLAYER_STYLE }.takeIf { it.isNotEmpty() }?.let { listOf(group("player", "", it)) }.orEmpty()),
        link(MINI_PLAYER_STYLE, stringResource(Res.string.personalize_mini)),
    )
    val options = karaokeDisplayOptions()
    fun section(id: SettingsPageId, title: String, icon: ImageVector, vararg keys: String) =
        destination(id, title, icon, listOf(group(id.name, "", options.filter { it.id in keys })))
    val karaoke = listOfNotNull(
        section(KARAOKE_SING, stringResource(Res.string.personalize_ksing), icons.MusicNote, "sing", "mixes"),
        destination(KARAOKE_STATS, stringResource(Res.string.singing_stats), icons.Equalizer,
            listOf(group("singing", "", listOf(
                toggle("singingSummary", stringResource(Res.string.singing_summary), settings.singingSummary) { settings.singingSummary = it },
                toggle("singingActivity", stringResource(Res.string.singing_activity), settings.singingActivity) { settings.singingActivity = it },
                toggle("singingStreak", stringResource(Res.string.singing_streak), settings.singingStreak) { settings.singingStreak = it },
                toggle("singingRankings", stringResource(Res.string.singing_rankings), settings.singingRankings) { settings.singingRankings = it },
                toggle("singingArtists", stringResource(Res.string.singing_artists), settings.singingArtists) { settings.singingArtists = it },
                toggle("singingHabits", stringResource(Res.string.singing_habits), settings.singingHabits) { settings.singingHabits = it },
                toggle("singingMilestones", stringResource(Res.string.singing_milestones), settings.singingMilestones) { settings.singingMilestones = it },
                toggle("singingAnimations", stringResource(Res.string.singing_animations), settings.singingAnimations) { settings.singingAnimations = it },
                toggle("singingRemember", stringResource(Res.string.singing_remember), settings.singingRemember) { settings.singingRemember = it },
            )))),
        section(KARAOKE_QUEUE, stringResource(Res.string.personalize_queue), LuctifyIcons.AutoMirrored.Outlined.QueueMusic, "art"),
        section(KARAOKE_BOOK, stringResource(Res.string.personalize_book), icons.MenuBook, "counts"),
        section(KARAOKE_SEARCH, stringResource(Res.string.personalize_ksearch), icons.Search, "recent", "suggest"),
        section(KARAOKE_PLAYER, stringResource(Res.string.personalize_kplayer), icons.PlayArrow, "restart"),
    )
    val drawerOptions = with(Settings.shared) {
        listOfNotNull(
            toggle("drawer_Illustration", stringResource(Res.string.drawer_illustration), drawerIllustration) { drawerIllustration = it },
            toggle("drawer_Cookie", stringResource(Res.string.drawer_cookie), drawerCookie) { drawerCookie = it },
            toggle("drawer_Aware", stringResource(Res.string.drawer_aware), drawerAware) { drawerAware = it },
            toggle("drawer_Motion", stringResource(Res.string.drawer_motion), drawerMotion) { drawerMotion = it },
            toggle("drawer_Activity", stringResource(Res.string.drawer_activity), drawerActivity) { drawerActivity = it },
            if (listenTogetherEnabled) {
                toggle("drawer_reverse_music", stringResource(Res.string.drawer_reverse_music), drawerReverseMusic) { drawerReverseMusic = it }
            } else null,
            toggle("drawer_reverse_karaoke", stringResource(Res.string.drawer_reverse_karaoke), drawerReverseKaraoke) { drawerReverseKaraoke = it },
            toggle("drawer_Compact", stringResource(Res.string.drawer_compact), drawerCompact) { drawerCompact = it },
            SettingsItemRegistration("drawer_restore", stringResource(Res.string.drawer_restore), control = SettingsControl.ACTION, onClick = {
                drawerReverseMusic = false
                drawerReverseKaraoke = false
            }),
            SettingsItemRegistration("drawer_reset", stringResource(Res.string.drawer_reset), control = SettingsControl.ACTION, onClick = {
                resetDrawerPreferences()
            }),
        )
    }
    val reset = destination(RESET_PERSONALIZATION, stringResource(Res.string.personalize_reset), icons.Replay, listOf(resetOptions()))
    updated[APPEARANCE] = appearance.copy(title = stringResource(Res.string.personalize_personal), groups = listOf(
        group("appearance", stringResource(Res.string.personalize_appearance), appearanceRows + (density + haptics + navigation).map { it.copy(description = null) }),
        group("music", stringResource(Res.string.personalize_music), music),
        group("karaoke", stringResource(Res.string.personalize_karaoke), karaoke),
        group("drawer", stringResource(Res.string.drawer_title), drawerOptions),
    ) + updated.getValue(APPEARANCE).groups + group("reset", "", listOfNotNull(reset)))
    val hub = updated.getValue(APPEARANCE)
    updated[APPEARANCE] = hub.copy(groups = hub.groups.map { g ->
        g.copy(items = g.items.map { row ->
            val target = row.destination
            val icon = target?.let { updated[it]?.icon } ?: icons.Tune
            row.copy(badge = target?.let { host.customPageIcons[it] } ?: { tint ->
                androidx.compose.material3.Icon(icon, null, tint = tint)
            })
        })
    })
    return SettingsUiRegistry(updated.values.toList(), roots)
}

@Composable
private fun resetOptions(): SettingsGroupRegistration {
    val resetLabel = stringResource(Res.string.reset)
    fun action(id: String, label: String, message: String, reset: () -> Unit) =
        SettingsItemRegistration(id, label, control = SettingsControl.ACTION, valueLabel = resetLabel, confirmationMessage = message, onClick = reset)
    fun appearance() = with(Settings.shared) {
        themeMode = defaultValue(this::themeMode)
        materialYouEnabled = defaultValue(this::materialYouEnabled)
        dynamicTheme = defaultValue(this::dynamicTheme)
        luctifyDarkTheme = defaultValue(this::luctifyDarkTheme)
        luctifyAccent = defaultValue(this::luctifyAccent)
        selectedThemeColor = defaultValue(this::selectedThemeColor)
        themePaletteStyle = defaultValue(this::themePaletteStyle)
        densityScaleFactor = defaultValue(this::densityScaleFactor)
        enableLandscapeScaling = defaultValue(this::enableLandscapeScaling)
        enableHapticFeedback = defaultValue(this::enableHapticFeedback)
        uiEnhancements = defaultValue(this::uiEnhancements)
    }
    fun music() = with(Settings.shared) {
        homeSectionVisibility = defaultValue(this::homeSectionVisibility)
        showLikedPlaylist = defaultValue(this::showLikedPlaylist)
        showDownloadedPlaylist = defaultValue(this::showDownloadedPlaylist)
        showTopPlaylist = defaultValue(this::showTopPlaylist)
        showUploadedPlaylist = defaultValue(this::showUploadedPlaylist)
        showCachedPlaylist = defaultValue(this::showCachedPlaylist)
        hideRecentSearches = defaultValue(this::hideRecentSearches)
        voiceSearchEnabled = defaultValue(this::voiceSearchEnabled)
        personalizeLocal = defaultValue(this::personalizeLocal)
        showLocalSummary = defaultValue(this::showLocalSummary)
        showHistorySummary = defaultValue(this::showHistorySummary)
        showIdentifyBanner = defaultValue(this::showIdentifyBanner)
        showMusicMoods = defaultValue(this::showMusicMoods)
        showMusicGenres = defaultValue(this::showMusicGenres)
        historyPlaylistsEnabled = defaultValue(this::historyPlaylistsEnabled)
        historyDuration = defaultValue(this::historyDuration)
        playerType = defaultValue(this::playerType)
        playerThumbnailStyle = defaultValue(this::playerThumbnailStyle)
        playerBackgroundStyle = defaultValue(this::playerBackgroundStyle)
        sliderStyle = defaultValue(this::sliderStyle)
        sliderTrackThicknessDp = defaultValue(this::sliderTrackThicknessDp)
        showPlayerCastButton = defaultValue(this::showPlayerCastButton)
        showPlayerVideoButton = defaultValue(this::showPlayerVideoButton)
        cropAlbumArt = defaultValue(this::cropAlbumArt)
        swapPlayerControls = defaultValue(this::swapPlayerControls)
        immersivePlayer = defaultValue(this::immersivePlayer)
    }
    fun karaoke() = with(Settings.shared) {
        singingSummary = defaultValue(this::singingSummary)
        singingActivity = defaultValue(this::singingActivity)
        singingStreak = defaultValue(this::singingStreak)
        singingRankings = defaultValue(this::singingRankings)
        singingArtists = defaultValue(this::singingArtists)
        singingHabits = defaultValue(this::singingHabits)
        singingMilestones = defaultValue(this::singingMilestones)
        singingAnimations = defaultValue(this::singingAnimations)
        singingRemember = defaultValue(this::singingRemember)
        singingPeriod = defaultValue(this::singingPeriod)
        personalizeSing = defaultValue(this::personalizeSing)
        personalizeMixes = defaultValue(this::personalizeMixes)
        personalizeArt = defaultValue(this::personalizeArt)
        personalizeCounts = defaultValue(this::personalizeCounts)
        personalizeRecent = defaultValue(this::personalizeRecent)
        personalizeSuggest = defaultValue(this::personalizeSuggest)
        personalizeRestart = defaultValue(this::personalizeRestart)
    }
    val a = stringResource(Res.string.personalize_da)
    val m = stringResource(Res.string.personalize_dm)
    val k = stringResource(Res.string.personalize_dk)
    return group("reset", "", listOf(
        action("appearance", stringResource(Res.string.personalize_ra), a, ::appearance),
        action("music", stringResource(Res.string.personalize_rm), m, ::music),
        action("karaoke", stringResource(Res.string.personalize_rk), k, ::karaoke),
        action("all", stringResource(Res.string.personalize_all), "$a\n\n$m\n\n$k") {
            appearance()
            music()
            karaoke()
        },
    ))
}
