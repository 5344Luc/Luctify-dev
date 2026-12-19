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

/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.luctify.android.ui.menu

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import com.luctify.android.ui.component.AdaptiveModalBottomSheet
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luctify.android.LocalListenTogetherManager
import com.luctify.android.LocalPlaylistAdder
import com.luctify.android.listentogether.AndroidListenTogetherManager
import com.luctify.android.playback.AudioCacheManager
import com.luctify.android.playback.DownloadQueueState
import com.luctify.android.playback.LocalPlayerConnection
import com.luctify.android.playback.SongDownloadManager
import com.luctify.android.playback.launchSystemEqualizer
import com.luctify.android.ui.component.rememberMetroEqProfilePicker
import com.luctify.android.ui.download.rememberDownloadPermissionGate
import com.luctify.android.utils.LuctifyStorySharer
import com.luctify.android.utils.StoryTarget
import com.luctify.shared.db.MusicDatabase
import com.luctify.shared.generated.resources.Res
import com.luctify.shared.generated.resources.action_download
import com.luctify.shared.generated.resources.back
import com.luctify.shared.generated.resources.blocked_artists_count
import com.luctify.shared.generated.resources.could_not_queue_download
import com.luctify.shared.generated.resources.crossfade
import com.luctify.shared.generated.resources.crossfade_duration
import com.luctify.shared.generated.resources.disliked_song
import com.luctify.shared.generated.resources.download_not_found
import com.luctify.shared.generated.resources.equalizer
import com.luctify.shared.generated.resources.listen_together
import com.luctify.shared.generated.resources.music_video_quality_auto
import com.luctify.shared.generated.resources.music_video_quality_resolution
import com.luctify.shared.generated.resources.music_video_resolution
import com.luctify.shared.generated.resources.music_video_resolution_current
import com.luctify.shared.generated.resources.playback_speed
import com.luctify.shared.generated.resources.queued_song
import com.luctify.shared.generated.resources.remove_download
import com.luctify.shared.generated.resources.removed_dislike
import com.luctify.shared.generated.resources.removed_download
import com.luctify.shared.generated.resources.seconds
import com.luctify.shared.generated.resources.song_details
import com.luctify.shared.generated.resources.sleep_timer
import com.luctify.shared.generated.resources.suggested_to_host
import com.luctify.shared.generated.resources.system_equalizer_unavailable
import com.luctify.shared.generated.resources.tempo_and_pitch
import com.luctify.shared.generated.resources.unknown
import com.luctify.shared.generated.resources.unknown_artist
import com.luctify.shared.generated.resources.volume
import com.luctify.shared.listentogether.ListenTogetherRoomRole
import com.luctify.shared.model.isLive
import com.luctify.shared.model.isPodcast
import com.luctify.shared.settings.MusicVideoQuality
import com.luctify.shared.settings.Settings
import com.luctify.shared.settings.displayName
import com.luctify.shared.settings.targetHeight
import com.luctify.shared.state.SongLikeState
import com.luctify.shared.ui.LocalIsTv
import com.luctify.shared.ui.components.PlayerMenuAction
import com.luctify.shared.ui.components.PlayerMenuActionGroup
import com.luctify.shared.ui.components.PlayerMenuPrimaryActions
import com.luctify.shared.ui.components.PopupVisibility
import com.luctify.shared.ui.components.TempoPitchControls
import com.luctify.shared.ui.components.SleepTimerDialog
import com.luctify.shared.ui.components.formatSleepTimerRemaining
import com.luctify.shared.ui.components.rememberModalSheetState
import com.luctify.shared.ui.equalizer.EqualizerDialog
import com.luctify.shared.ui.equalizer.MetroEqSheet
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.menu.albumNavigationMenuAction
import com.luctify.shared.ui.menu.artistNavigationMenuAction
import com.luctify.shared.ui.menu.blockArtistMenuAction
import com.luctify.shared.ui.menu.dislikeMenuAction
import com.luctify.shared.ui.menu.equalizerMenuAction
import com.luctify.shared.ui.menu.rememberDeleteUploadAction
import com.luctify.shared.ui.menu.songPrimaryActions
import com.luctify.shared.ui.menu.suggestToHostMenuAction
import com.luctify.shared.ui.menu.tempoPitchMenuAction
import com.luctify.shared.ui.navigation.NavigationBackHandler
import com.luctify.shared.ui.navigation.acceptsInput
import com.luctify.shared.ui.navigation.blockInput
import com.luctify.shared.ui.navigation.rememberNavigationMotion
import com.luctify.shared.utils.formatPlaybackSpeed
import com.luctify.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayerMenu(
    playerViewModel: PlayerViewModel,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    playbackSpeed: Float,
    onPlaybackSpeedChange: (Float) -> Unit,
    playbackPitch: Float,
    onPlaybackPitchChange: (Float) -> Unit,
    onDismiss: () -> Unit,
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToListenTogether: () -> Unit = {},
    onShowSongDetails: () -> Unit = onDismiss,
    extraActions: List<PlayerMenuAction> = emptyList(),
) {
    val suggestedToHostText = stringResource(Res.string.suggested_to_host)

    val uiState by playerViewModel.uiState.collectAsState()
    val currentSong = uiState.currentSong
    val songItem = currentSong?.toSongItem()
    val hasServiceLink = songItem != null && !songItem.isLocal && !songItem.id.startsWith("local_")
    val songTitle = currentSong?.title ?: stringResource(Res.string.unknown)
    val artistName = currentSong?.artists?.joinToString(", ") { it.displayName } ?: stringResource(Res.string.unknown_artist)
    val thumbnail = currentSong?.displayThumbnail
    val firstArtistId = currentSong?.artists?.firstOrNull()?.id
    val blockedArtistText = pluralStringResource(Res.plurals.blocked_artists_count, 1, 1)
    val dislikedText = stringResource(Res.string.disliked_song)
    val removedDislikeText = stringResource(Res.string.removed_dislike)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var pendingCard by rememberSaveable { mutableStateOf<ArrayList<String>?>(null) }
    val saveCard = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/jpeg")) { destination ->
        val card = pendingCard
        pendingCard = null
        if (destination != null && card != null) {
            coroutineScope.launch {
                val message = try {
                    LuctifyStorySharer.saveTrackCard(context, destination, card[0], card[1], card[2].ifBlank { null })
                    "Now Playing card saved"
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    "Could not save Now Playing card"
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
    val database: MusicDatabase = koinInject()
    val deleteUploadAction = currentSong?.toSongItem()?.let { rememberDeleteUploadAction(it, database, onDismiss) }
    val downloadManager: SongDownloadManager = koinInject()
    val audioCacheManager: AudioCacheManager = koinInject()
    val requireDownloadNotifications = rememberDownloadPermissionGate()
    val listenTogetherManager = LocalListenTogetherManager.current
    val listenTogetherRole by listenTogetherManager?.role?.collectAsState()
        ?: remember { mutableStateOf(ListenTogetherRoomRole.NONE) }
    val isInListenTogetherRoom by listenTogetherManager?.isInRoom?.collectAsState()
        ?: remember { mutableStateOf(false) }

    val isGuest = isInListenTogetherRoom && listenTogetherRole == ListenTogetherRoomRole.GUEST

    val systemEqualizerUnavailable = stringResource(Res.string.system_equalizer_unavailable)
    val systemEqualizerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    val playerConnection = LocalPlayerConnection.current
    val currentPlaybackResource by playerConnection?.currentPlaybackResource?.collectAsState() ?: remember { mutableStateOf(null) }

    val addToPlaylist = LocalPlaylistAdder.current
    val isTv = LocalIsTv.current
    val allowPartial = canUseNowPlayingPreview()
    val menuSheetState = rememberModalSheetState(
        partialHeightFraction = 0.58f,
        enabledValues = if (allowPartial) {
            setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)
        } else {
            setOf(SheetValue.Hidden, SheetValue.Expanded)
        },
    )
    val castRoute = playerConnection?.castState?.collectAsState()?.value?.device?.id
    var showPlaybackSpeed by remember { mutableStateOf(false) }
    var showShare by remember(currentSong?.id) { mutableStateOf(false) }
    var shareFromExpanded by remember { mutableStateOf(false) }
    val closeShare = {
        showShare = false
        if (!shareFromExpanded) coroutineScope.launch { menuSheetState.show() }
        Unit
    }
    var showSleepTimer by remember { mutableStateOf(false) }
    var showCrossfade by remember { mutableStateOf(false) }
    var confirmRemoval by remember(currentSong?.id) { mutableStateOf(false) }
    var showEqualizer by remember { mutableStateOf(false) }
    if (showEqualizer) {
        EqualizerDialog(
            onDismiss = { showEqualizer = false },
            rememberProfilePicker = { onPicked -> rememberMetroEqProfilePicker(onPicked) },
            onOpenSystemEqualizer = {
                if (!launchSystemEqualizer(context, playerConnection?.audioSessionId ?: 0) {
                        systemEqualizerLauncher.launch(it)
                    }
                ) {
                    Toast.makeText(context, systemEqualizerUnavailable, Toast.LENGTH_SHORT).show()
                }
            },
            metroEqContent =
                if (isTv) {
                    null
                } else {
                    { close, searchAutoEq ->
                        MetroEqSheet(
                            onDismiss = close,
                            varispeed = Settings.shared.varispeed,
                            rememberProfilePicker = { onPicked -> rememberMetroEqProfilePicker(onPicked) },
                            initialAutoEqSearch = searchAutoEq,
                        ) { onBack ->
                            TempoPitchControls(
                                speed = playbackSpeed,
                                pitch = playbackPitch,
                                onSpeedChange = onPlaybackSpeedChange,
                                onPitchChange = onPlaybackPitchChange,
                                speedEnabled = !isInListenTogetherRoom,
                                varispeed = Settings.shared.varispeed,
                                onDone = onBack,
                            )
                        }
                    }
                },
        )
    }
    var showVideoResolution by remember { mutableStateOf(false) }
    var downloadRefreshKey by remember { mutableIntStateOf(0) }
    var isDownloaded by remember(currentSong?.id) { mutableStateOf(false) }
    val isDisliked = currentSong?.id?.let { SongLikeState.isDisliked(it) } ?: false

    val requests by downloadManager.requests.collectAsState()
    val download = requests.lastOrNull { it.song.id == currentSong?.id }
    val downloading = when (download?.state) {
        DownloadQueueState.QUEUED, DownloadQueueState.RUNNING, DownloadQueueState.PAUSED -> true
        else -> false
    }
    val percent = download?.let { request ->
        request.totalBytes?.takeIf { it > 0 }?.let { total ->
            ((request.downloadedBytes.toDouble() / total) * 100).toInt().coerceIn(0, 100)
        }
    }
    LaunchedEffect(currentSong?.id, download?.state, downloadRefreshKey) {
        isDownloaded = currentSong?.id?.let { audioCacheManager.isDownloaded(it) } == true
    }
    val downloadShortcut = songItem?.takeIf { hasServiceLink && !it.isUnavailable && !it.isLive }?.let { song ->
        PlayerMenuAction(
            icon = if (isDownloaded) LuctifyIcons.Outlined.OfflinePin else LuctifyIcons.Outlined.Download,
            title = when {
                isDownloaded -> "Downloaded"
                downloading -> percent?.let { "$it%" } ?: "Downloading"
                download?.state == DownloadQueueState.FAILED -> "Retry"
                else -> stringResource(Res.string.action_download)
            },
            enabled = !downloading,
            isLoading = downloading,
            onClick = {
                if (isDownloaded) {
                    confirmRemoval = true
                } else {
                    requireDownloadNotifications {
                        coroutineScope.launch {
                            val accepted = downloadManager.download(song)
                            val message = if (accepted) getString(Res.string.queued_song, song.title)
                                else getString(Res.string.could_not_queue_download)
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
        )
    }
    if (confirmRemoval && currentSong != null) {
        val song = currentSong.toSongItem()
        AlertDialog(
            onDismissRequest = { confirmRemoval = false },
            title = { Text(stringResource(Res.string.remove_download)) },
            text = { Text(song.title) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemoval = false
                    coroutineScope.launch {
                        val removed = downloadManager.removeDownload(song)
                        Toast.makeText(context, getString(if (removed) Res.string.removed_download else Res.string.download_not_found), Toast.LENGTH_SHORT).show()
                        downloadRefreshKey++
                    }
                }) { Text(stringResource(Res.string.remove_download)) }
            },
            dismissButton = { TextButton(onClick = { confirmRemoval = false }) { Text("Cancel") } },
        )
    }

    val sleepTimer = playerConnection?.sleepTimerState?.collectAsState()?.value
    if (showSleepTimer && playerConnection != null && sleepTimer != null) {
        SleepTimerDialog(
            state = sleepTimer,
            onDismiss = { showSleepTimer = false },
            onStart = playerConnection::startSleepTimer,
            onStopAfterCurrentSong = playerConnection::stopAfterCurrentSong,
            onCancelTimer = playerConnection::cancelSleepTimer,
        )
    }
    val listenTogether = if (Settings.shared.listenTogetherEnabled) {
        PlayerMenuAction(
            icon = LuctifyIcons.Default.Groups,
            title = stringResource(Res.string.listen_together),
            onClick = { onDismiss(); onNavigateToListenTogether() },
        )
    } else null
    val equalizer = equalizerMenuAction(onOpen = { showEqualizer = true }, showDescription = false)
    val tempo = tempoPitchMenuAction(Settings.shared.varispeed) { showPlaybackSpeed = true }
    val sleepTimerAction = if (!isGuest && sleepTimer != null && castRoute == null) {
        PlayerMenuAction(
            LuctifyIcons.Outlined.Bedtime,
            stringResource(Res.string.sleep_timer),
            description = sleepTimer.remainingMs?.takeIf { sleepTimer.isActive }?.let(::formatSleepTimerRemaining),
            onClick = { showSleepTimer = true },
        )
    } else null
    val crossfadeAction = if (!isInListenTogetherRoom && playerConnection != null && castRoute == null) {
        val enabled = Settings.shared.crossfadeEnabled
        val seconds = Settings.shared.crossfadeDuration.roundToInt()
        if (showCrossfade) {
            AlertDialog(
                onDismissRequest = { showCrossfade = false },
                title = { Text(stringResource(Res.string.crossfade)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(Res.string.crossfade))
                            Switch(checked = enabled, onCheckedChange = { Settings.shared.crossfadeEnabled = it })
                        }
                        Text(stringResource(Res.string.crossfade_duration) + " · " + pluralStringResource(Res.plurals.seconds, seconds, seconds))
                        Slider(
                            value = seconds.toFloat().coerceIn(1f, 15f),
                            onValueChange = { Settings.shared.crossfadeDuration = it.roundToInt().toFloat() },
                            valueRange = 1f..15f,
                            steps = 13,
                            enabled = enabled,
                        )
                    }
                },
                confirmButton = { TextButton(onClick = { showCrossfade = false }) { Text("Done") } },
            )
        }
        PlayerMenuAction(
            LuctifyIcons.Outlined.Tune,
            stringResource(Res.string.crossfade),
            description = if (enabled) pluralStringResource(Res.plurals.seconds, seconds, seconds) else null,
            onClick = { showCrossfade = true },
        )
    } else null
    val artistAction = artistNavigationMenuAction(currentSong?.artists.orEmpty(), onNavigateToArtist, onDismiss)
    AdaptiveModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = if (allowPartial) Modifier.fillMaxHeight() else Modifier,
        sheetState = menuSheetState,
        collapseOnBack = !showPlaybackSpeed && !showVideoResolution && !showShare,
    ) {
        NavigationBackHandler(enabled = showShare && !isTv, onBack = closeShare)
        if (showShare) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(onClick = closeShare) { Text(stringResource(Res.string.back)) }
                NowPlayingGroup(
                    title = "Share",
                    actions = listOfNotNull(
                    PlayerMenuAction(
                        icon = LuctifyIcons.Outlined.AutoAwesome,
                        title = "Share to Instagram Story",
                        onClick = {
                            onDismiss()
                            LuctifyStorySharer.shareTrackToStoryAsync(
                                context = context,
                                title = songTitle,
                                artist = artistName,
                                thumbnailUrl = thumbnail,
                                target = StoryTarget.INSTAGRAM,
                            )
                        },
                    ),
                    PlayerMenuAction(
                        icon = LuctifyIcons.Outlined.Share,
                        title = "Share to Facebook Story",
                        onClick = {
                            onDismiss()
                            LuctifyStorySharer.shareTrackToStoryAsync(
                                context = context,
                                title = songTitle,
                                artist = artistName,
                                thumbnailUrl = thumbnail,
                                target = StoryTarget.FACEBOOK,
                            )
                        },
                    ),
                        if (hasServiceLink) PlayerMenuAction(LuctifyIcons.Outlined.Share, "Share song link", onClick = {
                            playerViewModel.shareSong()
                            onDismiss()
                        }) else null,
                        if (hasServiceLink) PlayerMenuAction(LuctifyIcons.Outlined.ContentCopy, "Copy song link", onClick = {
                            playerViewModel.copySongLink()
                            closeShare()
                        }) else null,
                        PlayerMenuAction(LuctifyIcons.Outlined.Download, "Save Now Playing card", onClick = {
                            pendingCard = arrayListOf(songTitle, artistName, thumbnail.orEmpty())
                            saveCard.launch("Luctify Now Playing.jpg")
                        }),
                    ),
                )
            }
        } else if (showVideoResolution) {
            VideoResolutionPage(
                currentHeight = currentPlaybackResource?.videoHeight,
                availableHeights = currentPlaybackResource?.availableVideoHeights.orEmpty(),
                selectedQuality = Settings.shared.musicVideoQuality,
                onSelect = { quality ->
                    playerViewModel.changeMusicVideoResolution(quality)
                    showVideoResolution = false
                    onDismiss()
                },
                onBack = { showVideoResolution = false },
            )
        } else {
            val motion = rememberNavigationMotion()
            NavigationBackHandler(enabled = showPlaybackSpeed && !isTv) { showPlaybackSpeed = false }
            AnimatedContent(
                targetState = showPlaybackSpeed,
                transitionSpec = { motion.transition(isPop = !targetState) },
                label = "playerMenuTempoPitch",
            ) { playbackSpeedPage ->
                Box(Modifier.blockInput(!transition.acceptsInput(EnterExitState.Visible))) {
                    if (playbackSpeedPage) {
                        PlaybackSpeedPage(
                            speed = playbackSpeed,
                            onSpeedChange = onPlaybackSpeedChange,
                            pitch = playbackPitch,
                            onPitchChange = onPlaybackPitchChange,
                            speedEnabled = !isInListenTogetherRoom,
                            varispeed = Settings.shared.varispeed,
                            onBack = { showPlaybackSpeed = false },
                        )
                    } else {
                        LazyColumn(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding =
                                PaddingValues(
                                    bottom = 8.dp + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding(),
                                ),
                        ) {
                            item {
                                NowPlayingSongHeader(
                                    songTitle, artistName, thumbnail, uiState.isLiked,
                                    currentSong?.let { playerViewModel::toggleLike },
                                )
                            }
                            item {
                                NowPlayingVolume(volume, onVolumeChange, stringResource(Res.string.volume), castRoute)
                            }
                            item {
                                val actions = songPrimaryActions(
                                    onDismiss = onDismiss,
                                    isGuest = isGuest,
                                    onStartRadio = songItem
                                        ?.takeIf { hasServiceLink && !it.isUnavailable && !it.isPodcast }
                                        ?.let { song -> { playerViewModel.startRadio(song) } },
                                    onAddToPlaylist = currentSong?.let { song ->
                                        {
                                            addToPlaylist(listOf(song.toSongItem()))
                                            onDismiss()
                                        }
                                    },
                                ).map { action ->
                                    when (action.icon) {
                                        LuctifyIcons.Outlined.Sensors -> action.copy(title = "Radio")
                                        LuctifyIcons.AutoMirrored.Outlined.PlaylistAdd -> action.copy(title = "Playlist")
                                        else -> action
                                    }
                                }
                                val share = currentSong?.takeUnless { isTv }?.let {
                                    PlayerMenuAction(LuctifyIcons.Outlined.Share, "Share", onClick = {
                                        shareFromExpanded = !allowPartial || menuSheetState.isExpanded
                                        showShare = true
                                        coroutineScope.launch { menuSheetState.expand() }
                                    })
                                }
                                val shortcuts = actions + listOfNotNull(downloadShortcut, share)
                                if (isTv) PlayerMenuPrimaryActions(shortcuts) else NowPlayingQuickActions(shortcuts)
                            }
                            if (allowPartial && !menuSheetState.isExpanded) {
                                item {
                                    PlayerMenuActionGroup(listOfNotNull(listenTogether, equalizer), compact = true)
                                    MoreNowPlayingOptions { coroutineScope.launch { menuSheetState.expand() } }
                                }
                            } else {
                                item {
                                    val videoQuality = if (uiState.isVideoModeActive && !isInListenTogetherRoom) {
                                        PlayerMenuAction(
                                            LuctifyIcons.Outlined.Tune,
                                            stringResource(Res.string.music_video_resolution),
                                            onClick = { showVideoResolution = true },
                                        )
                                    } else null
                                    NowPlayingGroup(
                                        "Playback",
                                        listOfNotNull(listenTogether, equalizer, tempo, sleepTimerAction, crossfadeAction, videoQuality) + extraActions,
                                    )
                                }
                                if (isGuest) {
                                    item {
                                        PlayerMenuActionGroup(
                                            actions =
                                                listOf(
                                                    suggestToHostMenuAction(onDismiss) {
                                                        currentSong?.toSongItem()?.let { AndroidListenTogetherManager.suggestTrack(it) }
                                                        Toast.makeText(context, suggestedToHostText, Toast.LENGTH_SHORT).show()
                                                    },
                                                ),
                                        )
                                    }
                                }

                                deleteUploadAction?.let { action ->
                                    item { PlayerMenuActionGroup(actions = listOf(action)) }
                                }

                                item {
                                    NowPlayingGroup(
                                        title = "About this song",
                                        actions =
                                            buildList {
                                                artistAction?.let(::add)
                                                albumNavigationMenuAction(
                                                    onDismiss,
                                                    currentSong?.albumId?.let { albumId -> { onNavigateToAlbum(albumId) } },
                                                    currentSong?.album?.takeIf { it.isNotBlank() },
                                                )?.let(::add)
                                                if (currentSong != null) {
                                                    add(PlayerMenuAction(
                                                        LuctifyIcons.Outlined.Info,
                                                        stringResource(Res.string.song_details),
                                                        onClick = onShowSongDetails,
                                                    ))
                                                }
                                                val bitrate = currentPlaybackResource?.takeIf {
                                                    castRoute == null && it.videoId == currentSong?.id &&
                                                        it.isDirectFile && it.mimeType.orEmpty().startsWith("audio/")
                                                }?.bitrate?.takeIf { it > 0 }
                                                if (bitrate != null) {
                                                    add(PlayerMenuAction(
                                                        LuctifyIcons.Outlined.Tune,
                                                        "Audio quality",
                                                        description = "${bitrate / 1_000} kbps",
                                                        onClick = onShowSongDetails,
                                                    ))
                                                }
                                            },
                                    )
                                }

                                item {
                                    NowPlayingGroup(
                                        title = "Recommendations",
                                        actions = listOfNotNull(
                                                dislikeMenuAction(
                                                    isDisliked,
                                                    onDismiss,
                                                    onDislike = {
                                                        playerViewModel.toggleDislikeCurrentSong()
                                                        Toast
                                                            .makeText(
                                                                context,
                                                                if (isDisliked) removedDislikeText else dislikedText,
                                                                Toast.LENGTH_SHORT,
                                                            ).show()
                                                    },
                                                ),
                                                blockArtistMenuAction(
                                                    onDismiss,
                                                    onBlockArtist =
                                                        firstArtistId?.let {
                                                            {
                                                                playerViewModel.blockCurrentArtist()
                                                                Toast.makeText(context, blockedArtistText, Toast.LENGTH_SHORT).show()
                                                            }
                                                        },
                                                    description = artistName,
                                                ),
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybackSpeedPage(
    speed: Float,
    onSpeedChange: (Float) -> Unit,
    pitch: Float,
    onPitchChange: (Float) -> Unit,
    speedEnabled: Boolean,
    varispeed: Boolean,
    onBack: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(if (varispeed) Res.string.playback_speed else Res.string.tempo_and_pitch),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        TempoPitchControls(speed, pitch, onSpeedChange, onPitchChange, speedEnabled, varispeed, onDone = onBack)
    }
}

@Composable
internal fun VideoResolutionPage(
    currentHeight: Int?,
    availableHeights: List<Int>,
    selectedQuality: MusicVideoQuality,
    onSelect: (MusicVideoQuality) -> Unit,
    onBack: () -> Unit,
) {
    val selectableQualities =
        MusicVideoQuality.entries.filter { quality ->
            quality.targetHeight == null ||
                quality.targetHeight in availableHeights ||
                quality.targetHeight == currentHeight
        }
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack, shapes = ButtonDefaults.shapes()) { Text(stringResource(Res.string.back)) }
                Text(
                    text = stringResource(Res.string.music_video_resolution),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
        item {
            PlayerMenuActionGroup(
                actions =
                    selectableQualities.map { quality ->
                        PlayerMenuAction(
                            icon = LuctifyIcons.Outlined.Tune,
                            title = quality.displayName(),
                            description =
                                if (
                                    quality == selectedQuality ||
                                    (quality.targetHeight != null && quality.targetHeight == currentHeight)
                                ) {
                                    stringResource(Res.string.music_video_resolution_current)
                                } else {
                                    null
                                },
                            onClick = { onSelect(quality) },
                        )
                    },
            )
        }
    }
}

@Composable
private fun MusicVideoQuality.displayName(): String =
    when (this) {
        MusicVideoQuality.AUTO -> stringResource(Res.string.music_video_quality_auto)
        MusicVideoQuality.P2160 -> "4K (2160p)"
        else -> stringResource(Res.string.music_video_quality_resolution, name.drop(1))
    }
