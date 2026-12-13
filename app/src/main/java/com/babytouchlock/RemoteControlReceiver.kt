/*
 * Baby Touch Lock
 * Copyright (C) 2026 Davide Micieli
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.babytouchlock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Optional remote control for automation apps (Tasker, MacroDroid, Home Assistant Companion, ...).
 *
 * Disabled by default. When enabled in settings, it accepts the actions [ACTION_LOCK],
 * [ACTION_UNLOCK] and [ACTION_TOGGLE], and only if the "token" string extra matches the
 * token shown in the app. Any other broadcast is silently ignored.
 */
class RemoteControlReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (!PreferencesManager.verifyRemoteToken(context, intent.getStringExtra(EXTRA_TOKEN))) return
        val service = BabyTouchLockAccessibilityService.instance ?: return

        val locked = BabyTouchLockAccessibilityService.isLocked || service.isPendingLockActive
        val shouldLock = when (intent.action) {
            ACTION_LOCK -> true
            ACTION_UNLOCK -> false
            ACTION_TOGGLE -> !locked
            else -> return
        }

        if (shouldLock && !locked) {
            service.collapseSystemUI()
            service.lock()
        } else if (!shouldLock && locked) {
            service.unlock()
        }
        BabyTouchLockTileService.updateTile(context, shouldLock)
    }

    companion object {
        const val ACTION_LOCK = "com.babytouchlock.LOCK"
        const val ACTION_UNLOCK = "com.babytouchlock.UNLOCK"
        const val ACTION_TOGGLE = "com.babytouchlock.TOGGLE"
        const val EXTRA_TOKEN = "token"
    }
}
