package com.example.evparcial2.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Perfiles que pueden entrar a la app. rol = "VENDEDOR" o "DIGITADOR". */
@Entity(tableName = "usuarios", indices = [Index(value = ["usuario"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuario: String,
    val clave: String,
    val nombre: String,
    val rol: String
)

/**
 * Clientes ficticios que el vendedor elige al registrar una venta.
 * Los que vienen de la API REST tienen remoteId (id en jsonplaceholder);
 * los locales de respaldo lo tienen en null.
 */
@Entity(tableName = "clientes", indices = [Index(value = ["remoteId"], unique = true)])
data class ClienteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rut: String,
    val nombre: String,
    val remoteId: Long? = null,
    val email: String? = null,
    val telefono: String? = null,
    val direccion: String? = null,
    val ciudad: String? = null,
    val empresa: String? = null
)

/** Catálogo de convenios / servicios. El porcentaje se usa para la comisión simulada. */
@Entity(tableName = "convenios")
data class ConvenioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val porcentajeComision: Double
)

/** Tabla de estados posibles de una venta (ver [EstadoVenta]). */
@Entity(tableName = "estados")
data class EstadoEntity(
    @PrimaryKey val codigo: String,
    val descripcion: String
)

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
    /** Texto leído del QR del comprobante con la cámara (respaldo opcional). */
    val contenidoQr: String? = null,
    val observacionVendedor: String,
    val observacionRevisor: String? = null,
    val estado: String,
    val creadaEn: Long,
    val actualizadaEn: Long
)

/** Cada cambio de estado queda registrado para la trazabilidad. */
@Entity(
    tableName = "historial",
    foreignKeys = [ForeignKey(
        entity = VentaEntity::class, parentColumns = ["id"], childColumns = ["ventaId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("ventaId")]
)
data class HistorialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ventaId: Long,
    val estadoAnterior: String?,
    val estadoNuevo: String,
    val usuarioId: Long,
    val comentario: String?,
    val fecha: Long
)

/** Comisión simulada: se genera una sola vez cuando la venta es aprobada. */
@Entity(
    tableName = "comisiones",
    indices = [Index(value = ["ventaId"], unique = true), Index("vendedorId")]
)
data class ComisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ventaId: Long,
    val vendedorId: Long,
    val porcentaje: Double,
    val monto: Long,
    val fecha: Long
)
