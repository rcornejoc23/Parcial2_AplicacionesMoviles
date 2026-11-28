package com.example.evparcial2.model.historial

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.evparcial2.model.venta.VentaEntity

// CADA CAMBIO DE ESTADO QUEDA REGISTRADO PARA LA TRAZABILIDAD
@Entity(
    tableName = "historial",
    foreignKeys = [ForeignKey(
        entity = VentaEntity::class, parentColumns = ["id"], childColumns = ["ventaId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("ventaId")]
)
data class HistorialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ventaId: Long,
    val estadoAnterior: String?,
    val estadoNuevo: String,
    val usuarioId: Long,
    val comentario: String?,
    val fecha: Long
)

// FILA DEL HISTORIAL CON EL NOMBRE DE QUIEN HIZO EL CAMBIO
data class HistorialItem(
    val id: Long,
    val estadoAnterior: String?,
    val estadoNuevo: String,
    val usuarioNombre: String,
    val comentario: String?,
    val fecha: Long
)
