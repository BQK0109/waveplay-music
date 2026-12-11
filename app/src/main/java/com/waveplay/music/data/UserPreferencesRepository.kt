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
        val safe = when (lang) {
            "en", "zh" -> lang
            else -> "vi"
        }
        prefs.edit().putString(KEY_LANGUAGE, safe).apply()
    }

    fun getAvatarPath(): String = prefs.getString(KEY_AVATAR_PATH, "") ?: ""

    fun saveAvatarPath(path: String) {
        prefs.edit().putString(KEY_AVATAR_PATH, path.trim()).apply()
    }

    fun getDriveFolderUrl(): String = prefs.getString(KEY_DRIVE_FOLDER_URL, "") ?: ""

    fun saveDriveFolderUrl(url: String) {
        prefs.edit().putString(KEY_DRIVE_FOLDER_URL, url.trim()).apply()
    }

    fun getThemeId(): String = prefs.getString(KEY_THEME_ID, "midnight") ?: "midnight"

    fun saveThemeId(themeId: String) {
        prefs.edit().putString(KEY_THEME_ID, themeId).apply()
    }

    fun isEdgeLightEnabled(): Boolean = prefs.getBoolean(KEY_EDGE_ENABLED, true)

    fun saveEdgeLightEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EDGE_ENABLED, enabled).apply()
    }

    fun getEdgeLightSpeed(): Float = prefs.getFloat(KEY_EDGE_SPEED, 1.0f).coerceIn(0.5f, 2.5f)

    fun saveEdgeLightSpeed(speed: Float) {
        prefs.edit().putFloat(KEY_EDGE_SPEED, speed.coerceIn(0.5f, 2.5f)).apply()
    }

    fun getEdgeLightThickness(): Float = prefs.getFloat(KEY_EDGE_THICKNESS, 3.5f).coerceIn(2f, 8f)

    fun saveEdgeLightThickness(thicknessDp: Float) {
        prefs.edit().putFloat(KEY_EDGE_THICKNESS, thicknessDp.coerceIn(2f, 8f)).apply()
    }

    companion object {
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_DRIVE_FOLDER_URL = "drive_folder_url"
        private const val KEY_THEME_ID = "theme_id"
        private const val KEY_EDGE_ENABLED = "edge_light_enabled"
        private const val KEY_EDGE_SPEED = "edge_light_speed"
        private const val KEY_EDGE_THICKNESS = "edge_light_thickness"
        private const val KEY_AVATAR_PATH = "user_avatar_path"
    }
}
