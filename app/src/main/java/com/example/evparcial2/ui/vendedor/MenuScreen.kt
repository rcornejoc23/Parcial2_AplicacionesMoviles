package com.example.evparcial2.ui.vendedor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Sell
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.evparcial2.ui.componentes.Encabezado
import com.example.evparcial2.ui.componentes.OpcionMenu

/*
 * MENÚ PRINCIPAL DEL VENDEDOR:
 * 1. REGISTRAR VENTA
 * 2. MIS VENTAS (CON BURBUJA SI HAY VENTAS OBSERVADAS)
 * 3. COMISIONES
 * 4. CERRAR SESIÓN
 */
@Composable
fun MenuScreen(
    vm: MenuViewModel,
    onRegistrarVenta: () -> Unit,
    onMisVentas: () -> Unit,
    onComisiones: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val usuario by vm.usuario.collectAsState()
    val observadas by vm.cantidadObservadas.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Encabezado(
            titulo = "Bienvenido/a, ${usuario?.nombre.orEmpty()}",
            subtitulo = "Perfil vendedor"
        )

        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            OpcionMenu("Registrar venta", Icons.Default.Sell, onRegistrarVenta)
            OpcionMenu(
                texto = "Mis ventas",
                icono = Icons.Default.Checklist,
                onClick = onMisVentas,
                contador = observadas,
                detalle = if (observadas > 0) "Tienes ventas observadas por corregir" else null
            )
            OpcionMenu("Comisiones", Icons.Default.MonetizationOn, onComisiones)
            OpcionMenu("Cerrar sesión", Icons.AutoMirrored.Filled.Logout, onCerrarSesion)
        }
    }
}
