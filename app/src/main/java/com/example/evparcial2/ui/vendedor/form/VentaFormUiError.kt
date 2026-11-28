package com.example.evparcial2.ui.vendedor.form

// ERRORES DE VALIDACIÓN DE LOS CAMPOS DEL FORMULARIO (NULL = SIN ERROR)
data class VentaFormUiError(
    val cliente: String? = null,
    val convenio: String? = null,
    val fechaOperacion: String? = null,
    val monto: String? = null,
    val codigoAutorizacion: String? = null,
    val comprobante: String? = null
)
