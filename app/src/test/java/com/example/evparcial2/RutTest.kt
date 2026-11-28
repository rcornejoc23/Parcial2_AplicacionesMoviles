package com.example.evparcial2

import com.example.evparcial2.metodosAux.Rut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RutTest {

    @Test
    fun digitoVerificadorDeRutsConocidos() {
        assertEquals('1', Rut.digitoVerificador(11_111_111))
        assertEquals('5', Rut.digitoVerificador(12_345_678))
        assertEquals('K', Rut.digitoVerificador(10_000_013))
    }

    @Test
    fun rutFicticioEsEstableYConFormato() {
        val rut = Rut.ficticioPara(3)
        assertEquals(rut, Rut.ficticioPara(3))
        assertTrue(rut, Regex("""^\d{1,2}\.\d{3}\.\d{3}-[0-9K]$""").matches(rut))
    }
}
