package com.example.evparcial2.ui.administrador.lista

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.evparcial2.model.data.local.AppDatabase
import com.example.evparcial2.model.data.repository.VentaRepository
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.model.venta.VentaResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/*
 * VENTAS RECIBIDAS POR EL ADMINISTRADOR, CON FILTRO POR ESTADO Y BÚSQUEDA.
 * EL CONSTRUCTOR INTERNO RECIBE EL FLUJO DE VENTAS PARA PROBAR EL FILTRO SIN ROOM.
 */
class AdminListaViewModel internal constructor(
    app: Application,
    ventasRecibidas: Flow<List<VentaResumen>>
) : AndroidViewModel(app) {

    constructor(app: Application) : this(
        app = app,
        ventasRecibidas = VentaRepository(AppDatabase.getDatabase(app)).obtenerVentasRecibidas()
    )

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    // POR DEFECTO SE MUESTRAN LAS PENDIENTES, QUE ES LO QUE EL ADMINISTRADOR DEBE REVISAR
    private val _filtro = MutableStateFlow<EstadoVenta?>(EstadoVenta.EN_REVISION)
    val filtro: StateFlow<EstadoVenta?> = _filtro.asStateFlow()

    // SE COMBINAN LAS VENTAS CON EL FILTRO Y LA BÚSQUEDA. NULL MIENTRAS CARGA
    val ventas: StateFlow<List<VentaResumen>?> =
        combine(ventasRecibidas, _busqueda, _filtro) { todas, texto, estado ->
            val q = texto.trim().lowercase()
            todas.filter { v ->
                (estado == null || v.estado == estado.codigo) &&
                    (q.isEmpty() || listOf(
                        v.clienteNombre, v.clienteRut, v.convenioNombre,
                        v.vendedorNombre, v.codigoAutorizacion, "#${v.id}"
                    ).any { it.lowercase().contains(q) })
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onBusquedaChange(texto: String) { _busqueda.value = texto }
    fun onFiltroChange(estado: EstadoVenta?) { _filtro.value = estado }
}
