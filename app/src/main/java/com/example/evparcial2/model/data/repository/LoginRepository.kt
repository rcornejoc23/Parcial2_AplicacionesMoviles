package com.example.evparcial2.model.data.repository

import com.example.evparcial2.model.usuario.UsuarioDao
import com.example.evparcial2.model.usuario.UsuarioEntity
import com.example.evparcial2.ui.login.LoginResult
import kotlinx.coroutines.flow.Flow

class LoginRepository(
    private val usuarioDao: UsuarioDao
) {
    // FUNCIÓN PARA AUTENTICAR AL USUARIO. EL ROL SE TOMA DE LA BASE, NO SE ELIGE EN PANTALLA
    suspend fun autenticarUsuario(usuario: String, claveIngresada: String): LoginResult {

        // SE BUSCA EL USUARIO EN LA BD
        val encontrado = usuarioDao.buscarPorUsuario(usuario.trim())
            ?: return LoginResult.UsuarioNoEncontrado

        // SE VERIFICA LA CONTRASEÑA
        if (encontrado.clave != claveIngresada) {
            return LoginResult.CredencialesInvalidas
        }

        // SI SE SUPERARON TODAS LAS VALIDACIONES SE RETORNA EL ESTADO DE ÉXITO
        return LoginResult.Exito(encontrado)
    }

    // USUARIO QUE INICIÓ SESIÓN (LAS PANTALLAS LO RECIBEN POR SU ID EN LA RUTA)
    fun observarUsuario(id: Long): Flow<UsuarioEntity?> = usuarioDao.observarPorId(id)
}
