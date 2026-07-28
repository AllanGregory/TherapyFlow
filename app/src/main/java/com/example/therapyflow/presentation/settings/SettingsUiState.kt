package com.example.therapyflow.presentation.settings

data class SettingsUiState(
    val darkTheme: Boolean = false,
    val defaultDuration: String = "50",
    val defaultValue: String = "0,00",
    val preferences: String = "",
    val lastBackupPath: String? = null,
    val message: String? = null,
    val errorMessage: String? = null
)
