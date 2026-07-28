package com.example.therapyflow.presentation.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.AgendaSlot
import com.example.therapyflow.domain.model.Availability
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.ScheduleBlock
import com.example.therapyflow.domain.model.TherapySession
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.ui.components.MaskedOutlinedTextField
import com.example.therapyflow.ui.components.SelectorCard
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    ScheduleContent(
        uiState = uiState,
        onSelectWorkspace = viewModel::selectWorkspace,
        onSelectPsychologist = viewModel::selectPsychologist,
        onDateChanged = viewModel::onDateChanged,
        onAvailabilityWeekdayToggled = viewModel::toggleAvailabilityWeekday,
        onAvailabilityStartChanged = viewModel::onAvailabilityStartChanged,
        onAvailabilityEndChanged = viewModel::onAvailabilityEndChanged,
        onAvailabilityDurationChanged = viewModel::onAvailabilityDurationChanged,
        onSaveAvailability = viewModel::saveAvailability,
        onDeleteAvailability = viewModel::deleteAvailability,
        onBlockStartChanged = viewModel::onBlockStartChanged,
        onBlockEndChanged = viewModel::onBlockEndChanged,
        onBlockReasonChanged = viewModel::onBlockReasonChanged,
        onSaveBlock = viewModel::saveBlock,
        onDeleteBlock = viewModel::deleteBlock,
        modifier = modifier
    )
}

@Composable
private fun ScheduleContent(
    uiState: ScheduleUiState,
    onSelectWorkspace: (Workspace) -> Unit,
    onSelectPsychologist: (Psychologist) -> Unit,
    onDateChanged: (String) -> Unit,
    onAvailabilityWeekdayToggled: (Int) -> Unit,
    onAvailabilityStartChanged: (String) -> Unit,
    onAvailabilityEndChanged: (String) -> Unit,
    onAvailabilityDurationChanged: (String) -> Unit,
    onSaveAvailability: () -> Unit,
    onDeleteAvailability: (Availability) -> Unit,
    onBlockStartChanged: (String) -> Unit,
    onBlockEndChanged: (String) -> Unit,
    onBlockReasonChanged: (String) -> Unit,
    onSaveBlock: () -> Unit,
    onDeleteBlock: (ScheduleBlock) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Agenda", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Disponibilidade, bloqueios e sessões agendadas.",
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
                onSelect = onSelectWorkspace
            )
        }

        item {
            SelectorCard(
                title = "Psicólogo",
                emptyText = "Cadastre um psicólogo.",
                selectedText = uiState.selectedPsychologist?.name,
                items = uiState.psychologists,
                itemLabel = { it.name },
                onSelect = onSelectPsychologist
            )
        }

        item {
            AvailabilityForm(
                uiState = uiState,
                onWeekdayToggled = onAvailabilityWeekdayToggled,
                onStartChanged = onAvailabilityStartChanged,
                onEndChanged = onAvailabilityEndChanged,
                onDurationChanged = onAvailabilityDurationChanged,
                onSaveAvailability = onSaveAvailability
            )
        }

        items(uiState.availabilities) { availability ->
            AvailabilityRow(
                availability = availability,
                onDeleteAvailability = onDeleteAvailability
            )
        }

        item {
            BlockForm(
                uiState = uiState,
                onDateChanged = onDateChanged,
                onStartChanged = onBlockStartChanged,
                onEndChanged = onBlockEndChanged,
                onReasonChanged = onBlockReasonChanged,
                onSaveBlock = onSaveBlock
            )
        }

        uiState.errorMessage?.let { message ->
            item {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        items(uiState.blocks) { block ->
            BlockRow(block = block, onDeleteBlock = onDeleteBlock)
        }

        item {
            Text(text = "Horários do dia", style = MaterialTheme.typography.titleMedium)
        }

        items(uiState.slots) { slot ->
            SlotRow(slot = slot)
        }

        if (uiState.sessions.isNotEmpty()) {
            item {
                Text(text = "Sessões agendadas", style = MaterialTheme.typography.titleMedium)
            }

            items(uiState.sessions) { session ->
                SessionRow(session = session)
            }
        }
    }
}

@Composable
private fun AvailabilityForm(
    uiState: ScheduleUiState,
    onWeekdayToggled: (Int) -> Unit,
    onStartChanged: (String) -> Unit,
    onEndChanged: (String) -> Unit,
    onDurationChanged: (String) -> Unit,
    onSaveAvailability: () -> Unit
) {
    var showWeekdayDialog by remember { mutableStateOf(false) }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Disponibilidade do psicólogo", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = { showWeekdayDialog = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(weekdaySummary(uiState.selectedAvailabilityWeekdays))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MaskedOutlinedTextField(
                    value = uiState.availabilityStart,
                    onValueChange = onStartChanged,
                    modifier = Modifier.weight(1f),
                    label = "Início"
                )
                MaskedOutlinedTextField(
                    value = uiState.availabilityEnd,
                    onValueChange = onEndChanged,
                    modifier = Modifier.weight(1f),
                    label = "Fim"
                )
            }
            OutlinedTextField(
                value = uiState.availabilityDuration,
                onValueChange = onDurationChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Duração da sessão") },
                singleLine = true
            )
            Button(
                onClick = onSaveAvailability,
                enabled = uiState.selectedPsychologist != null
            ) {
                Text("Salvar disponibilidade")
            }
        }
    }

    if (showWeekdayDialog) {
        AlertDialog(
            onDismissRequest = { showWeekdayDialog = false },
            title = { Text("Dias da semana") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    weekdayOptions.forEach { option ->
                        Row {
                            Checkbox(
                                checked = option.value in uiState.selectedAvailabilityWeekdays,
                                onCheckedChange = { onWeekdayToggled(option.value) }
                            )
                            Text(
                                text = option.label,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWeekdayDialog = false }) {
                    Text("Concluir")
                }
            }
        )
    }
}

@Composable
private fun BlockForm(
    uiState: ScheduleUiState,
    onDateChanged: (String) -> Unit,
    onStartChanged: (String) -> Unit,
    onEndChanged: (String) -> Unit,
    onReasonChanged: (String) -> Unit,
    onSaveBlock: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Horário bloqueado", style = MaterialTheme.typography.titleMedium)
            MaskedOutlinedTextField(
                value = uiState.date,
                onValueChange = onDateChanged,
                modifier = Modifier.fillMaxWidth(),
                label = "Data",
                placeholder = "dd/MM/aaaa"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MaskedOutlinedTextField(
                    value = uiState.blockStart,
                    onValueChange = onStartChanged,
                    modifier = Modifier.weight(1f),
                    label = "Início"
                )
                MaskedOutlinedTextField(
                    value = uiState.blockEnd,
                    onValueChange = onEndChanged,
                    modifier = Modifier.weight(1f),
                    label = "Fim"
                )
            }
            OutlinedTextField(
                value = uiState.blockReason,
                onValueChange = onReasonChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Motivo") },
                singleLine = true
            )
            Button(
                onClick = onSaveBlock,
                enabled = uiState.selectedPsychologist != null
            ) {
                Text("Bloquear horário")
            }
        }
    }
}

@Composable
private fun AvailabilityRow(
    availability: Availability,
    onDeleteAvailability: (Availability) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${weekdayLabel(availability.weekday)}: ${formatTime(availability.startMinute)}-${formatTime(availability.endMinute)}")
            TextButton(onClick = { onDeleteAvailability(availability) }) {
                Text("Excluir")
            }
        }
    }
}

@Composable
private fun BlockRow(
    block: ScheduleBlock,
    onDeleteBlock: (ScheduleBlock) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${formatTime(block.startMinute)}-${formatTime(block.endMinute)} ${block.reason}")
            TextButton(onClick = { onDeleteBlock(block) }) {
                Text("Excluir")
            }
        }
    }
}

@Composable
private fun SlotRow(slot: AgendaSlot) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (slot.isAvailable) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        )
    ) {
        Text(
            modifier = Modifier.padding(12.dp),
            text = "${formatTime(slot.startMinute)}-${formatTime(slot.endMinute)} ${slot.label}"
        )
    }
}

@Composable
private fun SessionRow(session: TherapySession) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier.padding(12.dp),
            text = "${formatTime(session.startMinute)} - ${session.durationMinutes} min - ${session.status}"
        )
    }
}

private fun formatTime(startMinute: Int): String {
    val hour = startMinute / 60
    val minute = startMinute % 60
    return "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
}

private fun weekdaySummary(selectedWeekdays: Set<Int>): String {
    if (selectedWeekdays.isEmpty()) return "Selecionar dias da semana"
    return selectedWeekdays
        .sorted()
        .joinToString(", ") { weekdayLabel(it) }
}

private fun weekdayLabel(weekday: Int): String {
    return weekdayOptions.firstOrNull { it.value == weekday }?.label ?: "Dia não identificado"
}

private data class WeekdayOption(
    val value: Int,
    val label: String
)

private val weekdayOptions = listOf(
    WeekdayOption(1, "Segunda-feira"),
    WeekdayOption(2, "Terça-feira"),
    WeekdayOption(3, "Quarta-feira"),
    WeekdayOption(4, "Quinta-feira"),
    WeekdayOption(5, "Sexta-feira"),
    WeekdayOption(6, "Sábado"),
    WeekdayOption(7, "Domingo")
)

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
