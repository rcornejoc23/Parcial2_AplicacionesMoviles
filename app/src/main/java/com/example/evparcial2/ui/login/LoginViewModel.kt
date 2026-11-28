package com.example.evparcial2.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.evparcial2.model.data.local.AppDatabase
import com.example.evparcial2.model.data.repository.LoginRepository
import com.example.evparcial2.model.usuario.UsuarioEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
 * EL CONSTRUCTOR INTERNO RECIBE EL REPOSITORIO PARA PODER PROBARLO CON DATOS FALSOS.
 * LA APP USA EL CONSTRUCTOR SECUNDARIO, QUE ARMA EL REPOSITORIO CON ROOM.
 */
class LoginViewModel internal constructor(
    app: Application,
    private val repo: LoginRepository
) : AndroidViewModel(app) {

    constructor(app: Application) : this(
        app = app,
        repo = LoginRepository(AppDatabase.getDatabase(app).usuarioDao())
    )

    // ESTADO INTERNO MUTABLE
    private val _estado = MutableStateFlow(LoginUiState())

    // ESTADO EXPUESTO PARA LA UI
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    // FUNCIONES DE MONITOREO DE CAMBIOS EN LOS CAMPOS DEL LOGIN

    fun onUsuarioChange(valor: String) {
        _estado.update { it.copy(usuario = valor, errors = it.errors.copy(usuario = null)) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errors = it.errors.copy(clave = null)) }
    }

    // VALIDACIÓN LOCAL DEL FORMULARIO
    private fun validarForm(): Boolean {
        val actual = _estado.value
        val errores = LoginUiError(
            usuario = if (actual.usuario.isBlank()) "Campo obligatorio" else null,
            clave = if (actual.clave.isBlank()) "Campo obligatorio" else null
        )
        _estado.update { it.copy(errors = errores) }
        return errores.usuario == null && errores.clave == null
    }

    // LOGIN: VALIDA LOS CAMPOS Y LUEGO CONSULTA AL REPOSITORIO
    fun autenticar(onExito: (UsuarioEntity) -> Unit, onError: (String) -> Unit) {

        if (!validarForm()) return

        viewModelScope.launch {
            _estado.update { it.copy(isLoading = true) }

            val actual = _estado.value
            val resultado = repo.autenticarUsuario(actual.usuario, actual.clave)

            _estado.update { it.copy(isLoading = false) }

            // SE EVALÚA EL RESULTADO DE LA AUTENTICACIÓN
            when (resultado) {
                is LoginResult.Exito -> {
                    _estado.value = LoginUiState()
                    onExito(resultado.usuario)
                }
                is LoginResult.CredencialesInvalidas -> onError("Contraseña incorrecta")
                is LoginResult.UsuarioNoEncontrado -> onError("El usuario no existe")
            }
        }
    }
}
