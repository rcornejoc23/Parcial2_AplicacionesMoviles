package com.example.evparcial2.ui.vendedor.form

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.evparcial2.metodosAux.Validaciones
import com.example.evparcial2.model.cliente.ClienteEntity
import com.example.evparcial2.model.convenio.ConvenioEntity
import com.example.evparcial2.model.data.local.AppDatabase
import com.example.evparcial2.model.data.repository.ClienteRepository
import com.example.evparcial2.model.data.repository.ConvenioRepository
import com.example.evparcial2.model.data.repository.DatosVenta
import com.example.evparcial2.model.data.repository.LoginRepository
import com.example.evparcial2.model.data.repository.VentaRepository
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.model.remote.RetrofitInstance
import com.example.evparcial2.model.usuario.UsuarioEntity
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

/*
 * FORMULARIO DEL VENDEDOR: SIRVE PARA REGISTRAR UNA VENTA NUEVA O CORREGIR UNA OBSERVADA.
 * EL ID DEL VENDEDOR Y (SI SE ESTÁ CORRIGIENDO) EL DE LA VENTA LLEGAN POR LA RUTA.
 */
class VentaFormViewModel(app: Application, savedStateHandle: SavedStateHandle) : AndroidViewModel(app) {

    private val usuarioId: Long = savedStateHandle["usuarioId"] ?: 0L
    val ventaId: Long? = savedStateHandle.get<Long>("ventaId")?.takeIf { it > 0 }

    // SE INVOCAN LOS REPOSITORIOS QUE USA EL FORMULARIO
    private val db = AppDatabase.getDatabase(app)
    private val ventaRepo = VentaRepository(db)
    private val clienteRepo = ClienteRepository(db.clienteDao(), RetrofitInstance.clientesApi)
    private val convenioRepo = ConvenioRepository(db.convenioDao(), RetrofitInstance.catalogoApi)

    // VENDEDOR QUE INICIÓ SESIÓN (Eagerly: SE NECESITA AL GUARDAR AUNQUE NADIE LO OBSERVE)
    private val vendedor: StateFlow<UsuarioEntity?> = LoginRepository(db.usuarioDao())
        .observarUsuario(usuarioId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _uiState = MutableStateFlow(VentaFormUiState(cargando = ventaId != null))
    val uiState: StateFlow<VentaFormUiState> = _uiState.asStateFlow()

    // LISTAS PARA LOS SELECTORES, DESDE ROOM Y DE FORMA REACTIVA
    val clientes: StateFlow<List<ClienteEntity>> = clienteRepo.obtenerClientes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val convenios: StateFlow<List<ConvenioEntity>> = convenioRepo.obtenerConvenios()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        sincronizarCatalogos()
        if (ventaId != null) cargarVenta(ventaId)
    }

    // ---------- API REST Y MICROSERVICIO ----------

    /*
     * ACTUALIZA LOS CATÁLOGOS DEL FORMULARIO EN PARALELO:
     * - CLIENTES DESDE JSONPLACEHOLDER (GET /users)
     * - CONVENIOS DESDE EL MICROSERVICIO (GET /api/convenios)
     */
    fun sincronizarCatalogos() {
        _uiState.update { it.copy(sincronizando = true) }
        viewModelScope.launch {
            val clientes = async { clienteRepo.sincronizarClientes() }
            val convenios = async { convenioRepo.sincronizarConvenios() }
            val sinClientes = clientes.await().onFailure { Log.w(TAG, "GET /users falló", it) }.isFailure
            val sinConvenios = convenios.await().onFailure { Log.w(TAG, "GET /api/convenios falló", it) }.isFailure
            val aviso = when {
                sinClientes && sinConvenios -> "Sin conexión: se usan los clientes y convenios guardados"
                sinClientes -> "Sin conexión con la API: se usan los clientes guardados"
                sinConvenios -> "Microservicio no disponible: se usan los convenios guardados"
                else -> null
            }
            _uiState.update { it.copy(sincronizando = false, mensaje = aviso ?: it.mensaje) }
        }
    }

    // GET /users/{id}: MUESTRA LA FICHA ACTUALIZADA DEL CLIENTE ELEGIDO
    private fun cargarFichaCliente(clienteId: Long) = viewModelScope.launch {
        val local = clienteRepo.obtenerClientePorId(clienteId)
        _uiState.update { it.copy(fichaCliente = local) }
        clienteRepo.actualizarDetalleCliente(clienteId).getOrNull()?.let { fresco ->
            // SOLO SI EL USUARIO NO CAMBIÓ DE CLIENTE MIENTRAS LLEGABA LA RESPUESTA
            _uiState.update { if (it.clienteId == clienteId) it.copy(fichaCliente = fresco) else it }
        }
    }

    // CARGA UNA VENTA EXISTENTE PARA CORREGIRLA
    private fun cargarVenta(id: Long) = viewModelScope.launch {
        val venta = ventaRepo.obtenerVentaPorId(id)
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

    // ---------- CAMBIOS EN LOS CAMPOS ----------

    fun onClienteChange(id: Long) {
        _uiState.update { it.copy(clienteId = id, errors = it.errors.copy(cliente = null)) }
        cargarFichaCliente(id)
    }

    fun onConvenioChange(id: Long) =
        _uiState.update { it.copy(convenioId = id, errors = it.errors.copy(convenio = null)) }

    fun onFechaOperacionChange(valor: String) =
        _uiState.update { it.copy(fechaOperacion = valor, errors = it.errors.copy(fechaOperacion = null)) }

    fun onMontoChange(valor: String) =
        _uiState.update { it.copy(monto = valor.filter(Char::isDigit), errors = it.errors.copy(monto = null)) }

    fun onCodigoAutorizacionChange(valor: String) = _uiState.update {
        it.copy(codigoAutorizacion = valor.uppercase().trim(), errors = it.errors.copy(codigoAutorizacion = null))
    }

    fun onObservacionesChange(valor: String) = _uiState.update { it.copy(observaciones = valor) }
    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }
    fun avisar(texto: String) = _uiState.update { it.copy(mensaje = texto) }

    // ---------- COMPROBANTE (FOTO DE BOLETA / VALE) ----------

    // ARCHIVO DONDE LA CÁMARA ESCRIBIRÁ LA SIGUIENTE FOTO
    fun nuevoArchivoComprobante(): File {
        val carpeta = File(getApplication<Application>().filesDir, "comprobantes").apply { mkdirs() }
        return File(carpeta, "comprobante_${System.currentTimeMillis()}.jpg")
    }

    fun onFotoTomada(archivo: File) {
        if (archivo.length() > 0) {
            _uiState.update {
                it.copy(rutaComprobante = archivo.absolutePath, errors = it.errors.copy(comprobante = null))
            }
        }
    }

    // COPIA LA IMAGEN ELEGIDA DESDE LA GALERÍA A LA CARPETA PRIVADA DE LA APP
    fun onImagenElegida(uri: Uri) = viewModelScope.launch {
        val destino = nuevoArchivoComprobante()
        val ok = withContext(Dispatchers.IO) {
            runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { entrada ->
                    destino.outputStream().use { entrada.copyTo(it) }
                } != null
            }.getOrDefault(false)
        }
        if (ok) onFotoTomada(destino)
        else _uiState.update { it.copy(mensaje = "No se pudo adjuntar la imagen") }
    }

    /*
     * LECTURA DEL QR DEL COMPROBANTE: QUEDA COMO RESPALDO Y, SI EL CÓDIGO DE
     * AUTORIZACIÓN ESTÁ VACÍO, SE COMPLETA CON LO LEÍDO.
     */
    fun onQrLeido(texto: String) {
        val limpio = texto.trim()
        _uiState.update {
            val codigo = if (it.codigoAutorizacion.isBlank()) limpio.uppercase().take(10) else it.codigoAutorizacion
            it.copy(
                contenidoQr = limpio,
                codigoAutorizacion = codigo,
                errors = it.errors.copy(codigoAutorizacion = null),
                mensaje = "QR leído correctamente"
            )
        }
    }

    // ---------- VALIDACIONES ----------

    // VALIDA TODO EL FORMULARIO Y MARCA TODOS LOS ERRORES A LA VEZ
    private fun validarFormulario(): Boolean {
        val s = _uiState.value
        val errores = VentaFormUiError(
            cliente = if (s.clienteId == null) "Selecciona un cliente" else null,
            convenio = if (s.convenioId == null) "Selecciona un convenio o servicio" else null,
            fechaOperacion = errorFecha(s.fechaOperacion.trim()),
            monto = errorMonto(s.monto),
            codigoAutorizacion = when {
                s.codigoAutorizacion.isEmpty() -> "El código de autorización es obligatorio"
                !Validaciones.codigoAutorizacionValido(s.codigoAutorizacion) -> "Debe tener entre 6 y 10 letras o números"
                else -> null
            },
            comprobante = if (s.rutaComprobante == null) "Adjunta la foto de la boleta o vale" else null
        )
        _uiState.update { it.copy(errors = errores) }
        return errores == VentaFormUiError()
    }

    // EL BORRADOR SOLO EXIGE CLIENTE Y CONVENIO PARA PODER RETOMARLO DESPUÉS
    private fun validarBorrador(): Boolean {
        val s = _uiState.value
        val errores = VentaFormUiError(
            cliente = if (s.clienteId == null) "Selecciona un cliente" else null,
            convenio = if (s.convenioId == null) "Selecciona un convenio o servicio" else null
        )
        _uiState.update { it.copy(errors = errores) }
        return errores == VentaFormUiError()
    }

    private fun errorFecha(texto: String): String? = when {
        texto.isEmpty() -> "La fecha de operación es obligatoria"
        else -> try {
            if (LocalDate.parse(texto).isAfter(LocalDate.now())) "La fecha no puede ser futura" else null
        } catch (e: DateTimeParseException) {
            "Usa el formato AAAA-MM-DD"
        }
    }

    private fun errorMonto(texto: String): String? {
        val valor = texto.toLongOrNull()
        return when {
            texto.isEmpty() -> "El monto es obligatorio"
            valor == null -> "El monto debe ser numérico"
            valor <= 0 -> "El monto debe ser mayor que cero"
            else -> null
        }
    }

    // ---------- GUARDAR / ENVIAR ----------

    fun guardarBorrador() {
        if (!validarBorrador()) return
        guardar(enviar = false)
    }

    // ENVIAR VENTA: REGISTRA LA OPERACIÓN Y LA DEJA "EN REVISIÓN"
    fun enviar() {
        if (!validarFormulario()) return
        guardar(enviar = true)
    }

    private fun guardar(enviar: Boolean) {
        val s = _uiState.value
        val usuario = vendedor.value ?: run {
            _uiState.update { it.copy(mensaje = "La sesión expiró, vuelve a ingresar") }
            return
        }
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            if (enviar && ventaRepo.codigoRepetido(s.codigoAutorizacion, ventaId ?: 0L)) {
                _uiState.update {
                    it.copy(
                        guardando = false,
                        errors = it.errors.copy(codigoAutorizacion = "Este código ya fue usado en otra venta")
                    )
                }
                return@launch
            }
            runCatching {
                ventaRepo.guardarDelVendedor(
                    ventaId = ventaId,
                    vendedor = usuario,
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
        private const val TAG = "VentaFormViewModel"
    }
}
