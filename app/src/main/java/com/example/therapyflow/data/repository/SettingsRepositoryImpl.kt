package com.example.therapyflow.data.repository

import com.example.therapyflow.data.datasource.SettingsPreferencesDataSource
import com.example.therapyflow.domain.model.AppSettings
import com.example.therapyflow.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val dataSource: SettingsPreferencesDataSource
) : SettingsRepository {
    override fun observeSettings(): Flow<AppSettings> {
        return dataSource.settings
    }

    override suspend fun saveSettings(settings: AppSettings) {
        dataSource.saveSettings(settings)
    }
}
