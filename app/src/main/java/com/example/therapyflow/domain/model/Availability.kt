package com.example.therapyflow.domain.model

data class Availability(
    val id: Long,
    val psychologistId: Long,
    val weekday: Int,
    val startMinute: Int,
    val endMinute: Int,
    val sessionDurationMinutes: Int
)
