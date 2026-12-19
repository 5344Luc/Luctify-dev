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

package com.luctify.android.ui.menu

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.luctify.shared.model.isLive
import com.luctify.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.luctify.shared.ui.components.PlayerMenuAction
import com.luctify.shared.ui.components.PlayerMenuActionGroup
import com.luctify.shared.ui.components.PlayerMenuActionIcon
import com.luctify.shared.ui.components.rememberModalSheetState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.luctify.android.playback.PlayerConnection
import com.luctify.android.deviceconnect.AndroidDeviceConnect
import com.luctify.android.ui.component.AdaptiveModalBottomSheet
import com.luctify.shared.model.SongItem
import com.luctify.shared.ui.LocalIsTv
import com.luctify.shared.ui.haptics.rememberMetrolistHaptics
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.menu.ExpressiveMediaMenuHeader
import com.luctify.shared.ui.menu.MediaMenuHeaderAction
import com.luctify.shared.ui.navigation.NavigationBackHandler
import com.luctify.shared.utils.playbackPitchToSemitones
import com.luctify.shared.utils.semitonesToPlaybackPitch
import com.luctify.shared.utils.ShareUrls
import com.luctify.shared.utils.formatDuration
import java.text.NumberFormat
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KaraokeNowPlayingOptions(
    song: SongItem,
    title: String,
    connection: PlayerConnection,
    favorite: Boolean,
    onFavorite: (() -> Unit)?,
    downloaded: Boolean,
    downloading: Boolean,
    downloadProgress: Float?,
    onDownload: (() -> Unit)?,
    onAddToQueue: (() -> Unit)?,
    onCollection: (() -> Unit)?,
    onQueue: () -> Unit,
    onPlayNext: (() -> Unit)?,
    onViewInSongbook: (() -> Unit)?,
    onRestart: (() -> Unit)?,
    canAdjust: Boolean,
    onDismiss: () -> Unit,
) {
    val partial = canUseNowPlayingPreview()
    val state = rememberModalSheetState(
        partialHeightFraction = 0.58f,
        enabledValues = if (partial) {
            setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)
        } else {
            setOf(SheetValue.Hidden, SheetValue.Expanded)
        },
    )
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val volume by connection.volume.collectAsStateWithLifecycle()
    val cast by connection.castState.collectAsStateWithLifecycle()
    val remote by AndroidDeviceConnect.manager.remote.state.collectAsStateWithLifecycle()
    val speed by connection.playbackSpeedFlow.collectAsStateWithLifecycle()
    val pitch by connection.playbackPitchFlow.collectAsStateWithLifecycle()
    val turnId = song.karaokeTurn?.id
    val followsRemote = remote.targetId != null && AndroidDeviceConnect.manager.remote.isFollowing
    val adjustable = canAdjust && turnId != null && !cast.isConnected && !followsRemote
    val repeat by connection.repeatMode.collectAsStateWithLifecycle()
    var adjustment by remember(turnId, adjustable) { mutableStateOf<KaraokeAdjustment?>(null) }
    var adjustmentFromExpanded by remember { mutableStateOf(false) }
    val closeAdjustment = {
        adjustment = null
        if (!adjustmentFromExpanded) scope.launch { state.show() }
        Unit
    }
    var confirmRestart by remember(turnId) { mutableStateOf(false) }
    var showDetails by remember(turnId) { mutableStateOf(false) }
    val artist = song.artists.joinToString { it.name }
    if (showDetails) {
        AlertDialog(
            onDismissRequest = { showDetails = false },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (artist.isNotBlank()) Text(artist)
                    song.duration?.takeIf { it > 0 }?.let { Text(formatDuration(it * 1_000)) }
                }
            },
            confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Done") } },
        )
    }
    if (confirmRestart && onRestart != null) {
        AlertDialog(
            onDismissRequest = { confirmRestart = false },
            title = { Text("Restart song?") },
            text = { Text(title) },
            confirmButton = {
                TextButton(onClick = { confirmRestart = false; onRestart() }) { Text("Restart") }
            },
            dismissButton = { TextButton(onClick = { confirmRestart = false }) { Text("Cancel") } },
        )
    }
    val shortcuts = listOfNotNull(
        onAddToQueue?.let { PlayerMenuAction(LuctifyIcons.AutoMirrored.Outlined.QueueMusic, "Queue", onClick = it) },
        onCollection?.let { PlayerMenuAction(LuctifyIcons.AutoMirrored.Outlined.PlaylistAdd, "Collection", onClick = it) },
        onDownload?.let {
            PlayerMenuAction(
                icon = if (downloaded) LuctifyIcons.Outlined.OfflinePin else LuctifyIcons.Outlined.Download,
                title = when {
                    downloaded -> "Downloaded"
                    downloading -> downloadProgress?.let { "${(it * 100).roundToInt()}%" } ?: "Downloading"
                    else -> "Download"
                },
                enabled = !downloaded && !downloading,
                isLoading = downloading,
                onClick = it,
            )
        },
        if (adjustable) PlayerMenuAction(LuctifyIcons.Outlined.Tune, "Key", onClick = {
            adjustmentFromExpanded = !partial || state.isExpanded
            adjustment = KaraokeAdjustment.Key
            scope.launch { state.expand() }
        }) else null,
    )
    val tempo = if (adjustable) PlayerMenuAction(LuctifyIcons.Outlined.Tune, "Tempo and pitch", onClick = {
        adjustmentFromExpanded = !partial || state.isExpanded
        adjustment = KaraokeAdjustment.Tempo
        scope.launch { state.expand() }
    }) else null
    val restart = onRestart?.let {
        PlayerMenuAction(LuctifyIcons.Outlined.Replay, "Restart song", onClick = { confirmRestart = true })
    }
    val playback = listOfNotNull(
        restart,
        onPlayNext?.let {
            PlayerMenuAction(LuctifyIcons.AutoMirrored.Outlined.QueueMusic, "Play next", onClick = it)
        },
        if (adjustable) PlayerMenuAction(
            LuctifyIcons.Outlined.RepeatOne,
            if (repeat == Player.REPEAT_MODE_ONE) "Stop repeating song" else "Repeat song",
            onClick = {
                connection.setRepeatMode(if (repeat == Player.REPEAT_MODE_ONE) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE)
            },
        ) else null,
        PlayerMenuAction(LuctifyIcons.AutoMirrored.Outlined.QueueMusic, "Karaoke queue", onClick = onQueue),
    )
    val songbook = listOfNotNull(
        onViewInSongbook?.let {
            PlayerMenuAction(LuctifyIcons.Outlined.MusicNote, "View in Songbook", onClick = it)
        },
        PlayerMenuAction(LuctifyIcons.Outlined.Info, "Karaoke song details", onClick = { showDetails = true }),
        if (!song.isLocal && !song.id.startsWith("local_")) PlayerMenuAction(
            LuctifyIcons.Outlined.Share,
            "Share karaoke link",
            onClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, ShareUrls.song(song.id))
                }
                context.startActivity(Intent.createChooser(share, null))
            },
        ) else null,
    )
    AdaptiveModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = if (partial) Modifier.fillMaxHeight() else Modifier,
        sheetState = state,
        collapseOnBack = adjustment == null,
    ) {
        NavigationBackHandler(enabled = adjustment != null, onBack = closeAdjustment)
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val activeAdjustment = adjustment
            if (activeAdjustment != null && turnId != null) {
                item {
                    KaraokeAdjustmentControls(activeAdjustment, speed, pitch, { newSpeed, newPitch ->
                        connection.setKaraokeTempoPitch(turnId, newSpeed, newPitch)
                    }, onBack = closeAdjustment)
                }
                return@LazyColumn
            }
            item {
                NowPlayingSongHeader(
                    title, artist, song.thumbnail, favorite, onFavorite,
                )
            }
            item { NowPlayingVolume(volume, connection::setVolume, "backing track volume", cast.device?.id ?: remote.targetId) }
            if (shortcuts.isNotEmpty()) item { NowPlayingQuickActions(shortcuts) }
            if (partial && !state.isExpanded) {
                item {
                    PlayerMenuActionGroup(listOfNotNull(tempo, restart), compact = true)
                    MoreNowPlayingOptions { scope.launch { state.expand() } }
                }
            } else {
                if (tempo != null) item { NowPlayingGroup("Singing controls", listOf(tempo)) }
                item { NowPlayingGroup("Karaoke playback", playback) }
                item { NowPlayingGroup("Songbook", songbook) }
            }
        }
    }
}

@Composable
internal fun canUseNowPlayingPreview(): Boolean {
    val configuration = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    return !LocalIsTv.current &&
        configuration.screenWidthDp >= 382 * fontScale &&
        configuration.screenHeightDp >= 760 * fontScale
}

@Composable
internal fun androidx.compose.foundation.layout.RowScope.KaraokeAdjustmentButtons(
    connection: PlayerConnection,
    allowed: Boolean,
    fullscreen: Boolean = false,
    compact: Boolean = false,
    onDialog: (Boolean) -> Unit = {},
) {
    val song by connection.currentSong.collectAsStateWithLifecycle()
    val speed by connection.playbackSpeedFlow.collectAsStateWithLifecycle()
    val pitch by connection.playbackPitchFlow.collectAsStateWithLifecycle()
    val resource by connection.currentPlaybackResource.collectAsStateWithLifecycle()
    val remote by AndroidDeviceConnect.manager.remote.state.collectAsStateWithLifecycle()
    val turn = song?.karaokeTurn?.id ?: return
    if (!allowed || song?.isLive == true || resource?.hasVideo != true ||
        (remote.targetId != null && AndroidDeviceConnect.manager.remote.isFollowing)
    ) return
    var selected by remember(turn) { mutableStateOf<KaraokeAdjustment?>(null) }
    androidx.compose.runtime.DisposableEffect(selected) {
        onDialog(selected != null)
        onDispose { onDialog(false) }
    }
    for (action in KaraokeAdjustment.entries) {
        val key = action == KaraokeAdjustment.Key
        androidx.compose.material3.Surface(
            onClick = { selected = action }, modifier = Modifier.weight(if (fullscreen && key && !compact) 1.45f else 1f),
            contentColor = if (fullscreen) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(if (fullscreen) 0.dp else 16.dp),
            color = if (fullscreen) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(Modifier.heightIn(min = if (fullscreen) 48.dp else 52.dp), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                if (!fullscreen || key && !compact) Icon(if (key) LuctifyIcons.Outlined.MusicNote else LuctifyIcons.Default.Speed, null, Modifier.size(20.dp))
                val steps = playbackPitchToSemitones(pitch).roundToInt()
                Text(
                    if (fullscreen && key) "Key " + (if (steps > 0) "+" else "") + steps
                    else if (fullscreen) NumberFormat.getNumberInstance().format(speed) + "×"
                    else if (key) stringResource(Res.string.karaoke_key_value, playbackPitchToSemitones(pitch).roundToInt())
                    else stringResource(Res.string.karaoke_speed_value, NumberFormat.getNumberInstance().format(speed)),
                    Modifier.padding(start = if (fullscreen) 0.dp else 4.dp), style = MaterialTheme.typography.labelLarge, maxLines = 1,
                )
            }
        }
        if (fullscreen) androidx.compose.material3.VerticalDivider(Modifier.heightIn(max = 26.dp), color = androidx.compose.ui.graphics.Color.White.copy(alpha = .4f))
    }
    selected?.let { action ->
        AlertDialog(
            onDismissRequest = { selected = null },
            confirmButton = {},
            text = {
                KaraokeAdjustmentControls(action, speed, pitch, { newSpeed, newPitch ->
                    connection.setKaraokeTempoPitch(turn, newSpeed, newPitch)
                }, onBack = { selected = null })
            },
        )
    }
}

private enum class KaraokeAdjustment { Key, Tempo }

@Composable
private fun KaraokeAdjustmentControls(
    adjustment: KaraokeAdjustment,
    speed: Float,
    pitch: Float,
    onChange: (Float, Float) -> Unit,
    onBack: () -> Unit,
) {
    val semitones = playbackPitchToSemitones(pitch).roundToInt()
    val tempo = adjustment == KaraokeAdjustment.Tempo
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(Res.string.back)) }
        Text(stringResource(if (tempo) Res.string.karaoke_adjust_tempo else Res.string.karaoke_adjust_key), style = MaterialTheme.typography.titleLarge)
        if (tempo) {
            val label = stringResource(Res.string.karaoke_speed_value, NumberFormat.getNumberInstance().format(speed))
            Text(label)
            Slider(
                value = speed,
                onValueChange = { onChange(it, pitch) },
                valueRange = 0.5f..2f,
                modifier = Modifier.semantics { contentDescription = label },
            )
        }
        Text(stringResource(Res.string.karaoke_key_value, semitones))
        val lower = stringResource(Res.string.karaoke_lower_key)
        val raise = stringResource(Res.string.karaoke_raise_key)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(enabled = semitones > -12, onClick = {
                onChange(speed, semitonesToPlaybackPitch((semitones - 1).toFloat()))
            }) { Text("−", Modifier.semantics { contentDescription = lower }) }
            TextButton(onClick = { onChange(speed, 1f) }) { Text(stringResource(Res.string.karaoke_reset_key)) }
            TextButton(enabled = semitones < 12, onClick = {
                onChange(speed, semitonesToPlaybackPitch((semitones + 1).toFloat()))
            }) { Text("+", Modifier.semantics { contentDescription = raise }) }
        }
    }
}

@Composable
internal fun NowPlayingSongHeader(
    title: String,
    artist: String,
    artwork: String?,
    favorite: Boolean,
    onFavorite: (() -> Unit)?,
) {
    val haptics = rememberMetrolistHaptics()
    ExpressiveMediaMenuHeader(
        title = title,
        subtitle = artist,
        thumbnail = artwork,
        fallbackIcon = LuctifyIcons.Outlined.MusicNote,
        actions = if (onFavorite == null) emptyList() else listOf(
            MediaMenuHeaderAction(
                icon = if (favorite) LuctifyIcons.Filled.Favorite else LuctifyIcons.Outlined.FavoriteBorder,
                contentDescription = if (favorite) "Remove from Favorites" else "Add to Favorites",
                onClick = {
                    haptics.toggle(!favorite)
                    onFavorite()
                },
                isToggle = true,
                isChecked = favorite,
            ),
        ),
    )
}

@Composable
internal fun NowPlayingVolume(
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    label: String,
    route: Any? = null,
) {
    var mutedLevel by rememberSaveable(route) { mutableFloatStateOf(0f) }
    val level = volume.coerceIn(0f, 1f)
    val muted = level == 0f
    val percentageStyle = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum")
    val textMeasurer = rememberTextMeasurer()
    val percentageWidth = with(LocalDensity.current) {
        textMeasurer.measure("100%", percentageStyle).size.width.toDp()
    }
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                enabled = !muted || mutedLevel > 0f,
                onClick = {
                    if (muted) {
                        onVolumeChange(mutedLevel)
                        mutedLevel = 0f
                    } else {
                        mutedLevel = level
                        onVolumeChange(0f)
                    }
                },
            ) {
                Icon(
                    if (muted) LuctifyIcons.AutoMirrored.Outlined.VolumeOff else LuctifyIcons.AutoMirrored.Outlined.VolumeUp,
                    contentDescription = if (muted) "Restore $label" else "Mute $label",
                )
            }
            Slider(
                value = level,
                onValueChange = {
                    mutedLevel = 0f
                    onVolumeChange(it)
                },
                modifier = Modifier.weight(1f).semantics { contentDescription = label },
            )
            Text(
                text = "${(level * 100).roundToInt()}%",
                modifier = Modifier.padding(end = 8.dp).width(percentageWidth),
                style = percentageStyle,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
internal fun NowPlayingQuickActions(actions: List<PlayerMenuAction>) {
    if (actions.isEmpty()) return
    BoxWithConstraints {
        val fontScale = LocalDensity.current.fontScale
        val maxColumns = if (maxWidth >= (350 * fontScale.coerceAtLeast(1f)).dp) 4 else 2
        val columns = minOf(maxColumns, actions.size)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            actions.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach { action ->
                        Card(
                            onClick = action.onClick,
                            enabled = action.enabled,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                            ) {
                                PlayerMenuActionIcon(action, Modifier.size(28.dp))
                                Text(action.title, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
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
internal fun NowPlayingGroup(title: String, actions: List<PlayerMenuAction>) {
    if (actions.isEmpty()) return
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.fillMaxWidth().padding(6.dp)) {
            Text(title, Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.titleMedium)
            PlayerMenuActionGroup(actions, compact = true)
        }
    }
}

@Composable
internal fun MoreNowPlayingOptions(onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(LuctifyIcons.Outlined.KeyboardArrowUp, contentDescription = null)
            Text("More options")
        }
    }
}
