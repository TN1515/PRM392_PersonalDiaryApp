package com.example.personaldiaryapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.personaldiaryapp.data.UserSettings

class SharedPreferencesManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "diary_app_preferences"
        private const val KEY_THEME = "theme"
        private const val KEY_FONT_SIZE = "font_size"
    }
    
    fun saveUserSettings(settings: UserSettings) {
        sharedPreferences.edit().apply {
            putString(KEY_THEME, settings.theme)
            putInt(KEY_FONT_SIZE, settings.fontSize)
            apply()
        }
    }
    
    fun getUserSettings(): UserSettings {
        return UserSettings(
            theme = sharedPreferences.getString(KEY_THEME, "light") ?: "light",
            fontSize = sharedPreferences.getInt(KEY_FONT_SIZE, 16)
        )
    }
    
    fun saveTheme(theme: String) {
        sharedPreferences.edit().putString(KEY_THEME, theme).apply()
    }
    
    fun getTheme(): String {
        return sharedPreferences.getString(KEY_THEME, "light") ?: "light"
    }
    
    fun saveFontSize(fontSize: Int) {
        sharedPreferences.edit().putInt(KEY_FONT_SIZE, fontSize).apply()
    }
    
    fun getFontSize(): Int {
        return sharedPreferences.getInt(KEY_FONT_SIZE, 16)
    }
}
