package com.luctify.shared.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun TonalBadge(index: Int, content: @Composable (Color) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val (fill, ink) = when (index % 4) {
        0 -> colors.tertiaryContainer to colors.onTertiaryContainer
        1 -> colors.primaryContainer to colors.onPrimaryContainer
        2 -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.errorContainer to colors.onErrorContainer
    }
    Box(Modifier.size(42.dp, 32.dp).background(fill, CircleShape), contentAlignment = Alignment.Center) {
        content(ink)
    }
}

@Composable
internal fun PersonalizationPreview() {
    val c = MaterialTheme.colorScheme
    Canvas(Modifier.padding(horizontal = 16.dp).fillMaxWidth().heightIn(max = 210.dp)
        .aspectRatio(2.45f).clip(RoundedCornerShape(26.dp))) {
        val w = size.width
        val h = size.height
        drawRect(Brush.linearGradient(listOf(c.primaryContainer, c.tertiaryContainer)))
        drawOval(c.primary.copy(.14f), Offset(-w * .15f, h * .58f), Size(w * 1.4f, h))
        val center = Offset(w * .51f, h * .52f)
        drawCircle(c.inverseSurface, h * .39f, center)
        repeat(6) { drawCircle(c.inverseOnSurface.copy(.2f), h * (.21f + it * .03f), center, style = Stroke(1.dp.toPx())) }
        drawCircle(c.tertiaryContainer, h * .15f, center)
        drawCircle(c.inverseSurface, h * .025f, center)
        val x = w * .29f
        rotate(-8f, Offset(x, h * .53f)) {
            drawRoundRect(c.surface, Offset(x - h * .43f, h * .08f), Size(.86f * h, .9f * h), CornerRadius(.1f * h))
            drawRoundRect(Brush.verticalGradient(listOf(c.tertiary, c.primaryContainer, c.primary), h * .13f, h * .62f),
                Offset(x - h * .38f, h * .13f), Size(.76f * h, .49f * h), CornerRadius(.07f * h))
            drawCircle(c.surface, h * .09f, Offset(x, h * .37f))
            drawLine(c.outlineVariant, Offset(x - .36f*h, .69f*h), Offset(x + .36f*h, .69f*h), .018f*h)
            drawLine(c.primary, Offset(x - .36f*h, .69f*h), Offset(x, .69f*h), .018f*h)
            drawCircle(c.primary, .03f*h, Offset(x, .69f*h))
            drawCircle(c.primary, .095f*h, Offset(x, .84f*h))
            drawPath(Path().apply {
                moveTo(x - .025f*h, .79f*h)
                lineTo(x + .055f*h, .84f*h)
                lineTo(x - .025f*h, .89f*h)
                close()
            }, c.onPrimary)
        }
        listOf(c.primary, c.tertiary, c.secondary, c.surface).forEachIndexed { i, color ->
            val p = Offset(w * .74f + (i % 2) * .24f*h, (.27f + i / 2 * .24f)*h)
            drawRoundRect(color, p, Size(.2f*h, .2f*h), CornerRadius(.06f*h))
            drawRoundRect(c.surface, p, Size(.2f*h, .2f*h), CornerRadius(.06f*h), style = Stroke(2.dp.toPx()))
        }
    }
}
