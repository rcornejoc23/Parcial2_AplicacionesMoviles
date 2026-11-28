package com.example.evparcial2.ui.componentes

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.evparcial2.model.estado.EstadoVenta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * ENCABEZADO COMÚN DE TODAS LAS PANTALLAS: FRANJA DEL COLOR PRINCIPAL CON EL TÍTULO ABAJO.
 * - onVolver: SI VIENE, MUESTRA LA FLECHA PARA VOLVER
 * - acciones: BOTONES OPCIONALES A LA DERECHA
 */
@Composable
fun Encabezado(
    titulo: String,
    subtitulo: String? = null,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .height(104.dp)
    ) {
        Row(
            modifier = Modifier.align(Alignment.TopStart).fillMaxWidth().padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onVolver != null) {
                IconButton(onClick = onVolver) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Box(Modifier.weight(1f))
            acciones()
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            subtitulo?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

// SNACKBAR FLOTANTE CON ÍCONO (ÉXITO O AVISO) Y BOTÓN OK, COMO EN EL RESTO DE LA APP
@Composable
fun SnackbarConIcono(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    esError: Boolean = false
) {
    SnackbarHost(hostState = hostState, modifier = modifier.padding(16.dp)) { data ->
        Snackbar(
            containerColor = if (esError) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (esError) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.onPrimaryContainer,
            action = {
                TextButton(onClick = { data.dismiss() }) { Text("OK") }
            }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (esError) Icons.Default.Info else Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(data.visuals.message)
            }
        }
    }
}

// BURBUJA CON UN NÚMERO (NOVEDADES EN LOS MENÚS)
@Composable
fun BurbujaContador(cantidad: Int, modifier: Modifier = Modifier) {
    if (cantidad <= 0) return
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = modifier
    ) {
        Text(
            text = if (cantidad > 99) "99+" else cantidad.toString(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

// ETIQUETA DE COLOR SEGÚN EL ESTADO DE LA VENTA
@Composable
fun EstadoChip(codigo: String, modifier: Modifier = Modifier) {
    val estado = EstadoVenta.desde(codigo)
    val fondo = when (estado) {
        EstadoVenta.BORRADOR -> Color(0xFFE0E0E0)
        EstadoVenta.EN_REVISION -> Color(0xFFFFE9A8)
        EstadoVenta.VALIDADA -> Color(0xFFC8EBC9)
        EstadoVenta.OBSERVADA -> Color(0xFFFFD3A8)
        EstadoVenta.RECHAZADA -> Color(0xFFF6C1C1)
    }
    Box(
        modifier
            .background(fondo, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(estado.etiqueta, style = MaterialTheme.typography.labelMedium, color = Color(0xFF1F1F1F))
    }
}

// MUESTRA LA FOTO DEL COMPROBANTE GUARDADA EN EL ALMACENAMIENTO INTERNO DE LA APP
@Composable
fun FotoComprobante(ruta: String?, modifier: Modifier = Modifier) {
    var imagen by remember(ruta) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(ruta) {
        imagen = ruta?.let { cargarReducida(it) }
    }
    val actual = imagen
    if (actual != null) {
        Image(
            bitmap = actual,
            contentDescription = "Comprobante",
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.AutoMirrored.Filled.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(end = 6.dp)
            )
            Text(
                if (ruta == null) "Sin comprobante adjunto" else "No se pudo cargar el comprobante",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// CARGA LA IMAGEN REDUCIDA (MÁX. 1200 PX) PARA NO LLENAR LA MEMORIA
private suspend fun cargarReducida(ruta: String): ImageBitmap? = withContext(Dispatchers.IO) {
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(ruta, limites)
    if (limites.outWidth <= 0) return@withContext null
    var escala = 1
    while (limites.outWidth / escala > 1200 || limites.outHeight / escala > 1200) escala *= 2
    BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = escala })
        ?.asImageBitmap()
}

// MENSAJE CENTRADO CUANDO NO HAY VENTAS PARA MOSTRAR
@Composable
fun ListaVacia(texto: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.Inbox,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(texto, color = MaterialTheme.colorScheme.outline)
        }
    }
}
