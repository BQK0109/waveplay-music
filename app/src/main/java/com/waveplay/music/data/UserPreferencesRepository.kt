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

    fun getDriveFolderUrl(): String = prefs.getString(KEY_DRIVE_FOLDER_URL, "") ?: ""

    fun saveDriveFolderUrl(url: String) {
        prefs.edit().putString(KEY_DRIVE_FOLDER_URL, url.trim()).apply()
    }

    fun getThemeId(): String = prefs.getString(KEY_THEME_ID, "midnight") ?: "midnight"

    fun saveThemeId(themeId: String) {
        prefs.edit().putString(KEY_THEME_ID, themeId).apply()
    }

    companion object {
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_DRIVE_FOLDER_URL = "drive_folder_url"
        private const val KEY_THEME_ID = "theme_id"
    }
}
