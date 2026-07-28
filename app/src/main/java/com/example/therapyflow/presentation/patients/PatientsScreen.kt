package com.example.therapyflow.presentation.patients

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.Patient
import com.example.therapyflow.domain.model.PatientActivationStatus
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.util.formatBrazilianPhone
import com.example.therapyflow.ui.components.MaskedOutlinedTextField
import com.example.therapyflow.ui.components.PhoneOutlinedTextField
import com.example.therapyflow.ui.components.SelectorCard

@Composable
fun PatientsScreen(
    viewModel: PatientsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    PatientsContent(
        uiState = uiState,
        onSelectWorkspace = viewModel::selectWorkspace,
        onSelectPsychologist = viewModel::selectPsychologist,
        onNameChanged = viewModel::onNameChanged,
        onPhoneChanged = viewModel::onPhoneChanged,
        onCpfChanged = viewModel::onCpfChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onAddressChanged = viewModel::onAddressChanged,
        onBirthDateChanged = viewModel::onBirthDateChanged,
        onNotesChanged = viewModel::onNotesChanged,
        onSavePatient = viewModel::savePatient,
        onEditPatient = viewModel::editPatient,
        onDeletePatient = viewModel::deletePatient,
        onRequestActivationCodeRegeneration = viewModel::requestActivationCodeRegeneration,
        onCancelActivationCodeRegeneration = viewModel::cancelActivationCodeRegeneration,
        onConfirmActivationCodeRegeneration = viewModel::confirmActivationCodeRegeneration,
        modifier = modifier
    )
}

@Composable
private fun PatientsContent(
    uiState: PatientsUiState,
    onSelectWorkspace: (Workspace) -> Unit,
    onSelectPsychologist: (Psychologist) -> Unit,
    onNameChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onCpfChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onAddressChanged: (String) -> Unit,
    onBirthDateChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onSavePatient: () -> Unit,
    onEditPatient: (Patient) -> Unit,
    onDeletePatient: (Patient) -> Unit,
    onRequestActivationCodeRegeneration: (Patient) -> Unit,
    onCancelActivationCodeRegeneration: () -> Unit,
    onConfirmActivationCodeRegeneration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Pacientes",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Cadastro vinculado ao psicólogo selecionado.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            SelectorCard(
                title = "Workspace",
                emptyText = "Cadastre um workspace antes de adicionar pacientes.",
                selectedText = uiState.selectedWorkspace?.name,
                items = uiState.workspaces,
                itemLabel = { it.name },
                onSelect = onSelectWorkspace
            )
        }

        item {
            SelectorCard(
                title = "Psicólogo",
                emptyText = "Cadastre um psicólogo no workspace selecionado.",
                selectedText = uiState.selectedPsychologist?.name,
                items = uiState.psychologists,
                itemLabel = { it.name },
                onSelect = onSelectPsychologist
            )
        }

        item {
            PatientForm(
                uiState = uiState,
                onNameChanged = onNameChanged,
                onPhoneChanged = onPhoneChanged,
                onCpfChanged = onCpfChanged,
                onEmailChanged = onEmailChanged,
                onAddressChanged = onAddressChanged,
                onBirthDateChanged = onBirthDateChanged,
                onNotesChanged = onNotesChanged,
                onSavePatient = onSavePatient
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

        uiState.successMessage?.let { message ->
            item {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        uiState.generatedActivationCode?.let { code ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Novo código de ativação: $code",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(onClick = { clipboardManager.setText(AnnotatedString(code)) }) {
                            Text("Copiar código")
                        }
                    }
                }
            }
        }

        items(uiState.patients) { patient ->
            PatientRow(
                patient = patient,
                onEditPatient = onEditPatient,
                onDeletePatient = onDeletePatient,
                onRequestActivationCodeRegeneration = onRequestActivationCodeRegeneration
            )
        }
    }

    uiState.patientPendingActivationCodeRegeneration?.let { patient ->
        AlertDialog(
            onDismissRequest = onCancelActivationCodeRegeneration,
            title = { Text("Gerar novo código?") },
            text = {
                Text(
                    "O código atual de ${patient.name} será invalidado. " +
                        "Somente o novo código poderá ser utilizado para ativar a conta."
                )
            },
            confirmButton = {
                Button(onClick = onConfirmActivationCodeRegeneration) {
                    Text("Gerar novo código")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelActivationCodeRegeneration) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun PatientForm(
    uiState: PatientsUiState,
    onNameChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onCpfChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onAddressChanged: (String) -> Unit,
    onBirthDateChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onSavePatient: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nome") },
                singleLine = true
            )
            PhoneOutlinedTextField(
                value = uiState.phone,
                onValueChange = onPhoneChanged,
                modifier = Modifier.fillMaxWidth(),
                label = "Telefone",
                placeholder = "(00) 00000-0000"
            )
            OutlinedTextField(
                value = uiState.cpf,
                onValueChange = onCpfChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("CPF") },
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.email,
                onValueChange = onEmailChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                singleLine = true
            )
            OutlinedTextField(
                value = uiState.address,
                onValueChange = onAddressChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Endereço") },
                singleLine = true
            )
            MaskedOutlinedTextField(
                value = uiState.birthDate,
                onValueChange = onBirthDateChanged,
                modifier = Modifier.fillMaxWidth(),
                label = "Data de nascimento",
                placeholder = "dd/MM/aaaa"
            )
            OutlinedTextField(
                value = uiState.notes,
                onValueChange = onNotesChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Observações") },
                minLines = 2
            )
            Button(
                onClick = onSavePatient,
                enabled = uiState.selectedPsychologist != null
            ) {
                Text(if (uiState.editingPatient == null) "Salvar paciente" else "Atualizar paciente")
            }
        }
    }
}

@Composable
private fun PatientRow(
    patient: Patient,
    onEditPatient: (Patient) -> Unit,
    onDeletePatient: (Patient) -> Unit,
    onRequestActivationCodeRegeneration: (Patient) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = patient.name,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = formatBrazilianPhone(patient.phone).ifBlank { "Telefone não informado" },
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = patient.email.ifBlank { "Email não informado" },
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Status: ${patient.activationStatus}",
                style = MaterialTheme.typography.bodyMedium
            )
            if (patient.activationStatus == PatientActivationStatus.PENDING) {
                Text(
                    text = "Código de ativação: ${patient.activationCode.orEmpty()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (patient.activationStatus == PatientActivationStatus.PENDING) {
                TextButton(onClick = { onRequestActivationCodeRegeneration(patient) }) {
                    Text("Gerar novo código de ativação")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onEditPatient(patient) }) {
                    Text("Editar")
                }
                TextButton(onClick = { onDeletePatient(patient) }) {
                    Text("Excluir")
                }
            }
        }
    }
}
