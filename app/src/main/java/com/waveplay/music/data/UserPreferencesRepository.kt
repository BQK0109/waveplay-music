package com.waveplay.music.data

import android.content.Context

class UserPreferencesRepository(context: Context) {

    private val prefs = context.getSharedPreferences("starmusic_user_prefs", Context.MODE_PRIVATE)

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""

    fun saveUserName(name: String) {
        prefs.edit().putString(KEY_USER_NAME, name.trim()).apply()
    }

    fun getLanguage(): String = prefs.getString(KEY_LANGUAGE, "vi") ?: "vi"

    fun saveLanguage(lang: String) {
        val safe = if (lang == "en") "en" else "vi"
        prefs.edit().putString(KEY_LANGUAGE, safe).apply()
    }

    companion object {
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_LANGUAGE = "language"
    }
}
