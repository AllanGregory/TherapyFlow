package com.example.therapyflow.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.util.formatBrazilianPhone
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PsychologistDashboardScreen(
    viewModel: PsychologistDashboardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface {
        LazyColumn(
            modifier = modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Dashboard Psicólogo",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = uiState.psychologist?.name ?: "Resumo profissional",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            uiState.emptyMessage?.let { message ->
                item {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                MetricGrid(uiState = uiState)
            }

            item {
                PsychologistCharts(uiState = uiState)
            }

            item {
                Text(text = "Atendimentos do dia", style = MaterialTheme.typography.titleMedium)
            }

            if (uiState.todaySessions.isEmpty()) {
                item { EmptyText("Nenhum atendimento hoje.") }
            } else {
                items(uiState.todaySessions) { session ->
                    SessionSummaryRow(session = session)
                }
            }

            item {
                Text(text = "Proximos atendimentos", style = MaterialTheme.typography.titleMedium)
            }

            if (uiState.upcomingSessions.isEmpty()) {
                item { EmptyText("Nenhum proximo atendimento.") }
            } else {
                items(uiState.upcomingSessions) { session ->
                    SessionSummaryRow(session = session)
                }
            }

            item {
                Text(text = "Pacientes inadimplentes", style = MaterialTheme.typography.titleMedium)
            }

            if (uiState.overduePatients.isEmpty()) {
                item { EmptyText("Nenhum paciente inadimplente.") }
            } else {
                items(uiState.overduePatients) { patient ->
                    OverduePatientRow(patient = patient)
                }
            }
        }
    }
}

@Composable
private fun PsychologistCharts(uiState: PsychologistDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DashboardBarChart(
            title = "Ganhos",
            items = listOf(
                DashboardChartItem(
                    label = "Hoje",
                    value = uiState.todayEarningsInCents.toFloat(),
                    displayValue = formatMoney(uiState.todayEarningsInCents)
                ),
                DashboardChartItem(
                    label = "Mes",
                    value = uiState.monthEarningsInCents.toFloat(),
                    displayValue = formatMoney(uiState.monthEarningsInCents)
                )
            )
        )
        DashboardBarChart(
            title = "Sessões",
            items = listOf(
                DashboardChartItem(
                    label = "Hoje",
                    value = uiState.todaySessions.size.toFloat(),
                    displayValue = uiState.todaySessions.size.toString()
                ),
                DashboardChartItem(
                    label = "Proximas",
                    value = uiState.upcomingSessions.size.toFloat(),
                    displayValue = uiState.upcomingSessions.size.toString()
                )
            ),
            color = MaterialTheme.colorScheme.secondary
        )
        DashboardBarChart(
            title = "Horas",
            items = listOf(
                DashboardChartItem(
                    label = "Trabalhadas hoje",
                    value = uiState.workedMinutes.toFloat(),
                    displayValue = formatWorkedHours(uiState.workedMinutes)
                )
            ),
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

@Composable
private fun MetricGrid(uiState: PsychologistDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                title = "Ganhos do dia",
                value = formatMoney(uiState.todayEarningsInCents),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Ganhos do mes",
                value = formatMoney(uiState.monthEarningsInCents),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                title = "Horas trabalhadas",
                value = formatWorkedHours(uiState.workedMinutes),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Inadimplentes",
                value = uiState.overduePatients.size.toString(),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(text = value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun SessionSummaryRow(session: TherapySession) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${dateFormat.format(session.date)} ${formatTime(session.startMinute)}",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${session.durationMinutes} min - ${formatMoney(session.priceInCents)} - ${session.status}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun OverduePatientRow(patient: Patient) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = patient.name, style = MaterialTheme.typography.titleSmall)
            Text(
                text = formatBrazilianPhone(patient.phone).ifBlank { patient.email.ifBlank { "Contato nao informado" } },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun formatTime(startMinute: Int): String {
    val hour = startMinute / 60
    val minute = startMinute % 60
    return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
}

private fun formatWorkedHours(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return "${hours}h ${remainingMinutes}min"
}

private fun formatMoney(valueInCents: Long): String {
    return "R$ %.2f".format(Locale("pt", "BR"), valueInCents / 100.0)
}

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
