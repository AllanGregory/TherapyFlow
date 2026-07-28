package com.example.therapyflow.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.therapyflow.domain.usecase.ActivatePatientAccountResult
import com.example.therapyflow.domain.usecase.ActivatePatientAccountUseCase
import com.example.therapyflow.domain.usecase.LoginResult
import com.example.therapyflow.domain.usecase.LoginUseCase
import com.example.therapyflow.domain.usecase.SeedLoginUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val seedLoginUsersUseCase: SeedLoginUsersUseCase,
    private val activatePatientAccountUseCase: ActivatePatientAccountUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            seedLoginUsersUseCase()
        }
    }

    fun onEmailChanged(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                errorMessage = null,
                successMessage = null,
                authenticatedUser = null
            )
        }
    }

    fun onActivationCodeChanged(code: String) {
        _uiState.update {
            it.copy(
                activationCode = code.filter(Char::isDigit).take(6),
                errorMessage = null,
                successMessage = null,
                authenticatedUser = null
            )
        }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                errorMessage = null,
                successMessage = null,
                authenticatedUser = null
            )
        }
    }

    fun onNewPasswordChanged(password: String) {
        _uiState.update {
            it.copy(
                newPassword = password,
                errorMessage = null,
                successMessage = null,
                authenticatedUser = null
            )
        }
    }

    fun onNewPasswordConfirmationChanged(password: String) {
        _uiState.update {
            it.copy(
                newPasswordConfirmation = password,
                errorMessage = null,
                successMessage = null,
                authenticatedUser = null
            )
        }
    }

    fun toggleActivationMode() {
        _uiState.update {
            it.copy(
                isActivationMode = !it.isActivationMode,
                password = "",
                activationCode = "",
                newPassword = "",
                newPasswordConfirmation = "",
                errorMessage = null,
                successMessage = null,
                authenticatedUser = null
            )
        }
    }

    fun onLoginClick() {
        val currentState = _uiState.value

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    authenticatedUser = null
                )
            }

            seedLoginUsersUseCase()

            when (val result = loginUseCase(currentState.email, currentState.password)) {
                is LoginResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Bem-vindo, ${result.user.name}.",
                            authenticatedUser = result.user
                        )
                    }
                }

                is LoginResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onActivateAccountClick() {
        val currentState = _uiState.value

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    authenticatedUser = null
                )
            }

            when (
                val result = activatePatientAccountUseCase(
                    email = currentState.email,
                    activationCode = currentState.activationCode,
                    password = currentState.newPassword,
                    passwordConfirmation = currentState.newPasswordConfirmation
                )
            ) {
                ActivatePatientAccountResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isActivationMode = false,
                            password = "",
                            activationCode = "",
                            newPassword = "",
                            newPasswordConfirmation = "",
                            isLoading = false,
                            successMessage = "Conta ativada. Entre com sua nova senha."
                        )
                    }
                }

                is ActivatePatientAccountResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        _uiState.update {
            it.copy(
                password = "",
                activationCode = "",
                newPassword = "",
                newPasswordConfirmation = "",
                errorMessage = null,
                successMessage = null,
                authenticatedUser = null
            )
        }
    }
}
