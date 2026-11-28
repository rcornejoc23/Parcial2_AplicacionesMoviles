package com.example.evparcial2.model.data.repository

import com.example.evparcial2.model.comision.ComisionDao
import com.example.evparcial2.model.comision.ComisionPorVendedor
import kotlinx.coroutines.flow.Flow

// REPOSITORIO DE COMISIONES SIMULADAS (SE GENERAN EN VentaRepository AL APROBAR UNA VENTA)
class ComisionRepository(
    private val comisionDao: ComisionDao
) {
    fun obtenerComisionesPorVendedor(): Flow<List<ComisionPorVendedor>> =
        comisionDao.obtenerComisionesPorVendedor()
}
