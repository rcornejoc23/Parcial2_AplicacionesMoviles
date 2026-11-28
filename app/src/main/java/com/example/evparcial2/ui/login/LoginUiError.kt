package com.example.evparcial2.ui.login

// ERRORES DE VALIDACIÓN DE CADA CAMPO DEL LOGIN (NULL = SIN ERROR)
data class LoginUiError(
    val usuario: String? = null,
    val clave: String? = null
)
