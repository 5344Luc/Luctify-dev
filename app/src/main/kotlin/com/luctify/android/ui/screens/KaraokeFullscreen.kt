/*
 * Luctify — Music Streaming & Karaoke
 *
 * Author: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña
 *
 * Original implementation for Luctify.
 */

@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.luctify.android.ui.screens

import android.content.Context
import android.media.AudioManager
import android.provider.Settings.System as DisplaySettings
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luctify.android.playback.PlayerConnection
import com.luctify.android.ui.component.AdaptiveModalBottomSheet
import com.luctify.android.ui.menu.KaraokeAdjustmentButtons
import com.luctify.android.ui.menu.VideoResolutionPage
import com.luctify.shared.settings.Settings
import com.luctify.shared.settings.SliderStyle
import com.luctify.shared.ui.components.sliders.PlaybackProgressSlider
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.player.KaraokeFullscreenActions
import com.luctify.shared.utils.formatDuration
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val glass = Color.Black.copy(alpha = .49f)
private val rim = BorderStroke(1.dp, Color.White.copy(alpha = .38f))

@Composable
internal fun KaraokeFullscreen(actions: KaraokeFullscreenActions, state: KaraokePlayerState, connection: PlayerConnection) {
    val player = actions.player
    val ui by player.uiState.collectAsStateWithLifecycle()
    val focused = LocalWindowInfo.current.isWindowFocused
    val resource by connection.currentPlaybackResource.collectAsStateWithLifecycle()
    var visible by remember { mutableStateOf(true) }
    var interaction by remember { mutableIntStateOf(0) }
    var pressed by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var adjusting by remember { mutableStateOf(false) }
    var quality by remember { mutableStateOf(false) }
    var seeking by remember { mutableStateOf(false) }
    val busy = menu || adjusting || quality || seeking || pressed || !focused || actions.dialogVisible || state.modalVisible
    LaunchedEffect(actions.playing, visible, busy, interaction, state.current?.key) {
        if (!actions.playing) visible = true
        else if (visible && !busy) {
            delay(3000)
            visible = false
        }
    }
    val primary = MaterialTheme.colorScheme.primaryContainer
    val accent = if (primary.luminance() < .42f) lerp(primary, Color.White, .58f) else primary
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        BoxWithConstraints(Modifier.fillMaxSize().pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    pressed = event.changes.any { it.pressed }
                    if (!pressed) interaction++
                }
            }
        }) {
            val narrow = maxWidth < 620.dp
            val compact = maxWidth < 780.dp
            val padding = if (compact) 8.dp else 22.dp
            GestureLayer(actions, ui.isLive) { visible = !visible || !actions.playing }
            AnimatedVisibility(visible, Modifier.align(Alignment.TopCenter),
                enter = fadeIn(tween(240)) + slideInVertically(tween(240)) { -it },
                exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { -it }) {
                Row(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Black.copy(.9f), Color.Black.copy(.64f), Color.Transparent)))
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(start = padding, end = padding, top = 8.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Surface(onClick = actions.exit, shape = CircleShape, color = glass, border = rim) {
                        Icon(LuctifyIcons.Outlined.KeyboardArrowDown, "Exit fullscreen", Modifier.padding(12.dp), tint = Color.White)
                    }
                    val song = state.current?.song
                    val info = remember(song) { song?.playerCredits() }
                    Column(Modifier.weight(1f).padding(horizontal = if (compact) 8.dp else 16.dp)) {
                        Text(info?.title ?: ui.currentSong?.title.orEmpty(), fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 20.sp else 24.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val provider = song?.artists?.joinToString { it.name }
                        Text(listOfNotNull(info?.artist, provider).filter { it.isNotBlank() }.distinct().joinToString(" · "),
                            color = Color.White.copy(.8f), fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    val entry = state.current
                    if (entry != null && actions.canControl) {
                        Surface(onClick = { state.currentSingerKey = entry.key }, shape = CircleShape,
                            color = glass, contentColor = Color.White, border = rim,
                            modifier = Modifier.widthIn(max = if (compact) 142.dp else 226.dp)
                                .semantics { contentDescription = "Assign singer, " + entry.song.queueSingerName() }) {
                            Row(Modifier.height(48.dp).padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                if (!narrow) {
                                    KaraokeMicrophone(accent)
                                    DividerLine()
                                }
                                SingerIdentity(entry.song, state, narrow)
                            }
                        }
                    }
                    if (!narrow) {
                        IconButton(actions.like) {
                            Icon(if (actions.liked) LuctifyIcons.Filled.Favorite else LuctifyIcons.Outlined.FavoriteBorder,
                                if (actions.liked) "Unlike" else "Like", tint = if (actions.liked) accent else Color.White)
                        }
                        if (actions.canControl) IconButton(actions.cast) { Icon(LuctifyIcons.Outlined.Cast, "Cast") }
                    }
                    Box {
                        IconButton({ menu = true }) { Icon(LuctifyIcons.Outlined.MoreVert, "Playback options") }
                        DropdownMenu(menu, { menu = false }) {
                            @Composable
                            fun option(title: String, run: () -> Unit) {
                                DropdownMenuItem(text = { Text(title) }, onClick = { menu = false; run() })
                            }
                            if (narrow) {
                                option(if (actions.liked) "Unlike" else "Like", actions.like)
                                if (actions.canControl) option("Cast", actions.cast)
                            }
                            option("Share", actions.share)
                            if (actions.canControl) {
                                option("Sleep timer", actions.timer)
                                option(if (ui.isShuffleOn) "Turn off shuffle" else "Shuffle") { player.toggleShuffle() }
                                option("Repeat · " + when (ui.repeatMode) { 1 -> "One"; 2 -> "All"; else -> "Off" }) { player.toggleRepeat() }
                            }
                            option(if (ui.isLyricsVisible) "Hide lyrics" else "Lyrics") { player.setLyricsVisible(!ui.isLyricsVisible) }
                            option(if (ui.isSubtitleActive) "Hide captions" else "Captions") { player.setSubtitleActive(!ui.isSubtitleActive) }
                            actions.pip?.let { option("Picture-in-picture", it) }
                            if (actions.canControl && !actions.casting && resource?.hasVideo == true) {
                                option("Video quality") { quality = true }
                            }
                            option("More playback settings", actions.settings)
                        }
                    }
                }
            }
            AnimatedVisibility(visible, Modifier.align(Alignment.BottomCenter),
                enter = fadeIn(tween(240)) + slideInVertically(tween(240)) { it },
                exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { it }) {
                Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(.64f), Color.Black.copy(.9f))))
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(horizontal = padding).padding(top = 12.dp, bottom = if (compact) 8.dp else 22.dp)) {
                    key(state.current?.key) {
                        Timeline(actions, accent, ui.isLive) { seeking = it }
                    }
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val stacked = maxWidth < 578.dp
                        val side = if (stacked) maxWidth / 2 - 4.dp else (maxWidth - if (compact) 168.dp else 212.dp) / 2
                        val offset = if (stacked && actions.canControl) 68.dp else 0.dp
                        if (actions.canControl) Transport(actions, compact, Modifier.align(Alignment.TopCenter))
                        state.next?.let { next ->
                            val credits = remember(next.song) { next.song.playerCredits() }
                            Surface(onClick = { state.selectedKey = next.key }, color = glass, border = rim,
                                shape = RoundedCornerShape(20.dp), contentColor = Color.White,
                                modifier = Modifier.align(Alignment.TopStart).padding(top = offset).width(side.coerceAtMost(310.dp))) {
                                Row(Modifier.height(if (compact) 52.dp else 64.dp).padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    if (side >= 160.dp) {
                                        KaraokeArtwork(next.song, Modifier.width(if (compact) 54.dp else 78.dp).aspectRatio(16f / 9f), 8.dp)
                                        DividerLine()
                                    }
                                    Column {
                                        Text("Up next", color = accent, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                        Text(credits.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                        Row(Modifier.align(Alignment.TopEnd).padding(top = offset).width(side.coerceAtMost(282.dp))
                            .height(if (compact) 52.dp else 64.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End) {
                            Surface(shape = CircleShape, color = glass, contentColor = Color.White, border = rim,
                                modifier = Modifier.weight(1f, fill = false)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    KaraokeAdjustmentButtons(connection, actions.canControl && !actions.casting && side >= 194.dp,
                                        fullscreen = true, compact = side < 244.dp, onDialog = { adjusting = it })
                                    IconButton({ player.setQueueVisible(!ui.isQueueVisible) }) {
                                        Icon(LuctifyIcons.AutoMirrored.Outlined.QueueMusic, "Queue")
                                    }
                                }
                            }
                            IconButton(actions.exit) { Icon(LuctifyIcons.Default.FullscreenExit, "Exit fullscreen") }
                        }
                    }
                }
            }
            SnackbarHost(state.snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
        }
    }
    if (quality) {
        AdaptiveModalBottomSheet(onDismissRequest = { quality = false }) {
            VideoResolutionPage(resource?.videoHeight, resource?.availableVideoHeights.orEmpty(), Settings.shared.musicVideoQuality,
                onSelect = { player.changeMusicVideoResolution(it); quality = false }, onBack = { quality = false })
        }
    }
}

@Composable
private fun DividerLine() {
    VerticalDivider(Modifier.padding(horizontal = 9.dp).height(26.dp), color = Color.White.copy(.4f))
}

@Composable
private fun Transport(actions: KaraokeFullscreenActions, compact: Boolean, modifier: Modifier) {
    val input = remember { MutableInteractionSource() }
    val down by input.collectIsPressedAsState()
    val scale by animateFloatAsState(if (down) .92f else 1f, label = "Playback press")
    val colors = MaterialTheme.colorScheme
    val glow = colors.primaryContainer.copy(.38f)
    Row(modifier, verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 22.dp)) {
        IconButton({ actions.player.previous() }) { Icon(LuctifyIcons.Rounded.SkipPrevious, "Previous", Modifier.size(32.dp)) }
        Surface(onClick = { actions.player.togglePlayPause() }, interactionSource = input,
            shape = RoundedCornerShape(20.dp), color = colors.primaryContainer, contentColor = colors.onPrimaryContainer,
            shadowElevation = 6.dp, border = rim,
            modifier = Modifier.size(if (compact) 64.dp else 68.dp).scale(scale).drawBehind {
                val radius = size.width * .94f
                drawCircle(Brush.radialGradient(listOf(glow, Color.Transparent), radius = radius), radius)
            }) {
            Crossfade(actions.playing, animationSpec = tween(210), label = "Play pause") { playing ->
                Icon(if (playing) LuctifyIcons.Rounded.Pause else LuctifyIcons.Rounded.PlayArrow,
                    if (playing) "Pause" else "Play", Modifier.fillMaxSize().padding(13.dp))
            }
        }
        IconButton({ actions.player.next() }) { Icon(LuctifyIcons.Rounded.SkipNext, "Next", Modifier.size(32.dp)) }
    }
}

@Composable
private fun Timeline(actions: KaraokeFullscreenActions, accent: Color, live: Boolean, onSeeking: (Boolean) -> Unit) {
    val player = actions.player
    val position by player.currentPosition.collectAsStateWithLifecycle()
    val buffered by player.bufferedProgress.collectAsStateWithLifecycle()
    val duration = actions.duration.coerceAtLeast(0)
    var drag by remember(duration) { mutableStateOf<Float?>(null) }
    val fraction = drag ?: (position.toFloat() / duration.coerceAtLeast(1)).coerceIn(0f, 1f)
    val elapsed = formatDuration(drag?.let { (duration * it).toLong() } ?: position.coerceAtLeast(0))
    DisposableEffect(duration) { onDispose { onSeeking(false) } }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(elapsed, style = MaterialTheme.typography.titleMedium)
        BoxWithConstraints(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            PlaybackProgressSlider(value = fraction, isPlaying = actions.playing, enabled = actions.canControl && !live && duration > 0,
                style = SliderStyle.WAVY, trackThicknessDp = 2.5f, bufferedFraction = buffered,
                colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = Color.White.copy(.28f)),
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Seek" }.drawBehind {
                    val point = center.copy(x = size.width * if (layoutDirection == LayoutDirection.Rtl) 1f - fraction else fraction)
                    val radius = 19.dp.toPx()
                    drawCircle(Brush.radialGradient(listOf(accent.copy(.5f), Color.Transparent), point, radius), radius, point)
                },
                onValueChange = { drag = it; onSeeking(true) },
                onValueChangeFinished = {
                    drag?.let { player.seekTo(it, duration, player.uiState.value.currentSong?.id) }
                    drag = null
                    onSeeking(false)
                })
            if (drag != null) {
                Text(elapsed, Modifier.offset(x = (maxWidth - 64.dp).coerceAtLeast(0.dp) * fraction, y = (-32).dp)
                    .background(Color.Black.copy(.85f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
        Text(if (live) "Live" else formatDuration(duration), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun GestureLayer(actions: KaraokeFullscreenActions, live: Boolean, toggle: () -> Unit) {
    val window = LocalActivity.current?.window
    val context = LocalContext.current
    val audio = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val stream = AudioManager.STREAM_MUSIC
    val latestToggle by rememberUpdatedState(toggle)
    var hint by remember { mutableStateOf("") }
    var revision by remember { mutableIntStateOf(0) }
    var showing by remember { mutableStateOf(false) }
    fun feedback(value: String) {
        hint = value
        revision++
    }
    LaunchedEffect(revision) {
        if (revision > 0) {
            showing = true
            delay(780)
            showing = false
        }
    }
    DisposableEffect(window) {
        val initial = window?.attributes?.screenBrightness
        onDispose {
            if (window != null && initial != null) window.attributes = window.attributes.apply { screenBrightness = initial }
        }
    }
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemGestures)
        .pointerInput(actions.canControl, live, actions.player) {
            detectTapGestures(onTap = { latestToggle() }, onDoubleTap = { point ->
                if (actions.canControl && !live) {
                    val forward = point.x >= size.width / 2f
                    actions.player.seekBy(if (forward) 10000L else -10000L)
                    feedback(if (forward) "+10 s" else "−10 s")
                }
            })
        }.pointerInput(window, audio) {
            var brightness = false
            var level = 0f
            val maximum = audio.getStreamMaxVolume(stream).coerceAtLeast(1)
            detectVerticalDragGestures(onDragStart = { point ->
                brightness = point.x < size.width / 2f
                level = if (brightness) window?.attributes?.screenBrightness?.takeIf { it >= 0f }
                    ?: (DisplaySettings.getInt(context.contentResolver, DisplaySettings.SCREEN_BRIGHTNESS, 128) / 255f)
                else audio.getStreamVolume(stream).toFloat() / maximum
            }) { change, amount ->
                change.consume()
                level = (level - amount / size.height.coerceAtLeast(1)).coerceIn(if (brightness) .02f else 0f, 1f)
                if (brightness && window != null) {
                    window.attributes = window.attributes.apply { screenBrightness = level }
                    feedback("Brightness ${(level * 100).roundToInt()}%")
                } else if (!brightness && !audio.isVolumeFixed) {
                    val value = (level * maximum).roundToInt()
                    runCatching { audio.setStreamVolume(stream, value, 0) }
                    feedback("Volume ${(audio.getStreamVolume(stream) * 100f / maximum).roundToInt()}%")
                }
            }
        }, contentAlignment = Alignment.Center) {
        AnimatedVisibility(showing, enter = fadeIn(), exit = fadeOut()) {
            Text(hint, Modifier.background(Color.Black.copy(.78f), CircleShape).padding(horizontal = 20.dp, vertical = 10.dp))
        }
    }
}
