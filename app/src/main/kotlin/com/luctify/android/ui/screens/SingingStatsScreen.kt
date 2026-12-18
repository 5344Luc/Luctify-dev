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
internal fun singingTime(ms: Long): String {
    val sec = ms / 1000
    return when {
        sec >= 3600 -> stringResource(R.string.ss_hours, sec / 3600, sec / 60 % 60)
        sec >= 60 -> stringResource(R.string.ss_minutes, sec / 60, sec % 60)
        else -> stringResource(R.string.ss_seconds, sec)
    }
}

@Composable
internal fun songsSung(n: Int) = pluralStringResource(R.plurals.ss_sung, n, n)

private fun LocalDate.display() = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT))

@Composable
internal fun StatsTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SingingStatsScreen(
    singer: KaraokeSinger,
    onBack: () -> Unit,
    privacy: () -> Unit,
    find: () -> Unit,
    dock: (@Composable () -> Unit)?,
    snackbar: SnackbarHostState,
    onSong: (SongItem) -> Unit,
    canQueue: Boolean,
    enqueue: (List<SongItem>) -> Unit,
    save: (KaraokeCollection?, String, List<SongItem>) -> Unit,
    downloaded: Set<String>,
    modifier: Modifier = Modifier,
    viewModel: SingingStatsViewModel = org.koin.androidx.compose.koinViewModel(),
) {
    val prefs = Settings.shared
    val unavailable = stringResource(R.string.ss_unavailable)
    val network by com.luctify.shared.youtube.playback.PlaybackNetworkStateStore.state.collectAsStateWithLifecycle()
    val revision by viewModel.revision.collectAsStateWithLifecycle()
    var key by rememberSaveable { mutableStateOf(if (prefs.singingRemember) prefs.singingPeriod.ifBlank { "7" } else "7") }
    var calendar by rememberSaveable { mutableStateOf(false) }
    var share by rememberSaveable { mutableStateOf(false) }
    var details by rememberSaveable { mutableStateOf(false) }
    var artist by rememberSaveable { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }
    var zone by remember { mutableStateOf(ZoneId.systemDefault()) }
    var today by remember { mutableStateOf(LocalDate.now(zone)) }
    LaunchedEffect(Unit) {
        while (isActive) {
            zone = ZoneId.systemDefault()
            today = LocalDate.now(zone)
            delay(30000)
        }
    }
    val range = remember(key, today) { singingRange(key, today) }
    var data by remember(range, singer.id, zone) { mutableStateOf<SingingReport?>(null) }
    var failed by remember(range, singer.id) { mutableStateOf(false) }
    LaunchedEffect(revision, range, zone, singer.id, retry) {
        failed = false
        try {
            data = viewModel.report(range, zone, singer.id, today)
        } catch (e: CancellationException) { throw e } catch (_: Exception) { failed = true }
    }
    fun choose(value: String) {
        key = value
        if (prefs.singingRemember) prefs.singingPeriod = value
    }
    fun back() {
        if (details) { details = false; artist = "" } else onBack()
    }
    BackHandler { back() }
    val period = if (range.start == null) stringResource(R.string.ss_all)
        else stringResource(R.string.ss_period, range.start.display(), range.end.display())
    if (calendar) {
        val dates = rememberDateRangePickerState(
            initialSelectedStartDateMillis = (range.start ?: today).toEpochDay() * 86400000L,
            initialSelectedEndDateMillis = range.end.toEpochDay() * 86400000L,
        )
        DatePickerDialog(onDismissRequest = { calendar = false }, confirmButton = {
            TextButton(enabled = dates.selectedEndDateMillis != null, onClick = {
                val first = LocalDate.ofEpochDay(requireNotNull(dates.selectedStartDateMillis) / 86400000L)
                val last = LocalDate.ofEpochDay(requireNotNull(dates.selectedEndDateMillis) / 86400000L)
                choose(first.toString() + "/" + last)
                calendar = false
            }) { Text(stringResource(R.string.ss_ok)) }
        }, dismissButton = { TextButton(onClick = { calendar = false }) { Text(stringResource(R.string.ss_cancel)) } }) {
            DateRangePicker(dates, title = null, showModeToggle = true, modifier = Modifier.heightIn(max = 460.dp))
        }
    }
    val report = data
    val scope = rememberCoroutineScope()
    val haptic = com.luctify.shared.ui.haptics.rememberMetrolistHaptics()
    var lastTap by remember { mutableLongStateOf(-1000) }
    val queue: (List<SongItem>) -> Unit = { songs ->
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastTap >= 800) {
            lastTap = now
            val playable = songs.filter { !it.isUnavailable && !it.isLive && (network.connected || it.isLocal || it.id in downloaded) }
            if (playable.isEmpty() || !canQueue) scope.launch { snackbar.showSnackbar(unavailable) }
            else {
                haptic.perform(com.luctify.shared.ui.haptics.HapticEvent.SEGMENT_TICK)
                enqueue(playable)
            }
        }
    }
    if (share && report != null && report.count > 0) SingingShare(report, period) { share = false }
    Surface(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = ::back) { Icon(LuctifyIcons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.ss_back)) }
                Text(stringResource(if (details) R.string.ss_most else R.string.ss_title), Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (!details && report != null && report.count > 0 && !failed) {
                    IconButton(onClick = { share = true }) { Icon(LuctifyIcons.Outlined.Share, stringResource(R.string.ss_share)) }
                }
            }
            if (!details) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    val labels = listOf(stringResource(R.string.ss_days, 7), stringResource(R.string.ss_days, 30),
                        stringResource(R.string.ss_months), stringResource(R.string.ss_all))
                    listOf("7","30","90","all").forEachIndexed { i, value ->
                        val c = MaterialTheme.colorScheme
                        val color by animateColorAsState(if (value == key) c.primary else c.secondaryContainer)
                        Surface(onClick = { choose(value) }, color = color, shape = CircleShape,
                            contentColor = if (key == value) c.onPrimary else c.onSecondaryContainer,
                            modifier = Modifier.semantics { selected = key == value }) {
                            Text(labels[i], Modifier.padding(horizontal = 11.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    FilledTonalIconButton(onClick = { calendar = true }) {
                        Icon(painterResource(R.drawable.singing_calendar_month), stringResource(R.string.ss_custom))
                    }
                }
            }
            if (details || '/' in key) Text(period, Modifier.padding(horizontal = 16.dp))
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                when {
                    failed -> Column(Modifier.align(Alignment.Center)) {
                        Text(stringResource(R.string.ss_error))
                        TextButton(onClick = { retry++ }) { Text(stringResource(R.string.ss_retry)) }
                    }
                    report == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    details -> SingingRankings(report, singer, artist, onSong, queue, save)
                    report.count == 0 -> Column(
                        Modifier.widthIn(max = 520.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        val previous = remember(prefs.karaokePerformanceCounts) {
                            runCatching { readPerformance(prefs.karaokePerformanceCounts).bySinger[singer.id]?.started ?: 0 }.getOrDefault(0)
                        }
                        val fresh = previous == 0L && report.attempts == 0
                        SingingArtwork(true, Modifier.widthIn(max = 350.dp).fillMaxWidth().aspectRatio(1.08f))
                        Text(stringResource(when {
                            fresh -> R.string.ss_wait
                            key == "7" -> R.string.ss_emptyweek
                            key == "30" -> R.string.ss_emptymonth
                            else -> R.string.ss_empty
                        }), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text(stringResource(when {
                            prefs.pauseSingingStats -> R.string.ss_paused
                            fresh -> R.string.ss_start
                            else -> R.string.ss_pick
                        }), Modifier.padding(vertical = 10.dp), textAlign = TextAlign.Center)
                        Button(onClick = if (prefs.pauseSingingStats) privacy else find, modifier = Modifier.heightIn(min = 50.dp)) {
                            Icon(painterResource(R.drawable.karaoke_symbol_mic_external_on), null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(if (prefs.pauseSingingStats) R.string.ss_privacy else R.string.ss_find))
                        }
                        if (key != "all") TextButton(onClick = { choose("all") }) { Text(stringResource(R.string.ss_view)) }
                        else LifetimeCounts(singer)
                    }
                    else -> SingingDashboard(report, key, singer, onSong, queue, privacy, network.connected, downloaded) {
                        artist = it
                        details = true
                    }
                }
                SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
            }
            dock?.invoke()
        }
    }
}

@Composable
internal fun LifetimeCounts(singer: KaraokeSinger) {
    val raw = Settings.shared.karaokePerformanceCounts
    val stats = remember(raw) { runCatching { readPerformance(raw) }.getOrNull() } ?: return
    if (stats.totals.started == 0L) return
    Column(Modifier.padding(vertical = 10.dp)) {
        StatsTitle(stringResource(R.string.ss_allcounts))
        Text(stringResource(R.string.ss_attempts, stats.totals.started, stats.totals.completed))
        stats.bySinger[singer.id]?.let {
            Text(singer.name + "  " + stringResource(R.string.ss_attempts, it.started, it.completed))
        }
        Text(stringResource(R.string.ss_legacy), style = MaterialTheme.typography.bodySmall)
    }
}
