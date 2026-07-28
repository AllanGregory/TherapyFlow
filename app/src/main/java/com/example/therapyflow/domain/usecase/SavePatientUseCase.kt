package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.repository.PatientRepository
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class SavePatientUseCase(
    private val patientRepository: PatientRepository
) {
    suspend operator fun invoke(
        workspaceId: Long,
        psychologistId: Long,
        name: String,
        phone: String,
        cpf: String,
        email: String,
        address: String,
        birthDate: String,
        notes: String,
        currentPatient: Patient?
    ): SavePatientResult {
        val normalizedName = name.trim()

        if (workspaceId <= 0) {
            return SavePatientResult.Error("Selecione um workspace.")
        }

        if (psychologistId <= 0) {
            return SavePatientResult.Error("Selecione um psicologo.")
        }

        if (normalizedName.isBlank()) {
            return SavePatientResult.Error("Informe o nome do paciente.")
        }

        val parsedBirthDate = parseBirthDate(birthDate)
            ?: return SavePatientResult.Error("Data de nascimento invalida. Use dd/MM/aaaa.")

        val patient = Patient(
            id = currentPatient?.id ?: 0,
            workspaceId = workspaceId,
            psychologistId = psychologistId,
            name = normalizedName,
            phone = phone.trim(),
            email = email.trim(),
            cpf = cpf.trim(),
            birthDate = parsedBirthDate,
            address = address.trim(),
            notes = notes.trim()
        )

        patientRepository.save(patient)
        return SavePatientResult.Success
    }

    private fun parseBirthDate(value: String): Long? {
        val normalizedValue = value.trim()
        if (normalizedValue.isBlank()) return null

        return try {
            dateFormat.parse(normalizedValue)?.time
        } catch (_: ParseException) {
            null
        }
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
            isLenient = false
        }
    }
}

sealed interface SavePatientResult {
    data object Success : SavePatientResult
    data class Error(val message: String) : SavePatientResult
}
