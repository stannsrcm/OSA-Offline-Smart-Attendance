package com.osa.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val PREFS_FILE = "osa_secure_prefs"
        private const val KEY_RECOVERY_KEY = "recovery_key"
        private const val KEY_LAST_ACTIVE = "last_active"
        private const val KEY_LOCK_ENABLED = "lock_enabled"
    }

    private val masterKey: MasterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    private val encryptedPrefs: SharedPreferences by lazy {
        EncryptedSharedPreferences.create(
            context,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun generateRecoveryKey(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val key = (1..8).map { chars.random() }.joinToString("")
        encryptedPrefs.edit().putString(KEY_RECOVERY_KEY, key).apply()
        return key
    }

    fun getRecoveryKey(): String? {
        return encryptedPrefs.getString(KEY_RECOVERY_KEY, null)
    }

    fun updateLastActiveTime() {
        encryptedPrefs.edit().putLong(KEY_LAST_ACTIVE, System.currentTimeMillis()).apply()
    }

    fun getLastActiveTime(): Long {
        return encryptedPrefs.getLong(KEY_LAST_ACTIVE, 0)
    }

    fun shouldLock(autoLockMinutes: Int): Boolean {
        if (autoLockMinutes <= 0) return false
        val lastActive = getLastActiveTime()
        if (lastActive == 0L) return false
        val elapsed = System.currentTimeMillis() - lastActive
        return elapsed > autoLockMinutes * 60 * 1000
    }

    fun setLockEnabled(enabled: Boolean) {
        encryptedPrefs.edit().putBoolean(KEY_LOCK_ENABLED, enabled).apply()
    }

    fun isLockEnabled(): Boolean {
        return encryptedPrefs.getBoolean(KEY_LOCK_ENABLED, true)
    }
}
