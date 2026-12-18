@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.luctify.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.luctify.android.onboarding.fetchDynamicStarterArtists
import com.luctify.shared.db.MusicDatabase
import com.luctify.shared.model.ArtistItem
import com.luctify.shared.model.SearchFilter
import com.luctify.shared.settings.BlockedContent
import com.luctify.shared.settings.HiddenLibraryItem
import com.luctify.shared.settings.HiddenLibraryItems
import com.luctify.shared.state.GlobalYouTubeRepository
import com.luctify.shared.state.setArtistSubscribed
import com.luctify.shared.ui.components.images.AsyncImage
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.utils.artistArtworkShape
import kotlinx.coroutines.CancellationException
import com.luctify.shared.generated.resources.Res
import com.luctify.shared.generated.resources.artist_more
import com.luctify.shared.generated.resources.artist_retry_more
import org.jetbrains.compose.resources.stringResource
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun LibraryArtistPicker(database: MusicDatabase, followed: Set<String>, close: () -> Unit) {
    val repository = GlobalYouTubeRepository.instance
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf("") }
    var suggestions by remember { mutableStateOf<List<ArtistItem>?>(null) }
    var results by remember { mutableStateOf<List<ArtistItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var retry by remember { mutableIntStateOf(0) }
    val pending = remember { mutableStateMapOf<String, Boolean>() }
    val added = remember { mutableStateMapOf<String, Boolean>() }
    var followError by remember { mutableStateOf<String?>(null) }
    val term = query.trim()
    var continuation by remember(term) { mutableStateOf<String?>(null) }
    var moreRequest by remember(term) { mutableIntStateOf(0) }
    var loadingMore by remember(term) { mutableStateOf(false) }
    var moreFailed by remember(term) { mutableStateOf(false) }
    val expandedArtists = remember(term) { mutableStateMapOf<String, Boolean>() }
    val consumed = remember(term) { mutableSetOf<String>() }
    LaunchedEffect(term, retry) {
        loading = true
        failed = false
        results = emptyList()
        try {
            val artists = if (term.isEmpty()) {
                suggestions ?: fetchDynamicStarterArtists(forLibrary = true).map {
                    ArtistItem(it.id, it.name, it.thumbnailUrl)
                }.also { if (it.isNotEmpty()) suggestions = it }
            } else {
                delay(300)
                repository.searchFiltered(term, SearchFilter.ARTIST, recordSearchHistory = false)
                    .also { continuation = it.continuation?.takeIf(String::isNotBlank) }
                    .items.filterIsInstance<ArtistItem>()
            }
            currentCoroutineContext().ensureActive()
            results = artists.filter { it.id.isNotBlank() && !BlockedContent.isArtistBlocked(it.id) }.distinctBy { it.id }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
        loading = false
    }

    // Expand the discovery graph on demand. Search pages use the provider's own cursor.
    LaunchedEffect(term, moreRequest) {
        if (moreRequest == 0) return@LaunchedEffect
        loadingMore = true
        moreFailed = false
        try {
            val seen = results.mapTo(mutableSetOf()) { it.id }
            fun eligible(item: ArtistItem) = item.id.isNotBlank() && item.title.isNotBlank() &&
                !BlockedContent.isArtistBlocked(item.id) && seen.add(item.id)
            if (term.isBlank()) {
                val seeds = (added.keys + followed + results.map { it.id }).distinct()
                    .filterNot { it in expandedArtists || BlockedContent.isArtistBlocked(it) }
                for (id in seeds.take(4)) {
                    val page = repository.getArtist(id).sections.values.flatten().filterIsInstance<ArtistItem>()
                    currentCoroutineContext().ensureActive()
                    expandedArtists[id] = true
                    val additions = page.filter(::eligible)
                    if (additions.isNotEmpty()) {
                        results = results + additions
                        suggestions = results
                        break
                    }
                }
            } else {
                val cursor = continuation ?: return@LaunchedEffect
                val page = repository.searchFiltered(term, SearchFilter.ARTIST, continuation = cursor, allowOfflineFallback = false)
                currentCoroutineContext().ensureActive()
                consumed.add(cursor)
                continuation = page.continuation?.takeIf { it.isNotBlank() && it !in consumed }
                results = results + page.items.filterIsInstance<ArtistItem>().filter(::eligible)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            moreFailed = true
        } finally {
            loadingMore = false
        }
    }

    fun follow(artist: ArtistItem) {
        if (artist.id in pending || artist.id in added || artist.id in followed) return
        pending[artist.id] = true
        followError = null
        scope.launch {
            try {
                if (database.setArtistSubscribed(repository, artist.id, artist.title, true, artist.thumbnail)) {
                    HiddenLibraryItems.restore(HiddenLibraryItem.from(artist).key)
                    added[artist.id] = true
                } else followError = artist.title
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                followError = artist.title
            } finally {
                pending.remove(artist.id)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = close,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.88f).padding(horizontal = 16.dp).imePadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Add artists", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                FilledTonalButton(onClick = close, enabled = pending.isEmpty()) { Text("Done") }
            }
            Text(
                "Tap to add artists. If signed in, you'll also follow them on YouTube Music.",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), shape = CircleShape,
                placeholder = { Text("Search artists") },
                leadingIcon = { Icon(LuctifyIcons.Outlined.Search, null) },
            )
            followError?.let { Text("Couldn’t add $it. Tap the artist to retry.", color = MaterialTheme.colorScheme.error) }
            when {
                loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                failed || (results.isEmpty() && term.isEmpty()) ->
                    TextButton(onClick = { retry++ }) { Text("Couldn’t load artists. Retry") }
                results.isEmpty() -> Text("No matching artists. Try another name.")
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(results, key = { it.id }) { artist ->
                        val saved = artist.id in followed || artist.id in added
                        val busy = artist.id in pending
                        Surface(
                            onClick = { follow(artist) }, enabled = !saved && !busy,
                            shape = androidx.compose.ui.graphics.RectangleShape, color = androidx.compose.ui.graphics.Color.Transparent,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box {
                                    val art = Modifier.fillMaxWidth().aspectRatio(1f).clip(artistArtworkShape(artist.id))
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                    if (artist.thumbnail.isNullOrBlank()) {
                                        Box(art, contentAlignment = Alignment.Center) {
                                            Text(artist.title.take(1), style = MaterialTheme.typography.headlineMedium)
                                        }
                                    } else AsyncImage(url = artist.thumbnail, modifier = art, contentScale = ContentScale.Crop)
                                    Surface(Modifier.align(Alignment.BottomEnd), shape = CircleShape,
                                        color = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest) {
                                        if (busy) CircularProgressIndicator(Modifier.padding(6.dp).size(18.dp))
                                        else Icon(if (saved) LuctifyIcons.Filled.Check else LuctifyIcons.Filled.Add,
                                            if (saved) "Following" else "Follow", Modifier.padding(5.dp).size(20.dp))
                                    }
                                }
                                Text(artist.title, Modifier.padding(top = 6.dp, bottom = 4.dp), style = MaterialTheme.typography.titleSmall,
                                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    val hasMore = if (term.isEmpty()) results.any { it.id !in expandedArtists } else continuation != null
                    if (hasMore) item(span = { GridItemSpan(maxLineSpan) }) {
                        if (loadingMore) LinearProgressIndicator(Modifier.fillMaxWidth())
                        else TextButton(onClick = { moreRequest++ }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(if (moreFailed) Res.string.artist_retry_more else Res.string.artist_more))
                        }
                    }
                }
            }
        }
    }
}
