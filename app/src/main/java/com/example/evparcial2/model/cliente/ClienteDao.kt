package com.example.evparcial2.model.cliente

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    // LISTA DE CLIENTES: PRIMERO LOS QUE VIENEN DE LA API, LUEGO LOS LOCALES DE RESPALDO
    @Query("SELECT * FROM clientes ORDER BY remoteId IS NULL, nombre")
    fun obtenerClientes(): Flow<List<ClienteEntity>>

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun obtenerPorId(id: Long): ClienteEntity?

    @Query("SELECT * FROM clientes WHERE remoteId = :remoteId")
    suspend fun obtenerPorRemoteId(remoteId: Long): ClienteEntity?

    @Insert
    suspend fun insertar(cliente: ClienteEntity): Long

    @Update
    suspend fun actualizar(cliente: ClienteEntity)
}
