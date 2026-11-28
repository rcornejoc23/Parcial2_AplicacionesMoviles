package com.example.evparcial2

import android.app.Application
import com.example.evparcial2.model.data.repository.LoginRepository
import com.example.evparcial2.model.usuario.Roles
import com.example.evparcial2.model.usuario.UsuarioEntity
import com.example.evparcial2.ui.login.LoginResult
import com.example.evparcial2.ui.login.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val vendedor = UsuarioEntity(
        id = 1, usuario = "vendedor1", clave = "venta123", nombre = "Camila", rol = Roles.VENDEDOR
    )

    // REPOSITORIO CON UN DAO FALSO: SOLO EXISTE EL VENDEDOR DE PRUEBA
    private val repo = LoginRepository(FakeUsuarioDao(listOf(vendedor)))

    private fun crearViewModel() = LoginViewModel(Application(), repo)

    @Before
    fun configurar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun credencialesCorrectasIniciaSesion() {
        var ingresado: UsuarioEntity? = null
        var error: String? = null
        val vm = crearViewModel()

        vm.onUsuarioChange("vendedor1")
        vm.onClaveChange("venta123")
        vm.autenticar(onExito = { ingresado = it }, onError = { error = it })

        assertEquals(vendedor, ingresado)
        assertNull(error)
    }

    @Test
    fun claveIncorrectaMuestraErrorYNoIniciaSesion() {
        var ingresado: UsuarioEntity? = null
        var error: String? = null
        val vm = crearViewModel()

        vm.onUsuarioChange("vendedor1")
        vm.onClaveChange("otra")
        vm.autenticar(onExito = { ingresado = it }, onError = { error = it })

        assertNull(ingresado)
        assertEquals("Contraseña incorrecta", error)
    }

    @Test
    fun camposVaciosMarcanErrorSinConsultarLaBase() {
        var llamado = false
        val vm = crearViewModel()

        vm.autenticar(onExito = { llamado = true }, onError = { llamado = true })

        assertEquals("Campo obligatorio", vm.estado.value.errors.usuario)
        assertEquals("Campo obligatorio", vm.estado.value.errors.clave)
        assertEquals(false, llamado)
    }

    @Test
    fun repositorioDistingueUsuarioInexistente() = runTest {
        assertEquals(LoginResult.UsuarioNoEncontrado, repo.autenticarUsuario("nadie", "123"))
        assertEquals(LoginResult.Exito(vendedor), repo.autenticarUsuario(" vendedor1 ", "venta123"))
    }
}
