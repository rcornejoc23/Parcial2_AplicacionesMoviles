package com.example.evparcial2.ui.componentes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

// OPCIÓN DE LOS MENÚS DEL VENDEDOR Y DEL ADMINISTRADOR, CON ÍCONO Y BURBUJA OPCIONAL
@Composable
fun OpcionMenu(
    texto: String,
    icono: ImageVector,
    onClick: () -> Unit,
    contador: Int = 0,
    detalle: String? = null
) {
    NavigationDrawerItem(
        label = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(texto)
                    if (contador > 0) {
                        Spacer(Modifier.width(8.dp))
                        BurbujaContador(contador)
                    }
                }
                detalle?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                }
            }
        },
        selected = false,
        onClick = onClick,
        icon = { Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}
