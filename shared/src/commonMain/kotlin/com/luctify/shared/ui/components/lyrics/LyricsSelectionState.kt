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

/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.luctify.shared.ui.components.lyrics

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
class LyricsSelectionState {
    var selectedIndices by mutableStateOf(emptySet<Int>())
        private set
    var limitReached by mutableStateOf(false)
        private set
    val isActive: Boolean get() = selectedIndices.isNotEmpty()

    fun select(index: Int) {
        if (index !in selectedIndices) toggle(index)
    }

    fun toggle(index: Int) {
        val next = toggleLyricsShareLine(selectedIndices, index)
        limitReached = next == selectedIndices
        selectedIndices = next
    }

    fun clear() {
        selectedIndices = emptySet()
        limitReached = false
    }
}
