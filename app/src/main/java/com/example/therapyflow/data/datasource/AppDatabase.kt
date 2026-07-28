package com.example.therapyflow.data.datasource

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.therapyflow.data.dao.AvailabilityDao
import com.example.therapyflow.data.dao.PatientDao
import com.example.therapyflow.data.dao.PsychologistDao
import com.example.therapyflow.data.dao.ScheduleBlockDao
import com.example.therapyflow.data.dao.TherapySessionDao
import com.example.therapyflow.data.dao.UserDao
import com.example.therapyflow.data.dao.WhatsAppScheduleDao
import com.example.therapyflow.data.dao.WorkspaceDao
import com.example.therapyflow.data.entity.AvailabilityEntity
import com.example.therapyflow.data.entity.PatientEntity
import com.example.therapyflow.data.entity.PsychologistEntity
import com.example.therapyflow.data.entity.ScheduleBlockEntity
import com.example.therapyflow.data.entity.TherapySessionEntity
import com.example.therapyflow.data.entity.UserEntity
import com.example.therapyflow.data.entity.WhatsAppScheduleEntity
import com.example.therapyflow.data.entity.WorkspaceEntity

@Database(
    entities = [
        WorkspaceEntity::class,
        PsychologistEntity::class,
        UserEntity::class,
        PatientEntity::class,
        AvailabilityEntity::class,
        TherapySessionEntity::class,
        ScheduleBlockEntity::class,
        WhatsAppScheduleEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun psychologistDao(): PsychologistDao
    abstract fun userDao(): UserDao
    abstract fun patientDao(): PatientDao
    abstract fun availabilityDao(): AvailabilityDao
    abstract fun therapySessionDao(): TherapySessionDao
    abstract fun scheduleBlockDao(): ScheduleBlockDao
    abstract fun whatsAppScheduleDao(): WhatsAppScheduleDao
}
