package com.example.evparcial2.ui.comisiones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.evparcial2.metodosAux.pesos
import com.example.evparcial2.model.comision.ComisionPorVendedor
import com.example.evparcial2.ui.componentes.Encabezado

// RESUMEN DE COMISIONES SIMULADAS POR VENDEDOR
@Composable
fun ComisionScreen(
    vm: ComisionViewModel,
    onVolver: () -> Unit
) {
    val filas by vm.filas.collectAsState()

    Scaffold(
        topBar = { Encabezado(titulo = "Comisiones", subtitulo = "Simulación sobre ventas validadas", onVolver = onVolver) }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding)
        ) {
            item {
                Text(
                    "Se calcula solo sobre ventas validadas, según el porcentaje de cada convenio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            if (filas.isEmpty()) {
                item { Text("Todavía no hay ventas validadas.") }
            }
            items(filas, key = { it.vendedorId }) { fila -> TarjetaComision(fila) }
            if (filas.size > 1) {
                item {
                    Text(
                        "Total comisiones: ${pesos(filas.sumOf { it.totalComision })}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaComision(fila: ComisionPorVendedor) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp).padding(end = 4.dp)
                )
                Text(fila.vendedorNombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text("Ventas validadas: ${fila.cantidadVentas}")
            Text("Total vendido: ${pesos(fila.totalVendido)}")
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp)
            Text(
                "Comisión: ${pesos(fila.totalComision)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
