package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Availability
import com.example.therapyflow.domain.repository.AvailabilityRepository
import kotlinx.coroutines.flow.Flow

class ObserveAvailabilitiesUseCase(
    private val availabilityRepository: AvailabilityRepository
) {
    operator fun invoke(psychologistId: Long): Flow<List<Availability>> {
        return availabilityRepository.observeByPsychologist(psychologistId)
    }
}
