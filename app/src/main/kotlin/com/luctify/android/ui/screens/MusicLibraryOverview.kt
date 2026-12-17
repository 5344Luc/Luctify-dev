@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.luctify.android.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luctify.android.viewmodels.LibraryViewModel
import com.luctify.shared.db.MusicDatabase
import com.luctify.shared.db.entities.KIND_CACHE
import com.luctify.shared.db.entities.toSongItem
import com.luctify.shared.model.*
import com.luctify.shared.model.toSongItem
import com.luctify.shared.settings.*
import com.luctify.shared.ui.components.LocalPlaylistArtwork
import com.luctify.shared.ui.components.PlayerMenuAction
import com.luctify.shared.ui.components.images.AsyncImage
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.menu.MediaMenuModel
import com.luctify.shared.ui.screens.LibraryFilter
import com.luctify.shared.ui.screens.LibraryItem
import com.luctify.shared.ui.screens.filterForLibrary
import com.luctify.shared.ui.screens.libraryContentText
import com.luctify.shared.ui.utils.artistArtworkShape
import sh.calvin.reorderable.ReorderableItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*

internal val LocalLibraryPinEnabled = staticCompositionLocalOf { false }

internal fun libraryKey(item: YTItem): String {
    val key = HiddenLibraryItem.from(item).key
    return "${key.type}:${key.id}"
}

internal fun pinKeys(value: String) = value.lineSequence().filter(String::isNotBlank).toSet()

@Composable
internal fun withLibraryPin(model: MediaMenuModel, item: YTItem, dismiss: () -> Unit): MediaMenuModel {
    if (!LocalLibraryPinEnabled.current || item.id.startsWith("auto:")) return model
    val key = libraryKey(item)
    val pinned = key in pinKeys(Settings.shared.musicLibraryPins)
    val action = PlayerMenuAction(LuctifyIcons.Filled.PushPin, if (pinned) "Unpin from library" else "Pin to library") {
        val pins = pinKeys(Settings.shared.musicLibraryPins)
        Settings.shared.musicLibraryPins = (if (pinned) pins - key else pins + key).joinToString("\n")
        dismiss()
    }
    return model.copy(actionGroups = listOf(listOf(action)) + model.actionGroups)
}

@Composable
internal fun LibraryChips(vm: LibraryViewModel, state: LazyListState = rememberLazyListState()) {
    val labels = libraryContentText().filterLabels
    val filters = LibraryFilter.entries.filterNot { it == LibraryFilter.PODCASTS && Settings.shared.hidePodcasts }
    val selected by vm.filter
    LaunchedEffect(selected) {
        val index = selected?.let { filters.indexOf(it) } ?: -1
        if (index >= 0) state.animateScrollToItem(index)
    }
    LazyRow(state = state, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filters, key = { it.name }) { filter ->
            MusicHeaderChip(
                label = labels.getValue(filter),
                selected = selected == filter,
                onClick = {
                    vm.collection.value = null
                    vm.filter.value = filter.takeUnless { selected == it }
                },
            )
        }
    }
}

internal fun recentLibraryItems(items: List<YTItem>) =
    items.filter { it.libraryAddedAt != null }.sortedByDescending { it.libraryAddedAt }.distinctBy(::libraryKey)

@Composable
internal fun MusicLibraryOverview(
    items: List<YTItem>, hidden: Set<HiddenLibraryItemKey>, database: MusicDatabase,
    loading: Boolean, error: Boolean, retry: () -> Unit, state: LazyListState, allState: LazyListState,
    top: Dp, bottom: Dp, viewModel: LibraryViewModel, desktop: Boolean,
    create: () -> Unit, openAuto: (String) -> Unit,
    open: (YTItem) -> Unit, menu: (YTItem) -> Unit, autoMenu: (String) -> Unit,
) {
    val version by BlockedContent.version.collectAsStateWithLifecycle()
    val hidePodcasts = Settings.shared.hidePodcasts
    val visible = remember(items, hidden, version, hidePodcasts) {
        BlockedContent.filterItems(items.filterForLibrary(null, hidden)).filter {
            when (it) {
                is SongItem -> it.karaokeTurn == null && !it.isPodcast
                is PlaylistItem -> !com.luctify.shared.db.isHistoryPlaylistId(it.id)
                is PodcastItem -> !hidePodcasts
                else -> it is ArtistItem || it is AlbumItem
            }
        }.distinctBy(::libraryKey)
    }
    val pins = Settings.shared.musicLibraryPins
    val pinned = remember(visible, pins) {
        val keys = pinKeys(pins)
        visible.filter { libraryKey(it) in keys }
    }
    val recent = remember(visible) { recentLibraryItems(visible) }
    var collection by viewModel.collection
    LaunchedEffect(collection) { if (collection == null) allState.scrollToItem(0) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var pickingArtists by rememberSaveable { mutableStateOf(false) }
    val findArtists = { pickingArtists = true }
    if (pickingArtists) {
        LibraryArtistPicker(database, visible.filterIsInstance<ArtistItem>().mapTo(mutableSetOf()) { it.id }) {
            pickingArtists = false
        }
    }
    val shortcuts = rememberShortcuts(hidden)
    if (editing) QuickEditor(shortcuts) { editing = false }
    val shelves = remember(visible) {
        listOf(
            Triple("Your Playlists", LibraryFilter.PLAYLISTS, visible.filterIsInstance<PlaylistItem>()),
            Triple("Your Artists", LibraryFilter.ARTISTS, visible.filterIsInstance<ArtistItem>()),
            Triple("Your Albums", LibraryFilter.ALBUMS, visible.filterIsInstance<AlbumItem>()),
            Triple("Your Podcasts", LibraryFilter.PODCASTS, visible.filterIsInstance<PodcastItem>()),
        )
    }
    BoxWithConstraints(Modifier.fillMaxSize().padding(top = top)) {
        val width = maxWidth
        val detail = collection
        LazyColumn(
            state = if (detail == null) state else allState,
            contentPadding = PaddingValues(top = 8.dp, bottom = bottom + 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (desktop) item { LibraryChips(viewModel) }
            if (loading && visible.isEmpty()) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (error && !loading) item { TextButton(onClick = retry) { Text("Couldn’t refresh library. Retry") } }
            if (detail != null) {
                item {
                    SectionTitle(detail) { TextButton(onClick = { collection = null }) { Text("Back") } }
                }
                val rows = if (detail == "Pinned") pinned else recent
                if (rows.isEmpty() && !loading) item {
                    Text("Long press a library item and choose Pin to library.", Modifier.padding(16.dp))
                }
                libraryRows(rows, open, menu)
            } else {
                item("quick") {
                    SectionTitle("Quick access") {
                        IconButton(onClick = { editing = true }) {
                            Icon(LuctifyIcons.Outlined.Edit, "Customize quick access")
                        }
                    }
                    QuickGrid(shortcuts, database, pinned.size, version, autoMenu) {
                        if (it == "pinned") collection = "Pinned" else openAuto(it)
                    }
                }
                shelves.forEach { (title, filter, entries) ->
                    val playlists = filter == LibraryFilter.PLAYLISTS
                    val artists = filter == LibraryFilter.ARTISTS
                    if (entries.isNotEmpty() || playlists || artists) item(filter.name) {
                        Column(Modifier.padding(top = 12.dp)) {
                            SectionTitle(title) {
                                if (playlists || artists) IconButton(onClick = if (artists) findArtists else create) {
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                        Icon(LuctifyIcons.Filled.Add, if (artists) "Add artists" else "Create playlist", Modifier.padding(5.dp).size(20.dp))
                                    }
                                }
                                SeeAll { viewModel.filter.value = filter }
                            }
                            if (entries.isEmpty() && !loading) {
                                FilledTonalButton(onClick = if (playlists) create else findArtists,
                                    modifier = Modifier.padding(horizontal = 16.dp)) {
                                    if (playlists) Icon(LuctifyIcons.Filled.Add, null)
                                    Text(if (playlists) "Create your first playlist" else "Find artists")
                                }
                            }
                            val size = if (artists) ((width - 56.dp) / 4).coerceIn(78.dp, 112.dp)
                                else ((width - 56.dp) / 3).coerceIn(100.dp, 160.dp)
                            if (playlists && entries.isNotEmpty()) {
                                PlaylistCarousel(entries, size, open, menu)
                            } else LazyRow(contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(if (artists) 8.dp else 12.dp)) {
                                items(entries, key = ::libraryKey) { entry -> Cover(entry, size, open, menu) }
                            }
                        }
                    }
                }
                if (recent.isNotEmpty()) {
                    item("recent") { SectionTitle("Recently added") { SeeAll { collection = "Recently added" } } }
                    libraryRows(recent.take(5), open, menu)
                }
            }
        }
    }
}

private fun LazyListScope.libraryRows(rows: List<YTItem>, open: (YTItem) -> Unit, menu: (YTItem) -> Unit) {
    items(rows, key = ::libraryKey) { item ->
        Box(Modifier.fillMaxWidth().combinedClickable(onClick = { open(item) }, onLongClick = { menu(item) })
            .padding(horizontal = 16.dp)) {
            LibraryItem("Artist", item, false, Modifier, isCurrent = false, isPlaying = false)
        }
    }
}

@Composable
private fun SectionTitle(title: String, actions: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        actions()
    }
}

@Composable
private fun SeeAll(action: () -> Unit) {
    TextButton(onClick = action, contentPadding = PaddingValues(horizontal = 4.dp)) {
        Text("See all")
        Icon(LuctifyIcons.Outlined.ChevronRight, null, Modifier.size(20.dp))
    }
}

private fun countLabel(n: Int, noun: String = "song") = "$n $noun" + if (n == 1) "" else "s"

@Composable
internal fun Cover(item: YTItem, size: Dp, open: (YTItem) -> Unit, menu: (YTItem) -> Unit, modifier: Modifier = Modifier) {
    val artist = item is ArtistItem
    val shape = if (artist) artistArtworkShape(item.id) else RoundedCornerShape(22.dp)
    Column(modifier.width(size).combinedClickable(onClick = { open(item) }, onLongClick = { menu(item) })) {
        val artwork = Modifier.size(size).clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh)
        if (item is PlaylistItem && item.customThumbnail.isNullOrBlank() && item.artworkThumbnails.isNotEmpty()) {
            LocalPlaylistArtwork(item.artworkThumbnails, artwork, item.thumbnail)
        } else {
            val url = (item as? PlaylistItem)?.customThumbnail?.takeIf { it.isNotBlank() } ?: item.displayThumbnailUrl
            if (url.isNullOrBlank()) Box(artwork, contentAlignment = Alignment.Center) {
                Icon(LuctifyIcons.Filled.LibraryMusic, null, Modifier.size(36.dp))
            } else AsyncImage(url = url, modifier = artwork, contentScale = ContentScale.Crop)
        }
        Text(item.displayTitle, Modifier.fillMaxWidth().padding(top = 5.dp),
            textAlign = if (artist) TextAlign.Center else TextAlign.Start,
            style = MaterialTheme.typography.titleSmall, fontWeight = if (artist) FontWeight.Medium else FontWeight.SemiBold,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        val subtitle = when (item) {
            is PlaylistItem -> item.songCount?.replace(",", "")?.toIntOrNull()?.let { countLabel(it) } ?: item.songCount
            is AlbumItem -> item.artists.joinToString { it.displayName }
            is PodcastItem -> item.author
            else -> null
        }
        if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private data class Shortcut(val id: String, val title: String, val icon: ImageVector, val color: Color, val shown: Boolean = true)

internal fun shortcutOrder(saved: String, defaults: List<String>): List<String> =
    (saved.split(",") + defaults).filter { it.removePrefix("-") in defaults }.distinctBy { it.removePrefix("-") }

@Composable
private fun rememberShortcuts(hidden: Set<HiddenLibraryItemKey>): List<Shortcut> {
    val settings = Settings.shared
    val defaults = remember {
        listOf(
            Shortcut("liked", "Liked songs", LuctifyIcons.Filled.Favorite, Color(0xFFE3185C)),
            Shortcut("downloaded", "Downloaded", LuctifyIcons.Outlined.Download, Color(0xFFFF9800)),
            Shortcut("top100", "My Top 100", LuctifyIcons.AutoMirrored.Outlined.TrendingUp, Color(0xFF64C544)),
            Shortcut("uploaded", "Uploaded", LuctifyIcons.Outlined.CloudUpload, Color(0xFF278AFF)),
            Shortcut("cached", "Cached", LuctifyIcons.Outlined.Cached, Color(0xFF9642EB)),
            Shortcut("pinned", "Pinned", LuctifyIcons.Filled.PushPin, Color(0xFFFF7246)),
        )
    }
    return shortcutOrder(settings.musicQuickAccess, defaults.map { it.id }).map { token ->
        val card = defaults.first { it.id == token.removePrefix("-") }
        val enabled = when (card.id) {
            "liked" -> settings.showLikedPlaylist
            "downloaded" -> settings.showDownloadedPlaylist
            "top100" -> settings.showTopPlaylist
            "uploaded" -> settings.showUploadedPlaylist
            "cached" -> settings.showCachedPlaylist
            else -> !token.startsWith("-")
        }
        card.copy(shown = enabled && HiddenLibraryItemKey(HiddenLibraryItemType.AUTO, card.id) !in hidden)
    }
}

internal fun shortcutColumns(widthDp: Float, fontScale: Float, count: Int): Int {
    val capacity = ((widthDp + 10) / (158 * fontScale.coerceAtLeast(1f))).toInt().coerceIn(1, 6)
    // Balance a full grid without stretching a single remaining shortcut across a tablet.
    return if (capacity in 4..5 && count > capacity) 3 else capacity
}

@Composable
private fun QuickGrid(cards: List<Shortcut>, database: MusicDatabase, pinned: Int, version: Int, autoMenu: (String) -> Unit, click: (String) -> Unit) {
    val shown = cards.filter { it.shown }
    if (shown.isEmpty()) return
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        val columns = shortcutColumns(maxWidth.value, LocalDensity.current.fontScale, shown.size)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            shown.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { card ->
                        val count = if (card.id == "pinned") pinned else {
                            val counts = remember(database, card.id, version) {
                                val dao = database.dao()
                                val live = when (card.id) {
                                    "liked" -> com.luctify.shared.state.SongLikeState.likedSongsFlow.map { BlockedContent.filterSongs(it).size }
                                    "uploaded" -> dao.uploadedSongsByNameAsc().map { it.size }
                                    "top100" -> dao.mostPlayedSongs(0L, limit = 100, toTimeStamp = Long.MAX_VALUE).map { rows ->
                                        BlockedContent.filterSongs(rows.map { it.toSongItem() }).size
                                    }
                                    else -> {
                                        val kind = if (card.id == "cached") KIND_CACHE else com.luctify.shared.db.entities.KIND_DOWNLOAD
                                        dao.cachedAudioByKind(kind).map { entries ->
                                            val songs = dao.getSongsByIds(entries.map { it.songId }).associateBy { it.id }
                                            BlockedContent.filterSongs(entries.map { it.toSongItem(songs[it.songId]) }).size
                                        }
                                    }
                                }
                                live.distinctUntilChanged().flowOn(Dispatchers.IO)
                            }
                            counts.collectAsStateWithLifecycle(initialValue = null).value
                        }
                        val colors = MaterialTheme.colorScheme
                        val dark = colors.surface.luminance() < 0.5f
                        val base = lerp(colors.surface, card.color, if (dark) .23f else .12f)
                        val ink = lerp(card.color, if (dark) Color.White else Color.Black, if (dark) .62f else .47f)
                        Surface(shape = RoundedCornerShape(18.dp), color = base,
                            contentColor = colors.onSurface, modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 64.dp)) {
                            Row(Modifier.combinedClickable(onClick = { click(card.id) },
                                onLongClick = if (card.id == "pinned") null else ({ autoMenu(card.id) })),
                                verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.width(64.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                    Box(Modifier.offset(x = (-7).dp).size(60.dp).scale(1.4f).clip(artistArtworkShape(card.id))
                                        .background(card.color.copy(alpha = .26f)))
                                    Box(Modifier.offset(x = 19.dp, y = 32.dp).size(36.dp).clip(CircleShape)
                                        .background(card.color.copy(alpha = .25f)))
                                    Icon(card.icon, null, Modifier.size(34.dp).rotate(if (card.id == "pinned") 40f else 0f), tint = ink)
                                }
                                Column(Modifier.padding(start = 4.dp, end = 5.dp, top = 6.dp, bottom = 6.dp)) {
                                    Text(card.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(count?.let { countLabel(it, if (card.id == "pinned") "item" else "song") } ?: "…",
                                        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun QuickEditor(cards: List<Shortcut>, close: () -> Unit) {
    val saver = remember(cards) {
        androidx.compose.runtime.saveable.Saver<List<Shortcut>, String>(
            save = { list -> list.joinToString(",") { if (it.shown) it.id else "-" + it.id } },
            restore = { saved ->
                shortcutOrder(saved, cards.map { it.id }).map { token ->
                    cards.first { it.id == token.removePrefix("-") }.copy(shown = !token.startsWith("-"))
                }
            },
        )
    }
    var draft by rememberSaveable(stateSaver = saver) { mutableStateOf(cards) }
    val state = rememberLazyListState()
    val reorder = sh.calvin.reorderable.rememberReorderableLazyListState(state) { from, to ->
        draft = draft.toMutableList().apply { add(to.index, removeAt(from.index)) }
    }
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
            Text("Customize quick access", style = MaterialTheme.typography.titleLarge)
            LazyColumn(Modifier.weight(1f, fill = false), state = state) {
                items(draft, key = { it.id }) { card ->
                    ReorderableItem(reorder, key = card.id) { dragging ->
                        Row(Modifier.fillMaxWidth().background(if (dragging) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(LuctifyIcons.Filled.DragHandle, "Move ${card.title}", Modifier.size(48.dp).draggableHandle().padding(12.dp))
                            Text(card.title, Modifier.weight(1f))
                            Switch(checked = card.shown, onCheckedChange = { enabled ->
                                draft = draft.map { if (it.id == card.id) it.copy(shown = enabled) else it }
                            })
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = {
                    val order = listOf("liked", "downloaded", "top100", "uploaded", "cached", "pinned")
                    draft = cards.sortedBy { order.indexOf(it.id) }.map { it.copy(shown = true) }
                }) {
                    Text("Reset")
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = close) { Text("Cancel") }
                Button(onClick = {
                    val settings = Settings.shared
                    draft.forEach { card ->
                        when (card.id) {
                            "liked" -> settings.showLikedPlaylist = card.shown
                            "downloaded" -> settings.showDownloadedPlaylist = card.shown
                            "top100" -> settings.showTopPlaylist = card.shown
                            "uploaded" -> settings.showUploadedPlaylist = card.shown
                            "cached" -> settings.showCachedPlaylist = card.shown
                        }
                        if (card.shown) HiddenLibraryItems.restore(HiddenLibraryItemKey(HiddenLibraryItemType.AUTO, card.id))
                    }
                    settings.musicQuickAccess = draft.joinToString(",") { if (it.shown) it.id else "-${it.id}" }
                    close()
                }) { Text("Save") }
            }
        }
    }
}
