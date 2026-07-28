package com.example.therapyflow.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.therapyflow.domain.model.Availability

@Entity(
    tableName = "availabilities",
    foreignKeys = [
        ForeignKey(
            entity = PsychologistEntity::class,
            parentColumns = ["id"],
            childColumns = ["psychologistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["psychologistId"]),
        Index(value = ["psychologistId", "weekday"])
    ]
)
data class AvailabilityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val psychologistId: Long,
    val weekday: Int,
    val startMinute: Int,
    val endMinute: Int,
    val sessionDurationMinutes: Int
) {
    fun toDomain(): Availability {
        return Availability(
            id = id,
            psychologistId = psychologistId,
            weekday = weekday,
            startMinute = startMinute,
            endMinute = endMinute,
            sessionDurationMinutes = sessionDurationMinutes
        )
    }
}
