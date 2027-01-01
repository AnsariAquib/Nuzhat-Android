package com.aquib.nuzhat.core.security

import android.content.Context
import androidx.core.content.edit

/**
 * Local preferences for Nuzhat's device-side security features:
 * App Lock (biometric / device credential gate) and Watchman (intruder alert
 * after repeated failed unlock attempts).
 */
class AppLockPreferences(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    var isAppLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_APP_LOCK, false)
        set(value) = prefs.edit { putBoolean(KEY_APP_LOCK, value) }

    var isWatchmanEnabled: Boolean
        get() = prefs.getBoolean(KEY_WATCHMAN, false)
        set(value) = prefs.edit { putBoolean(KEY_WATCHMAN, value) }

    var lastNfcText: String?
        get() = prefs.getString(KEY_LAST_NFC, null)
        set(value) = prefs.edit { putString(KEY_LAST_NFC, value) }

    companion object {
        const val PREFERENCES_NAME = "nuzhat_security_prefs"
        private const val KEY_APP_LOCK = "app_lock_enabled"
        private const val KEY_WATCHMAN = "watchman_enabled"
        private const val KEY_LAST_NFC = "last_nfc_text"
    }
}
