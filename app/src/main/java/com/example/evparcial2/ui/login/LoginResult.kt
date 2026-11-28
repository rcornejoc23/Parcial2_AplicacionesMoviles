package com.example.evparcial2.ui.login

import com.example.evparcial2.model.usuario.UsuarioEntity

// SEALED CLASS PARA CONTROLAR LOS RESULTADOS POSIBLES DEL LOGIN
sealed class LoginResult {
    data class Exito(val usuario: UsuarioEntity) : LoginResult()
    object CredencialesInvalidas : LoginResult()
    object UsuarioNoEncontrado : LoginResult()
}
