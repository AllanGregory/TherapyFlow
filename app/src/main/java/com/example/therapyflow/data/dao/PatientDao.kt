package com.example.therapyflow.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.therapyflow.data.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {
    @Query("SELECT * FROM patients WHERE workspaceId = :workspaceId ORDER BY name")
    fun observeByWorkspace(workspaceId: Long): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE psychologistId = :psychologistId ORDER BY name")
    fun observeByPsychologist(psychologistId: Long): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): PatientEntity?

    @Query("SELECT * FROM patients WHERE lower(email) = lower(:email) LIMIT 1")
    suspend fun findByEmail(email: String): PatientEntity?

    @Query("SELECT * FROM patients WHERE lower(email) = lower(:email) AND activationCode = :activationCode LIMIT 1")
    suspend fun findByEmailAndActivationCode(email: String, activationCode: String): PatientEntity?

    @Query("SELECT COUNT(*) FROM patients WHERE activationCode = :activationCode")
    suspend fun countByActivationCode(activationCode: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(patient: PatientEntity): Long

    @Update
    suspend fun update(patient: PatientEntity)

    @Delete
    suspend fun delete(patient: PatientEntity)
}
