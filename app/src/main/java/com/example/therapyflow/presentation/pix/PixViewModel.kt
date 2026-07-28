package com.example.therapyflow.presentation.pix

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.model.PixSettings
import com.example.therapyflow.domain.usecase.GeneratePixCopyPasteUseCase
import com.example.therapyflow.domain.usecase.ObservePixSettingsUseCase
import com.example.therapyflow.domain.usecase.SavePixSettingsResult
import com.example.therapyflow.domain.usecase.SavePixSettingsUseCase
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PixViewModel(
    private val observePixSettingsUseCase: ObservePixSettingsUseCase,
    private val savePixSettingsUseCase: SavePixSettingsUseCase,
    private val generatePixCopyPasteUseCase: GeneratePixCopyPasteUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(PixUiState())
    val uiState: StateFlow<PixUiState> = _uiState.asStateFlow()

    private var currentSettings = PixSettings()

    init {
        viewModelScope.launch {
            observePixSettingsUseCase().collectLatest { settings ->
                currentSettings = settings
                _uiState.update {
                    it.copy(
                        pixKey = settings.key,
                        defaultAmount = formatAmount(settings.defaultSessionAmountInCents),
                        copyPaste = generatePixCopyPasteUseCase(settings),
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun onPixKeyChanged(value: String) {
        _uiState.update {
            it.copy(
                pixKey = value,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onDefaultAmountChanged(value: String) {
        _uiState.update {
            it.copy(
                defaultAmount = value,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun saveSettings() {
        val state = _uiState.value

        viewModelScope.launch {
            when (val result = savePixSettingsUseCase(state.pixKey, state.defaultAmount)) {
                SavePixSettingsResult.Success -> {
                    _uiState.update {
                        it.copy(
                            successMessage = "Configuracao PIX salva.",
                            errorMessage = null
                        )
                    }
                }

                is SavePixSettingsResult.Error -> {
                    _uiState.update {
                        it.copy(
                            errorMessage = result.message,
                            successMessage = null
                        )
                    }
                }
            }
        }
    }

    fun regenerateCopyPaste() {
        _uiState.update {
            it.copy(copyPaste = generatePixCopyPasteUseCase(currentSettings))
        }
    }

    private fun formatAmount(amountInCents: Long): String {
        if (amountInCents <= 0) return ""
        return "%.2f".format(Locale("pt", "BR"), amountInCents / 100.0)
    }
}
