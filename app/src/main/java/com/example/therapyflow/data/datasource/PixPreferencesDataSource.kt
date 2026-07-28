package com.example.therapyflow.data.datasource

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.therapyflow.domain.model.PixSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pixDataStore by preferencesDataStore(name = "pix_settings")

class PixPreferencesDataSource(
    private val context: Context
) {
    val settings: Flow<PixSettings> = context.pixDataStore.data.map { preferences ->
        PixSettings(
            key = preferences[PIX_KEY].orEmpty(),
            defaultSessionAmountInCents = preferences[DEFAULT_SESSION_AMOUNT] ?: 0L
        )
    }

    suspend fun saveSettings(settings: PixSettings) {
        context.pixDataStore.edit { preferences ->
            preferences[PIX_KEY] = settings.key
            preferences[DEFAULT_SESSION_AMOUNT] = settings.defaultSessionAmountInCents
        }
    }

    private companion object {
        val PIX_KEY = stringPreferencesKey("pix_key")
        val DEFAULT_SESSION_AMOUNT = longPreferencesKey("default_session_amount")
    }
}
