package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "superedu_prefs")

class ThemePreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val examKey = stringPreferencesKey("selected_exam")

    val themeMode: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeKey] ?: AppThemeMode.DARK.name
        runCatching { AppThemeMode.valueOf(raw) }.getOrDefault(AppThemeMode.DARK)
    }

    val selectedExam: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[examKey] ?: ""
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setSelectedExam(examId: String) {
        context.dataStore.edit { it[examKey] = examId }
    }
}
