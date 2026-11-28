package com.example.evparcial2.ui.vendedor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.evparcial2.model.data.local.AppDatabase
import com.example.evparcial2.model.data.repository.LoginRepository
import com.example.evparcial2.model.data.repository.VentaRepository
import com.example.evparcial2.model.usuario.UsuarioEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// MENÚ DEL VENDEDOR. EL ID DEL USUARIO LLEGA POR LA RUTA (SavedStateHandle)
class MenuViewModel(app: Application, savedStateHandle: SavedStateHandle) : AndroidViewModel(app) {

    private val usuarioId: Long = savedStateHandle["usuarioId"] ?: 0L
    private val db = AppDatabase.getDatabase(app)

    val usuario: StateFlow<UsuarioEntity?> = LoginRepository(db.usuarioDao())
        .observarUsuario(usuarioId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // VENTAS QUE EL ADMINISTRADOR LE DEVOLVIÓ PARA CORREGIR (BURBUJA DEL MENÚ)
    val cantidadObservadas: StateFlow<Int> = VentaRepository(db)
        .contarObservadasDeVendedor(usuarioId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}
