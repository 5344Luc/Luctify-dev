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

package com.luctify.shared.spotifyimport

fun spotifySessionCookie(cookieHeader: String?): String? =
    cookieHeader
        ?.split(';')
        ?.firstNotNullOfOrNull { part ->
            val separator = part.indexOf('=')
            if (separator <= 0 || part.substring(0, separator).trim() != "sp_dc") {
                null
            } else {
                part.substring(separator + 1).trim().takeIf(String::isNotEmpty)
            }
        }
