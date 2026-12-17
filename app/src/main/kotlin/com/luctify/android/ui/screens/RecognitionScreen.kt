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

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.luctify.android.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.withResumed
import coil3.compose.AsyncImage
import com.luctify.android.LocalPlaylistAdder
import com.luctify.android.playback.LocalPlayerConnection
import com.luctify.android.recognition.MusicRecognitionService
import com.luctify.android.recognition.RecognitionWidgetService
import com.luctify.android.LocalMiniPlayerBottomInset
import com.luctify.shared.ui.components.PulseMark
import com.luctify.shared.generated.resources.back
import com.luctify.shared.generated.resources.play
import com.luctify.shared.generated.resources.pulse_identify
import com.luctify.shared.generated.resources.pulse_favorite
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.sp
import com.luctify.shared.db.MusicDatabase
import com.luctify.shared.db.entities.RecognitionHistory
import com.luctify.shared.db.entities.toSongItem
import com.luctify.shared.generated.resources.Res
import com.luctify.shared.generated.resources.add_to_playlist
import com.luctify.shared.generated.resources.cancel
import com.luctify.shared.generated.resources.clear_search
import com.luctify.shared.generated.resources.delete
import com.luctify.shared.generated.resources.device_has_no_microphone
import com.luctify.shared.generated.resources.last_week
import com.luctify.shared.generated.resources.liked
import com.luctify.shared.generated.resources.listening
import com.luctify.shared.generated.resources.microphone_unavailable
import com.luctify.shared.generated.resources.no_match_found
import com.luctify.shared.generated.resources.no_matches
import com.luctify.shared.generated.resources.no_recognized_songs_hint
import com.luctify.shared.generated.resources.no_recognized_songs_yet
import com.luctify.shared.generated.resources.processing
import com.luctify.shared.generated.resources.re_listen
import com.luctify.shared.generated.resources.recognition_error
import com.luctify.shared.generated.resources.recognition_history
import com.luctify.shared.generated.resources.recognition_history_earlier
import com.luctify.shared.generated.resources.recognition_history_save_failed
import com.luctify.shared.generated.resources.recognition_listening_hint
import com.luctify.shared.generated.resources.recognition_match_found
import com.luctify.shared.generated.resources.recognition_microphone_permission_description
import com.luctify.shared.generated.resources.recognition_microphone_permission_not_granted
import com.luctify.shared.generated.resources.recognition_no_match_message
import com.luctify.shared.generated.resources.recognize
import com.luctify.shared.generated.resources.search_recognized_songs
import com.luctify.shared.generated.resources.shortcut_open_settings
import com.luctify.shared.generated.resources.tap_to_recognize
import com.luctify.shared.generated.resources.this_week
import com.luctify.shared.generated.resources.today
import com.luctify.shared.generated.resources.try_again
import com.luctify.shared.generated.resources.yesterday
import com.luctify.shared.model.HistoryDateBucket
import com.luctify.shared.model.SongItem
import com.luctify.shared.model.historyDateBucket
import com.luctify.shared.recognition.RecognitionResult
import com.luctify.shared.recognition.RecognitionStatus
import com.luctify.shared.recognition.toSongItem
import com.luctify.shared.state.SongLikeState
import com.luctify.shared.ui.LocalIsTv
import com.luctify.shared.ui.components.AlertDialog
import com.luctify.shared.ui.components.HistoryEntryGroupPosition
import com.luctify.shared.ui.components.sliders.rememberWavePhase
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.navigation.LocalContentObscured
import com.luctify.shared.ui.navigation.LocalRootContentActive
import com.luctify.shared.ui.theme.ComponentShapes
import com.luctify.shared.ui.tv.tvFocusHighlight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Clock
import android.provider.Settings as AndroidSettings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RecognitionScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHistory: () -> Unit,
) {
    val context = LocalContext.current
    val database: MusicDatabase = koinInject()
    val playerConnection = LocalPlayerConnection.current
    val scope = rememberCoroutineScope()
    val isTv = LocalIsTv.current
    val hasMicrophone =
        remember(context) {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
        }
    val status by MusicRecognitionService.status.collectAsState()
    var hasPermission by remember { mutableStateOf(MusicRecognitionService.hasRecordPermission(context)) }
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    val activity = LocalActivity.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            hasPermission = MusicRecognitionService.hasRecordPermission(context)
            if (hasPermission) showPermissionDialog = false
        }
    }
    val addToPlaylist = LocalPlaylistAdder.current
    var recognitionRequested by remember { mutableStateOf(false) }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            hasPermission = granted
            showPermissionDialog = !granted
            if (granted) recognitionRequested = true
        }

    LaunchedEffect(recognitionRequested, lifecycle) {
        if (recognitionRequested) {
            lifecycle.withResumed {
                recognitionRequested = false
                if (MusicRecognitionService.hasRecordPermission(context)) {
                    RecognitionWidgetService.start(context)
                } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }
    }

    fun startRecognition() {
        if (hasMicrophone) recognitionRequested = true
    }

    if (showPermissionDialog) {
        val canRequestAgain =
            activity?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.RECORD_AUDIO) } == true
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text(stringResource(Res.string.recognition_microphone_permission_not_granted)) },
            text = { Text(stringResource(Res.string.recognition_microphone_permission_description)) },
            confirmButton = {
                Button(onClick = {
                    showPermissionDialog = false
                    if (canRequestAgain) {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        context.startActivity(
                            Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()),
                        )
                    }
                }, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(if (canRequestAgain) Res.string.try_again else Res.string.shortcut_open_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    LaunchedEffect(Unit) {
        if (!isTv && hasMicrophone && status is RecognitionStatus.Ready) startRecognition()
    }

    BackHandler(enabled = status !is RecognitionStatus.Ready) {
        if (status is RecognitionStatus.Listening || status is RecognitionStatus.Processing) {
            RecognitionWidgetService.stop(context)
        } else {
            MusicRecognitionService.reset()
        }
    }

    val scheme = MaterialTheme.colorScheme
    val page = scheme.surface
    val ink = scheme.onSurface
    val miniPlayerInset = LocalMiniPlayerBottomInset.current
    val screenHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    val heroLimit = (screenHeight - miniPlayerInset - 372.dp).coerceIn(176.dp, 346.dp)
    val scroll = rememberScrollState()
    LaunchedEffect(status is RecognitionStatus.Success) { scroll.scrollTo(0) }
    Column(
        Modifier.fillMaxSize().background(page).windowInsetsPadding(WindowInsets.statusBars)
            .padding(bottom = miniPlayerInset),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp).heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(LuctifyIcons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.back), tint = ink)
            }
            Text(
                stringResource(Res.string.pulse_identify), Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold,
                color = ink, textAlign = TextAlign.Center,
            )
            IconButton(onClick = onNavigateToHistory) {
                Icon(LuctifyIcons.Outlined.History, stringResource(Res.string.recognition_history), tint = ink)
            }
        }
        Column(
            modifier = Modifier.widthIn(max = 520.dp).fillMaxSize().verticalScroll(scroll)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            RecognitionHero(
                kind = status.heroKind(hasMicrophone),
                maxDiameter = heroLimit,
                isListening = status is RecognitionStatus.Listening,
                onCapture = {
                    if (status is RecognitionStatus.Listening) RecognitionWidgetService.stop(context) else startRecognition()
                },
            )
            AnimatedContent(
                targetState = status,
                // Keep capture controls stable when recording starts.
                contentKey = { target ->
                    when (target) {
                        RecognitionStatus.Ready, RecognitionStatus.Listening -> "capture"
                        RecognitionStatus.Processing -> "processing"
                        is RecognitionStatus.NoMatch -> "no_match"
                        is RecognitionStatus.Error -> "error"
                        is RecognitionStatus.Success -> "success"
                    }
                },
                transitionSpec = {
                    (
                        fadeIn(tween(220, delayMillis = 60)) +
                            scaleIn(tween(220, delayMillis = 60), initialScale = 0.94f)
                    ).togetherWith(
                        fadeOut(tween(100)) + scaleOut(tween(120), targetScale = 0.94f),
                    ).using(SizeTransform(clip = false))
                },
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                label = "recognition_status",
            ) { current ->
                when (current) {
                    RecognitionStatus.Ready, RecognitionStatus.Listening -> {
                        if (hasMicrophone) {
                            RecognitionCaptureFooter(
                                isListening = current is RecognitionStatus.Listening,
                                onCancel = { RecognitionWidgetService.stop(context) },
                            )
                        } else {
                            RecognitionMessageContent(
                                title = stringResource(Res.string.microphone_unavailable),
                                message = stringResource(Res.string.device_has_no_microphone),
                                onRetry = null,
                            )
                        }
                    }

                    RecognitionStatus.Processing -> {
                        RecognitionProcessingFooter()
                    }

                    is RecognitionStatus.NoMatch -> {
                        RecognitionNoMatchContent(message = current.message, onTryAgain = ::startRecognition)
                    }

                    is RecognitionStatus.Error -> {
                        RecognitionMessageContent(
                            title = stringResource(Res.string.recognition_error),
                            message = current.message,
                            onRetry = ::startRecognition,
                        )
                    }

                    is RecognitionStatus.Success -> {
                        val effectiveResult = current.result
                        val song = effectiveResult.toSongItem()
                        val isLiked = song != null && SongLikeState.isLiked(song.id)
                        RecognitionSuccessState(
                            result = effectiveResult,
                            historySaved = current.historySaved,
                            song = song,
                            isLiked = isLiked,
                            onPlay = { song?.let { playerConnection?.playSong(it, "") } },
                            onRetry = ::startRecognition,
                            onLike = {
                                song?.let { s ->
                                    val liked = SongLikeState.toggleLike(s)
                                    scope.launch(Dispatchers.IO) {
                                        val trackId =
                                            effectiveResult.trackId.ifBlank {
                                                "${effectiveResult.title}:${effectiveResult.artist}"
                                            }
                                        database.dao().updateRecognitionHistoryLikedByTrack(trackId, liked)
                                    }
                                }
                            },
                            onAddToPlaylist = { song?.let { addToPlaylist(listOf(it)) } },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecognitionHistoryContent(
    history: List<RecognitionHistory>,
    query: String,
    onQueryChange: (String) -> Unit,
    onPlay: (RecognitionHistory) -> Unit,
    onDelete: (RecognitionHistory) -> Unit,
) {
    val textFieldState = rememberTextFieldState(initialText = query)
    val searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded)
    val latestQuery by rememberUpdatedState(query)
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .collect { text ->
                if (text != latestQuery) {
                    latestOnQueryChange(text)
                }
            }
    }

    val searchBarColors =
        SearchBarDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
    var nowMs by remember { mutableLongStateOf(Clock.System.now().toEpochMilliseconds()) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                nowMs = Clock.System.now().toEpochMilliseconds()
                val zone = ZoneId.systemDefault()
                val nextDay =
                    Instant
                        .ofEpochMilli(
                            nowMs,
                        ).atZone(zone)
                        .toLocalDate()
                        .plusDays(1)
                        .atStartOfDay(zone)
                        .toInstant()
                        .toEpochMilli()
                delay((nextDay - nowMs).coerceAtLeast(1))
            }
        }
    }
    val grouped =
        remember(history, nowMs) {
            history.groupBy { entry ->
                historyDateBucket(entry.recognizedAt.toInstant(TimeZone.UTC).toEpochMilliseconds(), nowMs)
            }
        }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
            ) {
                SearchBarDefaults.InputField(
                    textFieldState = textFieldState,
                    searchBarState = searchBarState,
                    onSearch = {},
                    modifier = Modifier.fillMaxSize(),
                    placeholder = {
                        Text(stringResource(Res.string.search_recognized_songs))
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = LuctifyIcons.Default.Search,
                            contentDescription = null,
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }, shapes = IconButtonDefaults.shapes()) {
                                Icon(
                                    imageVector = LuctifyIcons.Default.Clear,
                                    contentDescription = stringResource(Res.string.clear_search),
                                )
                            }
                        }
                    },
                    colors = searchBarColors.inputFieldColors,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) {
            RecognitionHistoryEmptyState(isSearching = query.isNotBlank())
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                grouped.forEach { (bucket, entries) ->
                    item(key = "header_${bucket.name}") {
                        Text(
                            text = stringResource(bucket.labelRes()),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 4.dp),
                        )
                    }
                    itemsIndexed(entries, key = { _, entry -> entry.id }) { index, entry ->
                        RecognitionHistoryRow(
                            entry = entry,
                            groupPosition =
                                when {
                                    entries.size == 1 -> HistoryEntryGroupPosition.SINGLE
                                    index == 0 -> HistoryEntryGroupPosition.FIRST
                                    index == entries.lastIndex -> HistoryEntryGroupPosition.LAST
                                    else -> HistoryEntryGroupPosition.MIDDLE
                                },
                            onPlay = { onPlay(entry) },
                            onDelete = { onDelete(entry) },
                        )
                    }
                }
            }
        }
    }
}

private fun HistoryDateBucket.labelRes(): StringResource =
    when (this) {
        HistoryDateBucket.TODAY -> Res.string.today
        HistoryDateBucket.YESTERDAY -> Res.string.yesterday
        HistoryDateBucket.THIS_WEEK -> Res.string.this_week
        HistoryDateBucket.LAST_WEEK -> Res.string.last_week
        HistoryDateBucket.MONTH -> Res.string.recognition_history_earlier
    }

@Composable
private fun RecognitionHistoryRow(
    entry: RecognitionHistory,
    groupPosition: HistoryEntryGroupPosition,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
) {
    val time =
        remember(entry.recognizedAt) {
            val millis = entry.recognizedAt.toInstant(TimeZone.UTC).toEpochMilliseconds()
            DateTimeFormatter
                .ofLocalizedTime(FormatStyle.SHORT)
                .format(
                    Instant
                        .ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault()),
                )
        }
    val playable = remember(entry) { entry.toSongItem() != null }
    val shape =
        when (groupPosition) {
            HistoryEntryGroupPosition.SINGLE -> ComponentShapes.MenuGroupShape
            HistoryEntryGroupPosition.FIRST -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 5.dp, bottomEnd = 5.dp)
            HistoryEntryGroupPosition.MIDDLE -> RoundedCornerShape(5.dp)
            HistoryEntryGroupPosition.LAST -> RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
        }

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 1.dp)
                .clip(shape)
                .clickable(enabled = playable, onClick = onPlay),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = entry.coverArtHqUrl ?: entry.coverArtUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .size(56.dp)
                        .clip(ComponentShapes.SmallThumbnailShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.artist}${entry.album?.let { " ·\u00a0$it" }.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete, shapes = IconButtonDefaults.shapes()) {
                Icon(
                    imageVector = LuctifyIcons.Outlined.Delete,
                    contentDescription = stringResource(Res.string.delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RecognitionHistoryEmptyState(isSearching: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        RecognitionBlobIcon(
            icon = LuctifyIcons.Outlined.History,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            blobSize = 140.dp,
            iconSize = 52.dp,
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(if (isSearching) Res.string.no_matches else Res.string.no_recognized_songs_yet),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        if (!isSearching) {
            Text(
                text = stringResource(Res.string.no_recognized_songs_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

private const val WAVEFORM_BAR_COUNT = 25

private enum class HeroKind { Capture, Processing, NoMatch, Error, NoMic, None }

private fun RecognitionStatus.heroKind(hasMicrophone: Boolean): HeroKind =
    when (this) {
        RecognitionStatus.Ready -> if (hasMicrophone) HeroKind.Capture else HeroKind.NoMic
        RecognitionStatus.Listening -> HeroKind.Capture
        RecognitionStatus.Processing -> HeroKind.Processing
        is RecognitionStatus.NoMatch -> HeroKind.NoMatch
        is RecognitionStatus.Error -> HeroKind.Error
        is RecognitionStatus.Success -> HeroKind.None
    }

// Build one scalloped outline and transform it for each concentric band.
private fun pulseOutline(): Path = Path().apply {
    for (i in 0..360) {
        val angle = i * PI / 180.0
        val radius = 98.0 + 2.0 * cos(12.0 * angle)
        val x = (radius * cos(angle)).toFloat()
        val y = (radius * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
private fun RecognitionHero(
    kind: HeroKind,
    maxDiameter: androidx.compose.ui.unit.Dp,
    isListening: Boolean,
    onCapture: () -> Unit,
) {
    if (kind == HeroKind.None) return
    if (kind != HeroKind.Capture && kind != HeroKind.Processing) {
        val error = kind == HeroKind.NoMic || kind == HeroKind.Error
        RecognitionBlobIcon(
            icon = when (kind) {
                HeroKind.NoMic -> LuctifyIcons.Rounded.Mic
                HeroKind.NoMatch -> LuctifyIcons.Filled.SearchOff
                else -> LuctifyIcons.Filled.Error
            },
            containerColor = if (error) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
        )
        return
    }
    val label = stringResource(if (isListening) Res.string.cancel else Res.string.recognize)
    val scheme = MaterialTheme.colorScheme
    val active = recognitionMotionActive()
    val phase = rememberWavePhase(active && (isListening || kind == HeroKind.Processing), 4_800L)
    val level by MusicRecognitionService.audioLevel.collectAsState()
    val amplitude = animateFloatAsState(
        targetValue = if (active && isListening) level.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(115),
        label = "pulse_input",
    )
    val outline = remember { pulseOutline() }
    val outer = lerp(scheme.surface, scheme.primaryContainer, .42f)
    val inner = lerp(scheme.primaryContainer, scheme.primary, .72f)
    val stars = remember { listOf(.19f to .075f, .155f to .125f, .90f to .18f, .12f to .84f, .87f to .86f, .93f to .81f) }
    Box(
        Modifier.widthIn(max = maxDiameter).fillMaxWidth().aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val t = phase.value * 2f * PI.toFloat()
            val energy = amplitude.value
            val origin = center
            val radius = size.minDimension * .466f
            for (i in 0..8) {
                val fraction = i / 8f
                val ripple = sin(t * 2f - i * .62f)
                val scaleFactor = radius * (1f - .071f * i + ripple * .012f + energy * .025f) / 100f
                withTransform({
                    translate(origin.x, origin.y)
                    rotate(phase.value * 30f + i * 1.9f, Offset.Zero)
                    scale(scaleFactor, scaleFactor, Offset.Zero)
                }) {
                    drawPath(outline, if (i == 8) scheme.primary else lerp(outer, inner, fraction * fraction))
                }
            }
            stars.forEachIndexed { index, (x, y) ->
                val length = size.minDimension * (if (index % 3 == 0) .019f else .012f) *
                    (1f + .22f * sin(t + index))
                val px = x * size.width
                val py = y * size.height
                val star = Path().apply {
                    moveTo(px, py - length)
                    quadraticTo(px, py, px + length, py)
                    quadraticTo(px, py, px, py + length)
                    quadraticTo(px, py, px - length, py)
                    quadraticTo(px, py, px, py - length)
                    close()
                }
                drawPath(star, scheme.tertiary)
            }
        }
        Box(
            Modifier.fillMaxSize(.40f).clip(CircleShape).then(
                if (kind == HeroKind.Capture) Modifier.tvFocusHighlight(CircleShape)
                    .semantics { contentDescription = label }
                    .clickable(role = Role.Button, onClickLabel = label, onClick = onCapture)
                else Modifier,
            ),
            contentAlignment = Alignment.Center,
        ) {
            PulseMark(scheme.onPrimary, Modifier.fillMaxSize(.53f).graphicsLayer {
                scaleX = 1f + amplitude.value * .09f
                scaleY = scaleX
            })
        }
    }
    if (isListening) {
        var elapsedSeconds by remember { mutableIntStateOf(0) }
        LaunchedEffect(Unit) {
            while (true) {
                delay(1_000)
                elapsedSeconds++
            }
        }
        Text(stringResource(Res.string.listening), style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = scheme.onSurface)
        Text(formatElapsed(elapsedSeconds), style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun RecognitionCaptureFooter(
    isListening: Boolean,
    onCancel: () -> Unit,
) {
    val audioLevel by MusicRecognitionService.audioLevel.collectAsState()
    val latestLevel by rememberUpdatedState(audioLevel)
    val levels =
        remember {
            mutableStateListOf<Float>().apply { repeat(WAVEFORM_BAR_COUNT) { add(0f) } }
        }
    LaunchedEffect(isListening) {
        if (!isListening) return@LaunchedEffect
        for (i in levels.indices) levels[i] = 0f
        while (true) {
            delay(70)
            levels.removeAt(0)
            levels.add(latestLevel)
        }
    }
    val idlePhase = rememberWavePhase(isListening && recognitionMotionActive(), 2_400L)
    val scheme = MaterialTheme.colorScheme
    val accent = scheme.primary

    Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = !isListening,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(100)),
        ) {
            Text(
                text = stringResource(Res.string.tap_to_recognize),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        AnimatedVisibility(
            visible = isListening,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(100)),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RecognitionWaveform(
                    levels = levels,
                    idlePhase = { idlePhase.value * (2 * PI).toFloat() },
                    color = accent,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.recognition_listening_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                FilledTonalButton(
                    onClick = onCancel,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = scheme.secondaryContainer,
                        contentColor = scheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.tvFocusHighlight(RoundedCornerShape(100.dp)),
                    shape = CircleShape,
                ) {
                    Icon(
                        imageVector = LuctifyIcons.Outlined.Close,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.cancel))
                }
            }
        }
    }
}

@Composable
private fun RecognitionProcessingFooter() {
    Box(
        modifier = Modifier.fillMaxWidth().height(152.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Text(
            text = stringResource(Res.string.processing),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun RecognitionWaveform(
    levels: List<Float>,
    idlePhase: () -> Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val barWidth = minOf(5.dp.toPx(), size.width / (levels.size * 1.8f))
        val gap = barWidth * .78f
        val count = levels.size
        val totalWidth = count * barWidth + (count - 1) * gap
        val startX = (size.width - totalWidth) / 2f
        val minHeight = 8.dp.toPx()
        levels.forEachIndexed { index, level ->
            val position = index / (count - 1).coerceAtLeast(1).toFloat()
            val envelope = sin(position * PI.toFloat()).coerceAtLeast(0f)
            val wave = .5f + .5f * sin(position * 13f + idlePhase())
            val idle = .06f + envelope * (.14f + .45f * wave)
            val amount = maxOf(idle, level.coerceIn(0f, 1f))
            val barHeight = minHeight + (size.height - barWidth - minHeight) * amount
            val x = startX + index * (barWidth + gap) + barWidth / 2f
            drawLine(
                color = color,
                start = Offset(x, (size.height - barHeight) / 2f),
                end = Offset(x, (size.height + barHeight) / 2f),
                strokeWidth = barWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}

private val blobBasis =
    Array(241) { index ->
        val angle = 2.0 * PI * index / 240
        doubleArrayOf(cos(angle), sin(angle), cos(2 * angle), sin(2 * angle), cos(3 * angle), sin(3 * angle))
    }

@Composable
private fun recognitionMotionActive(): Boolean {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    return lifecycle == Lifecycle.State.RESUMED && LocalRootContentActive.current && !LocalContentObscured.current
}

private data class MorphingBlobShape(
    val amplitude2: Float,
    val amplitude3: Float,
    val phase2: Float,
    val phase3: Float,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val baseRadius = minOf(size.width, size.height) / 2f
        val steps = 240
        val path = Path()
        val cos2 = cos(phase2.toDouble())
        val sin2 = sin(phase2.toDouble())
        val cos3 = cos(phase3.toDouble())
        val sin3 = sin(phase3.toDouble())
        for (i in 0..steps) {
            val basis = blobBasis[i]
            val deviation = amplitude2 * (basis[2] * cos2 - basis[3] * sin2) + amplitude3 * (basis[4] * cos3 - basis[5] * sin3)
            val radius = baseRadius * (1f - amplitude2 - amplitude3 + deviation.toFloat())
            val x = centerX + radius * basis[0].toFloat()
            val y = centerY + radius * basis[1].toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

private fun formatElapsed(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"

@Composable
private fun RecognitionSuccessState(
    result: RecognitionResult,
    historySaved: Boolean,
    song: SongItem?,
    isLiked: Boolean,
    onRetry: () -> Unit,
    onPlay: () -> Unit,
    onLike: () -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val ink = scheme.onSurface
    val accent = scheme.primary
    val onAccent = scheme.onPrimary
    val artwork = result.coverArtHqUrl?.takeIf { it.isNotBlank() } ?: result.coverArtUrl
    val coverShape = RoundedCornerShape(12)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(lerp(scheme.surfaceContainer, scheme.primaryContainer, .42f))
            .padding(horizontal = 12.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(LuctifyIcons.Filled.Check, null,
                Modifier.size(30.dp).background(accent, CircleShape).padding(5.dp), tint = onAccent)
            Text(stringResource(Res.string.recognition_match_found), style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold, color = ink)
        }
        Box(
            Modifier.padding(vertical = 24.dp).widthIn(max = 288.dp).fillMaxWidth(.74f).aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            if (!artwork.isNullOrBlank()) {
                AsyncImage(
                    model = artwork, contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize().graphicsLayer { scaleX = 1.15f; scaleY = 1.15f }
                        .alpha(.37f).blur(28.dp, edgeTreatment = androidx.compose.ui.draw.BlurredEdgeTreatment.Unbounded)
                        .clip(coverShape),
                )
            }
            Box(Modifier.fillMaxSize().clip(coverShape).background(accent.copy(alpha = .17f)),
                contentAlignment = Alignment.Center) {
                Icon(LuctifyIcons.Rounded.MusicNote, null, Modifier.fillMaxSize(.28f), tint = accent)
                if (!artwork.isNullOrBlank()) {
                    AsyncImage(model = artwork, contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize())
                }
            }
        }
        Text(result.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(result.artist, style = MaterialTheme.typography.titleMedium, fontSize = 18.sp,
            textAlign = TextAlign.Center, color = ink.copy(alpha = .78f),
            modifier = Modifier.padding(top = 4.dp))
        result.album?.takeIf { it.isNotBlank() }?.let { album ->
            Text(album, style = MaterialTheme.typography.bodyLarge, color = ink.copy(alpha = .68f),
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
        }
        if (!historySaved) {
            Text(stringResource(Res.string.recognition_history_save_failed),
                color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onPlay, enabled = song != null, shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).heightIn(min = 52.dp)
                .tvFocusHighlight(CircleShape),
        ) {
            Icon(LuctifyIcons.Filled.PlayArrow, null, Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.play), style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            val favorite = stringResource(if (isLiked) Res.string.liked else Res.string.pulse_favorite)
            MatchAction(Modifier.weight(1f), favorite, song != null, onLike, ink) {
                Icon(if (isLiked) LuctifyIcons.Filled.Favorite else LuctifyIcons.Outlined.FavoriteBorder,
                    null, Modifier.size(28.dp), tint = accent)
            }
            MatchAction(Modifier.weight(1.25f), stringResource(Res.string.add_to_playlist),
                song != null, onAddToPlaylist, ink) {
                Icon(LuctifyIcons.AutoMirrored.Outlined.PlaylistAdd, null, Modifier.size(28.dp), tint = accent)
            }
            MatchAction(Modifier.weight(1f), stringResource(Res.string.re_listen), true, onRetry, ink) {
                PulseMark(accent, Modifier.size(28.dp), framed = false)
            }
        }
    }
}

@Composable
private fun MatchAction(
    modifier: Modifier,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    ink: Color,
    icon: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.alpha(if (enabled) 1f else .45f).tvFocusHighlight(shape).clip(shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        icon()
        Text(label, style = MaterialTheme.typography.bodySmall, fontSize = 13.sp,
            color = ink, textAlign = TextAlign.Center)
    }
}

@Composable
private fun RecognitionBlobIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    blobSize: androidx.compose.ui.unit.Dp = 150.dp,
    iconSize: androidx.compose.ui.unit.Dp = 56.dp,
) {
    val twoPi = (2.0 * PI).toFloat()
    val motionActive = recognitionMotionActive()
    val rotation by rememberWavePhase(motionActive, 20_000L)
    val morphA by rememberWavePhase(motionActive, 9_000L)
    val morphB by rememberWavePhase(motionActive, 11_000L)
    Box(
        modifier = modifier.size(blobSize + 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(blobSize)
                    .graphicsLayer { rotationZ = rotation * 360f }
                    .graphicsLayer {
                        clip = true
                        shape =
                            MorphingBlobShape(
                                amplitude2 = 0.04f,
                                amplitude3 = 0.035f,
                                phase2 = morphA * twoPi,
                                phase3 = -morphB * twoPi,
                            )
                    }.background(containerColor),
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = contentColor,
        )
    }
}

@Composable
private fun RecognitionMessageContent(
    title: String,
    message: String,
    onRetry: (() -> Unit)?,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, start = 16.dp, end = 16.dp),
        )

        if (onRetry != null) {
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onRetry,
                modifier = Modifier.tvFocusHighlight(RoundedCornerShape(100.dp)),
                shapes = ButtonDefaults.shapes(),
            ) {
                Icon(
                    imageVector = LuctifyIcons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.try_again))
            }
        }
    }
}

@Composable
private fun RecognitionNoMatchContent(
    message: String,
    onTryAgain: () -> Unit,
) {
    RecognitionMessageContent(
        title = stringResource(Res.string.no_match_found),
        message = message.ifBlank { stringResource(Res.string.recognition_no_match_message) },
        onRetry = onTryAgain,
    )
}
