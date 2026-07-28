package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Availability
import com.example.therapyflow.domain.repository.AvailabilityRepository

class SaveAvailabilityUseCase(
    private val availabilityRepository: AvailabilityRepository
) {
    suspend operator fun invoke(
        psychologistId: Long,
        weekday: String,
        startTime: String,
        endTime: String,
        duration: String,
        currentAvailability: Availability?
    ): SaveAvailabilityResult {
        if (psychologistId <= 0) {
            return SaveAvailabilityResult.Error("Selecione um psicologo.")
        }

        val parsedWeekday = weekday.trim().toIntOrNull()
            ?: return SaveAvailabilityResult.Error("Dia da semana invalido. Use 1 a 7.")
        val startMinute = parseTime(startTime)
            ?: return SaveAvailabilityResult.Error("Horario inicial invalido.")
        val endMinute = parseTime(endTime)
            ?: return SaveAvailabilityResult.Error("Horario final invalido.")
        val durationMinutes = duration.trim().toIntOrNull()
            ?: return SaveAvailabilityResult.Error("Duracao invalida.")

        if (parsedWeekday !in 1..7) return SaveAvailabilityResult.Error("Dia da semana deve ser 1 a 7.")
        if (endMinute <= startMinute) return SaveAvailabilityResult.Error("Horario final deve ser maior que inicial.")
        if (durationMinutes <= 0) return SaveAvailabilityResult.Error("Duracao deve ser maior que zero.")

        availabilityRepository.save(
            Availability(
                id = currentAvailability?.id ?: 0,
                psychologistId = psychologistId,
                weekday = parsedWeekday,
                startMinute = startMinute,
                endMinute = endMinute,
                sessionDurationMinutes = durationMinutes
            )
        )

        return SaveAvailabilityResult.Success
    }
}

sealed interface SaveAvailabilityResult {
    data object Success : SaveAvailabilityResult
    data class Error(val message: String) : SaveAvailabilityResult
}
