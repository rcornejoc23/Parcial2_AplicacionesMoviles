package com.example.evparcial2.ui.login

// ESTADO DE LOS CAMPOS DEL LOGIN
data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val isLoading: Boolean = false,
    val errors: LoginUiError = LoginUiError()
)
