package com.example.evparcial2.data.local

/**
 * Estados del flujo. El código es lo que se guarda en la columna ventas.estado
 * y en la tabla "estados".
 */
enum class EstadoVenta(val codigo: String, val etiqueta: String) {
    BORRADOR("BORRADOR", "Borrador"),
    EN_REVISION("EN_REVISION", "En revisión"),
    VALIDADA("VALIDADA", "Validada"),
    OBSERVADA("OBSERVADA", "Observada"),
    RECHAZADA("RECHAZADA", "Rechazada");

    /** El vendedor solo puede modificar ventas que no ha enviado o que le devolvieron. */
    val editablePorVendedor: Boolean get() = this == BORRADOR || this == OBSERVADA

    companion object {
        fun desde(codigo: String): EstadoVenta =
            entries.firstOrNull { it.codigo == codigo } ?: BORRADOR
    }
}

object Roles {
    const val VENDEDOR = "VENDEDOR"
    const val DIGITADOR = "DIGITADOR"
}
