package com.example.evparcial2

import android.app.Application
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.model.venta.VentaResumen
import com.example.evparcial2.ui.administrador.lista.AdminListaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminListaViewModelTest {

    private fun venta(id: Long, cliente: String, estado: EstadoVenta) = VentaResumen(
        id = id, vendedorId = 1, vendedorNombre = "Camila Rojas",
        clienteId = id, clienteNombre = cliente, clienteRut = "11.111.111-1",
        convenioId = 1, convenioNombre = "Limpieza dental",
        monto = 25_000, codigoAutorizacion = "AUT00$id", fechaOperacion = "2026-11-20",
        rutaComprobante = null, contenidoQr = null, observacionVendedor = "",
        observacionRevisor = null, estado = estado.codigo, actualizadaEn = 0
    )

    // DATOS FALSOS EN LUGAR DE ROOM
    private val ventas = listOf(
        venta(1, "Juan Pérez", EstadoVenta.EN_REVISION),
        venta(2, "María González", EstadoVenta.EN_REVISION),
        venta(3, "Pedro Fuentes", EstadoVenta.VALIDADA)
    )

    private fun crearViewModel() = AdminListaViewModel(Application(), flowOf(ventas))

    @Before
    fun configurar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun porDefectoMuestraSoloLasVentasEnRevision() = runTest {
        val vm = crearViewModel()

        val visibles = vm.ventas.filterNotNull().first()

        assertEquals(listOf(1L, 2L), visibles.map { it.id })
    }

    @Test
    fun busquedaPorClienteYFiltroTodasCombinados() = runTest {
        val vm = crearViewModel()

        vm.onFiltroChange(null)          // "Todas"
        vm.onBusquedaChange("pedro")     // sin importar mayúsculas
        val visibles = vm.ventas.filterNotNull().first()

        assertEquals(listOf(3L), visibles.map { it.id })
    }
}
