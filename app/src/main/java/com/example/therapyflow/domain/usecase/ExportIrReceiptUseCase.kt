package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.ReportSummary
import com.example.therapyflow.domain.repository.ReportFileRepository

class ExportIrReceiptUseCase(
    private val reportFileRepository: ReportFileRepository
) {
    suspend operator fun invoke(summary: ReportSummary, patient: Patient): String {
        return reportFileRepository.saveIrReceipt(summary, patient)
    }
}
