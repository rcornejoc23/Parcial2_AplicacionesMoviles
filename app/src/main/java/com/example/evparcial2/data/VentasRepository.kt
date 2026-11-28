package com.example.evparcial2.data

import androidx.room.withTransaction
import com.example.evparcial2.data.local.AppDatabase
import com.example.evparcial2.data.local.ClienteEntity
import com.example.evparcial2.data.local.ComisionEntity
import com.example.evparcial2.data.local.ConvenioEntity
import com.example.evparcial2.data.local.EstadoVenta
import com.example.evparcial2.data.local.HistorialEntity
import com.example.evparcial2.data.local.UsuarioEntity
import com.example.evparcial2.data.local.VentaEntity
import com.example.evparcial2.data.remote.ClienteRemotoDto
import com.example.evparcial2.data.remote.CatalogoApi
import com.example.evparcial2.data.remote.ClientesApi
import kotlin.math.roundToLong

/** Datos que vienen del formulario del vendedor. */
data class DatosVenta(
    val clienteId: Long,
    val convenioId: Long,
    val monto: Long,
    val codigoAutorizacion: String,
    val fechaOperacion: String,
    val rutaComprobante: String?,
    val contenidoQr: String?,
    val observacion: String
)

/**
 * Único punto de acceso a Room. Toda modificación de estado pasa por aquí para
 * que siempre quede una fila en el historial.
 */
class VentasRepository(
    private val db: AppDatabase,
    private val api: ClientesApi,
    private val catalogoApi: CatalogoApi
) {

    private val ventas = db.ventaDao()
    private val catalogo = db.catalogoDao()

    val clientes = catalogo.clientes()
    val convenios = catalogo.convenios()
    val ventasRecibidas = ventas.ventasRecibidas()
    val comisionesPorVendedor = ventas.comisionesPorVendedor()

    fun ventasDe(vendedorId: Long) = ventas.ventasDeVendedor(vendedorId)
    fun resumen(id: Long) = ventas.observarResumen(id)
    fun historial(id: Long) = ventas.historial(id)
    suspend fun venta(id: Long) = ventas.obtener(id)
    suspend fun cliente(id: Long) = catalogo.cliente(id)

    // ---------- API REST de clientes (solo GET) ----------

    /**
     * GET /users: descarga los clientes ficticios y los guarda en Room.
     * Si no hay internet devuelve el error y la app sigue con lo que ya tenía guardado.
     */
    suspend fun sincronizarClientes(): Result<Int> = runCatching {
        val remotos = api.listarClientes()
        db.withTransaction { remotos.forEach { guardarRemoto(it) } }
        remotos.size
    }

    /** GET /users/{id}: refresca la ficha de un cliente que vino de la API. */
    suspend fun actualizarDetalleCliente(clienteId: Long): Result<ClienteEntity?> = runCatching {
        val local = catalogo.cliente(clienteId) ?: return@runCatching null
        val remoteId = local.remoteId ?: return@runCatching local
        guardarRemoto(api.obtenerCliente(remoteId))
        catalogo.cliente(clienteId)
    }

    private suspend fun guardarRemoto(dto: ClienteRemotoDto) {
        val existente = catalogo.clientePorRemoteId(dto.id)
        val datos = ClienteEntity(
            id = existente?.id ?: 0,
            rut = existente?.rut ?: Rut.ficticioPara(dto.id),
            nombre = dto.nombre,
            remoteId = dto.id,
            email = dto.email,
            telefono = dto.telefono,
            direccion = dto.direccion?.let { listOfNotNull(it.calle, it.numero).joinToString(" ") },
            ciudad = dto.direccion?.ciudad,
            empresa = dto.empresa?.nombre
        )
        if (existente == null) catalogo.insertarCliente(datos) else catalogo.actualizarCliente(datos)
    }

    // ---------- Microservicio propio: catálogo de convenios (solo GET) ----------

    /**
     * GET /api/convenios: trae los convenios y sus comisiones y los deja en Room.
     * Los ids coinciden con los datos iniciales, así que los existentes se actualizan
     * y los nuevos se agregan. Sin conexión la app sigue con los convenios guardados.
     */
    suspend fun sincronizarConvenios(): Result<Int> = runCatching {
        val remotos = catalogoApi.listarConvenios()
        db.withTransaction {
            remotos.forEach { dto ->
                val datos = ConvenioEntity(
                    id = dto.id,
                    nombre = dto.nombre,
                    categoria = dto.categoria,
                    descripcion = dto.descripcion,
                    porcentajeComision = dto.porcentajeComision
                )
                if (catalogo.convenio(dto.id) == null) catalogo.insertarConvenio(datos)
                else catalogo.actualizarConvenio(datos)
            }
        }
        remotos.size
    }

    suspend fun login(usuario: String, clave: String): UsuarioEntity? =
        db.usuarioDao().buscarPorUsuario(usuario.trim())?.takeIf { it.clave == clave }

    suspend fun codigoRepetido(codigo: String, ventaId: Long): Boolean =
        ventas.contarCodigo(codigo.trim(), ventaId) > 0

    /**
     * Crea o actualiza la venta del vendedor. Si [enviar] es true queda "En revisión";
     * si no, queda como borrador. Devuelve el id de la venta.
     */
    suspend fun guardarDelVendedor(
        ventaId: Long?,
        vendedor: UsuarioEntity,
        datos: DatosVenta,
        enviar: Boolean
    ): Long = db.withTransaction {
        val ahora = System.currentTimeMillis()
        val nuevoEstado = if (enviar) EstadoVenta.EN_REVISION else EstadoVenta.BORRADOR
        val existente = ventaId?.let { ventas.obtener(it) }

        if (existente == null) {
            val id = ventas.insertar(
                VentaEntity(
                    vendedorId = vendedor.id,
                    clienteId = datos.clienteId,
                    convenioId = datos.convenioId,
                    monto = datos.monto,
                    codigoAutorizacion = datos.codigoAutorizacion.trim(),
                    fechaOperacion = datos.fechaOperacion.trim(),
                    rutaComprobante = datos.rutaComprobante,
                    contenidoQr = datos.contenidoQr,
                    observacionVendedor = datos.observacion.trim(),
                    estado = nuevoEstado.codigo,
                    creadaEn = ahora,
                    actualizadaEn = ahora
                )
            )
            ventas.insertarHistorial(
                HistorialEntity(
                    ventaId = id, estadoAnterior = null, estadoNuevo = nuevoEstado.codigo,
                    usuarioId = vendedor.id,
                    comentario = if (enviar) "Venta registrada y enviada" else "Venta registrada como borrador",
                    fecha = ahora
                )
            )
            id
        } else {
            check(EstadoVenta.desde(existente.estado).editablePorVendedor) {
                "La venta ya no se puede modificar"
            }
            ventas.actualizar(
                existente.copy(
                    clienteId = datos.clienteId,
                    convenioId = datos.convenioId,
                    monto = datos.monto,
                    codigoAutorizacion = datos.codigoAutorizacion.trim(),
                    fechaOperacion = datos.fechaOperacion.trim(),
                    rutaComprobante = datos.rutaComprobante,
                    contenidoQr = datos.contenidoQr,
                    observacionVendedor = datos.observacion.trim(),
                    estado = nuevoEstado.codigo,
                    actualizadaEn = ahora
                )
            )
            ventas.insertarHistorial(
                HistorialEntity(
                    ventaId = existente.id, estadoAnterior = existente.estado,
                    estadoNuevo = nuevoEstado.codigo, usuarioId = vendedor.id,
                    comentario = when {
                        enviar && existente.estado == EstadoVenta.OBSERVADA.codigo -> "Corregida y reenviada"
                        enviar -> "Venta enviada a revisión"
                        else -> "Borrador modificado"
                    },
                    fecha = ahora
                )
            )
            existente.id
        }
    }

    /**
     * Decisión del administrador: aprobar, observar o rechazar.
     * Al aprobar se genera la comisión simulada según el convenio.
     */
    suspend fun resolver(
        ventaId: Long,
        revisor: UsuarioEntity,
        decision: EstadoVenta,
        comentario: String
    ) = db.withTransaction {
        require(decision in listOf(EstadoVenta.VALIDADA, EstadoVenta.OBSERVADA, EstadoVenta.RECHAZADA))
        val venta = requireNotNull(ventas.obtener(ventaId)) { "La venta no existe" }
        check(venta.estado == EstadoVenta.EN_REVISION.codigo) { "La venta no está en revisión" }

        val ahora = System.currentTimeMillis()
        val texto = comentario.trim().ifEmpty { null }
        ventas.actualizar(
            venta.copy(estado = decision.codigo, observacionRevisor = texto, actualizadaEn = ahora)
        )
        ventas.insertarHistorial(
            HistorialEntity(
                ventaId = ventaId, estadoAnterior = venta.estado, estadoNuevo = decision.codigo,
                usuarioId = revisor.id, comentario = texto, fecha = ahora
            )
        )
        if (decision == EstadoVenta.VALIDADA) {
            val porcentaje = catalogo.convenio(venta.convenioId)?.porcentajeComision ?: 0.0
            ventas.insertarComision(
                ComisionEntity(
                    ventaId = ventaId,
                    vendedorId = venta.vendedorId,
                    porcentaje = porcentaje,
                    monto = (venta.monto * porcentaje / 100.0).roundToLong(),
                    fecha = ahora
                )
            )
        }
    }
}
