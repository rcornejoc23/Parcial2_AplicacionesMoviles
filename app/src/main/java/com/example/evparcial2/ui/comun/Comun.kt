package com.example.evparcial2.ui.comun

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.evparcial2.EvParcialApp
import com.example.evparcial2.data.local.EstadoVenta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun aplicacion(): EvParcialApp = LocalContext.current.applicationContext as EvParcialApp

private val formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))

fun pesos(monto: Long): String = "$" + formatoPesos.format(monto)

fun fechaHora(millis: Long): String =
    SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date(millis))

/** Etiqueta de color según el estado de la venta. */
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

/** Muestra la foto del comprobante guardada en el almacenamiento interno de la app. */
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
        Text(
            if (ruta == null) "Sin comprobante adjunto" else "No se pudo cargar el comprobante",
            style = MaterialTheme.typography.bodySmall,
            modifier = modifier
        )
    }
}

private suspend fun cargarReducida(ruta: String): ImageBitmap? = withContext(Dispatchers.IO) {
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(ruta, limites)
    if (limites.outWidth <= 0) return@withContext null
    var escala = 1
    while (limites.outWidth / escala > 1200 || limites.outHeight / escala > 1200) escala *= 2
    BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = escala })
        ?.asImageBitmap()
}

/** Tarjeta de una venta en las listas del vendedor y del administrador. */
@Composable
fun TarjetaVenta(
    venta: com.example.evparcial2.data.local.VentaResumen,
    mostrarVendedor: Boolean,
    onClick: () -> Unit
) {
    androidx.compose.material3.Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Column(Modifier.padding(12.dp)) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "#${venta.id} · ${venta.clienteNombre}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                EstadoChip(venta.estado)
            }
            Text(venta.convenioNombre, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${pesos(venta.monto)} · Cód. ${venta.codigoAutorizacion.ifBlank { "—" }} · ${venta.fechaOperacion}",
                style = MaterialTheme.typography.bodySmall
            )
            if (mostrarVendedor) {
                Text("Vendedor: ${venta.vendedorNombre}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
