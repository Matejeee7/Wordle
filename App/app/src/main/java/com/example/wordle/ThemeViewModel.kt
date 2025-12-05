package com.example.wordle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val themePreference = ThemePreference(application.applicationContext)

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme

    init {
        viewModelScope.launch {
            _isDarkTheme.value = themePreference.getTheme()
        }
    }

    fun toggleTheme(enabled: Boolean) {
        viewModelScope.launch {
            themePreference.saveTheme(enabled)
            _isDarkTheme.value = enabled
        }
    }
}
