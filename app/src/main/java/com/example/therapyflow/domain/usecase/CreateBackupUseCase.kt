package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.repository.BackupRepository

class CreateBackupUseCase(
    private val backupRepository: BackupRepository
) {
    suspend operator fun invoke(): String {
        return backupRepository.createBackup()
    }
}
