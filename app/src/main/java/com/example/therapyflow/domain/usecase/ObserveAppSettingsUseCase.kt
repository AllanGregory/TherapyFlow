package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.AppSettings
import com.example.therapyflow.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveAppSettingsUseCase(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Flow<AppSettings> {
        return settingsRepository.observeSettings()
    }
}
