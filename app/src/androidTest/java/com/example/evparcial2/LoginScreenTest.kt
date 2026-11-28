package com.example.evparcial2

import android.app.Application
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.evparcial2.model.data.repository.LoginRepository
import com.example.evparcial2.model.usuario.UsuarioDao
import com.example.evparcial2.model.usuario.UsuarioEntity
import com.example.evparcial2.ui.login.LoginScreen
import com.example.evparcial2.ui.login.LoginViewModel
import com.example.evparcial2.ui.theme.EvParcial2Theme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val compose = createComposeRule()

    // DAO FALSO SIN USUARIOS: LA PANTALLA NO TOCA LA BASE DE DATOS REAL
    private val daoVacio = object : UsuarioDao {
        override suspend fun buscarPorUsuario(usuario: String): UsuarioEntity? = null
        override fun observarPorId(id: Long): Flow<UsuarioEntity?> = flowOf(null)
    }

    @Test
    fun ingresarSinDatosMuestraErrorYNoNavega() {
        var navego = false
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
        val vm = LoginViewModel(app, LoginRepository(daoVacio))

        compose.setContent {
            EvParcial2Theme {
                LoginScreen(vm = vm, onIngreso = { navego = true })
            }
        }

        compose.onNodeWithText("Ingresar").performClick()

        // USUARIO Y CONTRASEÑA QUEDAN MARCADOS COMO OBLIGATORIOS
        compose.onAllNodesWithText("Campo obligatorio").assertCountEquals(2)
        assertFalse(navego)
    }
}
