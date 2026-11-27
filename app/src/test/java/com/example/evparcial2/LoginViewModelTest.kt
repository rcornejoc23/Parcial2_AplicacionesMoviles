package com.example.evparcial2

import com.example.evparcial2.data.local.Roles
import com.example.evparcial2.data.local.UsuarioEntity
import com.example.evparcial2.ui.login.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val vendedor = UsuarioEntity(id = 1, usuario = "vendedor1", clave = "venta123", nombre = "Camila", rol = Roles.VENDEDOR)

    /** Reemplaza al repositorio: solo acepta al vendedor de prueba. */
    private val autenticarFalso: suspend (String, String) -> UsuarioEntity? = { u, c ->
        vendedor.takeIf { u == it.usuario && c == it.clave }
    }

    @Before
    fun configurar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun credencialesCorrectasIniciaSesion() {
        var sesion: UsuarioEntity? = null
        val vm = LoginViewModel(autenticarFalso) { sesion = it }

        vm.onUsuario("vendedor1")
        vm.onClave("venta123")
        vm.ingresar()

        assertEquals(vendedor, sesion)
        assertEquals(vendedor, vm.estado.value.ingresado)
        assertNull(vm.estado.value.error)
    }

    @Test
    fun claveIncorrectaMuestraErrorYNoIniciaSesion() {
        var sesion: UsuarioEntity? = null
        val vm = LoginViewModel(autenticarFalso) { sesion = it }

        vm.onUsuario("vendedor1")
        vm.onClave("otra")
        vm.ingresar()

        assertNull(sesion)
        assertNull(vm.estado.value.ingresado)
        assertEquals("Usuario o contraseña incorrectos", vm.estado.value.error)
    }
}
