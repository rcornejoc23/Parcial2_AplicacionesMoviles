package com.example.evparcial2.model.data.repository

import androidx.room.withTransaction
import com.example.evparcial2.model.comision.ComisionEntity
import com.example.evparcial2.model.data.local.AppDatabase
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.model.historial.HistorialEntity
import com.example.evparcial2.model.historial.HistorialItem
import com.example.evparcial2.model.usuario.UsuarioEntity
import com.example.evparcial2.model.venta.VentaEntity
import com.example.evparcial2.model.venta.VentaResumen
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToLong

// DATOS QUE VIENEN DEL FORMULARIO DEL VENDEDOR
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

/*
 * EL REPOSITORIO DE VENTAS ES EL INTERMEDIARIO ENTRE LOS VIEWMODEL Y ROOM.
 * TODA MODIFICACIÓN DE ESTADO PASA POR AQUÍ PARA QUE SIEMPRE QUEDE UNA FILA EN EL HISTORIAL.
 */
class VentaRepository(
    private val db: AppDatabase
) {
    private val ventaDao = db.ventaDao()
    private val historialDao = db.historialDao()
    private val convenioDao = db.convenioDao()
    private val comisionDao = db.comisionDao()

    // ---------- CONSULTAS ----------

    fun obtenerVentasPorVendedor(vendedorId: Long): Flow<List<VentaResumen>> =
        ventaDao.obtenerVentasPorVendedor(vendedorId)

    fun obtenerVentasRecibidas(): Flow<List<VentaResumen>> = ventaDao.obtenerVentasRecibidas()

    fun observarResumen(ventaId: Long): Flow<VentaResumen?> = ventaDao.observarResumen(ventaId)

    fun obtenerHistorial(ventaId: Long): Flow<List<HistorialItem>> = historialDao.obtenerHistorial(ventaId)

    suspend fun obtenerVentaPorId(ventaId: Long): VentaEntity? = ventaDao.obtenerVentaPorId(ventaId)

    // CONTADORES PARA LAS BURBUJAS DE LOS MENÚS
    fun contarPendientesDeRevision(): Flow<Int> = ventaDao.contarPendientesDeRevision()

    fun contarObservadasDeVendedor(vendedorId: Long): Flow<Int> = ventaDao.contarObservadasDeVendedor(vendedorId)

    // TRUE SI EL CÓDIGO YA EXISTE EN OTRA VENTA
    suspend fun codigoRepetido(codigo: String, ventaId: Long): Boolean =
        ventaDao.contarCodigo(codigo.trim(), ventaId) > 0

    // ---------- VENDEDOR ----------

    /*
     * CREA O ACTUALIZA LA VENTA DEL VENDEDOR.
     * - SI enviar ES TRUE QUEDA "EN REVISIÓN"
     * - SI NO, QUEDA COMO BORRADOR
     * DEVUELVE EL ID DE LA VENTA.
     */
    suspend fun guardarDelVendedor(
        ventaId: Long?,
        vendedor: UsuarioEntity,
        datos: DatosVenta,
        enviar: Boolean
    ): Long = db.withTransaction {
        val ahora = System.currentTimeMillis()
        val nuevoEstado = if (enviar) EstadoVenta.EN_REVISION else EstadoVenta.BORRADOR
        val existente = ventaId?.let { ventaDao.obtenerVentaPorId(it) }

        if (existente == null) {
            val id = ventaDao.insertar(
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
            historialDao.insertar(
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
            ventaDao.actualizar(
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
            historialDao.insertar(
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

    // ---------- ADMINISTRADOR ----------

    /*
     * DECISIÓN DEL ADMINISTRADOR: APROBAR, OBSERVAR O RECHAZAR.
     * AL APROBAR SE GENERA LA COMISIÓN SIMULADA SEGÚN EL CONVENIO.
     */
    suspend fun resolver(
        ventaId: Long,
        revisor: UsuarioEntity,
        decision: EstadoVenta,
        comentario: String
    ) = db.withTransaction {
        require(decision in listOf(EstadoVenta.VALIDADA, EstadoVenta.OBSERVADA, EstadoVenta.RECHAZADA))
        val venta = requireNotNull(ventaDao.obtenerVentaPorId(ventaId)) { "La venta no existe" }
        check(venta.estado == EstadoVenta.EN_REVISION.codigo) { "La venta no está en revisión" }

        val ahora = System.currentTimeMillis()
        val texto = comentario.trim().ifEmpty { null }
        ventaDao.actualizar(
            venta.copy(estado = decision.codigo, observacionRevisor = texto, actualizadaEn = ahora)
        )
        historialDao.insertar(
            HistorialEntity(
                ventaId = ventaId, estadoAnterior = venta.estado, estadoNuevo = decision.codigo,
                usuarioId = revisor.id, comentario = texto, fecha = ahora
            )
        )
        if (decision == EstadoVenta.VALIDADA) {
            val porcentaje = convenioDao.obtenerPorId(venta.convenioId)?.porcentajeComision ?: 0.0
            comisionDao.insertar(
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
