package com.example.evparcial2.model.historial

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialDao {
    @Insert
    suspend fun insertar(item: HistorialEntity)

    // HISTORIAL DE UNA VENTA, DEL CAMBIO MÁS RECIENTE AL MÁS ANTIGUO
    @Query(
        """
        SELECT h.id, h.estadoAnterior, h.estadoNuevo, u.nombre AS usuarioNombre, h.comentario, h.fecha
        FROM historial h JOIN usuarios u ON u.id = h.usuarioId
        WHERE h.ventaId = :ventaId ORDER BY h.fecha DESC, h.id DESC
        """
    )
    fun obtenerHistorial(ventaId: Long): Flow<List<HistorialItem>>
}
