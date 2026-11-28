package com.example.evparcial2.model.comision

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ComisionDao {
    // IGNORE: SI LA VENTA YA TENÍA COMISIÓN NO SE DUPLICA
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(comision: ComisionEntity)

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
    fun obtenerComisionesPorVendedor(): Flow<List<ComisionPorVendedor>>
}
