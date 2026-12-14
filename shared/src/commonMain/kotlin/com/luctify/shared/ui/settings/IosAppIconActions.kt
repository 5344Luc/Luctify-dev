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

package com.luctify.shared.ui.settings

import androidx.compose.runtime.Composable

class IosAppIconActions(
    val choices: List<SettingsChoice>,
    val select: (String) -> Unit,
)

@Composable
expect fun rememberIosAppIconActions(onError: () -> Unit): IosAppIconActions
