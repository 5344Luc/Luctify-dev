/*
 * Luctify — Music Streaming & Karaoke
 *
 * Author: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña
 *
 * Original implementation for Luctify.
 */

package com.luctify.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onSizeChanged
import com.luctify.shared.ui.utils.artworkVerticalProgressiveBlur
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import com.luctify.shared.ui.navigation.AdaptiveLayout
import com.luctify.shared.ui.navigation.AdaptiveNavigationItem
import com.luctify.shared.ui.navigation.AdaptiveNavigationScaffold
import com.luctify.shared.ui.navigation.isNavigationBar
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.luctify.android.R
import com.luctify.shared.listentogether.network.UserInfo
import com.luctify.android.playback.PlayerConnection
import com.luctify.shared.model.SongItem
import com.luctify.shared.ui.components.images.AsyncImage
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.utils.formatDuration
import kotlin.math.max
import kotlin.math.min

private val KaraokeLight = lightColorScheme(
    primary = Color(0xFF104733),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD0DCB6),
    onPrimaryContainer = Color(0xFF102419),
    secondary = Color(0xFF425F49),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E8D4),
    onSecondaryContainer = Color(0xFF18261A),
    background = Color(0xFFFAF7F0),
    onBackground = Color(0xFF121610),
    surface = Color(0xFFFAF7F0),
    onSurface = Color(0xFF121610),
    onSurfaceVariant = Color(0xFF42483D),
    surfaceVariant = Color(0xFFE8EADB),
    surfaceContainerLowest = Color(0xFFFFFDF8),
    surfaceContainerLow = Color(0xFFF5F3EA),
    surfaceContainer = Color(0xFFEEEEE2),
    surfaceContainerHigh = Color(0xFFE8EADB),
    surfaceContainerHighest = Color(0xFFE2E6D4),
    outline = Color(0xFF777F70),
    outlineVariant = Color(0xFFDDDCD1),
)

private val KaraokeDark = darkColorScheme(
    primary = Color(0xFFBEDBA6),
    onPrimary = Color(0xFF172B19),
    primaryContainer = Color(0xFF3A5434),
    onPrimaryContainer = Color(0xFFF0F6E9),
    secondary = Color(0xFFB4C8AE),
    onSecondary = Color(0xFF243525),
    secondaryContainer = Color(0xFF3A4A3A),
    onSecondaryContainer = Color(0xFFEAF2E3),
    background = Color(0xFF242B23),
    onBackground = Color(0xFFF0F3E8),
    surface = Color(0xFF242B23),
    onSurface = Color(0xFFF0F3E8),
    onSurfaceVariant = Color(0xFFCBD4C3),
    surfaceVariant = Color(0xFF364135),
    surfaceContainerLowest = Color(0xFF1F261E),
    surfaceContainerLow = Color(0xFF2C342A),
    surfaceContainer = Color(0xFF323C31),
    surfaceContainerHigh = Color(0xFF394438),
    surfaceContainerHighest = Color(0xFF414C3E),
    outline = Color(0xFF9BA695),
    outlineVariant = Color(0xFF495347),
)

internal fun karaokeColorScheme(artwork: ColorScheme?, dark: Boolean): ColorScheme {
    val base = if (dark) KaraokeDark else KaraokeLight
    if (artwork == null) return base

    // Keep surface tones stable when an artwork or Material You palette generates very dark neutrals.
    val tinted = artwork.copy(
        background = lerp(base.background, artwork.background, 0.3f),
        onBackground = base.onBackground,
        surface = lerp(base.surface, artwork.surface, 0.3f),
        onSurface = base.onSurface,
        surfaceVariant = lerp(base.surfaceVariant, artwork.surfaceVariant, 0.3f),
        onSurfaceVariant = base.onSurfaceVariant,
        surfaceContainerLowest = lerp(base.surfaceContainerLowest, artwork.surfaceContainerLowest, 0.3f),
        surfaceContainerLow = lerp(base.surfaceContainerLow, artwork.surfaceContainerLow, 0.3f),
        surfaceContainer = lerp(base.surfaceContainer, artwork.surfaceContainer, 0.3f),
        surfaceContainerHigh = lerp(base.surfaceContainerHigh, artwork.surfaceContainerHigh, 0.3f),
        surfaceContainerHighest = lerp(base.surfaceContainerHighest, artwork.surfaceContainerHighest, 0.3f),
        inverseSurface = base.inverseSurface,
        inverseOnSurface = base.inverseOnSurface,
        inversePrimary = base.inversePrimary,
        outline = base.outline,
        outlineVariant = base.outlineVariant,
    )
    val surfaces = listOf(tinted.background, tinted.surface, tinted.surfaceVariant, tinted.surfaceContainerLowest,
        tinted.surfaceContainerLow, tinted.surfaceContainer, tinted.surfaceContainerHigh, tinted.surfaceContainerHighest)
    if (surfaces.any { !karaokeTextReadable(tinted.onSurface, it) || !karaokeTextReadable(tinted.onSurfaceVariant, it) }) return base

    val primaryReadable = karaokeTextReadable(tinted.onPrimary, tinted.primary) &&
        surfaces.all { karaokeTextReadable(tinted.primary, it) }
    val selectedReadable = karaokeTextReadable(tinted.onPrimaryContainer, tinted.primaryContainer)
    val secondaryReadable = karaokeTextReadable(tinted.onSecondaryContainer, tinted.secondaryContainer)
    return tinted.copy(
        primary = if (primaryReadable) tinted.primary else base.primary,
        onPrimary = if (primaryReadable) tinted.onPrimary else base.onPrimary,
        primaryContainer = if (selectedReadable) tinted.primaryContainer else base.primaryContainer,
        onPrimaryContainer = if (selectedReadable) tinted.onPrimaryContainer else base.onPrimaryContainer,
        secondaryContainer = if (secondaryReadable) tinted.secondaryContainer else base.secondaryContainer,
        onSecondaryContainer = if (secondaryReadable) tinted.onSecondaryContainer else base.onSecondaryContainer,
    )
}

private fun karaokeTextReadable(foreground: Color, background: Color): Boolean {
    if (foreground.alpha != 1f || background.alpha != 1f) return false
    val a = foreground.luminance()
    val b = background.luminance()
    return (max(a, b) + 0.05f) / (min(a, b) + 0.05f) >= 4.5f
}

internal val LocalKaraokeTop = androidx.compose.runtime.compositionLocalOf { 0.dp }
internal val LocalKaraokeBottom = androidx.compose.runtime.compositionLocalOf { 0.dp }

@Composable
internal fun KaraokeScaffold(
    tab: KaraokeTab,
    onSelectTab: (KaraokeTab) -> Unit,
    layout: AdaptiveLayout,
    floatingNavigation: Boolean,
    queueCount: Int,
    modifier: Modifier = Modifier,
    dock: (@Composable () -> Unit)?,
    overlayContent: Boolean,
    header: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val destinations = KaraokeTab.entries.map { item ->
        val (label, outline, filled) = when (item) {
            KaraokeTab.SING -> Triple("Sing", R.drawable.karaoke_symbol_mic_external_on, R.drawable.karaoke_symbol_mic_external_on_filled)
            KaraokeTab.SEARCH -> Triple("Search", R.drawable.nav_music_search0, R.drawable.nav_music_search1)
            KaraokeTab.QUEUE -> Triple("Queue", R.drawable.karaoke_symbol_shuffle, R.drawable.karaoke_symbol_shuffle_filled)
            KaraokeTab.SONGBOOK -> Triple("Songbook", R.drawable.karaoke_symbol_menu_book, R.drawable.karaoke_symbol_menu_book_filled)
        }
        AdaptiveNavigationItem(
            key = item,
            label = label,
            icon = ImageVector.vectorResource(outline),
            selectedIcon = ImageVector.vectorResource(filled),
            badgeCount = if (item == KaraokeTab.QUEUE) queueCount else 0,
        )
    }
    val rail = !layout.navigationSuiteType.isNavigationBar
    var occupied by remember(layout.navigationSuiteType, floatingNavigation) { mutableStateOf(0.dp) }
    AdaptiveNavigationScaffold(
        layout = layout,
        items = destinations,
        selectedKey = tab,
        onSelect = onSelectTab,
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)),
        floatingNavigation = floatingNavigation,
        onFloatingNavigationOccupiedHeightChanged = { occupied = it },
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationBarContainerColor = Color.Transparent,
            navigationRailContainerColor = Color.Transparent,
        ),
        isSidebarExpanded = false,
        isSidebarExpandable = false,
        navigationItemVerticalArrangement = Arrangement.Center,
    ) {
        val density = LocalDensity.current
        var headerPx by remember { androidx.compose.runtime.mutableIntStateOf(0) }
        var dockPx by remember(dock != null) { androidx.compose.runtime.mutableIntStateOf(0) }
        var heightPx by remember { androidx.compose.runtime.mutableIntStateOf(0) }
        val headerHeight = with(density) { headerPx.toDp() }
        val navHeight = if (floatingNavigation) occupied else 0.dp
        val bottom = navHeight + with(density) { dockPx.toDp() }
        val fadePx = with(density) { 20.dp.toPx() }
        val contentHeight = heightPx.coerceAtLeast(1).toFloat()
        val blurStart = ((headerPx - fadePx) / contentHeight).coerceIn(0f, 1f)
        val blurEnd = (headerPx / contentHeight).coerceIn(0f, 1f)
        Box(
            Modifier.fillMaxSize()
                .then(if (rail) Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)) else Modifier)
                .onSizeChanged { heightPx = it.height },
        ) {
            // Keep the bars stationary. Only list insets reserve space so scrolled artwork passes behind them.
            val insetTop = overlayContent && tab != KaraokeTab.SEARCH
            Box(
                Modifier.fillMaxSize()
                    .artworkVerticalProgressiveBlur(
                        topStartFraction = blurStart,
                        topEndFraction = blurEnd,
                        bottomStartFraction = 1f,
                        bottomEndFraction = 1f,
                        maxRadius = 14.dp,
                        enabled = insetTop && headerPx > 0 && blurEnd > blurStart,
                    )
                    .padding(top = if (insetTop) 0.dp else headerHeight, bottom = if (overlayContent) 0.dp else bottom),
            ) {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalKaraokeTop provides if (insetTop) headerHeight else 0.dp,
                    LocalKaraokeBottom provides if (overlayContent) bottom else 0.dp,
                    content = content,
                )
            }
            // Both effects end at the header inset where the genre chips start.
            if (insetTop && headerPx > 0) {
                val surface = MaterialTheme.colorScheme.surface
                Box(
                    Modifier.fillMaxWidth().height(headerHeight)
                        .background(
                            Brush.verticalGradient(
                                0f to surface.copy(alpha = .82f),
                                (headerPx - fadePx).coerceAtLeast(0f) / headerPx to surface.copy(alpha = .64f),
                                1f to surface.copy(alpha = 0f),
                            ),
                        ),
                )
            }
            Box(
                Modifier.align(Alignment.TopCenter)
                    .onSizeChanged { headerPx = it.height }
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) { header() }
            if (dock != null) {
                Box(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = navHeight)
                        .fillMaxWidth().onSizeChanged { dockPx = it.height },
                    contentAlignment = Alignment.Center,
                ) { dock() }
            }
        }
    }
}

@Composable
internal fun KaraokeTopAppBar(
    singer: KaraokeSinger,
    avatar: String?,
    singerMenuExpanded: Boolean,
    onSwitch: () -> Unit,
    members: List<UserInfo>,
    hasRoom: Boolean,
    localMemberId: String?,
    onRoom: () -> Unit,
    singerMenu: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        val narrow = maxWidth < 322.dp || (maxWidth < 420.dp && LocalDensity.current.fontScale > 1.35f)
        val selectorWidth = (maxWidth * 0.34f).coerceAtMost(180.dp)
        Row(Modifier.widthIn(max = 1160.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box {
                Surface(onClick = onSwitch, shape = CircleShape, color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                    modifier = Modifier.widthIn(max = selectorWidth).heightIn(min = 48.dp)
                        .semantics { contentDescription = "Switch singer, ${singer.name}" }) {
                    Row(Modifier.padding(start = 4.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        KaraokeSingerAvatar(singer.name, avatar, 32.dp)
                        if (!narrow) Text(singer.name, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(if (singerMenuExpanded) LuctifyIcons.Outlined.KeyboardArrowUp else LuctifyIcons.Outlined.KeyboardArrowDown,
                            contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                singerMenu()
            }
            Text("Luctify Karaoke", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (hasRoom && !narrow) {
                KaraokeRoomMemberStrip(members, localMemberId, avatar, onRoom)
            } else {
                val label = if (hasRoom) "Open room" else "Host"
                Surface(onClick = onRoom, shape = CircleShape, color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = label }) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.karaoke_symbol_cast), contentDescription = null, modifier = Modifier.size(20.dp))
                        if (!narrow) Text("Host", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
internal fun KaraokeArtwork(song: SongItem?, modifier: Modifier, radius: Dp = 12.dp) {
    Box(
        modifier.clip(RoundedCornerShape(radius)).background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(LuctifyIcons.Outlined.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
        if (!song?.thumbnail.isNullOrBlank()) AsyncImage(song?.thumbnail, modifier = Modifier.matchParentSize())
    }
}

@Composable
internal fun KaraokePlaybackButton(
    playing: Boolean,
    onClick: () -> Unit,
    size: Dp = 52.dp,
    loading: Boolean = false,
    reconnecting: Boolean = false,
    retry: Boolean = false,
) {
    val description = when {
        reconnecting -> "Pause"
        loading -> "Loading video"
        retry -> "Retry playback"
        playing -> "Pause"
        else -> "Play"
    }
    Surface(
        onClick = onClick,
        enabled = !loading || reconnecting,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.size(size).semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (reconnecting) {
                Icon(LuctifyIcons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(29.dp))
            } else if (loading) {
                CircularProgressIndicator(Modifier.size(23.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
            } else if (retry) {
                BookIcon(R.drawable.karaoke_symbol_refresh, modifier = Modifier.size(24.dp))
            } else Icon(
                if (playing) LuctifyIcons.Rounded.Pause else LuctifyIcons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(if (size >= 60.dp) 38.dp else 29.dp),
            )
        }
    }
}

@Composable
internal fun KaraokeDock(song: SongItem, connection: PlayerConnection, expanded: Boolean, playing: Boolean, onOpen: () -> Unit) {
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics { contentDescription = "Open player for ${song.title}" },
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KaraokeArtwork(song, Modifier.size(if (expanded) 64.dp else 54.dp))
            Column(Modifier.weight(if (expanded) 0.8f else 1f)) {
                Text(song.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                KaraokeArtist(song)
            }
            if (expanded) {
                KaraokeSeekBar(song.id, connection, Modifier.weight(1.25f))
                IconButton(onClick = connection::skipToPrevious) {
                    Icon(LuctifyIcons.Rounded.SkipPrevious, contentDescription = "Previous song")
                }
            }
            KaraokePlaybackButton(playing, connection::togglePlayPause)
            if (expanded) {
                IconButton(onClick = connection::skipToNext) {
                    Icon(LuctifyIcons.Rounded.SkipNext, contentDescription = "Next song")
                }
                IconButton(onClick = onOpen) {
                    Icon(LuctifyIcons.Outlined.MoreVert, contentDescription = "Open full player")
                }
            }
        }
    }
}

@Composable
internal fun KaraokeMiniPlayer(
    song: SongItem,
    connection: PlayerConnection,
    playing: Boolean,
    loading: Boolean,
    reconnecting: Boolean,
    retry: Boolean,
    hasNext: Boolean,
    onOpen: () -> Unit,
    onUpcoming: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val credits = remember(song) { karaokeDisplay(song) }
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier.widthIn(max = 1160.dp).fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
        shape = shape,
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                    .pointerInput(onOpen) {
                        var distance = 0f
                        detectVerticalDragGestures(
                            onDragStart = { distance = 0f },
                            onDragEnd = { if (distance < -28.dp.toPx()) onOpen() },
                        ) { _, drag -> distance += drag }
                    }
                    .combinedClickable(onClickLabel = "Open full player", onLongClickLabel = "Playback actions",
                        onLongClick = onUpcoming, onClick = onOpen)
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                KaraokeArtwork(song, Modifier.size(50.dp), 11.dp)
                Column(Modifier.weight(1f)) {
                    Text(credits.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (credits.artist.isNotBlank()) Text(credits.artist, style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    KaraokeMiniProgress(connection)
                }
            }
            KaraokePlaybackButton(playing, connection::togglePlayPause, size = 48.dp,
                loading = loading, reconnecting = reconnecting, retry = retry)
            IconButton(onClick = connection::skipToNext, enabled = hasNext) {
                Icon(LuctifyIcons.Rounded.SkipNext, contentDescription = "Next song")
            }
        }
    }
}

@Composable
private fun KaraokeMiniProgress(connection: PlayerConnection) {
    val position by connection.currentPosition.collectAsStateWithLifecycle()
    val duration by connection.duration.collectAsStateWithLifecycle()
    val progress = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
    val colors = MaterialTheme.colorScheme
    Box(Modifier.padding(top = 5.dp).fillMaxWidth().height(3.dp).clip(CircleShape).background(colors.surfaceContainerHighest)) {
        Box(Modifier.fillMaxWidth(progress).fillMaxHeight().clip(CircleShape).background(colors.primary))
    }
}

@Composable
internal fun KaraokeArtist(song: SongItem, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    val artist = song.artists.joinToString(", ") { it.name }
    if (artist.isNotBlank()) {
        Text(artist, style = MaterialTheme.typography.bodyMedium, color = color,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun KaraokeNowPlaying(
    song: SongItem?,
    connection: PlayerConnection?,
    playing: Boolean,
    expanded: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        if (song == null || connection == null) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Now playing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Choose a song to start singing.", style = MaterialTheme.typography.bodyMedium)
            }
        } else if (expanded) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(onClick = onOpen, shape = RoundedCornerShape(14.dp)) {
                    KaraokeArtwork(song, Modifier.fillMaxWidth().aspectRatio(1.36f))
                }
                KaraokeCurrentSong(song, expanded = true)
                KaraokeSeekBar(song.id, connection, activeColor = colors.onSecondaryContainer)
                val shuffled by connection.shuffleModeEnabled.collectAsStateWithLifecycle()
                val repeat by connection.repeatMode.collectAsStateWithLifecycle()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(
                        onClick = connection::toggleShuffle,
                        modifier = Modifier.clip(CircleShape).background(if (shuffled) colors.primaryContainer else Color.Transparent),
                    ) {
                        Icon(LuctifyIcons.Rounded.Shuffle, contentDescription = if (shuffled) "Turn shuffle off" else "Turn shuffle on",
                            tint = if (shuffled) colors.onPrimaryContainer else colors.onSecondaryContainer)
                    }
                    IconButton(onClick = connection::skipToPrevious) {
                        Icon(LuctifyIcons.Rounded.SkipPrevious, contentDescription = "Previous song")
                    }
                    KaraokePlaybackButton(playing, connection::togglePlayPause, size = 64.dp)
                    IconButton(onClick = connection::skipToNext) {
                        Icon(LuctifyIcons.Rounded.SkipNext, contentDescription = "Next song")
                    }
                    IconButton(
                        onClick = connection::cycleRepeatMode,
                        modifier = Modifier.clip(CircleShape)
                            .background(if (repeat == Player.REPEAT_MODE_OFF) Color.Transparent else colors.primaryContainer),
                    ) {
                        Icon(
                            if (repeat == Player.REPEAT_MODE_ONE) LuctifyIcons.Rounded.RepeatOne else LuctifyIcons.Rounded.Repeat,
                            contentDescription = when (repeat) {
                                Player.REPEAT_MODE_ONE -> "Repeat one"
                                Player.REPEAT_MODE_ALL -> "Repeat all"
                                else -> "Repeat off"
                            },
                            tint = if (repeat == Player.REPEAT_MODE_OFF) colors.onSecondaryContainer else colors.onPrimaryContainer,
                        )
                    }
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(onClick = onOpen, shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.semantics { contentDescription = "Open full player" }) {
                    KaraokeArtwork(song, Modifier.size(112.dp))
                }
                Column(Modifier.weight(1f)) { KaraokeCurrentSong(song, expanded = false) }
                KaraokePlaybackButton(playing, connection::togglePlayPause)
            }
        }
    }
}

@Composable
private fun KaraokeCurrentSong(song: SongItem, expanded: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("Now playing", style = MaterialTheme.typography.labelLarge)
        Text(
            song.title,
            style = if (expanded) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        KaraokeArtist(song, color = MaterialTheme.colorScheme.onSecondaryContainer)
        song.karaokeTurn?.let { turn ->
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.karaoke_symbol_mic_external_on_filled), contentDescription = null, modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Text("Singing · ${turn.singerName}", style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun KaraokeSeekBar(
    songId: String,
    connection: PlayerConnection,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
) {
    val position by connection.currentPosition.collectAsStateWithLifecycle()
    val duration by connection.duration.collectAsStateWithLifecycle()
    var seekFraction by remember(songId) { mutableStateOf<Float?>(null) }
    val fraction = seekFraction ?: if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(formatDuration((duration * fraction).toLong()), style = MaterialTheme.typography.labelMedium)
        Slider(
            fraction,
            onValueChange = { seekFraction = it },
            onValueChangeFinished = {
                seekFraction?.let { connection.seekTo((duration * it).toLong()) }
                seekFraction = null
            },
            enabled = duration > 0,
            colors = SliderDefaults.colors(thumbColor = activeColor, activeTrackColor = activeColor,
                inactiveTrackColor = activeColor.copy(alpha = 0.28f)),
            modifier = Modifier.weight(1f).semantics { contentDescription = "Playback position" },
        )
        Text(formatDuration(duration), style = MaterialTheme.typography.labelMedium)
    }
}
