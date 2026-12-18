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
internal fun SingingDashboard(
    r: SingingReport, key: String, singer: KaraokeSinger, song: (SongItem) -> Unit,
    queue: (List<SongItem>) -> Unit, privacy: () -> Unit, online: Boolean, downloaded: Set<String>, all: (String) -> Unit,
) {
    val prefs = Settings.shared
    val colors = MaterialTheme.colorScheme
    val top = remember(r, online, downloaded) { r.ranked.filterNot { it.song.isUnavailable || it.song.isLive || (!online && !it.song.isLocal && it.song.id !in downloaded) }.take(3).map { it.song } }
    val summary: @Composable () -> Unit = {
        if (prefs.pauseSingingStats) TextButton(onClick = privacy) { Text(stringResource(R.string.ss_paused)) }
        if (prefs.singingSummary) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(colors.primaryContainer)) {
                SingingArtwork(false, Modifier.matchParentSize())
                Column(Modifier.fillMaxWidth(.69f).heightIn(min = 130.dp).padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)) {
                    val title = when (key) {
                        "7" -> R.string.ss_week
                        "30" -> R.string.ss_month
                        "90" -> R.string.ss_quarter
                        "all" -> R.string.ss_journey
                        else -> R.string.ss_your
                    }
                    Text(if (singer.name.isBlank() || title == R.string.ss_your) stringResource(R.string.ss_your)
                        else stringResource(title, singer.name), color = colors.onPrimaryContainer,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(songsSung(r.count), style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold, color = colors.onPrimaryContainer)
                    Text(stringResource(R.string.ss_info, singingTime(r.elapsed),
                        pluralStringResource(R.plurals.ss_active, r.activeDays, r.activeDays)),
                        color = colors.onPrimaryContainer, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (prefs.singingActivity || prefs.singingStreak) ActivityBars(r)
    }
    val rankings: @Composable () -> Unit = {
        if (prefs.singingRankings) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatsTitle(stringResource(R.string.ss_most), Modifier.weight(1f))
                    TextButton(onClick = { all("") }) {
                        Text(stringResource(R.string.ss_see))
                        Icon(LuctifyIcons.AutoMirrored.Filled.KeyboardArrowRight, null)
                    }
                }
                r.ranked.take(3).forEachIndexed { index, item ->
                    if (index > 0) HorizontalDivider(color = colors.outlineVariant.copy(.5f))
                    RankRow(index+1, item, song, queue)
                }
                if (top.isNotEmpty()) Button(onClick = { queue(top) },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp).heightIn(min = 50.dp)) {
                    Icon(LuctifyIcons.AutoMirrored.Filled.PlaylistAdd, null)
                    Spacer(Modifier.width(10.dp))
                    Text(if (top.size == 1) stringResource(R.string.ss_queue) else stringResource(R.string.ss_top, top.size))
                }
            }
        }
        if (prefs.singingArtists && r.artists.isNotEmpty()) {
            StatsTitle(stringResource(R.string.ss_artists))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(r.artists, key = { it.key }) { entry ->
                    val track = remember(r,entry.key) { r.ranked.first { karaokeDisplay(it.song).artist == entry.key }.song }
                    Column(Modifier.width(98.dp).clickable { all(entry.key) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        val art = track.artists.firstOrNull()?.thumbnail ?: track.thumbnail
                        Box(Modifier.size(74.dp).clip(artistArtworkShape(entry.key)).background(colors.secondaryContainer), contentAlignment = Alignment.Center) {
                            if (art != null) AsyncImage(art, Modifier.fillMaxSize()) else Text(entry.key.take(1))
                        }
                        Text(entry.key, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        Text(stringResource(R.string.ss_count, entry.value), color = colors.primary)
                    }
                }
            }
        }
    }
    val habits: @Composable () -> Unit = {
        if (prefs.singingHabits) {
            StatsTitle(stringResource(R.string.ss_habits))
            Text(stringResource(R.string.ss_habit_text,
                r.weekday?.getDisplayName(TextStyle.FULL, androidx.compose.ui.platform.LocalConfiguration.current.locales[0]).orEmpty(),
                LocalTime.of(r.hour ?: 0,0).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)),
                singingTime(r.elapsed / r.sessions.coerceAtLeast(1)), r.ranked.size))
        }
        if (prefs.singingMilestones) {
            StatsTitle(stringResource(R.string.ss_milestones))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(listOf(Triple(R.string.ss_first, r.count, 1), Triple(R.string.ss_star, r.count, 10),
                    Triple(R.string.ss_regular, r.longest, 7), Triple(R.string.ss_master, r.count, 100),
                    Triple(R.string.ss_explore, r.ranked.size, 25), Triple(R.string.ss_encore, r.ranked.first().count, 10))) { (title,n,goal) ->
                    Column(Modifier.width(166.dp).background(if(n>=goal) colors.primaryContainer else colors.surfaceContainerHigh,
                        RoundedCornerShape(20.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(if(n>=goal) LuctifyIcons.Filled.Check else LuctifyIcons.Outlined.Equalizer,null)
                        Text(stringResource(title), fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { (n.toFloat()/goal).coerceAtMost(1f) }, modifier = Modifier.fillMaxWidth())
                        Text(stringResource(R.string.ss_progress, n.coerceAtMost(goal), goal))
                    }
                }
            }
        }
        Text(stringResource(R.string.ss_attempts, r.attempts, r.count))
        Text(stringResource(R.string.ss_performance), style = MaterialTheme.typography.bodySmall)
        if (key == "all") LifetimeCounts(singer)
    }
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val wide = maxWidth >= 760.dp
        Row(Modifier.widthIn(max = 1200.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                summary()
                if (!wide) rankings()
                habits()
            }
            if (wide) Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) { rankings() }
        }
    }
}

@Composable
private fun ActivityBars(r: SingingReport) {
    val prefs = Settings.shared
    val colors = MaterialTheme.colorScheme
    var metric by rememberSaveable { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    var selected by remember(r.bars.firstOrNull()?.start, r.bars.size, metric) { mutableIntStateOf(-1) }
    val labels = listOf(R.string.ss_songs, R.string.ss_duration, R.string.ss_completed)
    val peak = r.bars.maxOf { it.value(metric) }.coerceAtLeast(1)
    if (prefs.singingActivity) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatsTitle(stringResource(R.string.ss_activity), Modifier.weight(1f))
                Box {
                    FilledTonalButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 12.dp)) {
                        Text(stringResource(labels[metric]))
                        Icon(LuctifyIcons.Outlined.KeyboardArrowDown, null)
                    }
                    DropdownMenu(expanded, { expanded = false }) {
                        labels.forEachIndexed { index, id ->
                            DropdownMenuItem(text = { Text(stringResource(id)) }, onClick = { metric = index; expanded = false })
                        }
                    }
                }
            }
            val fmt = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(androidx.compose.ui.platform.LocalConfiguration.current.locales[0])
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                r.bars.forEachIndexed { index, b ->
                    val value = b.value(metric)
                    val date = if (b.start == b.end) b.start.format(fmt) else stringResource(R.string.ss_period,b.start.format(fmt),b.end.format(fmt))
                    val summary = stringResource(R.string.ss_bar,date,songsSung(b.count),singingTime(b.elapsed))
                    val target = value.toFloat() / peak
                    var entered by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { entered = true }
                    val animated by animateFloatAsState(if (entered) target else 0f)
                    val fraction = if (prefs.singingAnimations) animated.coerceIn(0f,1f) else target
                    val color = when {
                        value == 0L -> colors.surfaceContainerHighest
                        value == peak -> colors.primary
                        index % 2 == 0 -> colors.secondary
                        else -> colors.tertiary
                    }
                    Column(Modifier.weight(1f).clickable { selected = if (selected == index) -1 else index }
                        .semantics { contentDescription = summary }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.fillMaxWidth().height(94.dp), contentAlignment = Alignment.BottomCenter) {
                            Box(Modifier.widthIn(max = 68.dp).fillMaxWidth()
                                .then(if (value == 0L) Modifier.height(3.dp) else Modifier.fillMaxHeight(fraction))
                                .background(color, RoundedCornerShape(11.dp)))
                        }
                        val label = when {
                            b.start == b.end -> b.start.dayOfWeek.getDisplayName(TextStyle.SHORT, androidx.compose.ui.platform.LocalConfiguration.current.locales[0])
                            b.start.year != b.end.year || b.end.toEpochDay()-b.start.toEpochDay() > 60 -> b.start.year.toString()
                            b.end.toEpochDay()-b.start.toEpochDay() > 20 -> b.start.month.getDisplayName(TextStyle.SHORT, androidx.compose.ui.platform.LocalConfiguration.current.locales[0])
                            else -> b.start.dayOfMonth.toString()
                        }
                        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
            r.bars.getOrNull(selected)?.let {
                Text(stringResource(R.string.ss_bar, stringResource(R.string.ss_period,it.start.format(fmt),it.end.format(fmt)),
                    songsSung(it.count), singingTime(it.elapsed)),style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    if (prefs.singingStreak) {
        val best = r.daily.maxByOrNull { it.value(metric) }
        Row(Modifier.fillMaxWidth().background(colors.secondaryContainer,CircleShape).padding(horizontal=14.dp,vertical=7.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(painterResource(R.drawable.singing_local_fire_department),null,Modifier.size(21.dp),tint=colors.primary)
            Text(stringResource(R.string.ss_streak,r.streak),Modifier.weight(1f),style=MaterialTheme.typography.labelLarge,fontWeight=FontWeight.Bold)
            VerticalDivider(Modifier.height(20.dp))
            Text(stringResource(R.string.ss_best,best?.start?.dayOfWeek?.getDisplayName(TextStyle.FULL,androidx.compose.ui.platform.LocalConfiguration.current.locales[0]).orEmpty()),
                Modifier.weight(1f),style=MaterialTheme.typography.labelMedium,textAlign=TextAlign.Center)
        }
    }
}
