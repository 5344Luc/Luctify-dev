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

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luctify.android.R
import com.luctify.android.playback.*
import com.luctify.shared.model.SongItem
import com.luctify.shared.model.isLive
import com.luctify.shared.settings.Settings
import com.luctify.shared.ui.components.images.AsyncImage
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.utils.artistArtworkShape
import kotlinx.coroutines.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

@Composable
internal fun RankRow(
    index: Int, rank: PerformanceRank, song: (SongItem) -> Unit, queue: (List<SongItem>) -> Unit,
    selected: Boolean? = null, toggle: () -> Unit = {},
) {
    val item = rank.song
    val display = remember(item) { karaokeDisplay(item) }
    Row(Modifier.fillMaxWidth().combinedClickable(
        onClick = { if (selected != null) toggle() else song(item) },
        onLongClick = { song(item) },
    ).padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        if (selected != null) Checkbox(selected, onCheckedChange = null)
        else Text(index.toString(), Modifier.widthIn(min = 22.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        Box(Modifier.size(48.dp).clip(artistArtworkShape(item.id)).background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center) {
            Icon(LuctifyIcons.Rounded.MusicNote, null)
            if (item.thumbnail != null) AsyncImage(item.thumbnail, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        }
        Column(Modifier.weight(1f)) {
            Text(display.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(display.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(stringResource(R.string.ss_count, rank.count), style = MaterialTheme.typography.titleMedium)
        if (selected == null) FilledTonalIconButton(onClick = { queue(listOf(item)) }, enabled = !item.isUnavailable && !item.isLive) {
            Icon(LuctifyIcons.AutoMirrored.Filled.PlaylistAdd, stringResource(R.string.ss_queue))
        }
    }
}

@Composable
internal fun SingingRankings(
    report: SingingReport, singer: KaraokeSinger, artist: String, song: (SongItem) -> Unit,
    queue: (List<SongItem>) -> Unit, save: (KaraokeCollection?, String, List<SongItem>) -> Unit,
) {
    var search by rememberSaveable { mutableStateOf(artist) }
    var sort by rememberSaveable { mutableIntStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    var selecting by rememberSaveable { mutableStateOf(false) }
    val selected = remember { mutableStateMapOf<String, Boolean>() }
    var saving by remember { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    val labels = listOf(R.string.ss_most,R.string.ss_recent,R.string.ss_alpha,R.string.ss_time)
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val rows = remember(search, sort, report, locale) {
        val filtered = report.ranked.withIndex().filter {
            val display = karaokeDisplay(it.value.song)
            display.title.contains(search.trim(),true) || display.artist.contains(search.trim(),true)
        }
        when (sort) {
            1 -> filtered.sortedByDescending { it.value.latest }
            2 -> filtered.sortedBy { karaokeDisplay(it.value.song).title.lowercase(locale) }
            3 -> filtered.sortedByDescending { it.value.elapsed }
            else -> filtered
        }
    }
    BackHandler(selecting && !saving) { selecting = false; selected.clear() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text(stringResource(R.string.ss_search)) }, shape = CircleShape)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                TextButton(onClick = { menu = true }) {
                    Text(stringResource(labels[sort]))
                    Icon(LuctifyIcons.Outlined.KeyboardArrowDown,null)
                }
                DropdownMenu(menu,{ menu = false }) {
                    labels.forEachIndexed { i, label ->
                        DropdownMenuItem(text = { Text(stringResource(label)) },onClick = { sort = i; menu = false })
                    }
                }
            }
            TextButton(onClick = { selecting = !selecting; selected.clear() }) {
                Text(stringResource(if (selecting) R.string.ss_cancel else R.string.ss_select))
            }
        }
        if (selecting) Button(onClick = { saving = true }, enabled = selected.isNotEmpty()) { Text(stringResource(R.string.ss_save)) }
        if (rows.isEmpty()) Text(stringResource(R.string.ss_noresult))
        LazyColumn {
            items(rows,key = { it.value.song.id }) { (index, rank) ->
                val id = rank.song.id
                RankRow(index+1,rank,song,queue, if (selecting) id in selected else null) {
                    if (selected.remove(id) == null) selected[id] = true
                }
            }
        }
    }
    if (saving) {
        fun commit(collection: KaraokeCollection?) {
            save(collection, name.trim(), report.ranked.map { it.song }.filter { it.id in selected })
            saving = false
            selecting = false
            selected.clear()
            name = ""
        }
        AlertDialog(onDismissRequest = { saving = false }, title = { Text(stringResource(R.string.ss_save)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    singer.collections.forEach { collection ->
                        TextButton(onClick = { commit(collection) }) { Text(collection.name) }
                    }
                    OutlinedTextField(name,{ name = it },singleLine = true,label = { Text(stringResource(R.string.ss_collection)) })
                }
            },
            confirmButton = { TextButton(onClick = { commit(null) }, enabled = name.isNotBlank() && singer.collections.none { it.name.equals(name.trim(),true) }) { Text(stringResource(R.string.ss_save)) } },
            dismissButton = { TextButton(onClick = { saving = false }) { Text(stringResource(R.string.ss_cancel)) } })
    }
}
