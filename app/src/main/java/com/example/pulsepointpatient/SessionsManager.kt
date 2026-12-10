package com.example.pulsepointpatient

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONObject

object SessionManager {

    private const val PREF_NAME = "PulsePointSession"
    private const val TOKEN_KEY = "jwt_token"
    private const val USER_ID_KEY = "user_id"
    private const val EMAIL_KEY = "user_email"
    private const val NAME_KEY = "full_name"
    private const val ROLE_KEY = "user_role"
    private const val REMEMBER_KEY = "remember_me"

    private lateinit var preferences: SharedPreferences

    fun initialize(context: Context) {
        preferences = context.applicationContext
            .getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
            )
    }

    private fun ready() = ::preferences.isInitialized

    fun saveSession(
        token: String,
        userId: String,
        email: String,
        fullName: String,
        role: String,
        rememberMe: Boolean = true
    ) {
        preferences.edit()
            .putString(TOKEN_KEY, token)
            .putString(USER_ID_KEY, userId)
            .putString(EMAIL_KEY, email)
            .putString(NAME_KEY, fullName)
            .putString(ROLE_KEY, role)
            .putBoolean(REMEMBER_KEY, rememberMe)
            .apply()
    }

    fun getToken(): String? =
        if (ready()) preferences.getString(TOKEN_KEY, null) else null

    fun getUserId(): String? =
        if (ready()) preferences.getString(USER_ID_KEY, null) else null

    fun getEmail(): String? =
        if (ready()) preferences.getString(EMAIL_KEY, null) else null

    fun getFullName(): String? =
        if (ready()) preferences.getString(NAME_KEY, null) else null

    fun getRole(): String? =
        if (ready()) preferences.getString(ROLE_KEY, null) else null

    /** True when the person ticked "Remember me" on the login screen. */
    fun shouldRemember(): Boolean =
        ready() && preferences.getBoolean(REMEMBER_KEY, false)

    /** A token only counts if it exists AND has not expired yet. */
    fun isLoggedIn(): Boolean {
        val token = getToken()
        if (token.isNullOrBlank()) return false

        val expiry = expiryMillis(token)
        return expiry == null || expiry > System.currentTimeMillis()
    }

    /** "Thabo Mokoena" -> "Thabo Mokoena", or the part of the email before the @. */
    fun displayName(): String {
        val name = getFullName()?.trim().orEmpty()
        if (name.isNotEmpty()) return name

        val emailName = getEmail()?.substringBefore("@")?.trim().orEmpty()
        return emailName.ifEmpty { "there" }
    }

    /** "Thabo Mokoena" -> "TM" */
    fun initials(): String {
        val parts = displayName().split(" ").filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts.first()[0]}${parts.last()[0]}".uppercase()
        }
    }

    fun clearSession() {
        if (ready()) preferences.edit().clear().apply()
    }

    // The middle part of a JWT is a Base64 JSON that contains "exp" (expiry, in seconds).
    private fun expiryMillis(token: String): Long? {
        return try {
            val payload = token.split(".")[1]
            val json = String(
                Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP),
                Charsets.UTF_8
            )
            val exp = JSONObject(json).optLong("exp", 0L)
            if (exp > 0) exp * 1000 else null
        } catch (e: Exception) {
            null
        }
    }
}
