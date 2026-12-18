/*
 * Luctify — Music Streaming & Karaoke
 *
 * Author: Louie Cabataña
 * Email: luc.cabatana5344@outlook.ph
 * Copyright (c) 2026 Louie Cabataña
 *
 * Original implementation for Luctify.
 */

package com.luctify.android.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalTrackTitleTest {
    @Test
    fun preservesEmbeddedMetadata() {
        assertEquals("01. A_B (Live)", localTrackTitle(" 01. A_B (Live) ", "other.mp3"))
    }

    @Test
    fun cleansOnlyFilenameFallbacks() {
        assertEquals("A.B Song", localTrackTitle("<unknown>", "A.B_Song.flac"))
        assertEquals("My Song", localTrackTitle("My_Song.mp3", "My_Song.mp3"))
        assertNull(localTrackTitle("  ", null))
    }
}
