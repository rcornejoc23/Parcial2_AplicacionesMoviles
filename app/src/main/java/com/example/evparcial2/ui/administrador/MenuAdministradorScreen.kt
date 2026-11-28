package com.example.evparcial2.ui.administrador

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.evparcial2.ui.componentes.Encabezado
import com.example.evparcial2.ui.componentes.OpcionMenu

/*
 * MENÚ PRINCIPAL DEL ADMINISTRADOR:
 * 1. VENTAS RECIBIDAS (CON BURBUJA DE PENDIENTES)
 * 2. COMISIONES DE TODOS LOS VENDEDORES
 * 3. CERRAR SESIÓN
 */
@Composable
fun MenuAdministradorScreen(
    vm: MenuAdministradorViewModel,
    onVentasRecibidas: () -> Unit,
    onComisiones: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val usuario by vm.usuario.collectAsState()
    val pendientes by vm.cantidadPendientes.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Encabezado(
            titulo = "Bienvenido/a, ${usuario?.nombre.orEmpty()}",
            subtitulo = "Perfil administrador"
        )

        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            OpcionMenu(
                texto = "Ventas recibidas",
                icono = Icons.AutoMirrored.Filled.FactCheck,
                onClick = onVentasRecibidas,
                contador = pendientes,
                detalle = if (pendientes > 0) "Ventas esperando tu revisión" else null
            )
            OpcionMenu("Comisiones", Icons.Default.MonetizationOn, onComisiones)
            OpcionMenu("Cerrar sesión", Icons.AutoMirrored.Filled.Logout, onCerrarSesion)
        }
    }
}
