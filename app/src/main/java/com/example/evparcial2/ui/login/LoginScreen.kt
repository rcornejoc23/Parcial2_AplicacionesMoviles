package com.example.evparcial2.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.evparcial2.model.usuario.UsuarioEntity
import com.example.evparcial2.ui.componentes.Encabezado
import com.example.evparcial2.ui.componentes.SnackbarConIcono
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    vm: LoginViewModel,
    onIngreso: (UsuarioEntity) -> Unit
) {
    val estado by vm.estado.collectAsState()
    var mostrarClave by remember { mutableStateOf(false) }

    // ESTADOS PARA CONTROLAR EL SNACKBAR FLOTANTE CON CORRUTINAS
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            Encabezado(titulo = "Inicio de sesión", subtitulo = "Registro y validación de ventas")

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // CAMPO DE USUARIO
                OutlinedTextField(
                    value = estado.usuario,
                    onValueChange = vm::onUsuarioChange,
                    label = { Text("Usuario") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    isError = estado.errors.usuario != null,
                    supportingText = { estado.errors.usuario?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                // CAMPO DE CONTRASEÑA CON BOTÓN PARA MOSTRARLA U OCULTARLA
                OutlinedTextField(
                    value = estado.clave,
                    onValueChange = vm::onClaveChange,
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { mostrarClave = !mostrarClave }) {
                            Icon(
                                if (mostrarClave) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (mostrarClave) "Ocultar contraseña" else "Ver contraseña"
                            )
                        }
                    },
                    visualTransformation = if (mostrarClave) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = estado.errors.clave != null,
                    supportingText = { estado.errors.clave?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                // BOTÓN DE INICIO DE SESIÓN: EL ROL SE OBTIENE DE LA BASE DE DATOS
                Button(
                    onClick = {
                        vm.autenticar(
                            onExito = onIngreso,
                            onError = { mensaje -> scope.launch { snackbarHostState.showSnackbar(mensaje) } }
                        )
                    },
                    enabled = !estado.isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (estado.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Ingresar")
                    }
                }
            }
        }

        // SNACKBAR FLOTANTE PARA LOS ERRORES DE AUTENTICACIÓN
        SnackbarConIcono(
            hostState = snackbarHostState,
            esError = true,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
