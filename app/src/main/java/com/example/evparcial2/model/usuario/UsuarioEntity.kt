package com.example.evparcial2.model.usuario

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// PERFILES QUE PUEDEN ENTRAR A LA APP. EL ROL DEFINE A QUÉ MENÚ LLEGA DESPUÉS DEL LOGIN
@Entity(tableName = "usuarios", indices = [Index(value = ["usuario"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuario: String,
    val clave: String,
    val nombre: String,
    val rol: String
) {
    val esAdministrador: Boolean get() = rol == Roles.ADMINISTRADOR
}

// ROLES QUE SE GUARDAN EN LA COLUMNA usuarios.rol
object Roles {
    const val VENDEDOR = "VENDEDOR"
    const val ADMINISTRADOR = "ADMINISTRADOR"
}
