package com.example.therapyflow.data.repository

import com.example.therapyflow.data.datasource.PixPreferencesDataSource
import com.example.therapyflow.domain.model.PixSettings
import com.example.therapyflow.domain.repository.PixRepository
import kotlinx.coroutines.flow.Flow

class PixRepositoryImpl(
    private val dataSource: PixPreferencesDataSource
) : PixRepository {
    override fun observeSettings(): Flow<PixSettings> {
        return dataSource.settings
    }

    override suspend fun saveSettings(settings: PixSettings) {
        dataSource.saveSettings(settings)
    }
}
