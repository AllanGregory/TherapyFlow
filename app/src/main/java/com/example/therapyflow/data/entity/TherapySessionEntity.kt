package com.example.therapyflow.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.therapyflow.domain.model.TherapySession

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PsychologistEntity::class,
            parentColumns = ["id"],
            childColumns = ["psychologistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["patientId"]),
        Index(value = ["psychologistId"]),
        Index(value = ["date"])
    ]
)
data class TherapySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long,
    val psychologistId: Long,
    val date: Long,
    val startMinute: Int,
    val durationMinutes: Int,
    val status: String,
    val priceInCents: Long,
    val paymentStatus: String,
    val paymentDate: Long?,
    val notes: String
) {
    fun toDomain(): TherapySession {
        return TherapySession(
            id = id,
            patientId = patientId,
            psychologistId = psychologistId,
            date = date,
            startMinute = startMinute,
            durationMinutes = durationMinutes,
            status = status,
            priceInCents = priceInCents,
            paymentStatus = paymentStatus,
            paymentDate = paymentDate,
            notes = notes
        )
    }
}
