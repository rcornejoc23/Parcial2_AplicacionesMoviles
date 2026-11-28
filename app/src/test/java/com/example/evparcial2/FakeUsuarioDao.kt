package com.example.evparcial2

import com.example.evparcial2.model.usuario.UsuarioDao
import com.example.evparcial2.model.usuario.UsuarioEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// DAO FALSO EN MEMORIA PARA PROBAR EL LOGIN SIN ROOM
class FakeUsuarioDao(private val usuarios: List<UsuarioEntity>) : UsuarioDao {
    override suspend fun buscarPorUsuario(usuario: String): UsuarioEntity? =
        usuarios.firstOrNull { it.usuario == usuario }

    override fun observarPorId(id: Long): Flow<UsuarioEntity?> =
        flowOf(usuarios.firstOrNull { it.id == id })
}
