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

/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.luctify.shared.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.luctify.shared.generated.resources.*
import com.luctify.shared.ui.components.images.AsyncImage
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.theme.luctifyAccent
import com.luctify.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun KaraokePlayerContent(
    song: PlayerViewModel.SongUiModel?,
    next: PlayerViewModel.QueueItemUiModel?,
    liked: Boolean,
    onClose: () -> Unit,
    onCast: () -> Unit,
    onMenu: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onQueue: () -> Unit,
    adjustments: @Composable RowScope.() -> Unit,
    video: @Composable BoxScope.() -> Unit,
    transport: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Surface(color = colors.surface, modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().widthIn(max = 620.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                IconButton(onClose, Modifier.align(Alignment.CenterStart)) {
                    Icon(LuctifyIcons.Outlined.KeyboardArrowDown, stringResource(Res.string.collapse))
                }
                Row(Modifier.padding(horizontal = 90.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(LuctifyIcons.Rounded.Mic, null, tint = luctifyAccent())
                    Text(stringResource(Res.string.karaoke_player_title), style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(Modifier.align(Alignment.CenterEnd)) {
                    IconButton(onCast) { Icon(LuctifyIcons.Outlined.Cast, stringResource(Res.string.cast)) }
                    IconButton(onMenu) { Icon(LuctifyIcons.Outlined.MoreVert, stringResource(Res.string.more_options)) }
                }
            }
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(shape).background(Color.Black),
                contentAlignment = Alignment.Center, content = video)
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(song?.title.orEmpty(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(song?.artists?.joinToString { it.name }.orEmpty(), color = colors.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(onClick = onLike, shape = shape, color = colors.surfaceContainerHigh) {
                    Icon(if (liked) LuctifyIcons.Filled.Favorite else LuctifyIcons.Outlined.FavoriteBorder,
                        stringResource(Res.string.action_like), Modifier.padding(12.dp),
                        tint = if (liked) luctifyAccent() else colors.onSurface)
                }
                Surface(onClick = onShare, shape = shape, color = colors.surfaceContainerHigh) {
                    Icon(LuctifyIcons.Outlined.Share, stringResource(Res.string.share), Modifier.padding(12.dp))
                }
            }
            Column(Modifier.padding(horizontal = 12.dp)) { transport() }
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                adjustments()
                Surface(onClick = onQueue, modifier = Modifier.weight(1f), color = colors.surfaceContainerHigh, shape = shape) {
                    Row(Modifier.heightIn(min = 52.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(LuctifyIcons.Filled.Menu, null)
                        Text(stringResource(Res.string.queue), Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            if (next != null) {
                Surface(onClick = onQueue, shape = shape, color = colors.surfaceContainerHigh) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(next.thumbnail, Modifier.width(100.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp)))
                        Column(Modifier.weight(1f)) {
                            val singer = next.karaokeTurn?.let { it.singerLabel() }
                            Text(
                                if (singer != null) stringResource(Res.string.karaoke_next_singer, singer)
                                else stringResource(Res.string.up_next),
                                color = luctifyAccent(), style = MaterialTheme.typography.labelLarge,
                            )
                            Text(next.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(LuctifyIcons.Filled.Menu, stringResource(Res.string.queue))
                    }
                }
            }
        }
    }
}

@Composable
internal fun com.luctify.shared.model.KaraokeTurn.singerLabel(): String {
    val singer = singerName.ifBlank { stringResource(Res.string.unknown) }
    val partner = partnerName
    return if (partner.isNullOrBlank()) stringResource(Res.string.karaoke_singer_label, singer)
    else stringResource(Res.string.karaoke_duet_label, singer, partner)
}

@Composable
internal fun KaraokeTurnDialog(
    track: QueueTrack,
    alreadyNext: Boolean,
    dismiss: () -> Unit,
    singNow: () -> Unit,
    playNext: () -> Unit,
    remove: () -> Unit,
) {
    val turn = track.karaokeTurn ?: return
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(track.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(turn.singerLabel(), style = MaterialTheme.typography.titleMedium)
                Text(track.artist, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Button(onClick = singNow, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.karaoke_sing_now))
                }
                if (!alreadyNext) {
                    FilledTonalButton(onClick = playNext, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.play_next))
                    }
                }
                if (track.canRemove) {
                    TextButton(onClick = remove, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.remove_from_queue), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = dismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}
