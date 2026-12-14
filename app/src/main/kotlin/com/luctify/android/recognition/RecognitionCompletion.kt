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

package com.luctify.android.recognition

import com.luctify.shared.recognition.RecognitionResult
import com.luctify.shared.recognition.RecognitionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber

internal suspend fun completeRecognition(
    result: RecognitionResult,
    save: suspend () -> Unit,
    resolve: suspend () -> String?,
    updateVideoId: suspend (String) -> Unit,
    publish: (RecognitionStatus.Success) -> Unit,
    enrichmentScope: CoroutineScope,
): RecognitionStatus.Success {
    var success = RecognitionStatus.Success(result)
    try {
        save()
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Timber.e(error, "Failed to save recognized song")
        success = success.copy(historySaved = false)
    }
    publish(success)
    if (result.youtubeVideoId == null) {
        enrichmentScope.launch {
            try {
                val videoId = resolve() ?: return@launch
                val enriched = success.copy(result = result.copy(youtubeVideoId = videoId))
                publish(enriched)
                if (success.historySaved) updateVideoId(videoId)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Timber.w(error, "Failed to resolve recognized song playback")
            }
        }
    }
    return success
}
