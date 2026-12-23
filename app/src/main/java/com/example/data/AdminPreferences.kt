package com.example.data

import android.content.Context

class AdminPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun verifyPin(input: String): Boolean = input == getPin()

    fun getPin(): String = prefs.getString(KEY_ADMIN_PIN, DEFAULT_PIN) ?: DEFAULT_PIN

    fun updatePin(newPin: String) {
        prefs.edit().putString(KEY_ADMIN_PIN, newPin).apply()
    }

    companion object {
        private const val PREFS_NAME = "new_prakash_admin_prefs"
        private const val KEY_ADMIN_PIN = "admin_pin"
        const val DEFAULT_PIN = "1234"
    }
}
