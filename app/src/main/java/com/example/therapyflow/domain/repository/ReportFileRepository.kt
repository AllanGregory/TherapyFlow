package com.example.therapyflow.domain.repository

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.ReportSummary

interface ReportFileRepository {
    suspend fun saveCsv(summary: ReportSummary): String
    suspend fun savePdf(summary: ReportSummary): String
    suspend fun saveIrReceipt(summary: ReportSummary, patient: Patient): String
}
