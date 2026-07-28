package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.ScheduleBlock
import com.example.therapyflow.domain.repository.ScheduleBlockRepository
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class SaveScheduleBlockUseCase(
    private val scheduleBlockRepository: ScheduleBlockRepository
) {
    suspend operator fun invoke(
        psychologistId: Long,
        date: String,
        startTime: String,
        endTime: String,
        reason: String
    ): SaveScheduleBlockResult {
        if (psychologistId <= 0) return SaveScheduleBlockResult.Error("Selecione um psicologo.")

        val parsedDate = parseDate(date)
            ?: return SaveScheduleBlockResult.Error("Data invalida. Use dd/MM/aaaa.")
        val startMinute = parseTime(startTime)
            ?: return SaveScheduleBlockResult.Error("Horario inicial invalido.")
        val endMinute = parseTime(endTime)
            ?: return SaveScheduleBlockResult.Error("Horario final invalido.")

        if (endMinute <= startMinute) return SaveScheduleBlockResult.Error("Horario final deve ser maior que inicial.")

        scheduleBlockRepository.save(
            ScheduleBlock(
                id = 0,
                psychologistId = psychologistId,
                date = parsedDate,
                startMinute = startMinute,
                endMinute = endMinute,
                reason = reason.trim()
            )
        )

        return SaveScheduleBlockResult.Success
    }

    private fun parseDate(value: String): Long? {
        return try {
            dateFormat.parse(value.trim())?.time
        } catch (_: ParseException) {
            null
        }
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
            isLenient = false
        }
    }
}

sealed interface SaveScheduleBlockResult {
    data object Success : SaveScheduleBlockResult
    data class Error(val message: String) : SaveScheduleBlockResult
}
