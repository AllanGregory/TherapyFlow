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
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.presentation.pix.PixScreen
import com.example.therapyflow.presentation.pix.PixViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PatientDashboardScreen(
    viewModel: PatientDashboardViewModel,
    pixViewModel: PixViewModel,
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
                    text = "Dashboard Paciente",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = uiState.patient?.name ?: "Paciente",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                MetricGrid(uiState = uiState)
            }

            item {
                PatientCharts(uiState = uiState)
            }

            item {
                Text(text = "Próxima sessão", style = MaterialTheme.typography.titleMedium)
            }

            item {
                uiState.nextSession?.let { session ->
                    SessionRow(session = session)
                } ?: EmptyText("Nenhuma próxima sessão.")
            }

            item {
                Text(text = "Historico", style = MaterialTheme.typography.titleMedium)
            }

            if (uiState.sessionHistory.isEmpty()) {
                item { EmptyText("Nenhuma sessão registrada.") }
            } else {
                items(uiState.sessionHistory) { session ->
                    SessionRow(session = session)
                }
            }

            item {
                PixScreen(viewModel = pixViewModel, editable = false)
            }
        }
    }
}

@Composable
private fun PatientCharts(uiState: PatientDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DashboardBarChart(
            title = "Sessões por mês",
            items = uiState.sessionHistory
                .groupBy { monthLabel(it.date) }
                .map { (month, sessions) ->
                    DashboardChartItem(
                        label = month,
                        value = sessions.size.toFloat(),
                        displayValue = sessions.size.toString()
                    )
                }
                .take(6)
        )
        DashboardBarChart(
            title = "Historico anual",
            items = uiState.sessionHistory
                .groupBy { yearLabel(it.date) }
                .map { (year, sessions) ->
                    DashboardChartItem(
                        label = year,
                        value = sessions.size.toFloat(),
                        displayValue = sessions.size.toString()
                    )
                },
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun MetricGrid(uiState: PatientDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                title = "Sessões",
                value = uiState.sessionCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Status financeiro",
                value = uiState.financialStatus,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                title = "Pago",
                value = formatMoney(uiState.paidAmountInCents),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Pendente",
                value = formatMoney(uiState.pendingAmountInCents),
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
            Text(text = value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SessionRow(session: TherapySession) {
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
                text = "${session.durationMinutes} min - ${formatMoney(session.priceInCents)} - ${session.status} - ${session.paymentStatus}",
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

private fun formatMoney(valueInCents: Long): String {
    return "R$ %.2f".format(Locale("pt", "BR"), valueInCents / 100.0)
}

private fun monthLabel(value: Long): String {
    return SimpleDateFormat("MM/yyyy", Locale("pt", "BR")).format(value)
}

private fun yearLabel(value: Long): String {
    return SimpleDateFormat("yyyy", Locale("pt", "BR")).format(value)
}

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
