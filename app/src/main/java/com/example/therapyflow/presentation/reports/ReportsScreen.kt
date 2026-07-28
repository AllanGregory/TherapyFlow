package com.example.therapyflow.presentation.reports

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.ReportSummary
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.ui.components.EmptyStateText
import com.example.therapyflow.ui.components.MaskedOutlinedTextField
import com.example.therapyflow.ui.components.SelectorCard
import java.util.Locale

@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Relatórios", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "CSV, PDF e recibo para IR.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            SelectorCard(
                title = "Workspace",
                emptyText = "Cadastre um workspace.",
                selectedText = uiState.selectedWorkspace?.name,
                items = uiState.workspaces,
                itemLabel = { it.name },
                onSelect = viewModel::selectWorkspace
            )
        }

        item {
            SelectorCard(
                title = "Psicólogo",
                emptyText = "Cadastre um psicólogo.",
                selectedText = uiState.selectedPsychologist?.name,
                items = uiState.psychologists,
                itemLabel = { it.name },
                onSelect = viewModel::selectPsychologist
            )
        }

        item {
            PeriodCard(
                startDate = uiState.startDate,
                endDate = uiState.endDate,
                onStartDateChanged = viewModel::onStartDateChanged,
                onEndDateChanged = viewModel::onEndDateChanged
            )
        }

        item {
            SummaryCard(summary = uiState.summary)
        }

        item {
            ExportCard(
                onCsv = viewModel::exportCsv,
                onPdf = viewModel::exportPdf
            )
        }

        item {
            SelectorCard(
                title = "Paciente para recibo IR",
                emptyText = "Cadastre um paciente.",
                selectedText = uiState.selectedPatient?.name,
                items = uiState.patients,
                itemLabel = { it.name },
                onSelect = viewModel::selectPatient
            )
        }

        item {
            Button(onClick = viewModel::exportIrReceipt) {
                Text("Gerar recibo IR")
            }
        }

        uiState.lastGeneratedFile?.let { path ->
            item {
                Text(
                    text = "Arquivo gerado em Downloads.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(onClick = { openGeneratedFile(context, path) }) {
                    Text("Abrir arquivo")
                }
            }
        }

        uiState.errorMessage?.let { message ->
            item {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(summary: ReportSummary?) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Resumo", style = MaterialTheme.typography.titleMedium)
            if (summary == null) {
                EmptyStateText("Selecione um psicólogo para visualizar.")
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricCard("Ganhos", formatMoney(summary.totalAmountInCents), Modifier.weight(1f))
                    MetricCard("Recebido", formatMoney(summary.paidAmountInCents), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricCard("Sessões", summary.sessionCount.toString(), Modifier.weight(1f))
                    MetricCard("Horas", formatHours(summary.workedMinutes), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricCard("Pacientes", summary.patientCount.toString(), Modifier.weight(1f))
                    MetricCard("Pendente", formatMoney(summary.pendingAmountInCents), Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ExportCard(
    onCsv: () -> Unit,
    onPdf: () -> Unit
) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onCsv, modifier = Modifier.weight(1f)) {
                Text("Gerar CSV")
            }
            Button(onClick = onPdf, modifier = Modifier.weight(1f)) {
                Text("Gerar PDF")
            }
        }
    }
}

@Composable
private fun PeriodCard(
    startDate: String,
    endDate: String,
    onStartDateChanged: (String) -> Unit,
    onEndDateChanged: (String) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MaskedOutlinedTextField(
                value = startDate,
                onValueChange = onStartDateChanged,
                modifier = Modifier.weight(1f),
                label = "Início",
                placeholder = "dd/MM/aaaa"
            )
            MaskedOutlinedTextField(
                value = endDate,
                onValueChange = onEndDateChanged,
                modifier = Modifier.weight(1f),
                label = "Fim",
                placeholder = "dd/MM/aaaa"
            )
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(text = value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

private fun formatMoney(valueInCents: Long): String {
    return "R$ %.2f".format(Locale("pt", "BR"), valueInCents / 100.0)
}

private fun formatHours(minutes: Int): String {
    return "%.1f".format(Locale("pt", "BR"), minutes / 60.0)
}

private fun openGeneratedFile(context: android.content.Context, path: String) {
    val uri = if (path.startsWith("content://")) {
        Uri.parse(path)
    } else {
        Uri.fromFile(java.io.File(path))
    }
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "*/*")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "Abrir arquivo")) }
}
