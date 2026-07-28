package com.example.therapyflow.presentation.login

import com.example.therapyflow.domain.model.User

data class LoginUiState(
    val isActivationMode: Boolean = false,
    val email: String = "",
    val password: String = "",
    val activationCode: String = "",
    val newPassword: String = "",
    val newPasswordConfirmation: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val authenticatedUser: User? = null
)
