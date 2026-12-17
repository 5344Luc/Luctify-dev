/*
 * Luctify — Music Streaming & Karaoke
 *
 * Author: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña
 *
 * Original implementation for Luctify.
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.luctify.android.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luctify.android.BuildConfig
import com.luctify.android.cloud.CloudSyncProvider
import com.luctify.android.cloud.CloudSyncState
import com.luctify.android.cloud.LuctifyCloudSyncManager
import com.luctify.android.extensions.isInternetConnected
import com.luctify.shared.auth.AuthManager
import com.luctify.shared.db.MusicDatabase
import com.luctify.shared.generated.resources.*
import com.luctify.shared.settings.Settings
import com.luctify.shared.ui.components.AlertDialog
import com.luctify.shared.ui.components.CartoonAvatar
import com.luctify.shared.ui.components.CartoonAvatarPreset
import com.luctify.shared.ui.components.LocalProfileAvatar
import com.luctify.shared.ui.components.PopupVisibility
import com.luctify.shared.ui.components.images.AsyncImage
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.icons.LuctifyIconsBrand
import com.luctify.shared.ui.utils.rememberCopyAppDiagnostics
import com.luctify.shared.ui.utils.toPolygonShape
import java.io.File
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private const val CLOUD_SYNC_ENABLED = false
private const val LUCTIFY_KOFI_URL = "https://ko-fi.com/5344louie"
private val DrawerMaxWidth = 360.dp
private val DrawerCornerRadius = 30.dp

@Composable
fun ProfileDrawerSheet(
    onSettings: () -> Unit,
    onPersonalize: () -> Unit,
    onAbout: () -> Unit,
    onQueue: () -> Unit,
    onBook: () -> Unit,
    drawerOpen: Boolean,
    onClose: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToTokenLogin: () -> Unit,
    onNavigateToSwitchChannel: () -> Unit,
    onNavigateToBackupRestore: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToIntegrations: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToListenTogether: () -> Unit = {},
    isKaraokeMode: Boolean = false,
    onToggleKaraokeMode: () -> Unit = {},
) {
    val context = LocalContext.current
    val authManager = remember(context) { AuthManager() }
    val uriHandler = LocalUriHandler.current
    val browserError = stringResource(Res.string.drawer_browser)
    val screenWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val drawerWidth = (screenWidth * 0.86f).coerceAtMost(DrawerMaxWidth)
    val isSignedIn = authManager.isLoggedIn
    val cloudState by LuctifyCloudSyncManager.state.collectAsStateWithLifecycle()
    val database: MusicDatabase = koinInject()
    var localProfileName by remember { mutableStateOf(Settings.shared.localProfileName) }
    var localProfileAvatarUri by remember { mutableStateOf(Settings.shared.localProfileAvatarUri) }
    var showEditLocalNameDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var pendingGoogleAuthAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val copyDiagnostics = rememberCopyAppDiagnostics(isSignedIn = isSignedIn)

    val effectiveAvatarUrl =
        if (isSignedIn) {
            authManager.accountThumbnail.takeIf { it.isNotBlank() }
        } else {
            localProfileAvatarUri
                .takeIf { uri ->
                    uri.isNotBlank() &&
                        (!uri.startsWith("file://") || runCatching { File(Uri.parse(uri).path.orEmpty()).exists() }.getOrDefault(false))
                }
        }

    val displayName =
        if (isSignedIn) {
            authManager.accountName.takeIf { it.isNotBlank() } ?: stringResource(Res.string.account_user_icon)
        } else {
            localProfileName.takeIf { it.isNotBlank() } ?: stringResource(Res.string.profile_local_default_name)
        }
    val displaySubtitle =
        if (isSignedIn) {
            authManager.accountChannelHandle
                .ifBlank { authManager.accountEmail }
                .takeIf { it.isNotBlank() }
                ?: stringResource(Res.string.youtube_music)
        } else {
            stringResource(Res.string.drawer_local)
        }

    ModalDrawerSheet(
        modifier = modifier.width(drawerWidth).fillMaxHeight(),
        drawerShape = RoundedCornerShape(topEnd = DrawerCornerRadius, bottomEnd = DrawerCornerRadius),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        ProfileDrawerContent(
            isSignedIn = isSignedIn,
            displayName = displayName,
            displaySubtitle = displaySubtitle,
            accountImageUrl = effectiveAvatarUrl,
            versionName = BuildConfig.VERSION_NAME,
            onHeaderClick = {
                if (isSignedIn) {
                    onClose()
                    onNavigateToSwitchChannel()
                } else {
                    showEditLocalNameDialog = true
                }
            },
            onSupportClick = {
                runCatching { uriHandler.openUri(LUCTIFY_KOFI_URL) }.onFailure {
                    android.widget.Toast.makeText(context, browserError, android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            onBackupSyncClick = {
                onClose()
                onNavigateToBackupRestore()
            },
            onStatisticsClick = {
                onClose()
                onNavigateToStatistics()
            },
            onIntegrationsClick = {
                onClose()
                onNavigateToIntegrations()
            },
            onListenTogetherClick =
                if (Settings.shared.listenTogetherEnabled) {
                    {
                        onClose()
                        onNavigateToListenTogether()
                    }
                } else {
                    null
                },
            onConnectAccountClick = {
                pendingGoogleAuthAction = onNavigateToLogin
            },
            onTokenLoginClick = {
                if (isSignedIn) {
                    onClose()
                    onNavigateToTokenLogin()
                } else {
                    pendingGoogleAuthAction = onNavigateToTokenLogin
                }
            },
            onLogoutClick = {
                showLogoutDialog = true
            },
            onSettings = { onClose(); onSettings() },
            onPersonalize = { onClose(); onPersonalize() },
            onAbout = { onClose(); onAbout() },
            onQueue = { onClose(); onQueue() },
            onBook = { onClose(); onBook() },
            onFooterClick = copyDiagnostics,
            drawerOpen = drawerOpen,
            cloudSyncState = cloudState,
            onCloudSignInDiscord = {
                LuctifyCloudSyncManager.startOAuthSignIn(context, CloudSyncProvider.DISCORD)
            },
            onCloudSignInFacebook = {
                LuctifyCloudSyncManager.startOAuthSignIn(context, CloudSyncProvider.FACEBOOK)
            },
            onCloudSyncNow = {
                LuctifyCloudSyncManager.syncNow(context, database)
            },
            onCloudSignOut = {
                LuctifyCloudSyncManager.signOut(context)
            },
            isKaraokeMode = isKaraokeMode,
            onToggleKaraokeMode = {
                onClose()
                onToggleKaraokeMode()
            },
        )
    }

    PopupVisibility(visible = showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(Res.string.action_logout)) },
            text = { Text(stringResource(Res.string.account_logout_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onClose()
                        onLogout()
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.action_logout), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }

    PopupVisibility(visible = pendingGoogleAuthAction != null) {
        AlertDialog(
            onDismissRequest = { pendingGoogleAuthAction = null },
            title = { Text(stringResource(Res.string.profile_google_warning_title)) },
            text = { Text(stringResource(Res.string.profile_google_warning_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val action = pendingGoogleAuthAction
                        pendingGoogleAuthAction = null
                        onClose()
                        action?.invoke()
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.profile_google_warning_continue), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingGoogleAuthAction = null }, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.profile_google_warning_stay_local), fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }

    PopupVisibility(visible = showEditLocalNameDialog) {
        val draftNameState = rememberTextFieldState(initialText = localProfileName)
        var draftAvatarUri by remember(showEditLocalNameDialog, localProfileAvatarUri) {
            mutableStateOf(localProfileAvatarUri)
        }
        val photoPickerLauncher =
            rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { pickedUri ->
                if (pickedUri != null) {
                    val savedUri = copyLocalProfileAvatar(context, pickedUri)
                    if (savedUri != null) {
                        draftAvatarUri = savedUri
                    }
                }
            }
        AlertDialog(
            onDismissRequest = { showEditLocalNameDialog = false },
            title = { Text(stringResource(Res.string.profile_edit_local_name)) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LocalProfileAvatar(
                        avatarUri = draftAvatarUri.takeIf { it.isNotBlank() },
                        contentDescription = stringResource(Res.string.account_user_icon),
                        fallbackIconSize = 36.dp,
                        modifier =
                            Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items(CartoonAvatarPreset.entries, key = { it.id }) { preset ->
                            val selected = draftAvatarUri == preset.uri
                            Box(
                                modifier =
                                    Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .then(
                                            if (selected) {
                                                Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        ).padding(2.dp)
                                        .clickable(role = Role.Button) { draftAvatarUri = preset.uri },
                            ) {
                                CartoonAvatar(preset = preset, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            shape = CircleShape,
                        ) {
                            Text(stringResource(Res.string.profile_change_photo))
                        }
                        if (draftAvatarUri.isNotBlank()) {
                            TextButton(
                                onClick = { draftAvatarUri = "" },
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Text(stringResource(Res.string.profile_remove_photo))
                            }
                        }
                    }
                    OutlinedTextField(
                        state = draftNameState,
                        label = { Text(stringResource(Res.string.profile_local_name_label)) },
                        inputTransformation = InputTransformation.maxLengthReject(32),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = draftNameState.text.toString().trim()
                        Settings.shared.localProfileName = cleaned
                        localProfileName = cleaned
                        Settings.shared.localProfileAvatarUri = draftAvatarUri
                        localProfileAvatarUri = draftAvatarUri
                        showEditLocalNameDialog = false
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.save), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditLocalNameDialog = false }, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }
}

@Composable
internal fun ProfileDrawerContent(
    isSignedIn: Boolean,
    displayName: String,
    displaySubtitle: String,
    accountImageUrl: String?,
    versionName: String,
    onHeaderClick: () -> Unit,
    onSupportClick: () -> Unit,
    onBackupSyncClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onIntegrationsClick: () -> Unit,
    onConnectAccountClick: () -> Unit,
    onTokenLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onFooterClick: () -> Unit,
    modifier: Modifier = Modifier,
    onListenTogetherClick: (() -> Unit)? = null,
    onSettings: () -> Unit = {},
    onPersonalize: () -> Unit = {},
    onAbout: () -> Unit = {},
    onQueue: () -> Unit = {},
    onBook: () -> Unit = {},
    drawerOpen: Boolean = false,
    cloudSyncState: CloudSyncState = CloudSyncState(),
    onCloudSignInDiscord: () -> Unit = {},
    onCloudSignInFacebook: () -> Unit = {},
    onCloudSyncNow: () -> Unit = {},
    onCloudSignOut: () -> Unit = {},
    isKaraokeMode: Boolean = false,
    onToggleKaraokeMode: () -> Unit = {},
) {
    val c = MaterialTheme.colorScheme
    val prefs = Settings.shared
    val icons = LuctifyIcons.Outlined
    val compact = prefs.drawerCompact || with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }
    val group = RoundedCornerShape(24.dp)
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    var accountMenu by remember { mutableStateOf(false) }
    val provider = cloudSyncState.provider.replaceFirstChar { it.uppercase() }
    val connected = cloudSyncState.isSignedIn && provider.isNotBlank()
    var lastAction by remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    fun open(action: () -> Unit) {
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastAction < 500) return
        lastAction = now
        action()
    }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth()) {
            if (prefs.drawerIllustration) {
                androidx.compose.animation.Crossfade(
                    targetState = prefs.drawerAware && isKaraokeMode,
                    animationSpec = androidx.compose.animation.core.tween(if (prefs.drawerMotion) 300 else 0),
                    modifier = Modifier.matchParentSize(),
                ) { karaoke -> DrawerArtwork(karaoke) }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = if (prefs.drawerIllustration) 54.dp else 12.dp)
                    .padding(vertical = if (compact) 12.dp else 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val shape = if (prefs.drawerCookie) MaterialShapes.Cookie12Sided.toPolygonShape() else CircleShape
                Box {
                    Box(Modifier.size(if (compact) 52.dp else 68.dp).clip(shape).background(c.primaryContainer)
                        .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.drawer_account)) { accountMenu = true }
                        .padding(5.dp)) {
                        LocalProfileAvatar(
                            avatarUri = accountImageUrl ?: CartoonAvatarPreset.BEAR.uri,
                            contentDescription = stringResource(Res.string.drawer_account),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    DropdownMenu(expanded = accountMenu, onDismissRequest = { accountMenu = false }) {
                        if (!isSignedIn) DropdownMenuItem(
                            text = { Text(stringResource(Res.string.profile_connect_account)) },
                            onClick = { accountMenu = false; onConnectAccountClick() },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.drawer_token)) },
                            onClick = { accountMenu = false; onTokenLoginClick() },
                        )
                        if (isSignedIn) DropdownMenuItem(
                            text = { Text(stringResource(Res.string.action_logout)) },
                            onClick = { accountMenu = false; onLogoutClick() },
                        )
                    }
                }
                Column(Modifier.weight(1f, fill = false)) {
                    Text(displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(if (connected) stringResource(Res.string.drawer_connected, provider) else displaySubtitle,
                        style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                IconButton(onClick = onHeaderClick) {
                    Icon(icons.Edit, stringResource(if (isSignedIn) Res.string.drawer_account else Res.string.profile_edit_local_name),
                        Modifier.background(c.secondaryContainer, CircleShape).padding(7.dp).size(18.dp), tint = c.onSecondaryContainer)
                }

            }
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 18.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val available = maxWidth.value / LocalDensity.current.fontScale
                val roomy = available >= 278
                Row(Modifier.selectableGroup().border(1.dp, c.outlineVariant, CircleShape).padding(3.dp)
                    .height(IntrinsicSize.Min)) {
                    for (karaoke in listOf(false, true)) {
                        val selected = karaoke == isKaraokeMode
                        val background by animateColorAsState(if (selected) c.primary else Color.Transparent)
                        val ink = if (selected) c.onPrimary else c.onSurface
                        Row(
                            Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp).clip(CircleShape).background(background)
                                .selectable(selected, role = Role.RadioButton) {
                                    if (!selected) open {
                                        if (prefs.enableHapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleKaraokeMode()
                                    }
                                }.padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (available >= 210) {
                                if (karaoke) DrawerMic(ink, Modifier.size(22.dp))
                                else Icon(icons.Headphones, null, Modifier.size(22.dp), tint = ink)
                            }
                            Text(stringResource(if (karaoke) Res.string.drawer_karaoke else Res.string.drawer_music),
                                Modifier.weight(1f, fill = false), color = ink, fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelLarge)
                            if (roomy && karaoke) Text(stringResource(Res.string.drawer_beta),
                                Modifier.background(c.tertiaryContainer, CircleShape).padding(horizontal = 5.dp, vertical = 2.dp),
                                color = c.onTertiaryContainer, style = MaterialTheme.typography.labelSmall)
                            else if (roomy && selected) Icon(LuctifyIcons.Filled.Check, null, Modifier.size(18.dp), tint = ink)
                        }
                    }
                }
            }
            if (prefs.drawerActivity) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DrawerHeading(stringResource(Res.string.drawer_your))
                    DrawerPair(minWidth = if (isKaraokeMode) 238 else 0, gap = 10) { cardModifier ->
                        val actions = if (isKaraokeMode) listOf(
                            Triple(icons.MenuBook, Res.string.drawer_book, onBook),
                            Triple(LuctifyIcons.AutoMirrored.Outlined.QueueMusic, Res.string.drawer_queue, onQueue),
                        ) else listOfNotNull(
                            Triple(icons.BarChart, Res.string.drawer_insights, onStatisticsClick),
                            onListenTogetherClick?.let { Triple(icons.Group, Res.string.listen_together, it) },
                        )
                        val reverse = if (isKaraokeMode) prefs.drawerReverseKaraoke else prefs.drawerReverseMusic
                        (if (reverse) actions.reversed() else actions).forEachIndexed { i, (icon, label, action) ->
                            Surface(onClick = { open(action) }, modifier = cardModifier,
                                shape = group, color = if (i == 0) c.primaryContainer else c.tertiaryContainer) {
                                if (!isKaraokeMode) {
                                    Row(
                                        Modifier.heightIn(min = if (compact) 58.dp else 70.dp)
                                            .drawerWaves(if (i == 0) c.primary else c.tertiary)
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(icon, null, Modifier.size(22.dp))
                                        Text(
                                            stringResource(label), Modifier.weight(1f),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium,
                                        )
                                    }
                                } else Column(Modifier.heightIn(min = if (compact) 84.dp else 106.dp)
                                    .drawerWaves(if (i == 0) c.primary else c.tertiary).padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween) {
                                    Icon(icon, null, Modifier.size(28.dp))
                                    Text(stringResource(label), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DrawerHeading(stringResource(Res.string.drawer_manage))
                Column(Modifier.clip(group).background(c.surfaceContainerHigh)) {
                    listOf(
                        Triple(icons.SettingsBackupRestore, Res.string.profile_backup_sync, onBackupSyncClick),
                        Triple(icons.Api, Res.string.integrations, onIntegrationsClick),
                        Triple(icons.Palette, Res.string.personalize_personal, onPersonalize),
                        Triple(icons.Settings, Res.string.settings, onSettings),
                    ).forEachIndexed { i, (icon, label, action) ->
                        if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = c.outlineVariant)
                        Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { open(action) }
                            .heightIn(min = if (compact) 48.dp else 54.dp).padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Icon(icon, null, tint = c.primary)
                            Text(stringResource(label), Modifier.weight(1f))
                            Icon(icons.ChevronRight, null, Modifier.size(20.dp).rtlMirror())
                        }
                    }
                }
            }
            if (CLOUD_SYNC_ENABLED) {
                DrawerCloud(drawerOpen, cloudSyncState, onCloudSignInDiscord, onCloudSignInFacebook, onCloudSyncNow, onCloudSignOut)
            } else {
                DisabledDrawerCloud()
            }
            Surface(onClick = { open(onSupportClick) }, shape = group, color = c.tertiaryContainer) {
                Row(Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(LuctifyIconsBrand.BuyMeACoffee, null, Modifier.size(40.dp), tint = Color.Unspecified)
                    Text(stringResource(Res.string.drawer_coffee), Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Icon(LuctifyIcons.AutoMirrored.Filled.OpenInNew, null)
                }
            }
            Column(Modifier.fillMaxWidth().combinedClickable(onClick = { open(onAbout) }, onLongClick = onFooterClick)
                .heightIn(min = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(Res.string.profile_drawer_footer, versionName), color = c.onSurfaceVariant)
                Text(stringResource(Res.string.profile_drawer_footer_maintainer), color = c.primary,
                    textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun DrawerPair(minWidth: Int, gap: Int, content: @Composable (Modifier) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth.value / LocalDensity.current.fontScale < minWidth) {
            Column(verticalArrangement = Arrangement.spacedBy(gap.dp)) { content(Modifier.fillMaxWidth()) }
        } else {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
                content(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun DrawerHeading(title: String) {
    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun Modifier.rtlMirror() =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) scale(-1f, 1f) else this

// Outline traced from the handheld microphone in the supplied drawer design.
@Composable
private fun DrawerMic(ink: Color, modifier: Modifier) {
    Canvas(modifier) {
        val unit = size.minDimension / 24f
        val stroke = Stroke(2.1f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(ink, 5.3f * unit, Offset(16.2f, 6.8f) * unit, style = stroke)
        drawPath(Path().apply {
            moveTo(11.2f * unit, 8.8f * unit)
            lineTo(2.6f * unit, 19.8f * unit)
            lineTo(5.1f * unit, 22f * unit)
            lineTo(14.9f * unit, 12f * unit)
        }, ink, style = stroke)
        drawLine(ink, Offset(3.7f, 21f) * unit, Offset(2.6f, 22.3f) * unit, 2f * unit, StrokeCap.Round)
    }
}

private fun Modifier.drawerWaves(tone: Color) = drawBehind {
    val w = size.width
    val h = size.height
    repeat(2) { layer ->
        drawPath(Path().apply {
            moveTo(w * .42f, h)
            cubicTo(w * .72f, h * (.48f + layer * .55f), w * .76f, h * (.98f - layer * .40f), w, h * (.72f - layer * .22f))
            lineTo(w, h)
            close()
        }, tone.copy(alpha = .13f))
    }
}

@Composable
private fun DrawerArtwork(karaoke: Boolean) {
    val c = MaterialTheme.colorScheme
    val tone = if (karaoke) c.tertiary else c.primary
    Box(Modifier.fillMaxSize().clipToBounds().background(tone.copy(alpha = .055f))) {
        Canvas(Modifier.fillMaxSize().rtlMirror()) {
            val w = size.width
            val h = size.height
            repeat(3) { layer ->
                drawPath(Path().apply {
                    moveTo(0f, h * (.82f + layer * .07f))
                    cubicTo(.23f * w, h * 1.3f, .25f * w, .54f * h, .48f * w, h * (.94f - layer * .18f))
                    cubicTo(.72f * w, h * (-.6f + layer * .65f), .79f * w, h * (1.2f - layer * .45f), w, .25f * h)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }, (if (layer == 1) c.secondary else tone).copy(alpha = .10f))
            }
            if (!karaoke) {
                val center = Offset(w - 3.dp.toPx(), h - 10.dp.toPx())
                val radius = 51.dp.toPx()
                drawCircle(Brush.radialGradient(listOf(c.inverseSurface, c.onSurfaceVariant, c.inverseSurface), center, radius), radius, center)
                repeat(5) { drawCircle(c.surface.copy(alpha = .16f), radius * (.51f + .1f * it), center, style = Stroke(1.dp.toPx())) }
                drawCircle(c.primaryContainer, radius * .38f, center)
                drawCircle(c.onPrimaryContainer, radius * .06f, center)
            } else {
                repeat(5) { i ->
                    val x = w - (6 + i * 7).dp.toPx()
                    val y = (6 + (i * 7) % 13).dp.toPx()
                    drawLine(tone.copy(alpha = .25f), Offset(x, h - y * 2), Offset(x, h), 4.dp.toPx(), StrokeCap.Round)
                }
            }
            for ((x, y) in listOf(.48f to .11f, .84f to .20f, .88f to .11f)) {
                val r = 5.dp.toPx()
                drawPath(Path().apply {
                    moveTo(w*x, h*y-r)
                    quadraticTo(w*x, h*y, w*x+r, h*y)
                    quadraticTo(w*x, h*y, w*x, h*y+r)
                    quadraticTo(w*x, h*y, w*x-r, h*y)
                    quadraticTo(w*x, h*y, w*x, h*y-r)
                }, tone)
            }
        }
        Icon(LuctifyIcons.Outlined.MusicNote, null, Modifier.align(Alignment.TopEnd).padding(end = 58.dp, top = 4.dp).size(18.dp), tint = tone)
        if (karaoke) DrawerMic(tone, Modifier.align(Alignment.BottomEnd).offset(x = 12.dp).size(60.dp).rtlMirror())
    }
}

@Composable
private fun DisabledDrawerCloud() {
    val c = MaterialTheme.colorScheme
    val ink = c.onSurface.copy(alpha = .38f)
    val fill = c.onSurface.copy(alpha = .12f)
    Column(
        Modifier.fillMaxWidth().background(c.surfaceContainerHigh, RoundedCornerShape(24.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(LuctifyIcons.Outlined.CloudUpload, null, Modifier.size(36.dp), tint = ink)
            Column(Modifier.weight(1f)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(Res.string.drawer_cloud), color = ink,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(stringResource(Res.string.drawer_coming_soon),
                        Modifier.background(fill, CircleShape).padding(horizontal = 8.dp, vertical = 3.dp),
                        color = ink, style = MaterialTheme.typography.labelSmall)
                }
                Text(stringResource(Res.string.drawer_cloud_soon), color = ink, style = MaterialTheme.typography.bodySmall)
            }
        }
        DrawerPair(minWidth = 255, gap = 8) { modifier ->
            CloudSyncProvider.entries.forEach { provider ->
                val discord = provider == CloudSyncProvider.DISCORD
                Surface(
                    modifier = modifier.semantics(mergeDescendants = true) { role = Role.Button; disabled() },
                    shape = CircleShape, color = fill, contentColor = ink,
                ) {
                    Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically) {
                        if (discord) {
                            Icon(LuctifyIconsBrand.Discord, null, Modifier.size(22.dp), tint = ink)
                        } else {
                            Icon(androidx.compose.ui.res.painterResource(com.luctify.android.R.drawable.drawer_facebook_disabled),
                                null, Modifier.size(22.dp), tint = ink)
                        }
                        Text(stringResource(if (discord) Res.string.drawer_discord else Res.string.drawer_facebook),
                            style = MaterialTheme.typography.labelLarge, color = ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerCloud(
    drawerOpen: Boolean,
    state: CloudSyncState,
    discord: () -> Unit,
    facebook: () -> Unit,
    sync: () -> Unit,
    signOut: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val context = LocalContext.current
    var launching by remember { mutableStateOf<CloudSyncProvider?>(null) }
    var online by remember { mutableStateOf(true) }
    var manage by remember { mutableStateOf(false) }
    LifecycleResumeEffect(context, drawerOpen) {
        if (drawerOpen) online = context.isInternetConnected()
        launching = null
        onPauseOrDispose {}
    }
    val active = state.authorizing ?: launching.takeUnless { state.signInFailed }
    Column(Modifier.fillMaxWidth().background(c.surfaceContainerHigh, RoundedCornerShape(24.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.isSignedIn && state.avatarUrl.isNotBlank()) {
                AsyncImage(url = state.avatarUrl, contentDescription = null, modifier = Modifier.size(36.dp).clip(CircleShape))
            } else Icon(LuctifyIcons.Outlined.CloudUpload, null, Modifier.size(32.dp), tint = c.primary)
            Column {
                Text(stringResource(Res.string.drawer_cloud), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(if (state.isSignedIn) listOf(state.displayName, state.provider.replaceFirstChar { it.uppercase() })
                    .filter { it.isNotBlank() }.joinToString(" / ") else stringResource(Res.string.drawer_signin),
                    style = MaterialTheme.typography.bodySmall)
                if (!online) Text(stringResource(Res.string.drawer_offline), style = MaterialTheme.typography.labelMedium)
            }
        }
        if (state.isSignedIn) {
            if (state.lastSyncedAtMs > 0) Text(stringResource(Res.string.drawer_last,
                java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT)
                    .format(java.util.Date(state.lastSyncedAtMs))), style = MaterialTheme.typography.bodySmall)
            if (state.statusMessage?.let { "failed" in it || "error" in it } == true) {
                Text(stringResource(Res.string.drawer_failed), color = c.error)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { manage = !manage }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(Res.string.drawer_account))
                }
                Button(onClick = sync, enabled = !state.isSyncing, modifier = Modifier.weight(1f)) {
                    Text(stringResource(if (state.isSyncing) Res.string.drawer_syncing else Res.string.drawer_now))
                }
            }
            if (manage) TextButton(onClick = { manage = false; signOut() }) { Text(stringResource(Res.string.action_logout)) }
        } else {
            if (state.signInFailed) {
                Text(stringResource(Res.string.scrobble_login_failed), color = c.error)
            }
            DrawerPair(minWidth = 255, gap = 8) { modifier ->
                CloudSyncProvider.entries.forEach { provider ->
                    val isDiscord = provider == CloudSyncProvider.DISCORD
                    Surface(
                        onClick = {
                            if (active == null && (launching == null || state.signInFailed)) {
                                launching = provider
                                if (isDiscord) discord() else facebook()
                            }
                        },
                        enabled = active == null,
                        shape = CircleShape, color = c.surfaceBright, shadowElevation = 1.dp, modifier = modifier,
                    ) {
                        Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically) {
                            if (active == provider) {
                                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else if (isDiscord) {
                                Icon(LuctifyIconsBrand.Discord, null, Modifier.size(22.dp), tint = Color(0xFF5865F2))
                            } else {
                                Icon(androidx.compose.ui.res.painterResource(com.luctify.android.R.drawable.drawer_facebook),
                                    null, Modifier.size(22.dp), tint = Color.Unspecified)
                            }
                            Text(stringResource(if (isDiscord) Res.string.drawer_discord else Res.string.drawer_facebook),
                                style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

private fun copyLocalProfileAvatar(
    context: Context,
    sourceUri: Uri,
): String? =
    runCatching {
        context.filesDir
            .listFiles { file -> file.name.startsWith("local_profile_avatar_") }
            ?.forEach { it.delete() }
        val destination = File(context.filesDir, "local_profile_avatar_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destination.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return null
        Uri.fromFile(destination).toString()
    }.getOrNull()

@Preview(name = "ProfileDrawer Light", showBackground = true, widthDp = 320, heightDp = 720)
@Composable
private fun ProfileDrawerLightPreview() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ProfileDrawerContent(
                isSignedIn = false,
                displayName = "Local Listener",
                displaySubtitle = "Local profile · On-device",
                accountImageUrl = null,
                versionName = BuildConfig.VERSION_NAME,
                onHeaderClick = {},
                onSupportClick = {},
                onBackupSyncClick = {},
                onStatisticsClick = {},
                onIntegrationsClick = {},
                onConnectAccountClick = {},
                onTokenLoginClick = {},
                onLogoutClick = {},
                onFooterClick = {},
            )
        }
    }
}

@Preview(name = "ProfileDrawer Dark", showBackground = true, widthDp = 320, heightDp = 720)
@Composable
private fun ProfileDrawerDarkPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ProfileDrawerContent(
                isSignedIn = false,
                displayName = "Local Listener",
                displaySubtitle = "Local profile · On-device",
                accountImageUrl = null,
                versionName = BuildConfig.VERSION_NAME,
                onHeaderClick = {},
                onSupportClick = {},
                onBackupSyncClick = {},
                onStatisticsClick = {},
                onIntegrationsClick = {},
                onConnectAccountClick = {},
                onTokenLoginClick = {},
                onLogoutClick = {},
                onFooterClick = {},
            )
        }
    }
}
