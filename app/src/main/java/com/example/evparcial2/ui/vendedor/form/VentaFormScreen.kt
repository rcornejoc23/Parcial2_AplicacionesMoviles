package com.example.evparcial2.ui.vendedor.form

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.evparcial2.model.cliente.ClienteEntity
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.ui.camera.QrScanner
import com.example.evparcial2.ui.componentes.Encabezado
import com.example.evparcial2.ui.componentes.FotoComprobante
import com.example.evparcial2.ui.componentes.SnackbarConIcono
import com.example.evparcial2.utils.CameraPermissionHelper
import java.io.File

@Composable
fun VentaFormScreen(
    vm: VentaFormViewModel,
    onListo: () -> Unit
) {
    val uiState by vm.uiState.collectAsState()
    val clientes by vm.clientes.collectAsState()
    val convenios by vm.convenios.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    // CÁMARA: LA RUTA SE GUARDA COMO TEXTO PARA SOBREVIVIR A LA ROTACIÓN MIENTRAS ESTÁ ABIERTA
    var fotoPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val ruta = fotoPendiente
        if (ok && ruta != null) vm.onFotoTomada(File(ruta))
        fotoPendiente = null
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let(vm::onImagenElegida)
    }

    // LECTOR QR (CAMERAX + ML KIT): NECESITA EL PERMISO DE CÁMARA EN TIEMPO DE EJECUCIÓN
    var mostrarEscaner by remember { mutableStateOf(false) }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) mostrarEscaner = true
        else vm.avisar("Se necesita el permiso de cámara para leer el QR")
    }
    if (mostrarEscaner) {
        Dialog(
            onDismissRequest = { mostrarEscaner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize()) {
                QrScanner(onQrCodeScanned = { texto ->
                    vm.onQrLeido(texto)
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
            vm.mensajeMostrado()
        }
    }

    Scaffold(
        topBar = {
            Encabezado(
                titulo = if (vm.ventaId == null) "Registrar venta" else "Corregir venta",
                subtitulo = if (uiState.sincronizando) "Actualizando clientes y convenios…"
                else "${clientes.size} clientes · ${convenios.size} convenios",
                onVolver = onListo,
                acciones = {
                    IconButton(onClick = vm::sincronizarCatalogos, enabled = !uiState.sincronizando) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar clientes y convenios",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarConIcono(snackbar) }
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
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // SI EL ADMINISTRADOR LA DEVOLVIÓ, SE MUESTRA QUÉ HAY QUE CORREGIR
            if (uiState.estado == EstadoVenta.OBSERVADA && !uiState.observacionRevisor.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                        Column {
                            Text("Observación del administrador", style = MaterialTheme.typography.titleSmall)
                            Text(uiState.observacionRevisor.orEmpty())
                        }
                    }
                }
            }

            // ---------- DATOS DE LA VENTA ----------
            Selector(
                etiqueta = "Cliente",
                opciones = clientes.map { it.id to "${it.nombre} (${it.rut})" },
                seleccionado = uiState.clienteId,
                error = uiState.errors.cliente,
                onSeleccion = vm::onClienteChange
            )

            uiState.fichaCliente?.let { FichaCliente(it) }

            Selector(
                etiqueta = "Convenio / servicio",
                opciones = convenios.map { it.id to "${it.categoria} · ${it.nombre}" },
                seleccionado = uiState.convenioId,
                error = uiState.errors.convenio,
                onSeleccion = vm::onConvenioChange
            )

            OutlinedTextField(
                value = uiState.fechaOperacion,
                onValueChange = vm::onFechaOperacionChange,
                label = { Text("Fecha de operación (AAAA-MM-DD)") },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                isError = uiState.errors.fechaOperacion != null,
                supportingText = { uiState.errors.fechaOperacion?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.monto,
                onValueChange = vm::onMontoChange,
                label = { Text("Monto (CLP)") },
                prefix = { Text("$") },
                isError = uiState.errors.monto != null,
                supportingText = { uiState.errors.monto?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.codigoAutorizacion,
                onValueChange = vm::onCodigoAutorizacionChange,
                label = { Text("Código de autorización") },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                isError = uiState.errors.codigoAutorizacion != null,
                supportingText = { uiState.errors.codigoAutorizacion?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.observaciones,
                onValueChange = vm::onObservacionesChange,
                label = { Text("Observaciones (opcional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // ---------- COMPROBANTE ----------
            Text(
                "Comprobante (foto de boleta / vale)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                BotonIcono("Tomar foto", Icons.Default.CameraAlt, Modifier.weight(1f)) {
                    val archivo = vm.nuevoArchivoComprobante()
                    fotoPendiente = archivo.absolutePath
                    camara.launch(FileProvider.getUriForFile(context, "${context.packageName}.archivos", archivo))
                }
                BotonIcono("Galería", Icons.Default.Image, Modifier.weight(1f)) {
                    galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
            BotonIcono("Escanear código QR", Icons.Default.QrCodeScanner, Modifier.fillMaxWidth()) {
                if (CameraPermissionHelper.hasCameraPermission(context)) mostrarEscaner = true
                else permisoCamara.launch(Manifest.permission.CAMERA)
            }
            uiState.contenidoQr?.let {
                Text("QR leído: $it", style = MaterialTheme.typography.bodySmall)
            }
            uiState.errors.comprobante?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (uiState.rutaComprobante != null) {
                FotoComprobante(
                    ruta = uiState.rutaComprobante,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp)
                )
            }

            // ---------- ACCIONES ----------
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) {
                OutlinedButton(
                    onClick = vm::guardarBorrador,
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Borrador")
                }
                Button(
                    onClick = vm::enviar,
                    enabled = !uiState.guardando,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Enviar venta")
                }
            }
        }
    }
}

// FICHA DEL CLIENTE ELEGIDO (DATOS QUE TRAE LA API REST)
@Composable
private fun FichaCliente(c: ClienteEntity) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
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

@Composable
private fun BotonIcono(texto: String, icono: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Icon(icono, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto)
    }
}

// CAMPO CON MENÚ DESPLEGABLE (EXPOSED DROPDOWN MENU) PARA ELEGIR UNA OPCIÓN
@OptIn(ExperimentalMaterial3Api::class)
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

    ExposedDropdownMenuBox(
        expanded = abierto,
        onExpandedChange = { abierto = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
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
