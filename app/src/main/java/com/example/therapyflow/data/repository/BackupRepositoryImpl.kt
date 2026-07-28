package com.example.therapyflow.data.repository

import android.content.Context
import com.example.therapyflow.domain.repository.BackupRepository
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

class BackupRepositoryImpl(
    context: Context
) : BackupRepository {
    private val databaseFile = context.getDatabasePath(DATABASE_NAME)
    private val backupDir = File(context.cacheDir, "backups").apply { mkdirs() }

    override suspend fun createBackup(): String {
        if (!databaseFile.exists()) {
            error("Banco de dados ainda nao foi criado.")
        }

        val backupFile = File(backupDir, "therapyflow_backup_${timestamp()}.db")
        databaseFile.copyTo(backupFile, overwrite = true)
        copySideFile("-wal", backupFile)
        copySideFile("-shm", backupFile)
        return backupFile.absolutePath
    }

    override suspend fun restoreLatestBackup(): String {
        val latestBackup = backupDir
            .listFiles { file -> file.name.startsWith("therapyflow_backup_") && file.extension == "db" }
            ?.maxByOrNull { it.lastModified() }
            ?: error("Nenhum backup local encontrado.")

        databaseFile.parentFile?.mkdirs()
        latestBackup.copyTo(databaseFile, overwrite = true)
        restoreSideFile(latestBackup, "-wal")
        restoreSideFile(latestBackup, "-shm")
        return latestBackup.absolutePath
    }

    private fun copySideFile(suffix: String, backupFile: File) {
        val sideFile = File(databaseFile.absolutePath + suffix)
        if (sideFile.exists()) {
            sideFile.copyTo(File(backupFile.absolutePath + suffix), overwrite = true)
        }
    }

    private fun restoreSideFile(backupFile: File, suffix: String) {
        val sideBackup = File(backupFile.absolutePath + suffix)
        if (sideBackup.exists()) {
            sideBackup.copyTo(File(databaseFile.absolutePath + suffix), overwrite = true)
        }
    }

    private fun timestamp(): String {
        return dateFormat.format(System.currentTimeMillis())
    }

    private companion object {
        const val DATABASE_NAME = "therapyflow.db"
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale("pt", "BR"))
    }
}
