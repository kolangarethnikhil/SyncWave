package com.syncwave.app.util

import android.content.Context
import com.syncwave.app.model.UserProfile

object UserSessionStore {
    private const val PREF_NAME = "syncwave_user_session"
    private const val KEY_NAME = "name"
    private const val KEY_EMAIL = "email"

    fun getUser(context: Context): UserProfile? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val name = prefs.getString(KEY_NAME, null)?.trim().orEmpty()
        val email = prefs.getString(KEY_EMAIL, null)?.trim().orEmpty()
        if (name.isBlank() || email.isBlank()) return null
        return UserProfile(displayName = name, email = email)
    }

    fun saveUser(context: Context, user: UserProfile) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NAME, user.displayName.trim())
            .putString(KEY_EMAIL, user.email.trim())
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}

