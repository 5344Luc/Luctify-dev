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

package com.luctify.shared.ui

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

val LocalIsTv: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

val LocalIsInPipMode: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

val LocalPlayerImmersiveMode: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }
