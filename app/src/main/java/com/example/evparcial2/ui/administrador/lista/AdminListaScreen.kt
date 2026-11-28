package com.example.evparcial2.ui.administrador.lista

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.ui.componentes.Encabezado
import com.example.evparcial2.ui.componentes.ListaVacia
import com.example.evparcial2.ui.componentes.VentaItemCard

// LISTA DE VENTAS RECIBIDAS POR EL ADMINISTRADOR, CON FILTRO Y BÚSQUEDA
@Composable
fun AdminListaScreen(
    vm: AdminListaViewModel,
    onAbrirVenta: (Long) -> Unit,
    onVolver: () -> Unit
) {
    val ventas by vm.ventas.collectAsState()
    val busqueda by vm.busqueda.collectAsState()
    val filtro by vm.filtro.collectAsState()

    Scaffold(
        topBar = { Encabezado(titulo = "Ventas recibidas", subtitulo = "Revisa y valida cada operación", onVolver = onVolver) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {

            // BUSCADOR
            OutlinedTextField(
                value = busqueda,
                onValueChange = vm::onBusquedaChange,
                label = { Text("Buscar por cliente, RUT, vendedor, código…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (busqueda.isNotEmpty()) {
                        IconButton(onClick = { vm.onBusquedaChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            // FILTRO POR ESTADO (LOS BORRADORES NO LE LLEGAN AL ADMINISTRADOR)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp)
            ) {
                FilterChip(selected = filtro == null, onClick = { vm.onFiltroChange(null) }, label = { Text("Todas") })
                EstadoVenta.entries.filter { it != EstadoVenta.BORRADOR }.forEach { estado ->
                    FilterChip(
                        selected = filtro == estado,
                        onClick = { vm.onFiltroChange(estado) },
                        label = { Text(estado.etiqueta) }
                    )
                }
            }

            val lista = ventas
            when {
                lista == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                lista.isEmpty() -> ListaVacia("No hay ventas con ese filtro")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(lista, key = { it.id }) { venta ->
                        VentaItemCard(venta, mostrarVendedor = true, onVerDetalleClick = { onAbrirVenta(venta.id) })
                    }
                }
            }
        }
    }
}
