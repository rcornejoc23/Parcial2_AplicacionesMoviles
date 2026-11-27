package com.example.evparcial2.ui.vendedor

import com.example.evparcial2.data.local.ClienteEntity
import com.example.evparcial2.data.local.EstadoVenta
import java.time.LocalDate

data class VentaUiState(
    val clienteId: Long? = null,
    val convenioId: Long? = null,
    val fechaOperacion: String = LocalDate.now().toString(),
    val monto: String = "",
    val codigoAutorizacion: String = "",
    val observaciones: String = "",
    val rutaComprobante: String? = null,
    val contenidoQr: String? = null,

    // Estado de la venta cuando se está corrigiendo una existente
    val estado: EstadoVenta = EstadoVenta.BORRADOR,
    val observacionRevisor: String? = null,

    val clienteError: String? = null,
    val convenioError: String? = null,
    val fechaOperacionError: String? = null,
    val montoError: String? = null,
    val codigoError: String? = null,
    val comprobanteError: String? = null,

    // API REST de clientes
    val sincronizandoClientes: Boolean = false,
    val fichaCliente: ClienteEntity? = null,

    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val terminado: Boolean = false
)
