package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.PixSettings
import kotlinx.coroutines.flow.Flow

interface PixRepository {
    fun observeSettings(): Flow<PixSettings>
    suspend fun saveSettings(settings: PixSettings)
}
