package com.example.evparcial2.model.venta

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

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
interface VentaDao {
    // FUNCIÓN PARA INSERTAR VENTAS
    @Insert
    suspend fun insertar(venta: VentaEntity): Long

    // FUNCIÓN PARA ACTUALIZAR VENTAS
    @Update
    suspend fun actualizar(venta: VentaEntity)

    // FUNCIÓN PARA BUSCAR UNA VENTA POR ID
    @Query("SELECT * FROM ventas WHERE id = :id")
    suspend fun obtenerVentaPorId(id: Long): VentaEntity?

    // DETALLE DE UNA VENTA CON LOS NOMBRES RESUELTOS
    @Query("$SELECT_RESUMEN WHERE v.id = :id")
    fun observarResumen(id: Long): Flow<VentaResumen?>

    // LISTA DE VENTAS DE UN VENDEDOR DETERMINADO
    @Query("$SELECT_RESUMEN WHERE v.vendedorId = :vendedorId ORDER BY v.actualizadaEn DESC")
    fun obtenerVentasPorVendedor(vendedorId: Long): Flow<List<VentaResumen>>

    // EL ADMINISTRADOR NO VE LOS BORRADORES: SOLO LO QUE EL VENDEDOR YA ENVIÓ
    @Query("$SELECT_RESUMEN WHERE v.estado != 'BORRADOR' ORDER BY v.actualizadaEn DESC")
    fun obtenerVentasRecibidas(): Flow<List<VentaResumen>>

    // CUENTA CUÁNTAS VECES APARECE UN CÓDIGO DE AUTORIZACIÓN (SIN CONTAR LA VENTA ACTUAL)
    @Query("SELECT COUNT(*) FROM ventas WHERE codigoAutorizacion = :codigo AND id != :exceptoId")
    suspend fun contarCodigo(codigo: String, exceptoId: Long): Int

    // CONTADOR PARA LA BURBUJA DEL ADMINISTRADOR (VENTAS ESPERANDO REVISIÓN)
    @Query("SELECT COUNT(*) FROM ventas WHERE estado = 'EN_REVISION'")
    fun contarPendientesDeRevision(): Flow<Int>

    // CONTADOR PARA LA BURBUJA DEL VENDEDOR (VENTAS QUE LE DEVOLVIERON PARA CORREGIR)
    @Query("SELECT COUNT(*) FROM ventas WHERE vendedorId = :vendedorId AND estado = 'OBSERVADA'")
    fun contarObservadasDeVendedor(vendedorId: Long): Flow<Int>
}
