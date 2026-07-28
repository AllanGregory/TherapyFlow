package com.example.therapyflow.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.usecase.CreateBackupUseCase
import com.example.therapyflow.domain.usecase.ObserveAppSettingsUseCase
import com.example.therapyflow.domain.usecase.RestoreBackupUseCase
import com.example.therapyflow.domain.usecase.SaveAppSettingsResult
import com.example.therapyflow.domain.usecase.SaveAppSettingsUseCase
import com.example.therapyflow.ui.components.maskMoney
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val observeAppSettingsUseCase: ObserveAppSettingsUseCase,
    private val saveAppSettingsUseCase: SaveAppSettingsUseCase,
    private val createBackupUseCase: CreateBackupUseCase,
    private val restoreBackupUseCase: RestoreBackupUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeAppSettingsUseCase().collect { settings ->
                _uiState.update {
                    it.copy(
                        darkTheme = settings.darkTheme,
                        defaultDuration = settings.defaultSessionDurationMinutes.toString(),
                        defaultValue = formatValue(settings.defaultSessionValueInCents),
                        preferences = settings.preferences
                    )
                }
            }
        }
    }

    fun onDarkThemeChanged(value: Boolean) {
        _uiState.update { it.copy(darkTheme = value, message = null, errorMessage = null) }
    }

    fun onDefaultDurationChanged(value: String) {
        _uiState.update { it.copy(defaultDuration = value, message = null, errorMessage = null) }
    }

    fun onDefaultValueChanged(value: String) {
        _uiState.update { it.copy(defaultValue = maskMoney(value), message = null, errorMessage = null) }
    }

    fun onPreferencesChanged(value: String) {
        _uiState.update { it.copy(preferences = value, message = null, errorMessage = null) }
    }

    fun saveSettings() {
        val state = _uiState.value

        viewModelScope.launch {
            when (
                val result = saveAppSettingsUseCase(
                    darkTheme = state.darkTheme,
                    defaultDuration = state.defaultDuration,
                    defaultValue = state.defaultValue,
                    preferences = state.preferences
                )
            ) {
                SaveAppSettingsResult.Success -> {
                    _uiState.update {
                        it.copy(message = "Configurações salvas.", errorMessage = null)
                    }
                }

                is SaveAppSettingsResult.Error -> {
                    _uiState.update {
                        it.copy(errorMessage = result.message, message = null)
                    }
                }
            }
        }
    }

    fun createBackup() {
        viewModelScope.launch {
            runCatching { createBackupUseCase() }
                .onSuccess { path ->
                    _uiState.update {
                        it.copy(
                            lastBackupPath = path,
                            message = "Backup criado.",
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Não foi possível criar backup.", message = null)
                    }
                }
        }
    }

    fun restoreBackup() {
        viewModelScope.launch {
            runCatching { restoreBackupUseCase() }
                .onSuccess { path ->
                    _uiState.update {
                        it.copy(
                            lastBackupPath = path,
                            message = "Backup restaurado. Reinicie o app para recarregar os dados.",
                            errorMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Não foi possível restaurar backup.", message = null)
                    }
                }
        }
    }

    private fun formatValue(valueInCents: Long): String {
        if (valueInCents <= 0) return "0,00"
        return "%.2f".format(Locale("pt", "BR"), valueInCents / 100.0)
    }
}
