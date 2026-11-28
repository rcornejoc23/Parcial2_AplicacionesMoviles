package com.example.evparcial2.model.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.evparcial2.model.cliente.ClienteDao
import com.example.evparcial2.model.cliente.ClienteEntity
import com.example.evparcial2.model.comision.ComisionDao
import com.example.evparcial2.model.comision.ComisionEntity
import com.example.evparcial2.model.convenio.ConvenioDao
import com.example.evparcial2.model.convenio.ConvenioEntity
import com.example.evparcial2.model.estado.EstadoEntity
import com.example.evparcial2.model.estado.EstadoVenta
import com.example.evparcial2.model.historial.HistorialDao
import com.example.evparcial2.model.historial.HistorialEntity
import com.example.evparcial2.model.usuario.Roles
import com.example.evparcial2.model.usuario.UsuarioDao
import com.example.evparcial2.model.usuario.UsuarioEntity
import com.example.evparcial2.model.venta.VentaDao
import com.example.evparcial2.model.venta.VentaEntity

// BASE DE DATOS DE LA APLICACIÓN (ROOM)
@Database(
    entities = [
        UsuarioEntity::class,
        ClienteEntity::class,
        ConvenioEntity::class,
        EstadoEntity::class,
        VentaEntity::class,
        HistorialEntity::class,
        ComisionEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun clienteDao(): ClienteDao
    abstract fun convenioDao(): ConvenioDao
    abstract fun ventaDao(): VentaDao
    abstract fun historialDao(): HistorialDao
    abstract fun comisionDao(): ComisionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // UNA SOLA INSTANCIA DE LA BASE PARA TODA LA APP
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ventas.db"
                )
                    .addCallback(DatabaseCallback)
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        // v2: EL USUARIO DEL ADMINISTRADOR PASÓ DE "digitador" A "admin"
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE usuarios SET usuario = 'admin' WHERE usuario = 'digitador'")
            }
        }

        // v3: EL ROL "DIGITADOR" PASÓ A LLAMARSE "ADMINISTRADOR".
        // ASÍ LAS APPS YA INSTALADAS NO TIENEN QUE BORRAR SUS DATOS
        val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE usuarios SET rol = '${Roles.ADMINISTRADOR}' WHERE rol = 'DIGITADOR'")
            }
        }
    }
}

/*
 * CALLBACK PARA CARGAR LOS DATOS DE PRUEBA CUANDO SE CREA LA BASE POR PRIMERA VEZ.
 * USUARIOS DE DEMOSTRACIÓN (USUARIO / CLAVE):
 *   vendedor1 / venta123   -> Vendedor
 *   vendedor2 / venta123   -> Vendedor
 *   admin     / revisa123  -> Administrador
 */
private object DatabaseCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)

        // PRECARGA DE ESTADOS
        EstadoVenta.entries.forEach {
            db.execSQL(
                "INSERT INTO estados (codigo, descripcion) VALUES (?, ?)",
                arrayOf(it.codigo, it.etiqueta)
            )
        }

        // PRECARGA DE USUARIOS
        listOf(
            arrayOf("vendedor1", "venta123", "Camila Rojas", Roles.VENDEDOR),
            arrayOf("vendedor2", "venta123", "Diego Muñoz", Roles.VENDEDOR),
            arrayOf("admin", "revisa123", "Valentina Soto", Roles.ADMINISTRADOR)
        ).forEach {
            db.execSQL("INSERT INTO usuarios (usuario, clave, nombre, rol) VALUES (?, ?, ?, ?)", it)
        }

        // PRECARGA DE CLIENTES LOCALES (RESPALDO SI NO HAY INTERNET)
        listOf(
            arrayOf("11.111.111-1", "Juan Pérez"),
            arrayOf("12.345.678-5", "María González"),
            arrayOf("15.222.333-K", "Pedro Fuentes"),
            arrayOf("17.888.999-2", "Fernanda Lagos"),
            arrayOf("19.456.789-0", "Tomás Herrera")
        ).forEach {
            db.execSQL("INSERT INTO clientes (rut, nombre) VALUES (?, ?)", it)
        }

        // PRECARGA DE CONVENIOS (EL MICROSERVICIO LOS ACTUALIZA CUANDO ESTÁ DISPONIBLE)
        listOf(
            arrayOf<Any>("Limpieza dental", "Dental", "Profilaxis y destartraje", 5.0),
            arrayOf<Any>("Ortodoncia inicial", "Dental", "Evaluación y primer control", 7.5),
            arrayOf<Any>("Mantención 10.000 km", "Automotriz", "Cambio de aceite y filtros", 4.0),
            arrayOf<Any>("Alineación y balanceo", "Automotriz", "Cuatro ruedas", 3.5),
            arrayOf<Any>("Consulta veterinaria", "Veterinaria", "Control general mascota", 6.0),
            arrayOf<Any>("Vacuna antirrábica", "Veterinaria", "Dosis anual", 5.5)
        ).forEach {
            db.execSQL(
                "INSERT INTO convenios (nombre, categoria, descripcion, porcentajeComision) VALUES (?, ?, ?, ?)",
                it
            )
        }
    }
}
