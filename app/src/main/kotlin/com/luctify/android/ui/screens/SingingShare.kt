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

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.luctify.android.R
import com.luctify.android.playback.*
import com.luctify.shared.model.SongItem
import com.luctify.shared.settings.Settings
import com.luctify.shared.ui.components.images.AsyncImage
import com.luctify.shared.ui.icons.LuctifyIcons
import com.luctify.shared.ui.utils.artistArtworkShape
import kotlinx.coroutines.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.core.content.FileProvider
import com.luctify.android.utils.LuctifyStorySharer
import com.luctify.android.utils.StoryTarget
import java.io.File

@Composable
internal fun SingingShare(report: SingingReport, period: String, dismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    val title = stringResource(R.string.ss_brand)
    var exporting by remember { mutableStateOf(false) }
    fun export(save: Uri? = null, target: StoryTarget? = null) {
        if (exporting) return
        exporting = true
        scope.launch {
            try {
                val bitmap = layer.toImageBitmap().asAndroidBitmap()
                val uri = withContext(Dispatchers.IO) {
                    val output = save ?: FileProvider.getUriForFile(context, context.packageName + ".fileprovider",
                        File(File(context.cacheDir,"images").apply { mkdirs() }, "singing-" + System.currentTimeMillis() + ".jpg"))
                    checkNotNull(context.contentResolver.openOutputStream(output)).use {
                        check(bitmap.compress(Bitmap.CompressFormat.JPEG,95,it))
                    }
                    output
                }
                when {
                    save != null -> Toast.makeText(context,R.string.ss_saved,Toast.LENGTH_SHORT).show()
                    target != null -> LuctifyStorySharer.launchStoryIntent(context,uri,title,period,target)
                    else -> context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "image/jpeg"
                        putExtra(Intent.EXTRA_STREAM,uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }, title))
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { Toast.makeText(context,R.string.ss_failure,Toast.LENGTH_SHORT).show() }
            finally { exporting = false }
        }
    }
    val file = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/jpeg")) { if (it != null) export(it) }
    AlertDialog(onDismissRequest = dismiss, confirmButton = {
        Button(onClick = { export() },enabled = !exporting) { Text(stringResource(R.string.ss_share)) }
    }, dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.ss_cancel)) } },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Column(Modifier.fillMaxWidth().drawWithContent {
                    layer.record { this@drawWithContent.drawContent() }
                    drawLayer(layer)
                }.background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatsTitle(title)
                    Text(period)
                    SingingArtwork(false,Modifier.fillMaxWidth().height(106.dp).clip(RoundedCornerShape(20.dp)))
                    StatsTitle(songsSung(report.count))
                    Text(singingTime(report.elapsed))
                    if (report.streak > 0) Text(stringResource(R.string.ss_streak,report.streak))
                    report.ranked.take(3).forEachIndexed { i, rank ->
                        Text((i+1).toString() + ". " + karaokeDisplay(rank.song).title + "  " + stringResource(R.string.ss_count,rank.count))
                    }
                }
                TextButton(onClick = { file.launch("Luctify-Karaoke.jpg") }) { Text(stringResource(R.string.ss_image)) }
                TextButton(onClick = { export(target = StoryTarget.INSTAGRAM) }) { Text(stringResource(R.string.ss_ig)) }
                TextButton(onClick = { export(target = StoryTarget.FACEBOOK) }) { Text(stringResource(R.string.ss_fb)) }
            }
        })
}
