package com.example.evparcial2.model.estado

/*
 * ESTADOS DEL FLUJO DE UNA VENTA.
 * EL CÓDIGO ES LO QUE SE GUARDA EN LA COLUMNA ventas.estado Y EN LA TABLA "estados".
 */
enum class EstadoVenta(val codigo: String, val etiqueta: String) {
    BORRADOR("BORRADOR", "Borrador"),
    EN_REVISION("EN_REVISION", "En revisión"),
    VALIDADA("VALIDADA", "Validada"),
    OBSERVADA("OBSERVADA", "Observada"),
    RECHAZADA("RECHAZADA", "Rechazada");

    // EL VENDEDOR SOLO PUEDE MODIFICAR VENTAS QUE NO HA ENVIADO O QUE LE DEVOLVIERON
    val editablePorVendedor: Boolean get() = this == BORRADOR || this == OBSERVADA

    companion object {
        fun desde(codigo: String): EstadoVenta =
            entries.firstOrNull { it.codigo == codigo } ?: BORRADOR
    }
}
