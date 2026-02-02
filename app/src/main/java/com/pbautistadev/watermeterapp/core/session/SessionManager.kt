package com.pbautistadev.watermeterapp.core.session

import android.content.Context
import android.content.SharedPreferences
import java.util.concurrent.TimeUnit

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("water_meter_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_EXPIRATION = "token_expiration"

        private val SESSION_DURATION_MS = TimeUnit.HOURS.toMillis(3)
    }

    fun saveToken(token: String) {
        val expireAt = System.currentTimeMillis() + SESSION_DURATION_MS

        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putLong(KEY_EXPIRATION, expireAt)
            .apply()
    }

    fun getToken(): String? {
        return if (isSessionValid()) {
            prefs.getString(KEY_TOKEN, null)
        } else {
            null
        }
    }

    fun isSessionValid(): Boolean {
        val token = prefs.getString(KEY_TOKEN, null)
        val expirationTime = prefs.getLong(KEY_EXPIRATION, 0L)
        val currentTime = System.currentTimeMillis()

        val isValid = token != null && currentTime < expirationTime

        if (!isValid && token != null) {
            clear()
        }

        return isValid
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}