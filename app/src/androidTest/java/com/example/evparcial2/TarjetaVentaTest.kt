package com.example.evparcial2

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.evparcial2.data.local.EstadoVenta
import com.example.evparcial2.data.local.VentaResumen
import com.example.evparcial2.ui.comun.TarjetaVenta
import com.example.evparcial2.ui.theme.EvParcial2Theme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TarjetaVentaTest {

    @get:Rule
    val compose = createComposeRule()

    private val venta = VentaResumen(
        id = 7, vendedorId = 1, vendedorNombre = "Camila Rojas",
        clienteId = 1, clienteNombre = "Juan Pérez", clienteRut = "11.111.111-1",
        convenioId = 1, convenioNombre = "Limpieza dental",
        monto = 25_000, codigoAutorizacion = "AUT123", fechaOperacion = "2026-11-20",
        rutaComprobante = null, contenidoQr = null, observacionVendedor = "",
        observacionRevisor = null, estado = EstadoVenta.EN_REVISION.codigo, actualizadaEn = 0
    )

    @Test
    fun muestraDatosDeLaVentaYResponderAlToque() {
        var abierta = false

        compose.setContent {
            EvParcial2Theme {
                TarjetaVenta(venta, mostrarVendedor = true, onClick = { abierta = true })
            }
        }

        compose.onNodeWithText("#7 · Juan Pérez").assertIsDisplayed()
        compose.onNodeWithText("En revisión").assertIsDisplayed()
        compose.onNodeWithText("25.000", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Vendedor: Camila Rojas").assertIsDisplayed()

        compose.onNodeWithText("Limpieza dental").performClick()
        assertTrue(abierta)
    }
}
