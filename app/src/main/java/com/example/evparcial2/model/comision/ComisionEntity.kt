package com.example.evparcial2.model.comision

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// COMISIÓN SIMULADA: SE GENERA UNA SOLA VEZ CUANDO LA VENTA ES APROBADA
@Entity(
    tableName = "comisiones",
    indices = [Index(value = ["ventaId"], unique = true), Index("vendedorId")]
)
data class ComisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ventaId: Long,
    val vendedorId: Long,
    val porcentaje: Double,
    val monto: Long,
    val fecha: Long
)

// RESUMEN DE COMISIONES AGRUPADO POR VENDEDOR
data class ComisionPorVendedor(
    val vendedorId: Long,
    val vendedorNombre: String,
    val cantidadVentas: Int,
    val totalVendido: Long,
    val totalComision: Long
)
