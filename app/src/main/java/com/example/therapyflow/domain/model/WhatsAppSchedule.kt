package com.example.therapyflow.domain.model

data class WhatsAppSchedule(
    val id: Long = 0,
    val patientId: Long? = null,
    val patientName: String,
    val phone: String,
    val message: String,
    val scheduledDate: Long,
    val recurrence: String,
    val chargeAfterDays: Int,
    val createdAt: Long = System.currentTimeMillis()
)
