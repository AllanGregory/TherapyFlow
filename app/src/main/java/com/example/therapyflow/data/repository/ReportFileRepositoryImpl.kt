package com.example.therapyflow.data.repository

import android.content.Context
import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.provider.MediaStore
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.ReportSummary
import com.example.therapyflow.domain.model.SessionPaymentStatus
import com.example.therapyflow.domain.repository.ReportFileRepository
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

class ReportFileRepositoryImpl(
    private val context: Context
) : ReportFileRepository {
    private val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }

    override suspend fun saveCsv(summary: ReportSummary): String {
        val fileName = "relatorio_${timestamp()}.csv"
        return writeDownloadFile(
            fileName = fileName,
            mimeType = "text/csv",
            bytes = buildCsv(summary).toByteArray(Charsets.UTF_8)
        )
    }

    override suspend fun savePdf(summary: ReportSummary): String {
        val fileName = "relatorio_${timestamp()}.pdf"
        val file = File(reportsDir, fileName)
        writePdf(
            file = file,
            title = "Relatório TherapyFlow",
            lines = buildReportLines(summary)
        )
        return writeDownloadFile(
            fileName = fileName,
            mimeType = "application/pdf",
            bytes = file.readBytes()
        )
    }

    override suspend fun saveIrReceipt(summary: ReportSummary, patient: Patient): String {
        val fileName = "recibo_ir_${safeName(patient.name)}_${timestamp()}.pdf"
        val file = File(reportsDir, fileName)
        val paidSessions = summary.sessions.filter {
            it.patientId == patient.id && it.paymentStatus == SessionPaymentStatus.PAID
        }
        val totalPaid = paidSessions.sumOf { it.priceInCents }

        writePdf(
            file = file,
            title = "Recibo para IR",
            lines = listOf(
                "Paciente: ${patient.name}",
                "CPF: ${patient.cpf.ifBlank { "Não informado" }}",
                "Psicólogo: ${summary.psychologistName}",
                "Período: ${summary.startDate} a ${summary.endDate}",
                "Sessões pagas: ${paidSessions.size}",
                "Valor total pago: ${formatMoney(totalPaid)}",
                "",
                "Declaração",
                "Recebemos do paciente acima identificado os valores referentes aos atendimentos psicológicos realizados no período informado.",
                "",
                "Documento gerado localmente pelo TherapyFlow."
            )
        )
        return writeDownloadFile(
            fileName = fileName,
            mimeType = "application/pdf",
            bytes = file.readBytes()
        )
    }

    private fun writeDownloadFile(
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("Não foi possível criar o arquivo.")
            context.contentResolver.openOutputStream(uri)?.use { output ->
                output.write(bytes)
            } ?: error("Não foi possível salvar o arquivo.")
            return uri.toString()
        }

        val file = File(reportsDir, fileName)
        file.writeBytes(bytes)
        return file.absolutePath
    }

    private fun buildCsv(summary: ReportSummary): String {
        return buildString {
            appendLine("Tipo;Nome;Sessões;Horas;Valor total;Pago;Pendente")
            appendLine(
                listOf(
                    "Resumo",
                    summary.psychologistName,
                    summary.sessionCount.toString(),
                    formatHours(summary.workedMinutes),
                    cents(summary.totalAmountInCents),
                    cents(summary.paidAmountInCents),
                    cents(summary.pendingAmountInCents)
                ).joinToString(";")
            )
            summary.patientSummaries.forEach { patientSummary ->
                appendLine(
                    listOf(
                        "Paciente",
                        patientSummary.patient.name,
                        patientSummary.sessionCount.toString(),
                        formatHours(patientSummary.workedMinutes),
                        cents(patientSummary.totalAmountInCents),
                        cents(patientSummary.paidAmountInCents),
                        cents(patientSummary.pendingAmountInCents)
                    ).joinToString(";")
                )
            }
        }
    }

    private fun buildReportLines(summary: ReportSummary): List<String> {
        return buildList {
            add("Workspace: ${summary.workspaceName}")
            add("Psicólogo: ${summary.psychologistName}")
            add("Período: ${summary.startDate} a ${summary.endDate}")
            add("")
            add("Ganhos totais: ${formatMoney(summary.totalAmountInCents)}")
            add("Recebido: ${formatMoney(summary.paidAmountInCents)}")
            add("Pendente: ${formatMoney(summary.pendingAmountInCents)}")
            add("Sessões: ${summary.sessionCount}")
            add("Horas: ${formatHours(summary.workedMinutes)}")
            add("Pacientes: ${summary.patientCount}")
            add("")
            add("Pacientes")
            summary.patientSummaries.forEach {
                add("${it.patient.name} - ${it.sessionCount} sessões - ${formatHours(it.workedMinutes)} - ${formatMoney(it.paidAmountInCents)} pagos")
            }
        }
    }

    private fun writePdf(file: File, title: String, lines: List<String>) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val titlePaint = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply { textSize = 12f }

        var y = 40f
        canvas.drawText(title, 32f, y, titlePaint)
        y += 28f

        lines.forEach { line ->
            if (y > PAGE_HEIGHT - 40f) return@forEach
            canvas.drawText(line.take(95), 32f, y, bodyPaint)
            y += 18f
        }

        document.finishPage(page)
        file.outputStream().use { output ->
            document.writeTo(output)
        }
        document.close()
    }

    private fun cents(value: Long): String {
        return "%.2f".format(Locale("pt", "BR"), value / 100.0)
    }

    private fun formatMoney(value: Long): String {
        return "R$ ${cents(value)}"
    }

    private fun formatHours(minutes: Int): String {
        return "%.1f".format(Locale("pt", "BR"), minutes / 60.0)
    }

    private fun timestamp(): String {
        return fileDateFormat.format(System.currentTimeMillis())
    }

    private fun safeName(value: String): String {
        return value.lowercase()
            .filter { it.isLetterOrDigit() || it == '_' || it == '-' }
            .ifBlank { "paciente" }
    }

    private companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        val fileDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale("pt", "BR"))
    }
}
