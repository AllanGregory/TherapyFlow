package com.example.therapyflow.domain.usecase

import com.example.therapyflow.domain.model.ReportSummary
import com.example.therapyflow.domain.repository.ReportFileRepository

class ExportReportPdfUseCase(
    private val reportFileRepository: ReportFileRepository
) {
    suspend operator fun invoke(summary: ReportSummary): String {
        return reportFileRepository.savePdf(summary)
    }
}
