package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.WhatsAppSchedule
import com.example.therapyflow.domain.repository.WhatsAppScheduleRepository
import kotlinx.coroutines.flow.Flow

class ObserveWhatsAppSchedulesUseCase(
    private val whatsAppScheduleRepository: WhatsAppScheduleRepository
) {
    operator fun invoke(): Flow<List<WhatsAppSchedule>> {
        return whatsAppScheduleRepository.observeAll()
    }
}
