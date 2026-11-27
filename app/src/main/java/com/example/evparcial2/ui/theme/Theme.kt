package com.example.evparcial2.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Modo claro: botones azul marino sobre fondo claro, tarjetas celestes.
private val LightColorScheme = lightColorScheme(
    primary = AzulMarino,
    onPrimary = Blanco,
    primaryContainer = AzulClaro,
    onPrimaryContainer = TextoOscuro,

    secondary = AzulMedio,
    onSecondary = Blanco,
    secondaryContainer = Celeste,
    onSecondaryContainer = TextoOscuro,

    tertiary = Verde,
    onTertiary = Blanco,
    tertiaryContainer = VerdeSuave,
    onTertiaryContainer = TextoOscuro,

    background = FondoClaro,
    onBackground = TextoOscuro,
    surface = FondoClaro,
    onSurface = TextoOscuro,
    surfaceVariant = Celeste,
    onSurfaceVariant = GrisTexto,
    surfaceContainerLowest = Blanco,
    surfaceContainerLow = Blanco,
    surfaceContainer = Celeste,
    surfaceContainerHigh = Celeste,
    surfaceContainerHighest = AzulClaro,

    outline = GrisTexto,
    outlineVariant = GrisBorde,

    error = ErrorRojo,
    onError = Blanco
)

// Modo oscuro: azul suave sobre fondo noche.
private val DarkColorScheme = darkColorScheme(
    primary = AzulNoche,
    onPrimary = NocheAzul,
    primaryContainer = AzulMarino,
    onPrimaryContainer = TextoNoche,

    secondary = AzulNoche,
    onSecondary = NocheAzul,
    secondaryContainer = NocheContenedorAlto,
    onSecondaryContainer = TextoNoche,

    tertiary = VerdeSuave,
    onTertiary = NocheAzul,

    background = NocheAzul,
    onBackground = TextoNoche,
    surface = NocheAzul,
    onSurface = TextoNoche,
    surfaceVariant = NocheContenedor,
    onSurfaceVariant = TextoNocheTenue,
    surfaceContainerLowest = NocheAzul,
    surfaceContainerLow = NocheSuperficie,
    surfaceContainer = NocheSuperficie,
    surfaceContainerHigh = NocheContenedor,
    surfaceContainerHighest = NocheContenedorAlto,

    outline = TextoNocheTenue,
    outlineVariant = NocheContenedorAlto,

    error = ErrorRojoClaro,
    onError = NocheAzul
)

@Composable
fun EvParcial2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Desactivado para que se use la paleta de la app
    // en vez de los colores del fondo de pantalla del teléfono.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
