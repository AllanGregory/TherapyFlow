package com.example.therapyflow.presentation.workspace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.therapyflow.domain.model.Psychologist
import com.example.therapyflow.domain.model.Workspace
import com.example.therapyflow.domain.util.formatBrazilianPhone
import com.example.therapyflow.ui.components.PhoneOutlinedTextField

@Composable
fun WorkspaceScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    WorkspaceContent(
        uiState = uiState,
        onWorkspaceNameChanged = viewModel::onWorkspaceNameChanged,
        onSaveWorkspace = viewModel::saveWorkspace,
        onNewWorkspace = viewModel::newWorkspace,
        onDeleteWorkspace = viewModel::deleteSelectedWorkspace,
        onSelectWorkspace = viewModel::selectWorkspace,
        onPsychologistNameChanged = viewModel::onPsychologistNameChanged,
        onPsychologistEmailChanged = viewModel::onPsychologistEmailChanged,
        onPsychologistPhoneChanged = viewModel::onPsychologistPhoneChanged,
        onPsychologistDocumentChanged = viewModel::onPsychologistDocumentChanged,
        onSavePsychologist = viewModel::savePsychologist,
        onEditPsychologist = viewModel::editPsychologist,
        onDeletePsychologist = viewModel::deletePsychologist,
        modifier = modifier
    )
}

@Composable
private fun WorkspaceContent(
    uiState: WorkspaceUiState,
    onWorkspaceNameChanged: (String) -> Unit,
    onSaveWorkspace: () -> Unit,
    onNewWorkspace: () -> Unit,
    onDeleteWorkspace: () -> Unit,
    onSelectWorkspace: (Workspace) -> Unit,
    onPsychologistNameChanged: (String) -> Unit,
    onPsychologistEmailChanged: (String) -> Unit,
    onPsychologistPhoneChanged: (String) -> Unit,
    onPsychologistDocumentChanged: (String) -> Unit,
    onSavePsychologist: () -> Unit,
    onEditPsychologist: (Psychologist) -> Unit,
    onDeletePsychologist: (Psychologist) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Workspace",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Clínica ou profissional responsável pelo atendimento.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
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
                        value = uiState.workspaceName,
                        onValueChange = onWorkspaceNameChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nome do workspace") },
                        singleLine = true
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = onSaveWorkspace) {
                            Text("Salvar")
                        }
                        OutlinedButton(onClick = onNewWorkspace) {
                            Text("Novo")
                        }
                        OutlinedButton(
                            onClick = onDeleteWorkspace,
                            enabled = uiState.selectedWorkspace != null
                        ) {
                            Text("Excluir")
                        }
                    }
                }
            }
        }

        if (uiState.workspaces.isNotEmpty()) {
            item {
                Text(
                    text = "Workspaces cadastrados",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(uiState.workspaces) { workspace ->
                WorkspaceRow(
                    workspace = workspace,
                    isSelected = workspace.id == uiState.selectedWorkspace?.id,
                    onSelectWorkspace = onSelectWorkspace
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Psicólogo",
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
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
                        value = uiState.psychologistName,
                        onValueChange = onPsychologistNameChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nome") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = uiState.psychologistEmail,
                        onValueChange = onPsychologistEmailChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("E-mail") },
                        singleLine = true
                    )
                    PhoneOutlinedTextField(
                        value = uiState.psychologistPhone,
                        onValueChange = onPsychologistPhoneChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = "Telefone",
                        placeholder = "(00) 00000-0000"
                    )
                    OutlinedTextField(
                        value = uiState.psychologistDocument,
                        onValueChange = onPsychologistDocumentChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Documento profissional") },
                        singleLine = true
                    )

                    Button(
                        onClick = onSavePsychologist,
                        enabled = uiState.selectedWorkspace != null
                    ) {
                        Text("Salvar psicólogo")
                    }
                }
            }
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

        items(uiState.psychologists) { psychologist ->
            PsychologistRow(
                psychologist = psychologist,
                onEditPsychologist = onEditPsychologist,
                onDeletePsychologist = onDeletePsychologist
            )
        }
    }
}

@Composable
private fun WorkspaceRow(
    workspace: Workspace,
    isSelected: Boolean,
    onSelectWorkspace: (Workspace) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectWorkspace(workspace) }
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = workspace.name,
                style = MaterialTheme.typography.bodyLarge
            )
            TextButton(onClick = { onSelectWorkspace(workspace) }) {
                Text("Selecionar")
            }
        }
    }
}

@Composable
private fun PsychologistRow(
    psychologist: Psychologist,
    onEditPsychologist: (Psychologist) -> Unit,
    onDeletePsychologist: (Psychologist) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = psychologist.name,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = psychologist.email.ifBlank { "E-mail não informado" },
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = formatBrazilianPhone(psychologist.phone).ifBlank { "Telefone não informado" },
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onEditPsychologist(psychologist) }) {
                    Text("Editar")
                }
                TextButton(onClick = { onDeletePsychologist(psychologist) }) {
                    Text("Excluir")
                }
            }
        }
    }
}
