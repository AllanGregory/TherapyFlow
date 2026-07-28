package com.example.therapyflow.data.datasource

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.therapyflow.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "app_settings")

class SettingsPreferencesDataSource(
    private val context: Context
) {
    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { preferences ->
        AppSettings(
            darkTheme = preferences[DARK_THEME] ?: false,
            defaultSessionDurationMinutes = preferences[DEFAULT_SESSION_DURATION] ?: 50,
            defaultSessionValueInCents = preferences[DEFAULT_SESSION_VALUE] ?: 0L,
            preferences = preferences[PREFERENCES].orEmpty()
        )
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.settingsDataStore.edit { preferences ->
            preferences[DARK_THEME] = settings.darkTheme
            preferences[DEFAULT_SESSION_DURATION] = settings.defaultSessionDurationMinutes
            preferences[DEFAULT_SESSION_VALUE] = settings.defaultSessionValueInCents
            preferences[PREFERENCES] = settings.preferences
        }
    }

    private companion object {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val DEFAULT_SESSION_DURATION = intPreferencesKey("default_session_duration")
        val DEFAULT_SESSION_VALUE = longPreferencesKey("default_session_value")
        val PREFERENCES = stringPreferencesKey("preferences")
    }
}
