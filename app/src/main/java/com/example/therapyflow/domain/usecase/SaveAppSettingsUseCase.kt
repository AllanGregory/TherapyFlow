package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.AppSettings
import com.example.therapyflow.domain.repository.SettingsRepository

class SaveAppSettingsUseCase(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(
        darkTheme: Boolean,
        defaultDuration: String,
        defaultValue: String,
        preferences: String
    ): SaveAppSettingsResult {
        val duration = defaultDuration.trim().toIntOrNull()
            ?: return SaveAppSettingsResult.Error("Tempo padrao invalido.")
        val valueInCents = parseValueInCents(defaultValue)
            ?: return SaveAppSettingsResult.Error("Valor padrao invalido.")

        if (duration <= 0) return SaveAppSettingsResult.Error("Tempo padrao deve ser maior que zero.")
        if (valueInCents < 0) return SaveAppSettingsResult.Error("Valor padrao nao pode ser negativo.")

        settingsRepository.saveSettings(
            AppSettings(
                darkTheme = darkTheme,
                defaultSessionDurationMinutes = duration,
                defaultSessionValueInCents = valueInCents,
                preferences = preferences.trim()
            )
        )

        return SaveAppSettingsResult.Success
    }

    private fun parseValueInCents(value: String): Long? {
        val normalized = value.trim()
        if (normalized.isBlank()) return 0L

        val parsed = normalized
            .replace(".", "")
            .replace(",", ".")
            .toDoubleOrNull() ?: return null

        return kotlin.math.round(parsed * 100).toLong()
    }
}

sealed interface SaveAppSettingsResult {
    data object Success : SaveAppSettingsResult
    data class Error(val message: String) : SaveAppSettingsResult
}
