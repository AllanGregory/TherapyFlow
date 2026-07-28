package com.example.therapyflow.domain.model

data class AgendaSlot(
    val startMinute: Int,
    val endMinute: Int,
    val isAvailable: Boolean,
    val label: String
)
