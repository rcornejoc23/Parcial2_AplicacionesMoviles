package com.example.evparcial2.metodosAux

/**
 * La API no trae RUT, así que a cada cliente remoto se le asigna uno ficticio,
 * siempre el mismo para el mismo id y con dígito verificador válido (módulo 11).
 */
object Rut {

    fun ficticioPara(idRemoto: Long): String {
        val cuerpo = 10_000_000 + (idRemoto * 1_234_567) % 15_000_000
        return formatear(cuerpo, digitoVerificador(cuerpo))
    }

    fun digitoVerificador(cuerpo: Long): Char {
        var suma = 0L
        var factor = 2
        var resto = cuerpo
        while (resto > 0) {
            suma += (resto % 10) * factor
            resto /= 10
            factor = if (factor == 7) 2 else factor + 1
        }
        return when (val dv = 11 - (suma % 11).toInt()) {
            11 -> '0'
            10 -> 'K'
            else -> '0' + dv
        }
    }

    private fun formatear(cuerpo: Long, dv: Char): String =
        "%,d".format(java.util.Locale.GERMANY, cuerpo) + "-" + dv
}
