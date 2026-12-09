
package com.example.pulsepointpatient

import android.content.Context
import android.content.SharedPreferences

object SessionManager {

    private const val PREF_NAME = "PulsePointSession"
    private const val TOKEN_KEY = "jwt_token"
    private const val USER_ID_KEY = "user_id"
    private const val EMAIL_KEY = "user_email"
    private const val NAME_KEY = "full_name"
    private const val ROLE_KEY = "user_role"

    private lateinit var preferences: SharedPreferences

    fun initialize(context: Context) {
        preferences = context.applicationContext
            .getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
            )
    }

    fun saveSession(
        token: String,
        userId: String,
        email: String,
        fullName: String,
        role: String
    ) {
        preferences.edit()
            .putString(TOKEN_KEY, token)
            .putString(USER_ID_KEY, userId)
            .putString(EMAIL_KEY, email)
            .putString(NAME_KEY, fullName)
            .putString(ROLE_KEY, role)
            .apply()
    }

    fun getToken(): String? {
        return preferences.getString(TOKEN_KEY, null)
    }

    fun getUserId(): String? {
        return preferences.getString(USER_ID_KEY, null)
    }

    fun getEmail(): String? {
        return preferences.getString(EMAIL_KEY, null)
    }

    fun getFullName(): String? {
        return preferences.getString(NAME_KEY, null)
    }

    fun getRole(): String? {
        return preferences.getString(ROLE_KEY, null)
    }

    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrBlank()
    }

    fun clearSession() {
        preferences.edit()
            .clear()
            .apply()
    }
}
