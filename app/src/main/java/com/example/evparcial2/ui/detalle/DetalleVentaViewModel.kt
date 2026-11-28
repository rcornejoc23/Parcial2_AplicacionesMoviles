package com.example.evparcial2.ui.detalle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.evparcial2.metodosAux.Validaciones
import com.example.evparcial2.model.data.local.AppDatabase
import com.example.evparcial2.model.data.repository.LoginRepository
import com.example.evparcial2.model.data.repository.VentaRepository
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.model.historial.HistorialItem
import com.example.evparcial2.model.usuario.UsuarioEntity
import com.example.evparcial2.model.venta.VentaResumen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
 * DETALLE DE UNA VENTA. LO USAN AMBOS PERFILES:
 * - VENDEDOR: VE EL ESTADO Y PUEDE CORREGIRLA SI FUE OBSERVADA
 * - ADMINISTRADOR: VALIDA EL CÓDIGO Y APRUEBA, OBSERVA O RECHAZA
 * EL ID DEL USUARIO Y DE LA VENTA LLEGAN POR LA RUTA (SavedStateHandle)
 */
class DetalleVentaViewModel(app: Application, savedStateHandle: SavedStateHandle) : AndroidViewModel(app) {

    private val usuarioId: Long = savedStateHandle["usuarioId"] ?: 0L
    val ventaId: Long = savedStateHandle["ventaId"] ?: 0L

    private val db = AppDatabase.getDatabase(app)
    private val repo = VentaRepository(db)

    val usuario: StateFlow<UsuarioEntity?> = LoginRepository(db.usuarioDao())
        .observarUsuario(usuarioId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val venta: StateFlow<VentaResumen?> = repo.observarResumen(ventaId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val historial: StateFlow<List<HistorialItem>> = repo.obtenerHistorial(ventaId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _revision = MutableStateFlow(RevisionUiState())
    val revision: StateFlow<RevisionUiState> = _revision.asStateFlow()

    fun onComentarioChange(texto: String) = _revision.update { it.copy(comentario = texto, comentarioError = null) }
    fun mensajeMostrado() = _revision.update { it.copy(mensaje = null) }

    // REVISA EL FORMATO DEL CÓDIGO Y QUE NO SE REPITA EN OTRA VENTA
    fun validarCodigo() {
        val codigo = venta.value?.codigoAutorizacion ?: return
        viewModelScope.launch {
            val (ok, detalle) = when {
                !Validaciones.codigoAutorizacionValido(codigo) -> false to "Formato inválido (6 a 10 letras o números)"
                repo.codigoRepetido(codigo, ventaId) -> false to "El código ya existe en otra venta"
                else -> true to "Código con formato correcto y sin duplicados"
            }
            _revision.update { it.copy(codigoOk = ok, codigoDetalle = detalle) }
        }
    }

    // APROBAR, OBSERVAR O RECHAZAR. OBSERVAR Y RECHAZAR EXIGEN ESCRIBIR EL MOTIVO
    fun resolver(decision: EstadoVenta) {
        val revisor = usuario.value ?: return
        val comentario = _revision.value.comentario
        if (decision != EstadoVenta.VALIDADA && comentario.isBlank()) {
            _revision.update { it.copy(comentarioError = "Escribe el motivo para ${decision.etiqueta.lowercase()}") }
            return
        }
        _revision.update { it.copy(procesando = true) }
        viewModelScope.launch {
            runCatching { repo.resolver(ventaId, revisor, decision, comentario) }
                .onSuccess { _revision.value = RevisionUiState(mensaje = "Venta marcada como ${decision.etiqueta}") }
                .onFailure { e -> _revision.update { it.copy(procesando = false, mensaje = e.message) } }
        }
    }
}
