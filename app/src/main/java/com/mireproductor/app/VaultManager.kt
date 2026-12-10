package com.mireproductor.app

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.File

object VaultManager {
    private const val PREFS_NAME = "vault_prefs"
    private const val KEY_NORMAL = "pass_normal"
    private const val KEY_PANIC = "pass_panic"
    private const val DEFAULT_NORMAL = "1234"
    private const val DEFAULT_PANIC = "0000"

    @Volatile private var cached: SharedPreferences? = null

    @Synchronized
    private fun getSecurePrefs(context: Context): SharedPreferences {
        cached?.let { return it }
        val app = context.applicationContext
        val masterKey = MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        val prefs = EncryptedSharedPreferences.create(app, PREFS_NAME, masterKey, EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
        cached = prefs
        return prefs
    }

    fun warmUp(context: Context) {
        try { getSecurePrefs(context) } catch (e: Exception) { }
    }

    fun checkPassword(context: Context, input: String): Int {
        val prefs = getSecurePrefs(context)
        val normal = prefs.getString(KEY_NORMAL, DEFAULT_NORMAL) ?: DEFAULT_NORMAL
        val panic = prefs.getString(KEY_PANIC, DEFAULT_PANIC) ?: DEFAULT_PANIC
        return when (input) { normal -> 1; panic -> 2; else -> 0 }
    }

    fun setPasswords(context: Context, normal: String, panic: String) {
        getSecurePrefs(context).edit().putString(KEY_NORMAL, normal).putString(KEY_PANIC, panic).apply()
    }

    fun getVaultDir(context: Context): File {
        val dir = File(context.filesDir, "vault_secret")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun wipeAllData(context: Context) {
        getVaultDir(context).deleteRecursively()
        getSecurePrefs(context).edit().clear().apply()
    }
}
