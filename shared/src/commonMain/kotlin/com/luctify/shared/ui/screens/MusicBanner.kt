/*
 * Luctify — Music Streaming & Karaoke
 *
 * Author: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña
 *
 * Original implementation for Luctify.
 */

package com.luctify.shared.ui.screens

import com.luctify.shared.settings.Settings
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

enum class MusicArt { Record, Cassette, Wave }

@Composable
fun MusicBanner(
    title: String,
    subtitle: String = "",
    art: MusicArt = MusicArt.Record,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = colors.primaryContainer) {
        Box(contentAlignment = Alignment.CenterEnd) {
            if (art == MusicArt.Cassette) {
                Icon(LuctifyIcons.Rounded.MusicNote, null, Modifier.align(Alignment.TopEnd).padding(end = 110.dp, top = 8.dp).size(20.dp).rotate(12f), tint = colors.primary)
            }
            if (art == MusicArt.Wave) {
                Icon(LuctifyIcons.Rounded.MusicNote, null, Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(42.dp).rotate(12f), tint = colors.primary)
            }
            Canvas(if (art == MusicArt.Wave) Modifier.align(Alignment.CenterStart).width(72.dp).height(96.dp) else Modifier.width(132.dp).height(104.dp)) {
                val w = size.width
                val h = size.height
                val ink = colors.onPrimaryContainer
                val accent = colors.primary
                if (art == MusicArt.Record) {
                    val sun = Offset(w * .36f, h * .36f)
                    drawCircle(Brush.radialGradient(listOf(colors.tertiaryContainer, colors.tertiaryContainer.copy(0f)), sun, h * .48f), h * .48f, sun)
                    drawCircle(colors.tertiaryContainer, h * .19f, sun)
                }
                if (art != MusicArt.Wave) repeat(3) { i ->
                    val y = h * (.68f + .12f * i)
                    val ridge = Path().apply {
                        moveTo(0f, y)
                        if (art == MusicArt.Record) {
                            for (step in 1..48) {
                                val fraction = step / 48f
                                val height = .12f * kotlin.math.sin(fraction * 11f + i * 2f) + (step * 13 % 7) * .006f
                                lineTo(w * fraction, y - h * (height + fraction * .44f))
                            }
                        } else {
                            cubicTo(w * .4f, y - h * .55f, w * .5f, y + h * .28f, w, y - h * .52f)
                        }
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(ridge, Brush.horizontalGradient(listOf(accent.copy(0f), accent.copy(.32f), ink.copy(.55f))))
                }
                when (art) {
                    MusicArt.Record -> {
                        val c = Offset(w * .9f, h * .76f)
                        drawCircle(Brush.sweepGradient(listOf(ink, accent, ink, ink, accent, ink), c), h * .51f, c)
                        repeat(5) { drawCircle(colors.primaryContainer.copy(alpha = .18f), h * (.26f + it * .05f), c, style = Stroke(1.dp.toPx())) }
                        drawCircle(colors.primaryContainer, h * .19f, c)
                        drawCircle(ink, h * .04f, c)
                    }
                    MusicArt.Cassette -> rotate(9f) {
                        drawRoundRect(accent, Offset(w * .14f, h * .2f), Size(w * .76f, h * .64f), CornerRadius(8.dp.toPx()))
                        drawRoundRect(colors.primaryContainer, Offset(w * .2f, h * .27f), Size(w * .64f, h * .4f), CornerRadius(5.dp.toPx()))
                        drawLine(ink, Offset(w * .34f, h * .5f), Offset(w * .7f, h * .5f), h * .14f)
                        listOf(.34f, .7f).forEach {
                            val c = Offset(w * it, h * .5f)
                            drawCircle(ink, h * .11f, c)
                            drawCircle(colors.primaryContainer, h * .055f, c)
                        }
                        drawLine(colors.onPrimary, Offset(w * .34f, h * .76f), Offset(w * .7f, h * .76f), h * .04f)
                    }
                    MusicArt.Wave -> repeat(9) {
                        val x = w * (.2f + it * .08f)
                        val dy = h * (.08f + (it * 7 % 5) * .045f)
                        drawLine(accent, Offset(x, h / 2 - dy), Offset(x, h / 2 + dy), 4.dp.toPx(), androidx.compose.ui.graphics.StrokeCap.Round)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(start = if (art == MusicArt.Wave) 76.dp else 16.dp, end = if (art == MusicArt.Wave) 54.dp else 128.dp, top = 8.dp, bottom = 8.dp)) {
                Text(title, style = if (art == MusicArt.Wave) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                actions()
            }
        }
    }
}

@Composable
internal fun IdentifyBanner(onIdentify: () -> Unit) {
    MusicBanner(
        stringResource(Res.string.music_identify),
        stringResource(Res.string.music_listen),
        MusicArt.Wave,
        Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).clickable(onClick = onIdentify),
    )
}

@Composable
internal fun BrowseMusic(search: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tones = listOf(colors.secondaryContainer, colors.tertiaryContainer, colors.primaryContainer, colors.surfaceContainerHighest)
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for ((heading, categories) in listOf(
            Res.string.music_mood to listOf(Res.string.music_chill, Res.string.music_focus, Res.string.music_energy, Res.string.music_romance),
            Res.string.music_genre to listOf(Res.string.music_pop, Res.string.music_rock, Res.string.music_jazz, Res.string.music_dance),
        )) {
            if (heading == Res.string.music_mood && !Settings.shared.showMusicMoods) continue
            if (heading == Res.string.music_genre && !Settings.shared.showMusicGenres) continue
            Text(stringResource(heading), style = MaterialTheme.typography.titleLarge)
            categories.chunked(2).forEachIndexed { row, pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEachIndexed { index, id ->
                        val label = stringResource(id)
                        val query = stringResource(Res.string.music_query, label)
                        Surface(
                            onClick = { search(query) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            color = tones[row * 2 + index],
                        ) {
                            Box(Modifier.fillMaxWidth().heightIn(min = 80.dp), contentAlignment = Alignment.CenterStart) {
                                val tint = LocalContentColor.current
                                Canvas(Modifier.matchParentSize()) {
                                    val w = size.width
                                    val h = size.height
                                    repeat(3) { layer ->
                                        val y = h * (.64f + layer * .12f)
                                        drawPath(Path().apply {
                                            moveTo(0f, y)
                                            cubicTo(.32f * w, y + .24f * h, .68f * w, y - .3f * h, w, y)
                                            lineTo(w, h)
                                            lineTo(0f, h)
                                            close()
                                        }, tint.copy(alpha = .09f))
                                    }
                                    if (id == Res.string.music_chill) {
                                        drawCircle(tint.copy(.32f), h * .23f, Offset(w * .8f, h * .35f))
                                        drawPath(Path().apply {
                                            moveTo(w * .74f, h * .24f)
                                            lineTo(w * .74f, h * .72f)
                                            lineTo(w * .6f, h * .72f)
                                            close()
                                        }, tint.copy(.65f))
                                    } else if (id == Res.string.music_energy) {
                                        drawPath(Path().apply {
                                            moveTo(w * .94f, h * .04f)
                                            lineTo(w * .62f, h * .56f)
                                            lineTo(w * .76f, h * .56f)
                                            lineTo(w * .6f, h)
                                            lineTo(w * .96f, h * .39f)
                                            lineTo(w * .8f, h * .39f)
                                            close()
                                        }, tint.copy(.48f))
                                    }
                                }
                                if (id != Res.string.music_chill && id != Res.string.music_energy) {
                                    Icon(
                                        when (id) {
                                            Res.string.music_romance -> LuctifyIcons.Rounded.Favorite
                                            Res.string.music_focus -> LuctifyIcons.Outlined.Headphones
                                            else -> LuctifyIcons.Rounded.MusicNote
                                        },
                                        null,
                                        Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).size(52.dp).rotate(14f),
                                        tint = tint.copy(.36f),
                                    )
                                }
                                Text(label, Modifier.padding(start = 14.dp, end = 48.dp, top = 12.dp, bottom = 12.dp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
