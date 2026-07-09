package com.example.therapyflow.data.datasource

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.therapyflow.data.dao.UserDao
import com.example.therapyflow.data.entity.UserEntity

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TherapyFlowDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
