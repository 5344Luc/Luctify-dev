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

package com.luctify.android.ui.screens

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.produceState
import com.luctify.shared.db.HistoryTotals
import com.luctify.shared.db.historyStatisticsSnapshot
import com.luctify.shared.generated.resources.*
import com.luctify.shared.ui.screens.MusicBanner
import com.luctify.shared.ui.screens.statisticsPlayCountDuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.luctify.android.LocalMiniPlayerBottomInset
import com.luctify.android.playback.LocalPlayerConnection
import com.luctify.android.ui.component.tabContentTopPadding
import com.luctify.android.ui.menu.SongMenu
import com.luctify.android.viewmodels.HistoryError
import com.luctify.android.viewmodels.HistoryViewModel
import com.luctify.shared.db.MusicDatabase
import com.luctify.shared.generated.resources.Res
import com.luctify.shared.generated.resources.delete
import com.luctify.shared.generated.resources.delete_failed
import com.luctify.shared.generated.resources.edit
import com.luctify.shared.generated.resources.error_unknown
import com.luctify.shared.model.BuiltinPlaylist
import com.luctify.shared.model.HistoryEntryUi
import com.luctify.shared.model.toSongItem
import com.luctify.shared.settings.Settings
import com.luctify.shared.state.SongLikeState
import com.luctify.shared.ui.components.PlayerMenuAction
import com.luctify.shared.ui.components.PopupContent
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.menu.BuiltinPlaylistMenuButton
import com.luctify.shared.ui.screens.DeleteHistoryDialog
import com.luctify.shared.ui.screens.EditHistoryDialog
import com.luctify.shared.ui.screens.HistoryContent
import com.luctify.shared.utils.formatHistoryMonth
import org.jetbrains.compose.resources.stringResource
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun HistoryScreen(
    onNavigateBack: (() -> Unit)? = null,
    onInsights: (() -> Unit)? = null,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    LaunchedEffect(
        Settings.shared.innerTubeCookie,
        Settings.shared.dataSyncId,
        Settings.shared.innerTubeAuthUser,
        Settings.shared.ytmSync,
        Settings.shared.pauseListenHistory,
    ) { viewModel.loadHistory() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playerConnection = LocalPlayerConnection.current ?: return
    var menuEntry by remember { mutableStateOf<HistoryEntryUi?>(null) }
    var editEntry by remember { mutableStateOf<HistoryEntryUi?>(null) }
    var deleteEntry by remember { mutableStateOf<HistoryEntryUi?>(null) }
    val entries = uiState.uiEntries
    val displayedEntries = uiState.uiDisplayedEntries

    val database = koinInject<MusicDatabase>()
    val showSummary = Settings.shared.showHistorySummary
    val totals by produceState<HistoryTotals?>(null, database, entries.firstOrNull()?.id, uiState.isDeleting, showSummary) {
        if (!showSummary || uiState.isDeleting) return@produceState
        kotlinx.coroutines.delay(250)
        val end = System.currentTimeMillis()
        value = try {
            withContext(Dispatchers.IO) {
                database.historyStatisticsSnapshot(end - 604_800_000L, end, catalogArtistIds = true).totals
            }
        } catch (cancel: kotlinx.coroutines.CancellationException) {
            throw cancel
        } catch (_: Exception) {
            null
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val timeFormat = remember(context, androidx.compose.ui.platform.LocalConfiguration.current) {
        android.text.format.DateFormat.getTimeFormat(context)
    }
    HistoryContent(
        clockLabel = { timeFormat.format(java.util.Date(it)) },
        dateFiltered = uiState.days != 0,
        overview = {
            if (showSummary) MusicBanner(
                title = stringResource(Res.string.music_week),
                subtitle = totals?.let { statisticsPlayCountDuration(it.playCount, it.playTimeMs) }.orEmpty(),
            ) {
                if (onInsights != null) TextButton(onClick = onInsights) { Text(stringResource(Res.string.music_view)) }
            }
        },
        dateFilters = {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (days in listOf(0, 1, 7, 30)) {
                    item(key = days) {
                        FilterChip(
                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                selectedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                selectedLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
                            border = null,
                            selected = uiState.days == days,
                            onClick = { viewModel.setDays(days) },
                            shape = CircleShape,
                            label = {
                                Text(when (days) {
                                    0 -> stringResource(Res.string.music_all)
                                    1 -> stringResource(Res.string.today)
                                    else -> stringResource(Res.string.music_days, days)
                                })
                            },
                        )
                    }
                }
            }
        },
        headerActions = { BuiltinPlaylistMenuButton(BuiltinPlaylist.HISTORY, koinInject<MusicDatabase>()) },
        entries = entries,
        onLoadMore = if (uiState.hasMore) viewModel::loadMore else null,
        displayedEntries = displayedEntries,
        query = uiState.query,
        sortMode = uiState.sortMode,
        sortDirection = uiState.sortDirection,
        onSortDirectionChange = viewModel::setSortDirection,
        selectedIds = uiState.selectedIds.mapTo(mutableSetOf(), Long::toString),
        isLoading = uiState.isLoading,
        isDeleting = uiState.isDeleting,
        error =
            when (uiState.error) {
                HistoryError.DELETE -> stringResource(Res.string.delete_failed)
                HistoryError.LOAD -> stringResource(Res.string.error_unknown)
                null -> null
            },
        canDeleteRemote = uiState.canDeleteRemote,
        onQueryChange = viewModel::setQuery,
        onSortChange = viewModel::setSortMode,
        onRefresh = viewModel::retry,
        onPlay = { playerConnection.playSong(it.toSongItem(), url = "") },
        onSongMenu = { menuEntry = it },
        onToggleSelection = { viewModel.toggleSelection(it.toLong()) },
        onSelectAll = { viewModel.selectAll(it.mapTo(mutableSetOf(), String::toLong)) },
        onUpdate = { entry, title, artists, album ->
            viewModel.updateEntry(entry.id.toLong(), title, artists, album)
        },
        onDelete = { entry, alsoRemote ->
            viewModel.deleteEntry(entry.id.toLong(), deleteRemote = alsoRemote)
        },
        onDeleteSelected = { ids, alsoRemote ->
            viewModel.deleteEntries(ids.mapTo(mutableSetOf(), String::toLong), deleteRemote = alsoRemote)
        },
        formatMonth = { formatHistoryMonth(it) },
        onNavigateBack = onNavigateBack,
        applyStatusBarPadding = onNavigateBack != null,
        showInlineEntryMenu = false,
        contentPadding =
            PaddingValues(
                top = if (onNavigateBack == null) tabContentTopPadding() else PaddingValues().calculateTopPadding(),
                bottom = LocalMiniPlayerBottomInset.current,
            ),
    )
    menuEntry?.let { entry ->
        val song = entry.toSongItem()
        SongMenu(
            song = song,
            isLiked = SongLikeState.isLiked(song.id),
            onDismiss = { menuEntry = null },
            onStartRadio = { playerConnection.startRadio(song) },
            onPlayNext = { playerConnection.addToQueue(song, playNext = true) },
            onAddToQueue = { playerConnection.addToQueue(song) },
            onLike = { SongLikeState.toggleLike(song) },
            showEditAction = false,
            leadingPrimaryActions =
                listOf(
                    PlayerMenuAction(LuctifyIcons.Outlined.Edit, stringResource(Res.string.edit)) {
                        menuEntry = null
                        editEntry = entry
                    },
                ),
            trailingPrimaryActions =
                listOf(
                    PlayerMenuAction(LuctifyIcons.Outlined.Delete, stringResource(Res.string.delete)) {
                        menuEntry = null
                        deleteEntry = entry
                    },
                ),
        )
    }
    PopupContent(editEntry) { entry ->
        EditHistoryDialog(
            entry = entry,
            onDismiss = { editEntry = null },
            onSave = { title, artists, album ->
                viewModel.updateEntry(entry.id.toLong(), title, artists, album)
                editEntry = null
            },
        )
    }
    PopupContent(deleteEntry) { entry ->
        DeleteHistoryDialog(
            entry = entry,
            canDeleteRemote = uiState.canDeleteRemote && !entry.remoteFeedbackToken.isNullOrBlank(),
            onDismiss = { deleteEntry = null },
            onDelete = { alsoRemote ->
                viewModel.deleteEntry(entry.id.toLong(), deleteRemote = alsoRemote)
                deleteEntry = null
            },
        )
    }
}
