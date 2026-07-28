package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.repository.AvailabilityRepository
import com.example.therapyflow.domain.repository.ScheduleBlockRepository
import com.example.therapyflow.domain.repository.TherapySessionRepository
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SaveTherapySessionUseCase(
    private val therapySessionRepository: TherapySessionRepository,
    private val availabilityRepository: AvailabilityRepository,
    private val scheduleBlockRepository: ScheduleBlockRepository
) {
    suspend operator fun invoke(
        patientId: Long,
        psychologistId: Long,
        date: String,
        time: String,
        duration: String,
        price: String,
        status: String,
        isPaid: Boolean,
        notes: String,
        currentSession: TherapySession?
    ): SaveTherapySessionResult {
        if (patientId <= 0) {
            return SaveTherapySessionResult.Error("Selecione um paciente.")
        }

        if (psychologistId <= 0) {
            return SaveTherapySessionResult.Error("Selecione um psicologo.")
        }

        val parsedDate = parseDate(date)
            ?: return SaveTherapySessionResult.Error("Data invalida. Use dd/MM/aaaa.")

        val parsedStartMinute = parseTime(time)
            ?: return SaveTherapySessionResult.Error("Hora invalida. Use HH:mm.")

        val parsedDuration = duration.trim().toIntOrNull()
            ?: return SaveTherapySessionResult.Error("Duracao invalida.")

        if (parsedDuration <= 0) {
            return SaveTherapySessionResult.Error("Duracao deve ser maior que zero.")
        }

        val parsedPrice = parsePriceInCents(price)
            ?: return SaveTherapySessionResult.Error("Valor invalido.")

        val parsedEndMinute = parsedStartMinute + parsedDuration
        val weekday = weekdayFromDate(parsedDate)
        val availabilities = availabilityRepository.findByPsychologistAndWeekday(psychologistId, weekday)
        val isInsideAvailability = availabilities.any {
            parsedStartMinute >= it.startMinute && parsedEndMinute <= it.endMinute
        }

        if (!isInsideAvailability) {
            return SaveTherapySessionResult.Error("Horario fora da disponibilidade do psicologo.")
        }

        val sessions = therapySessionRepository.findByPsychologistAndDate(psychologistId, parsedDate)
            .filter { it.id != currentSession?.id }
        val hasSessionConflict = sessions.any {
            overlaps(parsedStartMinute, parsedEndMinute, it.startMinute, it.startMinute + it.durationMinutes)
        }

        if (hasSessionConflict) {
            return SaveTherapySessionResult.Error("Horario conflita com outra sessao.")
        }

        val blocks = scheduleBlockRepository.findByPsychologistAndDate(psychologistId, parsedDate)
        val hasBlockConflict = blocks.any {
            overlaps(parsedStartMinute, parsedEndMinute, it.startMinute, it.endMinute)
        }

        if (hasBlockConflict) {
            return SaveTherapySessionResult.Error("Horario bloqueado na agenda.")
        }

        val session = TherapySession(
            id = currentSession?.id ?: 0,
            patientId = patientId,
            psychologistId = psychologistId,
            date = parsedDate,
            startMinute = parsedStartMinute,
            durationMinutes = parsedDuration,
            status = status.trim().ifBlank { currentSession?.status ?: "Agendada" },
            priceInCents = parsedPrice,
            paymentStatus = if (isPaid) SessionPaymentStatus.PAID else SessionPaymentStatus.PENDING,
            paymentDate = if (isPaid) currentSession?.paymentDate ?: System.currentTimeMillis() else null,
            notes = notes.trim()
        )

        therapySessionRepository.save(session)
        return SaveTherapySessionResult.Success
    }

    private fun parseDate(value: String): Long? {
        return try {
            dateFormat.parse(value.trim())?.time
        } catch (_: ParseException) {
            null
        }
    }

    private fun parseTime(value: String): Int? {
        return com.example.therapyflow.domain.usecase.parseTime(value)
    }

    private fun parsePriceInCents(value: String): Long? {
        val normalized = value.trim()
            .replace(".", "")
            .replace(",", ".")

        val price = normalized.toDoubleOrNull() ?: return null
        if (price < 0.0) return null
        return (price * 100).toLong()
    }

    private fun weekdayFromDate(date: Long): Int {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = date
        }

        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
            isLenient = false
        }
    }
}

sealed interface SaveTherapySessionResult {
    data object Success : SaveTherapySessionResult
    data class Error(val message: String) : SaveTherapySessionResult
}
