package com.example.evparcial2.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.evparcial2.data.local.Roles
import com.example.evparcial2.ui.comun.aplicacion
import com.example.evparcial2.ui.comisiones.ComisionesScreen
import com.example.evparcial2.ui.detalle.DetalleVentaScreen
import com.example.evparcial2.ui.digitador.BandejaScreen
import com.example.evparcial2.ui.login.LoginScreen
import com.example.evparcial2.ui.vendedor.ListaVentasScreen
import com.example.evparcial2.ui.vendedor.VentaFormScreen

object Rutas {
    const val LOGIN = "login"
    const val VENDEDOR = "vendedor"
    const val BANDEJA = "bandeja"
    const val COMISIONES = "comisiones"
    const val FORM = "venta_form?ventaId={ventaId}"
    const val DETALLE = "detalle/{ventaId}"

    fun form(ventaId: Long? = null) = if (ventaId == null) "venta_form" else "venta_form?ventaId=$ventaId"
    fun detalle(ventaId: Long) = "detalle/$ventaId"
}

@Composable
fun Navegacion(nav: NavHostController = rememberNavController()) {
    val app = aplicacion()

    fun salir() {
        app.cerrarSesion()
        nav.navigate(Rutas.LOGIN) { popUpTo(0) }
    }

    NavHost(navController = nav, startDestination = Rutas.LOGIN) {
        composable(Rutas.LOGIN) {
            LoginScreen(onIngreso = { usuario ->
                val destino = if (usuario.rol == Roles.DIGITADOR) Rutas.BANDEJA else Rutas.VENDEDOR
                nav.navigate(destino) { popUpTo(Rutas.LOGIN) { inclusive = true } }
            })
        }

        // 1. Vendedor
        composable(Rutas.VENDEDOR) {
            ListaVentasScreen(
                onNuevaVenta = { nav.navigate(Rutas.form()) },
                onAbrirVenta = { nav.navigate(Rutas.detalle(it)) },
                onComisiones = { nav.navigate(Rutas.COMISIONES) },
                onSalir = ::salir
            )
        }
        composable(
            Rutas.FORM,
            arguments = listOf(navArgument("ventaId") { type = NavType.LongType; defaultValue = -1L })
        ) { entrada ->
            val id = entrada.arguments?.getLong("ventaId")?.takeIf { it > 0 }
            VentaFormScreen(ventaId = id, onListo = { nav.popBackStack() })
        }

        // 2. Encargado de digitación
        composable(Rutas.BANDEJA) {
            BandejaScreen(
                onAbrirVenta = { nav.navigate(Rutas.detalle(it)) },
                onComisiones = { nav.navigate(Rutas.COMISIONES) },
                onSalir = ::salir
            )
        }

        // Compartidas
        composable(
            Rutas.DETALLE,
            arguments = listOf(navArgument("ventaId") { type = NavType.LongType })
        ) { entrada ->
            DetalleVentaScreen(
                ventaId = entrada.arguments?.getLong("ventaId") ?: 0L,
                onEditar = { nav.navigate(Rutas.form(it)) },
                onVolver = { nav.popBackStack() }
            )
        }
        composable(Rutas.COMISIONES) {
            ComisionesScreen(onVolver = { nav.popBackStack() })
        }
    }
}
