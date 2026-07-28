package com.example.therapyflow.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.therapyflow.domain.model.ScheduleBlock

@Entity(
    tableName = "schedule_blocks",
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
        Index(value = ["psychologistId", "date"])
    ]
)
data class ScheduleBlockEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val psychologistId: Long,
    val date: Long,
    val startMinute: Int,
    val endMinute: Int,
    val reason: String
) {
    fun toDomain(): ScheduleBlock {
        return ScheduleBlock(
            id = id,
            psychologistId = psychologistId,
            date = date,
            startMinute = startMinute,
            endMinute = endMinute,
            reason = reason
        )
    }
}
