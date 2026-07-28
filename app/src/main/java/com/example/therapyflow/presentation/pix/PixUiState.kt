package com.example.therapyflow.presentation.pix

data class PixUiState(
    val pixKey: String = "",
    val defaultAmount: String = "",
    val copyPaste: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)
