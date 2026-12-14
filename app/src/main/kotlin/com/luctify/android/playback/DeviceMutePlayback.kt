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

package com.luctify.android.playback

import androidx.media3.common.Player

internal fun playbackActiveForDeviceMute(
    isPlaying: Boolean,
    wantsPlayback: Boolean,
    playbackState: Int,
    hasSong: Boolean,
    isLocalPlayback: () -> Boolean,
): Boolean = isPlaying || (wantsPlayback && playbackState == Player.STATE_BUFFERING && hasSong && isLocalPlayback())
