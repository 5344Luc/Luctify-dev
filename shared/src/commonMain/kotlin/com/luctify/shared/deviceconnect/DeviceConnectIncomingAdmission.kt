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

package com.luctify.shared.deviceconnect

/** Accessed under the manager's state mutex; pending sockets cannot occupy every connection slot. */
internal class DeviceConnectIncomingAdmission {
    private val pendingByHost = mutableMapOf<String, Int>()

    fun tryAcquire(host: String): Boolean {
        val count = pendingByHost[host] ?: 0
        if (count >= 2 || pendingByHost.values.sum() >= 4) return false
        pendingByHost[host] = count + 1
        return true
    }

    fun release(host: String) {
        val count = pendingByHost[host] ?: return
        if (count == 1) pendingByHost.remove(host) else pendingByHost[host] = count - 1
    }
}
