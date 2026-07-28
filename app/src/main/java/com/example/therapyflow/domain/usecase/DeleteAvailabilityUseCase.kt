package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Availability
import com.example.therapyflow.domain.repository.AvailabilityRepository

class DeleteAvailabilityUseCase(
    private val availabilityRepository: AvailabilityRepository
) {
    suspend operator fun invoke(availability: Availability) {
        availabilityRepository.delete(availability)
    }
}
