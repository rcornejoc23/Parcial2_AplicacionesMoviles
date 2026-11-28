package com.example.evparcial2.ui.vendedor.lista

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.evparcial2.model.data.local.AppDatabase
import com.example.evparcial2.model.data.repository.VentaRepository
import com.example.evparcial2.model.venta.VentaResumen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// LISTA DE VENTAS DEL VENDEDOR QUE INICIÓ SESIÓN (SU ID LLEGA POR LA RUTA)
class VentaListViewModel(app: Application, savedStateHandle: SavedStateHandle) : AndroidViewModel(app) {

    private val vendedorId: Long = savedStateHandle["usuarioId"] ?: 0L

    private val repo = VentaRepository(AppDatabase.getDatabase(app))

    // NULL MIENTRAS CARGA, PARA NO MOSTRAR "AÚN NO REGISTRAS VENTAS" ANTES DE TIEMPO
    val ventas: StateFlow<List<VentaResumen>?> = repo.obtenerVentasPorVendedor(vendedorId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
