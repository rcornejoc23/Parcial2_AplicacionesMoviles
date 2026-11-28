package com.example.evparcial2.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.evparcial2.metodosAux.pesos
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.model.venta.VentaResumen

/*
 * TARJETA DE UNA VENTA EN LAS LISTAS DEL VENDEDOR Y DEL ADMINISTRADOR.
 * - mostrarVendedor: EL ADMINISTRADOR VE QUIÉN REGISTRÓ LA VENTA
 * - mostrarEditable: EL VENDEDOR VE SI TODAVÍA PUEDE MODIFICARLA
 */
@Composable
fun VentaItemCard(
    venta: VentaResumen,
    mostrarVendedor: Boolean,
    onVerDetalleClick: () -> Unit,
    mostrarEditable: Boolean = !mostrarVendedor
) {
    Card(
        onClick = onVerDetalleClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "#${venta.id} · ${venta.clienteNombre}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                EstadoChip(venta.estado)
            }
            Text(venta.convenioNombre, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Cód. ${venta.codigoAutorizacion.ifBlank { "—" }} · ${venta.fechaOperacion}",
                style = MaterialTheme.typography.bodySmall
            )
            if (mostrarVendedor) {
                Text("Vendedor: ${venta.vendedorNombre}", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                pesos(venta.monto),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mostrarEditable) {
                    val editable = EstadoVenta.desde(venta.estado).editablePorVendedor
                    Icon(
                        if (editable) Icons.Default.Edit else Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (editable) "Modificable" else "No modificable",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(onClick = onVerDetalleClick) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ver detalle")
                }
            }
        }
    }
}
