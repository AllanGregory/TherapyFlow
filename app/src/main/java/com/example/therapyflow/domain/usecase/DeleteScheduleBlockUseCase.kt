package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.ScheduleBlock
import com.example.therapyflow.domain.repository.ScheduleBlockRepository

class DeleteScheduleBlockUseCase(
    private val scheduleBlockRepository: ScheduleBlockRepository
) {
    suspend operator fun invoke(block: ScheduleBlock) {
        scheduleBlockRepository.delete(block)
    }
}
