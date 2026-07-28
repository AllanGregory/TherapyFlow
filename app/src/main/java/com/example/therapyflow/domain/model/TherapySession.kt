package com.example.therapyflow.domain.model

data class TherapySession(
    val id: Long,
    val patientId: Long,
    val psychologistId: Long,
    val date: Long,
    val startMinute: Int,
    val durationMinutes: Int,
    val status: String,
    val priceInCents: Long,
    val paymentStatus: String,
    val paymentDate: Long?,
    val notes: String
)
