package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.model.TherapySession
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BuildWhatsAppMessagesUseCase {
    fun individual(patient: Patient?, fallbackPhone: String, message: String): WhatsAppMessageDraft? {
        val phone = patient?.phone?.digitsOnly() ?: fallbackPhone.digitsOnly()
        val name = patient?.name ?: "Paciente"
        if (phone.isBlank() || message.isBlank()) return null

        return WhatsAppMessageDraft(
            title = name,
            phone = phone,
            message = message.trim()
        )
    }

    fun todayAppointments(
        sessions: List<TherapySession>,
        patients: List<Patient>,
        now: Long = System.currentTimeMillis()
    ): List<WhatsAppMessageDraft> {
        val todayStart = startOfDay(now)
        val patientsById = patients.associateBy { it.id }

        return sessions
            .filter { startOfDay(it.date) == todayStart }
            .mapNotNull { session ->
                val patient = patientsById[session.patientId] ?: return@mapNotNull null
                val phone = patient.phone.digitsOnly()
                if (phone.isBlank()) return@mapNotNull null

                WhatsAppMessageDraft(
                    title = patient.name,
                    phone = phone,
                    message = "Ola, ${patient.name}. Confirmando seu atendimento de hoje as ${formatTime(session.startMinute)}."
                )
            }
    }

    fun overdueCharges(
        sessions: List<TherapySession>,
        patients: List<Patient>,
        afterDays: Int,
        now: Long = System.currentTimeMillis()
    ): List<WhatsAppMessageDraft> {
        val patientsById = patients.associateBy { it.id }
        val limitDate = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -afterDays)
        }.timeInMillis

        return sessions
            .filter { it.paymentStatus == SessionPaymentStatus.PENDING && it.date <= limitDate }
            .mapNotNull { session ->
                val patient = patientsById[session.patientId] ?: return@mapNotNull null
                val phone = patient.phone.digitsOnly()
                if (phone.isBlank()) return@mapNotNull null

                WhatsAppMessageDraft(
                    title = patient.name,
                    phone = phone,
                    message = "Ola, ${patient.name}. Identificamos uma pendencia referente ao atendimento de ${dateFormat.format(session.date)} no valor de ${formatMoney(session.priceInCents)}."
                )
            }
    }

    private fun String.digitsOnly(): String {
        return filter { it.isDigit() }
    }

    private fun startOfDay(value: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = value
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun formatTime(startMinute: Int): String {
        val hour = startMinute / 60
        val minute = startMinute % 60
        return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
    }

    private fun formatMoney(valueInCents: Long): String {
        return "R$ %.2f".format(Locale("pt", "BR"), valueInCents / 100.0)
    }

    private companion object {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    }
}

data class WhatsAppMessageDraft(
    val title: String,
    val phone: String,
    val message: String
)
