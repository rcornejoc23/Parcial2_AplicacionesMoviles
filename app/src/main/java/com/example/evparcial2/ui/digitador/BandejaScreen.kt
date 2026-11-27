package com.example.evparcial2.ui.digitador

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.evparcial2.data.local.EstadoVenta
import com.example.evparcial2.data.local.VentaResumen
import com.example.evparcial2.ui.comun.TarjetaVenta
import com.example.evparcial2.ui.comun.aplicacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Recibe el flujo de ventas directamente para poder probar el filtro sin Room. */
class BandejaViewModel(
    val nombre: String,
    ventasRecibidas: Flow<List<VentaResumen>>
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    val busqueda = _busqueda.asStateFlow()

    /** Por defecto se muestran las pendientes, que es lo que el encargado debe revisar. */
    private val _filtro = MutableStateFlow<EstadoVenta?>(EstadoVenta.EN_REVISION)
    val filtro = _filtro.asStateFlow()

    val ventas: StateFlow<List<VentaResumen>?> =
        combine(ventasRecibidas, _busqueda, _filtro) { todas, texto, estado ->
            val q = texto.trim().lowercase()
            todas.filter { v ->
                (estado == null || v.estado == estado.codigo) &&
                    (q.isEmpty() || listOf(
                        v.clienteNombre, v.clienteRut, v.convenioNombre,
                        v.vendedorNombre, v.codigoAutorizacion, "#${v.id}"
                    ).any { it.lowercase().contains(q) })
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onBusqueda(texto: String) { _busqueda.value = texto }
    fun onFiltro(estado: EstadoVenta?) { _filtro.value = estado }
}

/** Lista de ventas recibidas por el encargado de digitación, con filtro y búsqueda. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BandejaScreen(
    onAbrirVenta: (Long) -> Unit,
    onComisiones: () -> Unit,
    onSalir: () -> Unit
) {
    val app = aplicacion()
    val vm: BandejaViewModel = viewModel(factory = viewModelFactory { initializer {
        BandejaViewModel(app.usuarioActual.value?.nombre.orEmpty(), app.repositorio.ventasRecibidas)
    } })
    val ventas by vm.ventas.collectAsState()
    val busqueda by vm.busqueda.collectAsState()
    val filtro by vm.filtro.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Ventas recibidas")
                        Text(vm.nombre, style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    TextButton(onClick = onComisiones) { Text("Comisiones") }
                    TextButton(onClick = onSalir) { Text("Salir") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = vm::onBusqueda,
                label = { Text("Buscar por cliente, RUT, vendedor, código…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp)
            ) {
                FilterChip(selected = filtro == null, onClick = { vm.onFiltro(null) }, label = { Text("Todas") })
                EstadoVenta.entries.filter { it != EstadoVenta.BORRADOR }.forEach { estado ->
                    FilterChip(
                        selected = filtro == estado,
                        onClick = { vm.onFiltro(estado) },
                        label = { Text(estado.etiqueta) }
                    )
                }
            }

            val lista = ventas
            when {
                lista == null -> Unit
                lista.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay ventas con ese filtro")
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(lista, key = { it.id }) { venta ->
                        TarjetaVenta(venta, mostrarVendedor = true, onClick = { onAbrirVenta(venta.id) })
                    }
                }
            }
        }
    }
}
