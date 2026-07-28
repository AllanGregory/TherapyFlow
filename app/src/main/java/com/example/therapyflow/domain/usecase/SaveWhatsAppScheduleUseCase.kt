package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.WhatsAppSchedule
import com.example.therapyflow.domain.repository.WhatsAppScheduleRepository
import com.example.therapyflow.domain.util.normalizeBrazilianPhone
import java.text.SimpleDateFormat
import java.util.Locale

class SaveWhatsAppScheduleUseCase(
    private val whatsAppScheduleRepository: WhatsAppScheduleRepository
) {
    suspend operator fun invoke(
        patient: Patient?,
        phone: String,
        patientName: String,
        message: String,
        scheduledDate: String,
        recurrence: String,
        chargeAfterDays: String
    ): SaveWhatsAppScheduleResult {
        val normalizedPhone = normalizePhone(phone)
        val normalizedName = patient?.name ?: patientName.trim()
        val normalizedMessage = message.trim()
        val date = parseDate(scheduledDate)
            ?: return SaveWhatsAppScheduleResult.Error("Data invalida.")
        val days = chargeAfterDays.trim().toIntOrNull() ?: 0

        if (normalizedPhone.isBlank()) return SaveWhatsAppScheduleResult.Error("Informe o telefone.")
        if (normalizedName.isBlank()) return SaveWhatsAppScheduleResult.Error("Informe o paciente.")
        if (normalizedMessage.isBlank()) return SaveWhatsAppScheduleResult.Error("Informe a mensagem.")
        if (days < 0) return SaveWhatsAppScheduleResult.Error("Dias para cobranca invalido.")

        whatsAppScheduleRepository.save(
            WhatsAppSchedule(
                patientId = patient?.id,
                patientName = normalizedName,
                phone = normalizedPhone,
                message = normalizedMessage,
                scheduledDate = date,
                recurrence = recurrence,
                chargeAfterDays = days
            )
        )

        return SaveWhatsAppScheduleResult.Success
    }

    private fun normalizePhone(value: String): String {
        return normalizeBrazilianPhone(value)
    }

    private fun parseDate(value: String): Long? {
        return runCatching {
            dateFormat.parse(value.trim())?.time
        }.getOrNull()
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    }
}

sealed interface SaveWhatsAppScheduleResult {
    data object Success : SaveWhatsAppScheduleResult
    data class Error(val message: String) : SaveWhatsAppScheduleResult
}
