package com.example.evparcial2.ui.vendedor.form

import com.example.evparcial2.model.cliente.ClienteEntity
import com.example.evparcial2.model.estado.EstadoVenta
import java.time.LocalDate

/*
 * ESTADO DEL FORMULARIO DE VENTA. SOLO ESTOS PARÁMETROS VAN AL FORM; EL RESTO
 * (VENDEDOR, FECHAS DE CREACIÓN Y ACTUALIZACIÓN, ESTADO) LO COMPLETA EL SISTEMA.
 */
data class VentaFormUiState(
    val clienteId: Long? = null,
    val convenioId: Long? = null,
    val fechaOperacion: String = LocalDate.now().toString(),
    val monto: String = "",
    val codigoAutorizacion: String = "",
    val observaciones: String = "",
    val rutaComprobante: String? = null,
    val contenidoQr: String? = null,

    // ESTADO DE LA VENTA CUANDO SE ESTÁ CORRIGIENDO UNA EXISTENTE
    val estado: EstadoVenta = EstadoVenta.BORRADOR,
    val observacionRevisor: String? = null,

    // ERRORES DE VALIDACIÓN DE CADA CAMPO
    val errors: VentaFormUiError = VentaFormUiError(),

    // API REST DE CLIENTES Y MICROSERVICIO DE CONVENIOS
    val sincronizando: Boolean = false,
    val fichaCliente: ClienteEntity? = null,

    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val terminado: Boolean = false
)
