package com.example.evparcial2.ui.vendedor.lista

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.evparcial2.ui.componentes.Encabezado
import com.example.evparcial2.ui.componentes.ListaVacia
import com.example.evparcial2.ui.componentes.VentaItemCard

// LISTA DE VENTAS DEL VENDEDOR CON EL ESTADO DE CADA UNA
@Composable
fun ListaVentasScreen(
    vm: VentaListViewModel,
    onNuevaVenta: () -> Unit,
    onAbrirVenta: (Long) -> Unit,
    onVolver: () -> Unit
) {
    val ventas by vm.ventas.collectAsState()

    Scaffold(
        topBar = { Encabezado(titulo = "Mis ventas", subtitulo = "Toca una venta para ver su detalle", onVolver = onVolver) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevaVenta,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva venta") }
            )
        }
    ) { padding ->
        val lista = ventas
        when {
            lista == null -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            lista.isEmpty() -> ListaVacia("Aún no registras ventas", Modifier.padding(padding))
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(lista, key = { it.id }) { venta ->
                    VentaItemCard(venta, mostrarVendedor = false, onVerDetalleClick = { onAbrirVenta(venta.id) })
                }
            }
        }
    }
}
