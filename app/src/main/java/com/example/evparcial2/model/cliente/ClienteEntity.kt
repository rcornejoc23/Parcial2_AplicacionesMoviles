package com.example.evparcial2.model.cliente

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/*
 * CLIENTES FICTICIOS QUE EL VENDEDOR ELIGE AL REGISTRAR UNA VENTA.
 * - LOS QUE VIENEN DE LA API REST TIENEN remoteId (ID EN JSONPLACEHOLDER)
 * - LOS LOCALES DE RESPALDO LO TIENEN EN NULL
 */
@Entity(tableName = "clientes", indices = [Index(value = ["remoteId"], unique = true)])
data class ClienteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rut: String,
    val nombre: String,
    val remoteId: Long? = null,
    val email: String? = null,
    val telefono: String? = null,
    val direccion: String? = null,
    val ciudad: String? = null,
    val empresa: String? = null
)
