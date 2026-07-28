package com.example.therapyflow.domain.model

data class AppSettings(
    val darkTheme: Boolean = false,
    val defaultSessionDurationMinutes: Int = 50,
    val defaultSessionValueInCents: Long = 0,
    val preferences: String = ""
)
