package com.example.evparcial2.ui.vendedor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evparcial2.EvParcialApp
import com.example.evparcial2.data.local.VentaResumen
import com.example.evparcial2.ui.comun.TarjetaVenta
import com.example.evparcial2.ui.comun.aplicacion
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class ListaVentasViewModel(app: EvParcialApp) : ViewModel() {
    val nombre = app.usuarioActual.value?.nombre.orEmpty()

    val ventas: StateFlow<List<VentaResumen>?> = app.usuarioActual
        .flatMapLatest { u -> if (u == null) flowOf(emptyList()) else app.repositorio.ventasDe(u.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

/** Inicio del vendedor: sus ventas con el estado de cada una. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaVentasScreen(
    onNuevaVenta: () -> Unit,
    onAbrirVenta: (Long) -> Unit,
    onComisiones: () -> Unit,
    onSalir: () -> Unit
) {
    val app = aplicacion()
    val vm: ListaVentasViewModel = viewModel(factory = viewModelFactory { initializer { ListaVentasViewModel(app) } })
    val ventas by vm.ventas.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mis ventas")
                        Text(vm.nombre, style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    TextButton(onClick = onComisiones) { Text("Comisiones") }
                    TextButton(onClick = onSalir) { Text("Salir") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onNuevaVenta) { Text("+ Nueva venta") }
        }
    ) { padding ->
        val lista = ventas
        when {
            lista == null -> Unit
            lista.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Aún no registras ventas")
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(lista, key = { it.id }) { venta ->
                    TarjetaVenta(venta, mostrarVendedor = false, onClick = { onAbrirVenta(venta.id) })
                }
            }
        }
    }
}
