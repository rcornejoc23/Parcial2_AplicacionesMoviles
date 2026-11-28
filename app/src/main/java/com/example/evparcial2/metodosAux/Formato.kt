package com.example.evparcial2.metodosAux

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// MÉTODOS AUXILIARES PARA MOSTRAR MONTOS Y FECHAS EN LA UI

private val formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))

// 25000 -> "$25.000"
fun pesos(monto: Long): String = "$" + formatoPesos.format(monto)

// MILISEGUNDOS -> "28-11-2026 14:30"
fun fechaHora(millis: Long): String =
    SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date(millis))
