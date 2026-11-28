package com.example.evparcial2.ui.vendedor

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evparcial2.data.local.EstadoVenta
import com.example.evparcial2.ui.comun.FotoComprobante
import com.example.evparcial2.ui.comun.aplicacion
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentaFormScreen(
    ventaId: Long?,
    onListo: () -> Unit
) {
    val app = aplicacion()
    val viewModel: VentaViewModel = viewModel(
        factory = viewModelFactory { initializer { VentaViewModel(app, ventaId) } }
    )
    val uiState by viewModel.uiState.collectAsState()
    val clientes by viewModel.clientes.collectAsState()
    val convenios by viewModel.convenios.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    // La ruta se guarda como texto para sobrevivir a la rotación mientras la cámara está abierta
    var fotoPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val ruta = fotoPendiente
        if (ok && ruta != null) viewModel.onFotoTomada(File(ruta))
        fotoPendiente = null
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let(viewModel::onImagenElegida)
    }

    // Lector QR (CameraX + ML Kit): necesita el permiso de cámara en tiempo de ejecución
    var mostrarEscaner by remember { mutableStateOf(false) }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) mostrarEscaner = true
        else viewModel.avisar("Se necesita el permiso de cámara para leer el QR")
    }
    if (mostrarEscaner) {
        Dialog(
            onDismissRequest = { mostrarEscaner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize()) {
                QrScanner(onQrCodeScanned = { texto ->
                    viewModel.onQrLeido(texto)
                    mostrarEscaner = false
                })
                Button(
                    onClick = { mostrarEscaner = false },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp)
                ) { Text("Cancelar") }
            }
        }
    }

    LaunchedEffect(uiState.terminado) { if (uiState.terminado) onListo() }
    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (ventaId == null) "Registrar venta" else "Corregir venta") },
                navigationIcon = { TextButton(onClick = onListo) { Text("Volver") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (uiState.cargando) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Si el administrador la devolvió, mostramos qué hay que corregir
            if (uiState.estado == EstadoVenta.OBSERVADA && !uiState.observacionRevisor.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Observación del administrador", style = MaterialTheme.typography.titleSmall)
                        Text(uiState.observacionRevisor!!)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (uiState.sincronizandoClientes) "Actualizando clientes y convenios…"
                    else "${clientes.size} clientes · ${convenios.size} convenios",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = viewModel::sincronizarClientes,
                    enabled = !uiState.sincronizandoClientes
                ) { Text("Actualizar") }
            }

            Selector(
                etiqueta = "Cliente",
                opciones = clientes.map { it.id to "${it.nombre} (${it.rut})" },
                seleccionado = uiState.clienteId,
                error = uiState.clienteError,
                onSeleccion = viewModel::onClienteChange
            )

            uiState.fichaCliente?.let { c ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Ficha del cliente", style = MaterialTheme.typography.titleSmall)
                        Text("RUT: ${c.rut}", style = MaterialTheme.typography.bodySmall)
                        c.email?.let { Text("Email: $it", style = MaterialTheme.typography.bodySmall) }
                        c.telefono?.let { Text("Teléfono: $it", style = MaterialTheme.typography.bodySmall) }
                        if (c.direccion != null || c.ciudad != null) {
                            Text(
                                "Dirección: " + listOfNotNull(c.direccion, c.ciudad).joinToString(", "),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        c.empresa?.let { Text("Empresa: $it", style = MaterialTheme.typography.bodySmall) }
                        Text(
                            if (c.remoteId != null) "Fuente: API REST (jsonplaceholder)" else "Fuente: datos locales",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            Selector(
                etiqueta = "Convenio / servicio",
                opciones = convenios.map { it.id to "${it.categoria} · ${it.nombre}" },
                seleccionado = uiState.convenioId,
                error = uiState.convenioError,
                onSeleccion = viewModel::onConvenioChange
            )

            OutlinedTextField(
                value = uiState.fechaOperacion,
                onValueChange = viewModel::onFechaOperacionChange,
                label = { Text("Fecha de operación (AAAA-MM-DD)") },
                isError = uiState.fechaOperacionError != null,
                supportingText = { uiState.fechaOperacionError?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.monto,
                onValueChange = viewModel::onMontoChange,
                label = { Text("Monto (CLP)") },
                prefix = { Text("$") },
                isError = uiState.montoError != null,
                supportingText = { uiState.montoError?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.codigoAutorizacion,
                onValueChange = viewModel::onCodigoAutorizacionChange,
                label = { Text("Código de autorización") },
                isError = uiState.codigoError != null,
                supportingText = { uiState.codigoError?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.observaciones,
                onValueChange = viewModel::onObservacionesChange,
                label = { Text("Observaciones (opcional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // Comprobante
            Text("Comprobante (foto de boleta / vale)", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val archivo = viewModel.nuevoArchivoComprobante()
                    fotoPendiente = archivo.absolutePath
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.archivos", archivo)
                    camara.launch(uri)
                }) { Text("Tomar foto") }
                OutlinedButton(onClick = {
                    galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Elegir de galería") }
            }
            OutlinedButton(onClick = {
                val concedido = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                if (concedido) mostrarEscaner = true else permisoCamara.launch(Manifest.permission.CAMERA)
            }) { Text("Escanear código QR") }
            uiState.contenidoQr?.let {
                Text("QR leído: $it", style = MaterialTheme.typography.bodySmall)
            }
            uiState.comprobanteError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (uiState.rutaComprobante != null) {
                FotoComprobante(
                    ruta = uiState.rutaComprobante,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) {
                OutlinedButton(
                    onClick = viewModel::guardarBorrador,
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                ) { Text("Guardar borrador") }
                Button(
                    onClick = viewModel::enviar,
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                ) { Text("Enviar venta") }
            }
        }
    }
}

/** Campo de solo lectura que abre una lista para elegir una opción. */
@Composable
private fun Selector(
    etiqueta: String,
    opciones: List<Pair<Long, String>>,
    seleccionado: Long?,
    error: String?,
    onSeleccion: (Long) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    val texto = opciones.firstOrNull { it.first == seleccionado }?.second ?: ""

    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = texto,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { Text("▾") },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        // Capa transparente que captura el toque sobre el campo
        Box(
            Modifier
                .matchParentSize()
                .clickable { abierto = true }
        )
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { (id, nombre) ->
                DropdownMenuItem(
                    text = { Text(nombre) },
                    onClick = {
                        onSeleccion(id)
                        abierto = false
                    }
                )
            }
        }
    }
}
