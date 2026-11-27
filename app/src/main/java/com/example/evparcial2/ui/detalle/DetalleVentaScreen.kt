package com.example.evparcial2.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evparcial2.EvParcialApp
import com.example.evparcial2.data.local.EstadoVenta
import com.example.evparcial2.data.local.HistorialItem
import com.example.evparcial2.data.local.Roles
import com.example.evparcial2.data.local.VentaResumen
import com.example.evparcial2.ui.comun.EstadoChip
import com.example.evparcial2.ui.comun.FotoComprobante
import com.example.evparcial2.ui.comun.aplicacion
import com.example.evparcial2.ui.comun.fechaHora
import com.example.evparcial2.ui.comun.pesos
import com.example.evparcial2.ui.vendedor.VentaViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RevisionUiState(
    val comentario: String = "",
    val comentarioError: String? = null,
    /** Resultado de "Validar código": null = aún no se revisa. */
    val codigoOk: Boolean? = null,
    val codigoDetalle: String? = null,
    val procesando: Boolean = false,
    val mensaje: String? = null
)

class DetalleVentaViewModel(private val app: EvParcialApp, private val ventaId: Long) : ViewModel() {
    private val repo = app.repositorio
    val usuario = app.usuarioActual.value
    val esDigitador = usuario?.rol == Roles.DIGITADOR

    val venta = repo.resumen(ventaId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val historial = repo.historial(ventaId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _revision = MutableStateFlow(RevisionUiState())
    val revision = _revision.asStateFlow()

    fun onComentario(texto: String) = _revision.update { it.copy(comentario = texto, comentarioError = null) }
    fun mensajeMostrado() = _revision.update { it.copy(mensaje = null) }

    /** Revisa formato del código y que no se repita en otra venta. */
    fun validarCodigo() {
        val codigo = venta.value?.codigoAutorizacion ?: return
        viewModelScope.launch {
            val (ok, detalle) = when {
                !VentaViewModel.CODIGO_VALIDO.matches(codigo) -> false to "Formato inválido (6 a 10 letras o números)"
                repo.codigoRepetido(codigo, ventaId) -> false to "El código ya existe en otra venta"
                else -> true to "Código con formato correcto y sin duplicados"
            }
            _revision.update { it.copy(codigoOk = ok, codigoDetalle = detalle) }
        }
    }

    fun resolver(decision: EstadoVenta) {
        val revisor = usuario ?: return
        val comentario = _revision.value.comentario
        if (decision != EstadoVenta.VALIDADA && comentario.isBlank()) {
            _revision.update { it.copy(comentarioError = "Escribe el motivo para ${decision.etiqueta.lowercase()}") }
            return
        }
        _revision.update { it.copy(procesando = true) }
        viewModelScope.launch {
            runCatching { repo.resolver(ventaId, revisor, decision, comentario) }
                .onSuccess { _revision.value = RevisionUiState(mensaje = "Venta marcada como ${decision.etiqueta}") }
                .onFailure { e -> _revision.update { it.copy(procesando = false, mensaje = e.message) } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleVentaScreen(
    ventaId: Long,
    onEditar: (Long) -> Unit,
    onVolver: () -> Unit
) {
    val app = aplicacion()
    val vm: DetalleVentaViewModel = viewModel(
        factory = viewModelFactory { initializer { DetalleVentaViewModel(app, ventaId) } }
    )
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
        topBar = {
            TopAppBar(
                title = { Text("Venta #$ventaId") },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val v = venta
        if (v == null) {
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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DatosVenta(v)

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Comprobante", style = MaterialTheme.typography.titleSmall)
                    FotoComprobante(v.rutaComprobante, Modifier.fillMaxWidth().heightIn(max = 320.dp))
                }
            }

            when {
                vm.esDigitador && estado == EstadoVenta.EN_REVISION ->
                    PanelValidacion(revision, vm::validarCodigo, vm::onComentario, vm::resolver)

                !vm.esDigitador && estado.editablePorVendedor ->
                    Button(onClick = { onEditar(v.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (estado == EstadoVenta.OBSERVADA) "Corregir y reenviar" else "Completar y enviar")
                    }
            }

            Historial(historial)
        }
    }
}

@Composable
private fun DatosVenta(v: VentaResumen) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(pesos(v.monto), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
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
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Validar operación", style = MaterialTheme.typography.titleMedium)

            OutlinedButton(onClick = onValidarCodigo) { Text("Validar código de autorización") }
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onResolver(EstadoVenta.VALIDADA) },
                    enabled = !revision.procesando,
                    modifier = Modifier.weight(1f)
                ) { Text("Aprobar") }
                OutlinedButton(
                    onClick = { onResolver(EstadoVenta.OBSERVADA) },
                    enabled = !revision.procesando,
                    modifier = Modifier.weight(1f)
                ) { Text("Observar") }
                Button(
                    onClick = { onResolver(EstadoVenta.RECHAZADA) },
                    enabled = !revision.procesando,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) { Text("Rechazar") }
            }
        }
    }
}

@Composable
private fun Historial(items: List<HistorialItem>) {
    Column(Modifier.padding(bottom = 24.dp)) {
        Text("Historial de cambios", style = MaterialTheme.typography.titleMedium)
        items.forEach { h ->
            HorizontalDivider(Modifier.padding(vertical = 6.dp))
            Text(
                buildString {
                    h.estadoAnterior?.let { append(EstadoVenta.desde(it).etiqueta).append(" → ") }
                    append(EstadoVenta.desde(h.estadoNuevo).etiqueta)
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Text("${h.usuarioNombre} · ${fechaHora(h.fecha)}", style = MaterialTheme.typography.bodySmall)
            h.comentario?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
