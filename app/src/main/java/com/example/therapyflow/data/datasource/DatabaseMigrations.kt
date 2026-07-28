package com.example.therapyflow.data.datasource

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE patients ADD COLUMN activationStatus TEXT NOT NULL DEFAULT 'Ativo'")
        db.execSQL("ALTER TABLE patients ADD COLUMN activationCode TEXT")
        db.execSQL("ALTER TABLE patients ADD COLUMN activationCodeCreatedAt INTEGER")
        db.execSQL("ALTER TABLE patients ADD COLUMN activatedAt INTEGER")
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS index_patients_activationCode " +
                "ON patients(activationCode) WHERE activationCode IS NOT NULL"
        )
    }
}
