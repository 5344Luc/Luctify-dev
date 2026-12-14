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

package com.luctify.shared.utils

import kotlin.math.roundToInt

internal fun parseTempoPitchInput(
    input: String,
    range: ClosedFloatingPointRange<Float>,
    decimalSeparator: Char = localeDecimalSeparator(),
): Float? {
    val normalized =
        buildString {
            for (character in input.trim()) {
                append(
                    when {
                        character == '.' || character == ',' || character == decimalSeparator -> '.'
                        character == '+' || character == '-' -> character
                        character.digitToIntOrNull() != null -> character.digitToInt()
                        else -> return null
                    },
                )
            }
        }
    val value = normalized.toDoubleOrNull() ?: return null
    if (!value.isFinite() || value < range.start.toDouble() || value > range.endInclusive.toDouble()) return null
    return value.toFloat()
}

internal fun stepTempoPitchValue(
    value: Float,
    delta: Float,
    range: ClosedFloatingPointRange<Float>,
): Float = ((value + delta) * 100).roundToInt().div(100f).coerceIn(range)
