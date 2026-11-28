package com.example.evparcial2.ui.detalle

// ESTADO DEL PANEL DE VALIDACIÓN DEL ADMINISTRADOR
data class RevisionUiState(
    val comentario: String = "",
    val comentarioError: String? = null,
    // RESULTADO DE "VALIDAR CÓDIGO": NULL = AÚN NO SE REVISA
    val codigoOk: Boolean? = null,
    val codigoDetalle: String? = null,
    val procesando: Boolean = false,
    val mensaje: String? = null
)
