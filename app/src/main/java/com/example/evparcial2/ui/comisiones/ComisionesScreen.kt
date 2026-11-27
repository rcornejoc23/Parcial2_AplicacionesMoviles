package com.example.evparcial2.ui.comisiones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evparcial2.EvParcialApp
import com.example.evparcial2.data.local.Roles
import com.example.evparcial2.ui.comun.aplicacion
import com.example.evparcial2.ui.comun.pesos
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ComisionesViewModel(app: EvParcialApp) : ViewModel() {
    private val usuario = app.usuarioActual.value

    /** El vendedor ve solo lo suyo; el administrador ve el resumen de todos. */
    val filas = app.repositorio.comisionesPorVendedor
        .map { lista -> if (usuario?.rol == Roles.DIGITADOR) lista else lista.filter { it.vendedorId == usuario?.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComisionesScreen(onVolver: () -> Unit) {
    val app = aplicacion()
    val vm: ComisionesViewModel = viewModel(factory = viewModelFactory { initializer { ComisionesViewModel(app) } })
    val filas by vm.filas.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comisiones (simulación)") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(padding)
        ) {
            item {
                Text(
                    "Se calcula solo sobre ventas validadas, según el porcentaje de cada convenio.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (filas.isEmpty()) {
                item { Text("Todavía no hay ventas validadas.") }
            }
            items(filas, key = { it.vendedorId }) { f ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(f.vendedorNombre, style = MaterialTheme.typography.titleMedium)
                        Text("Ventas validadas: ${f.cantidadVentas}")
                        Text("Total vendido: ${pesos(f.totalVendido)}")
                        Text("Comisión: ${pesos(f.totalComision)}", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            if (filas.size > 1) {
                item {
                    Text(
                        "Total comisiones: ${pesos(filas.sumOf { it.totalComision })}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
