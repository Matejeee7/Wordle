package com.example.wordle

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ThemePreference(private val context: Context) {
    companion object {
        private val Context.dataStore by preferencesDataStore(name = "settings")
        val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
    }

    suspend fun saveTheme(isDarkMode: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_THEME_KEY] = isDarkMode
        }
    }

    suspend fun getTheme(): Boolean {
        return context.dataStore.data
            .map { preferences -> preferences[DARK_THEME_KEY] ?: false }
            .first()
    }
}
