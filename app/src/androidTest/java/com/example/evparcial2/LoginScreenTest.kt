package com.example.evparcial2

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.evparcial2.ui.login.LoginScreen
import com.example.evparcial2.ui.login.LoginViewModel
import com.example.evparcial2.ui.theme.EvParcial2Theme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun ingresarSinDatosMuestraErrorYNoNavega() {
        var navego = false
        // ViewModel con autenticación falsa: no toca la base de datos
        val vm = LoginViewModel(autenticar = { _, _ -> null }, iniciarSesion = {})

        compose.setContent {
            EvParcial2Theme {
                LoginScreen(onIngreso = { navego = true }, vm = vm)
            }
        }

        compose.onNodeWithText("Ingresar").performClick()

        compose.onNodeWithText("Ingresa usuario y contraseña").assertIsDisplayed()
        assertFalse(navego)
    }
}
