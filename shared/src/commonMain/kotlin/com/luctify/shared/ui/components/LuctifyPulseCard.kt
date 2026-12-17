/*
 * Luctify — Music Streaming & Karaoke
 *
 * Author: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña
 *
 * Original implementation for Luctify.
 */

package com.luctify.shared.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luctify.shared.generated.resources.Res
import com.luctify.shared.generated.resources.home_pulse_badge
import com.luctify.shared.generated.resources.home_pulse_mood_title
import com.luctify.shared.generated.resources.home_pulse_play
import com.luctify.shared.generated.resources.home_pulse_title
import com.luctify.shared.generated.resources.pulse_for_you
import com.luctify.shared.generated.resources.pulse_identify
import com.luctify.shared.generated.resources.pulse_made_for
import com.luctify.shared.ui.components.images.AsyncImage
import com.luctify.shared.ui.icons.LuctifyIcons
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.compose.resources.stringResource

/** Shared waveform mark for Pulse, the listening target and Re-listen. */
@Composable
fun PulseMark(color: Color, modifier: Modifier, framed: Boolean = true) {
    Canvas(modifier) {
        val unit = size.minDimension / 100f
        val stroke = 7f * unit
        if (framed) {
            for (dx in listOf(-1f, 1f)) for (dy in listOf(-1f, 1f)) {
                fun point(x: Float, y: Float) = center + Offset(dx * x * unit, dy * y * unit)
                val start = point(42f, 16f)
                val corner = point(42f, 37f)
                val end = point(16f, 37f)
                val bracket = Path().apply {
                    moveTo(start.x, start.y)
                    quadraticTo(corner.x, start.y, corner.x, point(42f, 25f).y)
                    quadraticTo(corner.x, corner.y, point(30f, 37f).x, corner.y)
                    lineTo(end.x, end.y)
                }
                drawPath(bracket, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
            }
        }
        for (i in -2..2) {
            val half = (when (kotlin.math.abs(i)) { 0 -> 23f; 1 -> 13f; else -> 5f }) * unit
            val x = center.x + i * unit * (if (framed) 13f else 19f)
            drawLine(color, Offset(x, center.y - half), Offset(x, center.y + half),
                if (framed) stroke else 10f * unit, StrokeCap.Round)
        }
    }
}

@Composable
fun LuctifyPulseCard(
    selectedMood: String?,
    onPlayPulse: () -> Unit,
    onRecognizeMusic: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    listenerName: String = "",
    artwork: List<String> = emptyList(),
) {
    val scheme = MaterialTheme.colorScheme
    val ink = scheme.onPrimaryContainer
    val action = scheme.primary
    val base = scheme.primaryContainer
    val glow = lerp(base, scheme.surfaceBright, .32f)
    val playLabel = stringResource(Res.string.home_pulse_play)
    val identify = stringResource(Res.string.pulse_identify)
    val name = listenerName.trim()
    BoxWithConstraints(
        modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(base, glow, base)))
            .clickable(role = Role.Button, onClickLabel = playLabel, onClick = onPlayPulse),
    ) {
        val artSize = (maxWidth * .47f).coerceAtMost(166.dp)
        val showArt = maxWidth >= 270.dp
        if (showArt) PulseSleeves(artwork, Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).size(artSize))
        Column(
            Modifier.padding(start = 20.dp, end = if (showArt) artSize else 12.dp, top = 12.dp, bottom = 14.dp)
                .heightIn(min = 128.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PulseMark(ink, Modifier.size(19.dp), framed = false)
                Text(stringResource(Res.string.home_pulse_badge).uppercase(), color = ink,
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Text(
                if (selectedMood.isNullOrBlank()) stringResource(Res.string.home_pulse_title)
                else stringResource(Res.string.home_pulse_mood_title, selectedMood),
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                fontSize = 25.sp, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (name.isBlank()) stringResource(Res.string.pulse_for_you)
                else stringResource(Res.string.pulse_made_for, name),
                style = MaterialTheme.typography.bodyMedium, color = ink.copy(alpha = .87f),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(onClick = onPlayPulse, modifier = Modifier.size(48.dp), shape = CircleShape, color = action) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(LuctifyIcons.Filled.PlayArrow, playLabel, Modifier.size(25.dp),
                            tint = scheme.onPrimary)
                    }
                }
                if (onRecognizeMusic != null) {
                    Surface(onClick = onRecognizeMusic, shape = CircleShape, shadowElevation = 4.dp,
                        color = scheme.surfaceContainerLowest,
                        modifier = Modifier.size(48.dp).semantics { contentDescription = identify }) {
                        Box(contentAlignment = Alignment.Center) { PulseMark(scheme.primary, Modifier.size(32.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PulseSleeves(artwork: List<String>, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    // Keep the record dark even when the surface and content tones swap.
    val darkSurface = scheme.surface.luminance() < scheme.onSurface.luminance()
    val vinyl = if (darkSurface) scheme.surface else scheme.onSurface
    val shine = if (darkSurface) scheme.onSurface else scheme.surface
    val highlight = lerp(vinyl, shine, .29f)
    BoxWithConstraints(modifier) {
        val side = maxWidth
        Canvas(Modifier.matchParentSize()) {
            val r = size.width * .32f
            val hub = Offset(size.width * .60f, size.height * .54f)
            repeat(80) { i ->
                val angle = i * PI / 40
                val ray = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(scheme.primary.copy(alpha = .24f), center + ray * (r * .65f), center + ray * (r * 1.75f), .65.dp.toPx())
            }
            drawCircle(Brush.sweepGradient(listOf(vinyl, highlight, vinyl,
                lerp(vinyl, shine, .07f), highlight, vinyl), hub), r, hub)
            repeat(19) { i ->
                drawCircle(shine.copy(alpha = .08f), r * (.42f + .029f * i), hub,
                    style = Stroke(.45.dp.toPx()))
            }
            drawCircle(scheme.tertiaryContainer, r * .35f, hub)
            drawCircle(scheme.onTertiaryContainer, r * .055f, hub)
        }
        for (i in 2 downTo 0) {
            val shape = RoundedCornerShape(8.dp)
            val angle = when (i) { 2 -> 12f; 1 -> 5f; else -> -8f }
            val (tone, onTone) = when (i) {
                2 -> scheme.secondary to scheme.onSecondary
                1 -> scheme.tertiary to scheme.onTertiary
                else -> scheme.primary to scheme.onPrimary
            }
            val colors = listOf(lerp(tone, onTone, .16f), tone)
            Box(
                Modifier.offset(x = side * (.045f + i * .13f), y = side * (.42f - i * .14f))
                    .size(side * (.52f - i * .025f)).rotate(angle)
                    .shadow(6.dp, shape).clip(shape).background(Brush.verticalGradient(colors)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(LuctifyIcons.Rounded.MusicNote, null, Modifier.fillMaxSize(.42f), tint = onTone.copy(alpha = .85f))
                artwork.getOrNull(i)?.let { AsyncImage(url = it, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
            }
        }
    }
}
