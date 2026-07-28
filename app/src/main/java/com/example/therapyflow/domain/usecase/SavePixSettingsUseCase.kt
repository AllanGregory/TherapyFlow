package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.PixSettings
import com.example.therapyflow.domain.repository.PixRepository

class SavePixSettingsUseCase(
    private val pixRepository: PixRepository
) {
    suspend operator fun invoke(
        key: String,
        defaultAmount: String
    ): SavePixSettingsResult {
        val normalizedKey = key.trim()

        if (normalizedKey.isBlank()) {
            return SavePixSettingsResult.Error("Informe a chave PIX.")
        }

        val amountInCents = parseAmountInCents(defaultAmount)
            ?: return SavePixSettingsResult.Error("Valor padrao invalido.")

        pixRepository.saveSettings(
            PixSettings(
                key = normalizedKey,
                defaultSessionAmountInCents = amountInCents
            )
        )

        return SavePixSettingsResult.Success
    }

    private fun parseAmountInCents(value: String): Long? {
        val normalized = value.trim()
            .replace(".", "")
            .replace(",", ".")

        val amount = normalized.toDoubleOrNull() ?: return null
        if (amount <= 0.0) return null
        return kotlin.math.round(amount * 100).toLong()
    }
}

sealed interface SavePixSettingsResult {
    data object Success : SavePixSettingsResult
    data class Error(val message: String) : SavePixSettingsResult
}
