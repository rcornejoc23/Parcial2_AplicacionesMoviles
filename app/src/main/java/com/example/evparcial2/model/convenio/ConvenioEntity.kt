package com.example.evparcial2.model.convenio

import androidx.room.Entity
import androidx.room.PrimaryKey

// CATÁLOGO DE CONVENIOS / SERVICIOS. EL PORCENTAJE SE USA PARA LA COMISIÓN SIMULADA
@Entity(tableName = "convenios")
data class ConvenioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val porcentajeComision: Double
)
