package com.example.evparcial2.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Fila "aplanada" para listas y detalle: la venta con los nombres ya resueltos. */
data class VentaResumen(
    val id: Long,
    val vendedorId: Long,
    val vendedorNombre: String,
    val clienteId: Long,
    val clienteNombre: String,
    val clienteRut: String,
    val convenioId: Long,
    val convenioNombre: String,
    val monto: Long,
    val codigoAutorizacion: String,
    val fechaOperacion: String,
    val rutaComprobante: String?,
    val contenidoQr: String?,
    val observacionVendedor: String,
    val observacionRevisor: String?,
    val estado: String,
    val actualizadaEn: Long
)

data class HistorialItem(
    val id: Long,
    val estadoAnterior: String?,
    val estadoNuevo: String,
    val usuarioNombre: String,
    val comentario: String?,
    val fecha: Long
)

data class ComisionPorVendedor(
    val vendedorId: Long,
    val vendedorNombre: String,
    val cantidadVentas: Int,
    val totalVendido: Long,
    val totalComision: Long
)

private const val SELECT_RESUMEN = """
    SELECT v.id, v.vendedorId, u.nombre AS vendedorNombre,
           v.clienteId, c.nombre AS clienteNombre, c.rut AS clienteRut,
           v.convenioId, cv.nombre AS convenioNombre,
           v.monto, v.codigoAutorizacion, v.fechaOperacion, v.rutaComprobante, v.contenidoQr,
           v.observacionVendedor, v.observacionRevisor, v.estado, v.actualizadaEn
    FROM ventas v
    JOIN usuarios u ON u.id = v.vendedorId
    JOIN clientes c ON c.id = v.clienteId
    JOIN convenios cv ON cv.id = v.convenioId
"""

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE usuario = :usuario LIMIT 1")
    suspend fun buscarPorUsuario(usuario: String): UsuarioEntity?
}

@Dao
interface CatalogoDao {
    /** Primero los que vienen de la API, luego los locales de respaldo. */
    @Query("SELECT * FROM clientes ORDER BY remoteId IS NULL, nombre")
    fun clientes(): Flow<List<ClienteEntity>>

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun cliente(id: Long): ClienteEntity?

    @Query("SELECT * FROM clientes WHERE remoteId = :remoteId")
    suspend fun clientePorRemoteId(remoteId: Long): ClienteEntity?

    @Insert
    suspend fun insertarCliente(cliente: ClienteEntity): Long

    @Update
    suspend fun actualizarCliente(cliente: ClienteEntity)

    @Query("SELECT * FROM convenios ORDER BY categoria, nombre")
    fun convenios(): Flow<List<ConvenioEntity>>

    @Query("SELECT * FROM convenios WHERE id = :id")
    suspend fun convenio(id: Long): ConvenioEntity?

    @Insert
    suspend fun insertarConvenio(convenio: ConvenioEntity): Long

    @Update
    suspend fun actualizarConvenio(convenio: ConvenioEntity)
}

@Dao
interface VentaDao {
    @Insert
    suspend fun insertar(venta: VentaEntity): Long

    @Update
    suspend fun actualizar(venta: VentaEntity)

    @Query("SELECT * FROM ventas WHERE id = :id")
    suspend fun obtener(id: Long): VentaEntity?

    @Query("$SELECT_RESUMEN WHERE v.id = :id")
    fun observarResumen(id: Long): Flow<VentaResumen?>

    @Query("$SELECT_RESUMEN WHERE v.vendedorId = :vendedorId ORDER BY v.actualizadaEn DESC")
    fun ventasDeVendedor(vendedorId: Long): Flow<List<VentaResumen>>

    /** El administrador no ve los borradores: solo lo que el vendedor ya envió. */
    @Query("$SELECT_RESUMEN WHERE v.estado != 'BORRADOR' ORDER BY v.actualizadaEn DESC")
    fun ventasRecibidas(): Flow<List<VentaResumen>>

    @Query("SELECT COUNT(*) FROM ventas WHERE codigoAutorizacion = :codigo AND id != :exceptoId")
    suspend fun contarCodigo(codigo: String, exceptoId: Long): Int

    @Insert
    suspend fun insertarHistorial(item: HistorialEntity)

    @Query(
        """
        SELECT h.id, h.estadoAnterior, h.estadoNuevo, u.nombre AS usuarioNombre, h.comentario, h.fecha
        FROM historial h JOIN usuarios u ON u.id = h.usuarioId
        WHERE h.ventaId = :ventaId ORDER BY h.fecha DESC, h.id DESC
        """
    )
    fun historial(ventaId: Long): Flow<List<HistorialItem>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarComision(comision: ComisionEntity)

    @Query(
        """
        SELECT c.vendedorId, u.nombre AS vendedorNombre, COUNT(*) AS cantidadVentas,
               SUM(v.monto) AS totalVendido, SUM(c.monto) AS totalComision
        FROM comisiones c
        JOIN usuarios u ON u.id = c.vendedorId
        JOIN ventas v ON v.id = c.ventaId
        GROUP BY c.vendedorId ORDER BY totalComision DESC
        """
    )
    fun comisionesPorVendedor(): Flow<List<ComisionPorVendedor>>
}
