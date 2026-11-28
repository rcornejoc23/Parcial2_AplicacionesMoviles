package com.example.evparcial2.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.evparcial2.metodosAux.fechaHora
import com.example.evparcial2.metodosAux.pesos
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.model.historial.HistorialItem
import com.example.evparcial2.model.venta.VentaResumen
import com.example.evparcial2.ui.componentes.Encabezado
import com.example.evparcial2.ui.componentes.EstadoChip
import com.example.evparcial2.ui.componentes.FotoComprobante
import com.example.evparcial2.ui.componentes.SnackbarConIcono

@Composable
fun DetalleVentaScreen(
    vm: DetalleVentaViewModel,
    onEditar: (Long) -> Unit,
    onVolver: () -> Unit
) {
    val usuario by vm.usuario.collectAsState()
    val venta by vm.venta.collectAsState()
    val historial by vm.historial.collectAsState()
    val revision by vm.revision.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(revision.mensaje) {
        revision.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    Scaffold(
        topBar = { Encabezado(titulo = "Venta #${vm.ventaId}", subtitulo = "Detalle e historial", onVolver = onVolver) },
        snackbarHost = { SnackbarConIcono(snackbar) }
    ) { padding ->
        val v = venta
        val u = usuario
        if (v == null || u == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        val estado = EstadoVenta.desde(v.estado)

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DatosVenta(v)

            Seccion("Comprobante") {
                FotoComprobante(v.rutaComprobante, Modifier.fillMaxWidth().heightIn(max = 320.dp))
            }

            // SEGÚN EL PERFIL Y EL ESTADO SE MUESTRA EL PANEL QUE CORRESPONDE
            when {
                u.esAdministrador && estado == EstadoVenta.EN_REVISION ->
                    PanelValidacion(revision, vm::validarCodigo, vm::onComentarioChange, vm::resolver)

                !u.esAdministrador && estado.editablePorVendedor ->
                    Button(onClick = { onEditar(v.id) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (estado == EstadoVenta.OBSERVADA) "Corregir y reenviar" else "Completar y enviar")
                    }
            }

            Historial(historial)
        }
    }
}

// TARJETA CON TÍTULO, USADA PARA AGRUPAR CADA BLOQUE DEL DETALLE
@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            contenido()
        }
    }
}

@Composable
private fun DatosVenta(v: VentaResumen) {
    Seccion("Datos de la venta") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                pesos(v.monto),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            EstadoChip(v.estado)
        }
        Fila("Cliente", "${v.clienteNombre} (${v.clienteRut})")
        Fila("Convenio", v.convenioNombre)
        Fila("Vendedor", v.vendedorNombre)
        Fila("Fecha operación", v.fechaOperacion)
        Fila("Código autorización", v.codigoAutorizacion.ifBlank { "—" })
        v.contenidoQr?.let { Fila("QR de respaldo", it) }
        if (v.observacionVendedor.isNotBlank()) Fila("Obs. vendedor", v.observacionVendedor)
        v.observacionRevisor?.let { Fila("Obs. administrador", it) }
        Fila("Última actualización", fechaHora(v.actualizadaEn))
    }
}

@Composable
private fun Fila(etiqueta: String, valor: String) {
    Row {
        Text("$etiqueta: ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
        Text(valor, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PanelValidacion(
    revision: RevisionUiState,
    onValidarCodigo: () -> Unit,
    onComentario: (String) -> Unit,
    onResolver: (EstadoVenta) -> Unit
) {
    Seccion("Validar operación") {
        OutlinedButton(onClick = onValidarCodigo) {
            Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Validar código de autorización")
        }
        revision.codigoDetalle?.let {
            Text(
                (if (revision.codigoOk == true) "✔ " else "✖ ") + it,
                color = if (revision.codigoOk == true) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
            )
        }

        OutlinedTextField(
            value = revision.comentario,
            onValueChange = onComentario,
            label = { Text("Observaciones (obligatorio para observar o rechazar)") },
            isError = revision.comentarioError != null,
            supportingText = { revision.comentarioError?.let { Text(it) } },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        // LAS TRES DECISIONES POSIBLES DEL ADMINISTRADOR
        BotonDecision("Aprobar", Icons.Default.CheckCircle, !revision.procesando) { onResolver(EstadoVenta.VALIDADA) }
        BotonDecision("Observar", Icons.Default.ReportProblem, !revision.procesando, contorno = true) {
            onResolver(EstadoVenta.OBSERVADA)
        }
        BotonDecision("Rechazar", Icons.Default.Cancel, !revision.procesando, peligro = true) {
            onResolver(EstadoVenta.RECHAZADA)
        }
    }
}

@Composable
private fun BotonDecision(
    texto: String,
    icono: ImageVector,
    habilitado: Boolean,
    contorno: Boolean = false,
    peligro: Boolean = false,
    onClick: () -> Unit
) {
    val contenido: @Composable () -> Unit = {
        Icon(icono, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(texto)
    }
    if (contorno) {
        OutlinedButton(onClick = onClick, enabled = habilitado, modifier = Modifier.fillMaxWidth()) { contenido() }
    } else {
        Button(
            onClick = onClick,
            enabled = habilitado,
            colors = if (peligro) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            else ButtonDefaults.buttonColors(),
            modifier = Modifier.fillMaxWidth()
        ) { contenido() }
    }
}

@Composable
private fun Historial(items: List<HistorialItem>) {
    Seccion("Historial de cambios") {
        items.forEachIndexed { i, h ->
            if (i > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp), thickness = 0.5.dp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    buildString {
                        h.estadoAnterior?.let { append(EstadoVenta.desde(it).etiqueta).append(" → ") }
                        append(EstadoVenta.desde(h.estadoNuevo).etiqueta)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text("${h.usuarioNombre} · ${fechaHora(h.fecha)}", style = MaterialTheme.typography.bodySmall)
            h.comentario?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
