package com.example.evparcial2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.evparcial2.ui.administrador.MenuAdministradorScreen
import com.example.evparcial2.ui.administrador.MenuAdministradorViewModel
import com.example.evparcial2.ui.administrador.lista.AdminListaScreen
import com.example.evparcial2.ui.administrador.lista.AdminListaViewModel
import com.example.evparcial2.ui.comisiones.ComisionScreen
import com.example.evparcial2.ui.comisiones.ComisionViewModel
import com.example.evparcial2.ui.detalle.DetalleVentaScreen
import com.example.evparcial2.ui.detalle.DetalleVentaViewModel
import com.example.evparcial2.ui.login.LoginScreen
import com.example.evparcial2.ui.login.LoginViewModel
import com.example.evparcial2.ui.vendedor.MenuScreen
import com.example.evparcial2.ui.vendedor.MenuViewModel
import com.example.evparcial2.ui.vendedor.form.VentaFormScreen
import com.example.evparcial2.ui.vendedor.form.VentaFormViewModel
import com.example.evparcial2.ui.vendedor.lista.ListaVentasScreen
import com.example.evparcial2.ui.vendedor.lista.VentaListViewModel

/*
 * RUTAS DE LA APP. EL ID DEL USUARIO QUE INICIÓ SESIÓN VIAJA EN CADA RUTA
 * Y LOS VIEWMODEL LO LEEN DESDE SU SavedStateHandle.
 */
object Rutas {
    const val LOGIN = "login_screen"
    const val MENU_VENDEDOR = "vendedor_screen/{usuarioId}"
    const val LISTA_VENDEDOR = "vendedor_lista_screen/{usuarioId}"
    const val FORM_VENDEDOR = "vendedor_form_screen/{usuarioId}?ventaId={ventaId}"
    const val MENU_ADMINISTRADOR = "administrador_screen/{usuarioId}"
    const val LISTA_ADMINISTRADOR = "administrador_lista_screen/{usuarioId}"
    const val DETALLE = "detalle_screen/{usuarioId}/{ventaId}"
    const val COMISIONES = "comisiones_screen/{usuarioId}"

    fun menuVendedor(usuarioId: Long) = "vendedor_screen/$usuarioId"
    fun listaVendedor(usuarioId: Long) = "vendedor_lista_screen/$usuarioId"
    fun formVendedor(usuarioId: Long, ventaId: Long? = null) =
        if (ventaId == null) "vendedor_form_screen/$usuarioId" else "vendedor_form_screen/$usuarioId?ventaId=$ventaId"
    fun menuAdministrador(usuarioId: Long) = "administrador_screen/$usuarioId"
    fun listaAdministrador(usuarioId: Long) = "administrador_lista_screen/$usuarioId"
    fun detalle(usuarioId: Long, ventaId: Long) = "detalle_screen/$usuarioId/$ventaId"
    fun comisiones(usuarioId: Long) = "comisiones_screen/$usuarioId"
}

private val argUsuario = navArgument("usuarioId") { type = NavType.LongType }
private val argVenta = navArgument("ventaId") { type = NavType.LongType }

@Composable
fun AppNav(navController: NavHostController = rememberNavController()) {

    // CERRAR SESIÓN: VUELVE AL LOGIN Y BORRA TODA LA PILA DE PANTALLAS
    fun cerrarSesion() {
        navController.navigate(Rutas.LOGIN) { popUpTo(0) }
    }

    NavHost(
        // LA PANTALLA DE LOGIN ES EL PUNTO DE ACCESO DE LA APP
        navController = navController, startDestination = Rutas.LOGIN
    ) {
        // RUTA DE LA PANTALLA DE LOGIN
        composable(Rutas.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel()
            LoginScreen(vm = loginViewModel, onIngreso = { usuario ->
                val destino = if (usuario.esAdministrador) Rutas.menuAdministrador(usuario.id)
                else Rutas.menuVendedor(usuario.id)
                navController.navigate(destino) { popUpTo(Rutas.LOGIN) { inclusive = true } }
            })
        }

        // ---------- 1. VENDEDOR ----------

        // RUTA AL MENÚ DE OPCIONES DEL VENDEDOR
        composable(Rutas.MENU_VENDEDOR, arguments = listOf(argUsuario)) { entrada ->
            val usuarioId = entrada.arguments?.getLong("usuarioId") ?: 0L
            val menuViewModel: MenuViewModel = viewModel()
            MenuScreen(
                vm = menuViewModel,
                onRegistrarVenta = { navController.navigate(Rutas.formVendedor(usuarioId)) },
                onMisVentas = { navController.navigate(Rutas.listaVendedor(usuarioId)) },
                onComisiones = { navController.navigate(Rutas.comisiones(usuarioId)) },
                onCerrarSesion = ::cerrarSesion
            )
        }

        // RUTA A LA LISTA DE VENTAS DEL VENDEDOR
        composable(Rutas.LISTA_VENDEDOR, arguments = listOf(argUsuario)) { entrada ->
            val usuarioId = entrada.arguments?.getLong("usuarioId") ?: 0L
            val ventaListViewModel: VentaListViewModel = viewModel()
            ListaVentasScreen(
                vm = ventaListViewModel,
                onNuevaVenta = { navController.navigate(Rutas.formVendedor(usuarioId)) },
                onAbrirVenta = { navController.navigate(Rutas.detalle(usuarioId, it)) },
                onVolver = { navController.popBackStack() }
            )
        }

        // RUTA AL FORMULARIO DE VENTA (NUEVA O CORRECCIÓN DE UNA EXISTENTE)
        composable(
            Rutas.FORM_VENDEDOR,
            arguments = listOf(argUsuario, navArgument("ventaId") { type = NavType.LongType; defaultValue = -1L })
        ) {
            val ventaFormViewModel: VentaFormViewModel = viewModel()
            VentaFormScreen(vm = ventaFormViewModel, onListo = { navController.popBackStack() })
        }

        // ---------- 2. ADMINISTRADOR ----------

        // RUTA AL MENÚ DEL ADMINISTRADOR
        composable(Rutas.MENU_ADMINISTRADOR, arguments = listOf(argUsuario)) { entrada ->
            val usuarioId = entrada.arguments?.getLong("usuarioId") ?: 0L
            val menuViewModel: MenuAdministradorViewModel = viewModel()
            MenuAdministradorScreen(
                vm = menuViewModel,
                onVentasRecibidas = { navController.navigate(Rutas.listaAdministrador(usuarioId)) },
                onComisiones = { navController.navigate(Rutas.comisiones(usuarioId)) },
                onCerrarSesion = ::cerrarSesion
            )
        }

        // RUTA A LAS VENTAS RECIBIDAS POR EL ADMINISTRADOR
        composable(Rutas.LISTA_ADMINISTRADOR, arguments = listOf(argUsuario)) { entrada ->
            val usuarioId = entrada.arguments?.getLong("usuarioId") ?: 0L
            val adminListaViewModel: AdminListaViewModel = viewModel()
            AdminListaScreen(
                vm = adminListaViewModel,
                onAbrirVenta = { navController.navigate(Rutas.detalle(usuarioId, it)) },
                onVolver = { navController.popBackStack() }
            )
        }

        // ---------- COMPARTIDAS ----------

        // RUTA AL DETALLE DE LA VENTA (EL VENDEDOR LA CORRIGE, EL ADMINISTRADOR LA VALIDA)
        composable(Rutas.DETALLE, arguments = listOf(argUsuario, argVenta)) { entrada ->
            val usuarioId = entrada.arguments?.getLong("usuarioId") ?: 0L
            val detalleViewModel: DetalleVentaViewModel = viewModel()
            DetalleVentaScreen(
                vm = detalleViewModel,
                onEditar = { navController.navigate(Rutas.formVendedor(usuarioId, it)) },
                onVolver = { navController.popBackStack() }
            )
        }

        // RUTA A LA PANTALLA DE COMISIONES
        composable(Rutas.COMISIONES, arguments = listOf(argUsuario)) {
            val comisionViewModel: ComisionViewModel = viewModel()
            ComisionScreen(vm = comisionViewModel, onVolver = { navController.popBackStack() })
        }
    }
}
