package com.example.a0072_boardgameku.repositori

import android.content.Context

class TokenManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "boardgameku_session",
        Context.MODE_PRIVATE
    )

    fun saveSession(
        idAdmin: Int,
        email: String,
        accessToken: String,
        refreshToken: String
    ) {
        preferences.edit()
            .putInt("id_admin", idAdmin)
            .putString("email", email)
            .putString("access_token", accessToken)
            .putString("refresh_token", refreshToken)
            .apply()
    }

    fun getAccessToken(): String? {
        return preferences.getString("access_token", null)
    }

    fun getRefreshToken(): String? {
        return preferences.getString("refresh_token", null)
    }

    fun getIdAdmin(): Int {
        return preferences.getInt("id_admin", 0)
    }

    fun getEmail(): String? {
        return preferences.getString("email", null)
    }

    fun clearSession() {
        preferences.edit().clear().apply()
    }
}