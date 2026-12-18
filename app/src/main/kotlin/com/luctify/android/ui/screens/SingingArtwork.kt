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

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import kotlin.math.*

@Composable
internal fun SingingArtwork(stage: Boolean, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    val sky = c.primaryContainer
    val ink = c.onPrimaryContainer
    val accent = c.primary
    val gold = c.tertiaryContainer
    val light = lerp(gold, Color.White, .78f)
    val shade = lerp(accent, Color.Black, .55f)
    Canvas(modifier) {
        val width = if (stage) 360f else 400f
        val height = if (stage) 360f else 140f
        val factor = min(size.width / width, size.height / height)
        fun gradient(colors: List<Color>, start: Float, end: Float) =
            Brush.horizontalGradient(colors, start, end)
        fun star(x: Float, y: Float, r: Float) {
            drawPath(Path().apply {
                moveTo(x, y-r)
                quadraticTo(x, y, x+r*.7f, y)
                quadraticTo(x, y, x, y+r)
                quadraticTo(x, y, x-r*.7f, y)
                quadraticTo(x, y, x, y-r)
            }, light)
        }
        fun microphone(x: Float, y: Float, scale: Float) {
            translate(x,y) {
                rotate(if (stage) 44f else 34f, Offset.Zero) {
                    scale(scale, scale, Offset.Zero) {
                        val metal = gradient(listOf(shade, accent, light, accent, shade), start=-17f,end=17f)
                        val rim = gradient(listOf(shade, gold, light, gold, shade), start=-28f,end=28f)
                        drawRoundRect(shade, Offset(-5f,87f), Size(10f,20f), CornerRadius(3f))
                        drawPath(Path().apply {
                            moveTo(-17f,17f); lineTo(17f,17f); lineTo(7f,93f); lineTo(-7f,93f); close()
                        },metal)
                        drawRoundRect(rim,Offset(-18f,19f), Size(36f,9f),CornerRadius(2f))
                        drawRoundRect(rim,Offset(-8f,87f), Size(16f,4f),CornerRadius(1f))
                        val mesh = Path().apply { addOval(Rect(Offset.Zero,28f)) }
                        drawPath(mesh, Brush.radialGradient(listOf(light,accent,shade),Offset(-12f,-14f),42f))
                        clipPath(mesh) {
                            for (i in -15..15) {
                                for (sign in listOf(-1,1)) {
                                    drawLine(shade.copy(.9f),Offset(i*4f-32f*sign,-32f),Offset(i*4f+32f*sign,32f),1.35f)
                                    drawLine(light.copy(.55f),Offset(i*4f-32f*sign+1,-32f),Offset(i*4f+32f*sign+1,32f),.55f)
                                }
                            }
                        }
                        drawRoundRect(rim,Offset(-29f,-2f),Size(58f,5f),CornerRadius(2f))
                        drawLine(shade,Offset(-27f,3f),Offset(27f,3f),1f)
                    }
                }
            }
        }
        fun cord(path: Path) {
            drawPath(path,shade,style=Stroke(3.3f,cap=StrokeCap.Round))
            translate(0f,-.8f) { drawPath(path,light.copy(.72f),style=Stroke(.9f)) }
        }
        drawRect(if (stage) Color.Transparent else sky)
        translate(if (stage) (size.width-360f*factor)/2 else size.width-width*factor, (size.height-height*factor)/2) {
            scale(factor,factor,Offset.Zero) {
                val outline = Path().apply {
                    if (stage) {
                        for (i in 0..360) {
                            val a = i * PI / 180
                            val radius = (166 - 11*cos(10*a)).toFloat()
                            val x = 180 + radius*cos(a).toFloat()
                            val y = 180 + radius*sin(a).toFloat()
                            if (i == 0) moveTo(x,y) else lineTo(x,y)
                        }
                        close()
                    } else addRect(Rect(0f,0f,width,height))
                }
                clipPath(outline) {
                    drawRect(Brush.verticalGradient(listOf(sky,lerp(sky,gold,.65f),sky),0f,height),size=Size(width,height))
                    val sun = if (stage) Offset(180f,190f) else Offset(278f,58f)
                    drawCircle(Brush.radialGradient(listOf(light,gold.copy(.05f)),sun,100f),100f,sun)
                    drawCircle(Brush.verticalGradient(listOf(gold,light),sun.y-35,sun.y+35),if(stage)54f else 36f,sun)
                    repeat(4) { layer ->
                        drawPath(Path().apply {
                            moveTo(0f,height)
                            for (j in 0..80) {
                                val x = width*j/80
                                val y = (if(stage) 218f else 110f-x*.095f) + 10*layer +
                                    sin(j*.21f+layer*2)*9f + sin(j*.53f+layer)*4f + sin(j*1.65f)*1.5f
                                lineTo(x,y)
                            }
                            lineTo(width,height); close()
                        },accent.copy(.16f+layer*.065f))
                    }
                    if (!stage) {
                        drawRect(gradient(listOf(sky,sky.copy(.83f),sky.copy(0f)), start=0f,end=265f),size=Size(width,height))
                        cord(Path().apply {
                            moveTo(276f,143f); cubicTo(256f,165f,196f,139f,226f,109f)
                            cubicTo(258f,78f,287f,147f,204f,129f); cubicTo(167f,121f,150f,127f,121f,149f)
                        })
                        microphone(335f,45f,1.09f)
                        star(382f,23f,9f); star(359f,104f,12f); star(222f,24f,6f); star(377f,119f,4f)
                    } else {
                        repeat(2) { side ->
                            scale(if(side==0) 1f else -1f,1f,Offset(180f,180f)) {
                                drawPath(Path().apply {
                                    moveTo(111f,62f); lineTo(136f,53f); lineTo(242f,254f); lineTo(72f,260f); close()
                                },Brush.verticalGradient(listOf(light.copy(.87f),light.copy(.04f)),54f,248f))
                                rotate(-22f, Offset(120f,54f)) {
                                    drawRect(shade,Offset(116f,4f),Size(8f,44f))
                                    drawRoundRect(gradient(listOf(shade,accent,shade), start=105f,end=135f),Offset(105f,36f),Size(30f,27f),CornerRadius(7f))
                                    drawOval(light,Offset(105f,56f),Size(30f,14f))
                                }
                                val curtain = Path().apply {
                                    moveTo(-6f,0f); lineTo(118f,0f); quadraticTo(119f,92f,50f,171f)
                                    quadraticTo(73f,202f,83f,302f); lineTo(-6f,305f); close()
                                }
                                drawPath(curtain,gradient(listOf(accent,sky,accent,sky), start=0f,end=121f))
                                clipPath(curtain) {
                                    repeat(6) { n ->
                                        drawPath(Path().apply {
                                            moveTo(n*24f,0f); quadraticTo(n*19f,108f,15f+n*6f,169f)
                                            quadraticTo(n*15f,230f,n*18f,309f)
                                        },shade.copy(.18f),style=Stroke(9f))
                                    }
                                }
                                drawLine(gold,Offset(12f,162f),Offset(52f,174f),9f,StrokeCap.Round)
                                star(90f,202f,8f); star(144f,124f,12f)
                                drawLine(accent,Offset(97f,152f),Offset(97f,130f),3f)
                                drawLine(accent,Offset(97f,131f),Offset(114f,126f),5f)
                                drawLine(accent,Offset(114f,126f),Offset(114f,147f),3f)
                                drawOval(accent,Offset(86f,148f),Size(13f,9f))
                                drawOval(accent,Offset(103f,142f),Size(13f,9f))
                            }
                        }
                        for (y in 282 downTo 257) drawOval(gradient(listOf(accent,gold,accent), start=45f,end=315f),Offset(45f,y.toFloat()),Size(270f,53f))
                        drawOval(light,Offset(45f,228f),Size(270f,58f))
                        drawOval(sky,Offset(48f,230f),Size(264f,54f))
                        repeat(9) { n -> drawCircle(light,5f,Offset(62f+n*29.5f,295f-(4-n)*(4-n))) }
                        cord(Path().apply {
                            moveTo(140f,267f); cubicTo(66f,290f,70f,235f,145f,247f)
                            cubicTo(188f,260f,295f,227f,253f,273f)
                        })
                        microphone(205f,196f,.91f)
                        star(251f,171f,14f); star(151f,186f,9f)
                    }
                }
            }
        }
    }
}
