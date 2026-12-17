package com.luctify.android.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.luctify.shared.model.YTItem
import kotlin.math.abs

// Ease the covers at the viewport edges without changing the measured snap positions.
internal fun playlistEdgeProgress(offset: Int, width: Int, viewport: Int): Float {
    if (width <= 0 || viewport <= 0) return 0f
    val distance = abs(2f * offset + width - viewport) / viewport
    val edge = ((distance - .35f) / .8f).coerceIn(0f, 1f)
    return edge * edge * (3f - 2f * edge)
}

@Composable
internal fun PlaylistCarousel(
    entries: List<YTItem>,
    size: Dp,
    open: (YTItem) -> Unit,
    menu: (YTItem) -> Unit,
) {
    val state = rememberLazyListState()
    val entrance = remember { Animatable(if (state.firstVisibleItemIndex == 0) 0f else 1f) }
    LaunchedEffect(state) {
        if (entrance.value < 1f) entrance.animateTo(1f, tween(520))
    }
    LazyRow(
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(entries, key = { _, item -> libraryKey(item) }) { index, entry ->
            Cover(entry, size, open, menu, Modifier
                .animateItem(placementSpec = spring(dampingRatio = .78f, stiffness = 360f))
                .graphicsLayer {
                    val layout = state.layoutInfo
                    val info = layout.visibleItemsInfo.firstOrNull { it.index == index }
                    val edge = if (info == null) 0f else playlistEdgeProgress(
                        info.offset, info.size, layout.viewportEndOffset - layout.afterContentPadding,
                    )
                    val delay = index.coerceAtMost(4) * .075f
                    val reveal = FastOutSlowInEasing.transform(((entrance.value - delay) / (1f - delay)).coerceIn(0f, 1f))
                    val settle = 1f - reveal
                    alpha = reveal
                    scaleX = 1f - .12f * settle - .075f * edge
                    scaleY = scaleX
                    translationY = 16.dp.toPx() * settle + 3.dp.toPx() * edge
                    rotationZ = (if (index % 2 == 0) -4f else 4f) * settle
                })
        }
    }
}
