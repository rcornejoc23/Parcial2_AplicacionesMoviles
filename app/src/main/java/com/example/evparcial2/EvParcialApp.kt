package com.example.evparcial2

import android.app.Application
import com.example.evparcial2.data.VentasRepository
import com.example.evparcial2.data.local.AppDatabase
import com.example.evparcial2.data.local.UsuarioEntity
import com.example.evparcial2.data.remote.CatalogoApi
import com.example.evparcial2.data.remote.ClientesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Contenedor sencillo de dependencias + sesión del usuario que inició sesión. */
class EvParcialApp : Application() {

    lateinit var repositorio: VentasRepository
        private set

    private val _usuarioActual = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioActual: StateFlow<UsuarioEntity?> = _usuarioActual.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        repositorio = VentasRepository(AppDatabase.crear(this), ClientesApi.crear(), CatalogoApi.crear())
    }

    fun iniciarSesion(usuario: UsuarioEntity) {
        _usuarioActual.value = usuario
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
    }
}
