package com.example.therapyflow.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.therapyflow.domain.model.WhatsAppSchedule

@Entity(
    tableName = "whatsapp_schedules",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["patientId"]),
        Index(value = ["scheduledDate"])
    ]
)
data class WhatsAppScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val patientId: Long?,
    val patientName: String,
    val phone: String,
    val message: String,
    val scheduledDate: Long,
    val recurrence: String,
    val chargeAfterDays: Int,
    val createdAt: Long
) {
    fun toDomain(): WhatsAppSchedule {
        return WhatsAppSchedule(
            id = id,
            patientId = patientId,
            patientName = patientName,
            phone = phone,
            message = message,
            scheduledDate = scheduledDate,
            recurrence = recurrence,
            chargeAfterDays = chargeAfterDays,
            createdAt = createdAt
        )
    }
}
