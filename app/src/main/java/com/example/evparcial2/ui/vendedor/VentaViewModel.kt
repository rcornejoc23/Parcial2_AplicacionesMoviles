package com.example.evparcial2.ui.vendedor

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evparcial2.EvParcialApp
import com.example.evparcial2.data.DatosVenta
import com.example.evparcial2.data.local.EstadoVenta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Formulario del vendedor: sirve para registrar una venta nueva o corregir una observada. */
class VentaViewModel(
    private val app: EvParcialApp,
    private val ventaId: Long?
) : ViewModel() {

    private val repo = app.repositorio

    private val _uiState = MutableStateFlow(VentaUiState(cargando = ventaId != null))
    val uiState: StateFlow<VentaUiState> = _uiState.asStateFlow()

    val clientes = repo.clientes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val convenios = repo.convenios.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        sincronizarClientes()
        if (ventaId != null) cargarVenta(ventaId)
    }

    /**
     * Actualiza los catálogos del formulario en paralelo:
     * clientes desde jsonplaceholder (GET /users) y convenios desde el microservicio (GET /api/convenios).
     */
    fun sincronizarClientes() {
        _uiState.update { it.copy(sincronizandoClientes = true) }
        viewModelScope.launch {
            val clientes = async { repo.sincronizarClientes() }
            val convenios = async { repo.sincronizarConvenios() }
            val sinClientes = clientes.await().onFailure { Log.w(TAG, "GET /users falló", it) }.isFailure
            val sinConvenios = convenios.await().onFailure { Log.w(TAG, "GET /api/convenios falló", it) }.isFailure
            val aviso = when {
                sinClientes && sinConvenios -> "Sin conexión: se usan los clientes y convenios guardados"
                sinClientes -> "Sin conexión con la API: se usan los clientes guardados"
                sinConvenios -> "Microservicio no disponible: se usan los convenios guardados"
                else -> null
            }
            _uiState.update { it.copy(sincronizandoClientes = false, mensaje = aviso ?: it.mensaje) }
        }
    }

    /** GET /users/{id}: muestra la ficha actualizada del cliente elegido. */
    private fun cargarFichaCliente(clienteId: Long) = viewModelScope.launch {
        val local = repo.cliente(clienteId)
        _uiState.update { it.copy(fichaCliente = local) }
        repo.actualizarDetalleCliente(clienteId).getOrNull()?.let { fresco ->
            // Solo si el usuario no cambió de cliente mientras llegaba la respuesta
            _uiState.update { if (it.clienteId == clienteId) it.copy(fichaCliente = fresco) else it }
        }
    }

    private fun cargarVenta(id: Long) = viewModelScope.launch {
        val venta = repo.venta(id)
        _uiState.update {
            if (venta == null) it.copy(cargando = false, mensaje = "La venta no existe")
            else it.copy(
                clienteId = venta.clienteId,
                convenioId = venta.convenioId,
                fechaOperacion = venta.fechaOperacion,
                monto = venta.monto.toString(),
                codigoAutorizacion = venta.codigoAutorizacion,
                observaciones = venta.observacionVendedor,
                rutaComprobante = venta.rutaComprobante,
                contenidoQr = venta.contenidoQr,
                estado = EstadoVenta.desde(venta.estado),
                observacionRevisor = venta.observacionRevisor,
                cargando = false
            )
        }
        venta?.let { cargarFichaCliente(it.clienteId) }
    }

    fun onClienteChange(id: Long) {
        _uiState.update { it.copy(clienteId = id, clienteError = null) }
        cargarFichaCliente(id)
    }
    fun onConvenioChange(id: Long) = _uiState.update { it.copy(convenioId = id, convenioError = null) }
    fun onFechaOperacionChange(valor: String) =
        _uiState.update { it.copy(fechaOperacion = valor, fechaOperacionError = null) }

    fun onMontoChange(valor: String) =
        _uiState.update { it.copy(monto = valor.filter(Char::isDigit), montoError = null) }

    fun onCodigoAutorizacionChange(valor: String) =
        _uiState.update { it.copy(codigoAutorizacion = valor.uppercase().trim(), codigoError = null) }

    fun onObservacionesChange(valor: String) = _uiState.update { it.copy(observaciones = valor) }
    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }
    fun avisar(texto: String) = _uiState.update { it.copy(mensaje = texto) }

    // ---------- Comprobante (foto de boleta / vale) ----------

    /** Archivo donde la cámara escribirá la siguiente foto. */
    fun nuevoArchivoComprobante(): File {
        val carpeta = File(app.filesDir, "comprobantes").apply { mkdirs() }
        return File(carpeta, "comprobante_${System.currentTimeMillis()}.jpg")
    }

    fun onFotoTomada(archivo: File) {
        if (archivo.length() > 0) {
            _uiState.update { it.copy(rutaComprobante = archivo.absolutePath, comprobanteError = null) }
        }
    }

    /** Copia la imagen elegida desde la galería a la carpeta privada de la app. */
    fun onImagenElegida(uri: Uri) = viewModelScope.launch {
        val destino = nuevoArchivoComprobante()
        val ok = withContext(Dispatchers.IO) {
            runCatching {
                app.contentResolver.openInputStream(uri)?.use { entrada ->
                    destino.outputStream().use { entrada.copyTo(it) }
                } != null
            }.getOrDefault(false)
        }
        if (ok) onFotoTomada(destino)
        else _uiState.update { it.copy(mensaje = "No se pudo adjuntar la imagen") }
    }

    /**
     * Lectura del QR del comprobante: queda como respaldo y, si el código de
     * autorización está vacío, se completa con lo leído.
     */
    fun onQrLeido(texto: String) {
        val limpio = texto.trim()
        _uiState.update {
            val codigo = if (it.codigoAutorizacion.isBlank()) limpio.uppercase().take(10) else it.codigoAutorizacion
            it.copy(
                contenidoQr = limpio,
                codigoAutorizacion = codigo,
                codigoError = null,
                mensaje = "QR leído correctamente"
            )
        }
    }

    // ---------- Validaciones ----------

    fun validarCliente(): Boolean {
        val ok = _uiState.value.clienteId != null
        _uiState.update { it.copy(clienteError = if (ok) null else "Selecciona un cliente") }
        return ok
    }

    fun validarConvenio(): Boolean {
        val ok = _uiState.value.convenioId != null
        _uiState.update { it.copy(convenioError = if (ok) null else "Selecciona un convenio o servicio") }
        return ok
    }

    fun validarFechaOperacion(): Boolean {
        val texto = _uiState.value.fechaOperacion.trim()
        val error = when {
            texto.isEmpty() -> "La fecha de operación es obligatoria"
            else -> try {
                if (LocalDate.parse(texto).isAfter(LocalDate.now())) "La fecha no puede ser futura" else null
            } catch (e: DateTimeParseException) {
                "Usa el formato AAAA-MM-DD"
            }
        }
        _uiState.update { it.copy(fechaOperacionError = error) }
        return error == null
    }

    fun validarMonto(): Boolean {
        val valor = _uiState.value.monto.toLongOrNull()
        val error = when {
            _uiState.value.monto.isEmpty() -> "El monto es obligatorio"
            valor == null -> "El monto debe ser numérico"
            valor <= 0 -> "El monto debe ser mayor que cero"
            else -> null
        }
        _uiState.update { it.copy(montoError = error) }
        return error == null
    }

    fun validarCodigoAutorizacion(): Boolean {
        val codigo = _uiState.value.codigoAutorizacion
        val error = when {
            codigo.isEmpty() -> "El código de autorización es obligatorio"
            !CODIGO_VALIDO.matches(codigo) -> "Debe tener entre 6 y 10 letras o números"
            else -> null
        }
        _uiState.update { it.copy(codigoError = error) }
        return error == null
    }

    fun validarComprobante(): Boolean {
        val ok = _uiState.value.rutaComprobante != null
        _uiState.update { it.copy(comprobanteError = if (ok) null else "Adjunta la foto de la boleta o vale") }
        return ok
    }

    fun validarFormulario(): Boolean {
        // Se llaman todas para que se marquen todos los errores a la vez
        val resultados = listOf(
            validarCliente(),
            validarConvenio(),
            validarFechaOperacion(),
            validarMonto(),
            validarCodigoAutorizacion(),
            validarComprobante()
        )
        return resultados.all { it }
    }

    // ---------- Guardar / enviar ----------

    /** Guarda como borrador: solo exige cliente y convenio para poder retomarlo después. */
    fun guardarBorrador() {
        if (!(validarCliente() and validarConvenio())) return
        guardar(enviar = false)
    }

    /** Enviar venta: registra la operación y la deja "En revisión". */
    fun enviar() {
        if (!validarFormulario()) return
        guardar(enviar = true)
    }

    private fun guardar(enviar: Boolean) {
        val s = _uiState.value
        val vendedor = app.usuarioActual.value ?: run {
            _uiState.update { it.copy(mensaje = "La sesión expiró, vuelve a ingresar") }
            return
        }
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            if (enviar && repo.codigoRepetido(s.codigoAutorizacion, ventaId ?: 0L)) {
                _uiState.update {
                    it.copy(guardando = false, codigoError = "Este código ya fue usado en otra venta")
                }
                return@launch
            }
            runCatching {
                repo.guardarDelVendedor(
                    ventaId = ventaId,
                    vendedor = vendedor,
                    datos = DatosVenta(
                        clienteId = s.clienteId!!,
                        convenioId = s.convenioId!!,
                        monto = s.monto.toLongOrNull() ?: 0L,
                        codigoAutorizacion = s.codigoAutorizacion,
                        fechaOperacion = s.fechaOperacion,
                        rutaComprobante = s.rutaComprobante,
                        contenidoQr = s.contenidoQr,
                        observacion = s.observaciones
                    ),
                    enviar = enviar
                )
            }.onSuccess {
                _uiState.update { it.copy(guardando = false, terminado = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(guardando = false, mensaje = e.message ?: "No se pudo guardar") }
            }
        }
    }

    companion object {
        val CODIGO_VALIDO = Regex("^[A-Z0-9]{6,10}$")
        private const val TAG = "VentaViewModel"
    }
}
