package com.example.therapyflow.domain.repository

interface BackupRepository {
    suspend fun createBackup(): String
    suspend fun restoreLatestBackup(): String
}
