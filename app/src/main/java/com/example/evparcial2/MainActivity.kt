package com.example.evparcial2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.evparcial2.ui.navegacion.Navegacion
import com.example.evparcial2.ui.theme.EvParcial2Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            EvParcial2Theme {
                Navegacion()
            }
        }
    }
}
