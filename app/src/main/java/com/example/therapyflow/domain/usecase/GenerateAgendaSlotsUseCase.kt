package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.AgendaSlot
import com.example.therapyflow.domain.model.ScheduleBlock
import com.example.therapyflow.domain.model.TherapySession

class GenerateAgendaSlotsUseCase {
    operator fun invoke(
        startMinute: Int,
        endMinute: Int,
        durationMinutes: Int,
        blocks: List<ScheduleBlock>,
        sessions: List<TherapySession>
    ): List<AgendaSlot> {
        if (durationMinutes <= 0 || endMinute <= startMinute) return emptyList()

        val slots = mutableListOf<AgendaSlot>()
        var currentStart = startMinute

        while (currentStart + durationMinutes <= endMinute) {
            val currentEnd = currentStart + durationMinutes
            val hasBlock = blocks.any { overlaps(currentStart, currentEnd, it.startMinute, it.endMinute) }
            val hasSession = sessions.any { overlaps(currentStart, currentEnd, it.startMinute, it.startMinute + it.durationMinutes) }

            slots.add(
                AgendaSlot(
                    startMinute = currentStart,
                    endMinute = currentEnd,
                    isAvailable = !hasBlock && !hasSession,
                    label = when {
                        hasSession -> "Sessao agendada"
                        hasBlock -> "Bloqueado"
                        else -> "Disponivel"
                    }
                )
            )

            currentStart += durationMinutes
        }

        return slots
    }
}

fun parseTime(value: String): Int? {
    val parts = value.trim().split(":")
    if (parts.size != 2) return null

    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null

    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}

fun overlaps(startA: Int, endA: Int, startB: Int, endB: Int): Boolean {
    return startA < endB && startB < endA
}
