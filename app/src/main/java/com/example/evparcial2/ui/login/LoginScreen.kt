package com.example.evparcial2.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evparcial2.data.local.UsuarioEntity
import com.example.evparcial2.ui.comun.aplicacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val error: String? = null,
    val cargando: Boolean = false,
    val ingresado: UsuarioEntity? = null
)

/**
 * Recibe funciones en vez de la app completa para poder probarlo con datos falsos
 * en los tests unitarios (sin Room ni Android).
 */
class LoginViewModel(
    private val autenticar: suspend (usuario: String, clave: String) -> UsuarioEntity?,
    private val iniciarSesion: (UsuarioEntity) -> Unit
) : ViewModel() {
    private val _estado = MutableStateFlow(LoginUiState())
    val estado = _estado.asStateFlow()

    fun onUsuario(valor: String) = _estado.update { it.copy(usuario = valor, error = null) }
    fun onClave(valor: String) = _estado.update { it.copy(clave = valor, error = null) }

    fun ingresar() {
        val actual = _estado.value
        if (actual.usuario.isBlank() || actual.clave.isBlank()) {
            _estado.update { it.copy(error = "Ingresa usuario y contraseña") }
            return
        }
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val usuario = autenticar(actual.usuario, actual.clave)
            if (usuario == null) {
                _estado.update { it.copy(cargando = false, error = "Usuario o contraseña incorrectos") }
            } else {
                iniciarSesion(usuario)
                _estado.update { LoginUiState(ingresado = usuario) }
            }
        }
    }

    fun navegacionHecha() = _estado.update { it.copy(ingresado = null) }
}

@Composable
private fun loginViewModel(): LoginViewModel {
    val app = aplicacion()
    return viewModel(factory = viewModelFactory {
        initializer { LoginViewModel(app.repositorio::login, app::iniciarSesion) }
    })
}

@Composable
fun LoginScreen(
    onIngreso: (UsuarioEntity) -> Unit,
    vm: LoginViewModel = loginViewModel()
) {
    val estado by vm.estado.collectAsState()

    LaunchedEffect(estado.ingresado) {
        estado.ingresado?.let {
            onIngreso(it)
            vm.navegacionHecha()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Registro y validación de ventas", style = MaterialTheme.typography.headlineSmall)
        Text("Inicia sesión con tu perfil", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = estado.usuario,
            onValueChange = vm::onUsuario,
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = estado.clave,
            onValueChange = vm::onClave,
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = estado.error != null,
            supportingText = { estado.error?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = vm::ingresar,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.cargando) CircularProgressIndicator(Modifier.height(20.dp)) else Text("Ingresar")
        }
    }
}
