package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.ScheduleBlock
import com.example.therapyflow.domain.repository.ScheduleBlockRepository
import kotlinx.coroutines.flow.Flow

class ObserveScheduleBlocksUseCase(
    private val scheduleBlockRepository: ScheduleBlockRepository
) {
    operator fun invoke(psychologistId: Long, date: Long): Flow<List<ScheduleBlock>> {
        return scheduleBlockRepository.observeByPsychologistAndDate(psychologistId, date)
    }
}
