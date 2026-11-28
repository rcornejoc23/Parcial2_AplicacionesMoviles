package com.example.evparcial2.model.convenio

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ConvenioDao {
    // LISTA DE CONVENIOS AGRUPADOS POR CATEGORÍA
    @Query("SELECT * FROM convenios ORDER BY categoria, nombre")
    fun obtenerConvenios(): Flow<List<ConvenioEntity>>

    @Query("SELECT * FROM convenios WHERE id = :id")
    suspend fun obtenerPorId(id: Long): ConvenioEntity?

    @Insert
    suspend fun insertar(convenio: ConvenioEntity): Long

    @Update
    suspend fun actualizar(convenio: ConvenioEntity)
}
