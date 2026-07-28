package com.example.therapyflow.domain.model

data class ScheduleBlock(
    val id: Long,
    val psychologistId: Long,
    val date: Long,
    val startMinute: Int,
    val endMinute: Int,
    val reason: String
)
