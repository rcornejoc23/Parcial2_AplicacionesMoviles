package com.example.evparcial2.model.usuario

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    // BUSCA UN USUARIO POR SU NOMBRE DE USUARIO (PARA EL LOGIN)
    @Query("SELECT * FROM usuarios WHERE usuario = :usuario LIMIT 1")
    suspend fun buscarPorUsuario(usuario: String): UsuarioEntity?

    // OBSERVA AL USUARIO QUE INICIÓ SESIÓN (LAS PANTALLAS RECIBEN SU ID POR LA RUTA)
    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun observarPorId(id: Long): Flow<UsuarioEntity?>
}
