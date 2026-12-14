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

package com.luctify.android.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luctify.shared.viewmodels.BrowseViewModel as SharedBrowseViewModel

class BrowseViewModel(
    browseId: String,
    params: String?,
    title: String?,
) : ViewModel() {
    val shared = SharedBrowseViewModel(browseId, params, title, viewModelScope)
}
