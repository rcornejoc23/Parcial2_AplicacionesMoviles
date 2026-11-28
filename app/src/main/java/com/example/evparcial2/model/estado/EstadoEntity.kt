package com.example.evparcial2.model.estado

import androidx.room.Entity
import androidx.room.PrimaryKey

// TABLA CON LOS ESTADOS POSIBLES DE UNA VENTA (VER EstadoVenta)
@Entity(tableName = "estados")
data class EstadoEntity(
    @PrimaryKey val codigo: String,
    val descripcion: String
)
