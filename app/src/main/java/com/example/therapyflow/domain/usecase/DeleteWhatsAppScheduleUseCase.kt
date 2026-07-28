package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.WhatsAppSchedule
import com.example.therapyflow.domain.repository.WhatsAppScheduleRepository

class DeleteWhatsAppScheduleUseCase(
    private val whatsAppScheduleRepository: WhatsAppScheduleRepository
) {
    suspend operator fun invoke(schedule: WhatsAppSchedule) {
        whatsAppScheduleRepository.delete(schedule)
    }
}
