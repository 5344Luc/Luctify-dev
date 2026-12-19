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

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.luctify.android.R
import com.luctify.shared.model.SongItem
import com.luctify.shared.playback.MusicQueueEntry
import com.luctify.shared.ui.icons.LuctifyIcons

// KaraokeMode publishes the visible entries. Actions retain only their queue keys.
internal class KaraokePlayerState {
    var current by mutableStateOf<MusicQueueEntry?>(null)
    var next by mutableStateOf<MusicQueueEntry?>(null)
    var singers by mutableStateOf(emptyList<KaraokeSinger>())
    var defaultPhoto by mutableStateOf<String?>(null)
    var selectedKey by mutableStateOf<Long?>(null)
    var currentSingerKey by mutableStateOf<Long?>(null)
    var modalVisible by mutableStateOf(false)
    val snackbar = SnackbarHostState()
}

@Composable
internal fun KaraokeMicrophone(tint: Color = MaterialTheme.colorScheme.primary) {
    Icon(painterResource(R.drawable.karaoke_symbol_mic_external_on_filled), null, Modifier.size(24.dp), tint)
}

private val artistSeparator = Regex("""\s+[-–—]\s+""")

internal fun SongItem.playerCredits(): KaraokeDisplay {
    val display = karaokeDisplay(this)
    val parts = display.title.split(artistSeparator, limit = 2)
    if (parts.size != 2 || parts.any { it.isBlank() } || customTitle != null || canonicalTitle != null) return display
    return KaraokeDisplay(parts.last(), parts.first())
}

@Composable
internal fun RowScope.SingerIdentity(song: SongItem, state: KaraokePlayerState, compact: Boolean = false) {
    val turn = song.karaokeTurn
    val name = song.queueSingerName().ifBlank { "Unassigned" }
    val profile = state.singers.find { it.id == turn?.singerId }
    KaraokeSingerAvatar(turn?.singerName.orEmpty().ifBlank { name }, profile?.profilePhoto(state.defaultPhoto), 28.dp)
    if (!compact) Text(name, Modifier.weight(1f, fill = false).padding(start = 6.dp), style = MaterialTheme.typography.labelLarge,
        maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun KaraokeUpNext(state: KaraokePlayerState) {
    val entry = state.next
    val colors = MaterialTheme.colorScheme
    SnackbarHost(state.snackbar)
    if (entry == null) {
        Spacer(Modifier.navigationBarsPadding())
        return
    }
    val song = entry.song
    val info = remember(song) { song.playerCredits() }
    val open = { state.selectedKey = entry.key }
    Surface(onClick = open, shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = colors.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center) {
            Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .widthIn(max = 620.dp).fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    KaraokeMicrophone()
                    Text("Up next", Modifier.padding(start = 6.dp).weight(1f), color = colors.primary,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Surface(shape = CircleShape, color = colors.surfaceBright, modifier = Modifier.widthIn(max = 172.dp)) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center) { SingerIdentity(song, state) }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KaraokeArtwork(song, Modifier.fillMaxWidth(.25f).aspectRatio(16f / 9f), 10.dp)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(info.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(info.artist, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(open) { Icon(LuctifyIcons.Outlined.MoreVert, "Actions for ${info.title}") }
                }
            }
        }
    }
}
