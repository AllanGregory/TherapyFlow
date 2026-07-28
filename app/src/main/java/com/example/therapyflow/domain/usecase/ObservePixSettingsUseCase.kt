package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.PixSettings
import com.example.therapyflow.domain.repository.PixRepository
import kotlinx.coroutines.flow.Flow

class ObservePixSettingsUseCase(
    private val pixRepository: PixRepository
) {
    operator fun invoke(): Flow<PixSettings> {
        return pixRepository.observeSettings()
    }
}
