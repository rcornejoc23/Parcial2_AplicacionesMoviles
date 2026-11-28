package com.example.evparcial2.metodosAux

// REGLAS DE VALIDACIÓN COMPARTIDAS POR EL VENDEDOR (AL REGISTRAR) Y EL ADMINISTRADOR (AL REVISAR)
object Validaciones {

    // CÓDIGO DE AUTORIZACIÓN: 6 A 10 LETRAS MAYÚSCULAS O NÚMEROS
    val CODIGO_AUTORIZACION = Regex("^[A-Z0-9]{6,10}$")

    fun codigoAutorizacionValido(codigo: String): Boolean = CODIGO_AUTORIZACION.matches(codigo)
}
