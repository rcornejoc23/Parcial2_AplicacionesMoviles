package com.example.evparcial2.ui.comisiones

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.evparcial2.model.comision.ComisionPorVendedor
import com.example.evparcial2.model.data.local.AppDatabase
import com.example.evparcial2.model.data.repository.ComisionRepository
import com.example.evparcial2.model.data.repository.LoginRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn

// COMISIONES SIMULADAS. EL ID DEL USUARIO LLEGA POR LA RUTA (SavedStateHandle)
class ComisionViewModel(app: Application, savedStateHandle: SavedStateHandle) : AndroidViewModel(app) {

    private val usuarioId: Long = savedStateHandle["usuarioId"] ?: 0L
    private val db = AppDatabase.getDatabase(app)

    // EL VENDEDOR VE SOLO LO SUYO; EL ADMINISTRADOR VE EL RESUMEN DE TODOS
    val filas: StateFlow<List<ComisionPorVendedor>> = combine(
        LoginRepository(db.usuarioDao()).observarUsuario(usuarioId).filterNotNull(),
        ComisionRepository(db.comisionDao()).obtenerComisionesPorVendedor()
    ) { usuario, lista ->
        if (usuario.esAdministrador) lista else lista.filter { it.vendedorId == usuario.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
