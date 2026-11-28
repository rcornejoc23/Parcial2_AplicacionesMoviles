package com.example.evparcial2.model.venta

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.evparcial2.model.cliente.ClienteEntity
import com.example.evparcial2.model.convenio.ConvenioEntity
import com.example.evparcial2.model.estado.EstadoEntity
import com.example.evparcial2.model.usuario.UsuarioEntity

// VENTA REGISTRADA POR UN VENDEDOR. LOS PARÁMETROS INICIALIZADOS EN NULL NO SON OBLIGATORIOS
@Entity(
    tableName = "ventas",
    foreignKeys = [
        ForeignKey(entity = UsuarioEntity::class, parentColumns = ["id"], childColumns = ["vendedorId"]),
        ForeignKey(entity = ClienteEntity::class, parentColumns = ["id"], childColumns = ["clienteId"]),
        ForeignKey(entity = ConvenioEntity::class, parentColumns = ["id"], childColumns = ["convenioId"]),
        ForeignKey(entity = EstadoEntity::class, parentColumns = ["codigo"], childColumns = ["estado"])
    ],
    indices = [Index("vendedorId"), Index("clienteId"), Index("convenioId"), Index("estado")]
)
data class VentaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vendedorId: Long,
    val clienteId: Long,
    val convenioId: Long,
    val monto: Long,
    val codigoAutorizacion: String,
    val fechaOperacion: String,
    val rutaComprobante: String?,
    // TEXTO LEÍDO DEL QR DEL COMPROBANTE CON LA CÁMARA (RESPALDO OPCIONAL)
    val contenidoQr: String? = null,
    val observacionVendedor: String,
    val observacionRevisor: String? = null,
    val estado: String,
    val creadaEn: Long,
    val actualizadaEn: Long
)

// FILA "APLANADA" PARA LISTAS Y DETALLE: LA VENTA CON LOS NOMBRES YA RESUELTOS POR LOS JOIN
data class VentaResumen(
    val id: Long,
    val vendedorId: Long,
    val vendedorNombre: String,
    val clienteId: Long,
    val clienteNombre: String,
    val clienteRut: String,
    val convenioId: Long,
    val convenioNombre: String,
    val monto: Long,
    val codigoAutorizacion: String,
    val fechaOperacion: String,
    val rutaComprobante: String?,
    val contenidoQr: String?,
    val observacionVendedor: String,
    val observacionRevisor: String?,
    val estado: String,
    val actualizadaEn: Long
)
