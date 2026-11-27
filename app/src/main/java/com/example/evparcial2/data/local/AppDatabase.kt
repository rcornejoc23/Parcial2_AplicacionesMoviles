package com.example.evparcial2.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun catalogoDao(): CatalogoDao
    abstract fun ventaDao(): VentaDao

    companion object {
        fun crear(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "ventas.db")
                .addCallback(DatosIniciales)
                .addMigrations(MIGRACION_1_2)
                .build()

        /**
         * v2: el usuario del administrador pasó de "digitador" a "admin".
         * Así las apps ya instaladas no tienen que borrar sus datos.
         */
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE usuarios SET usuario = 'admin' WHERE usuario = 'digitador'")
            }
        }
    }
}

/**
 * Datos de prueba que se cargan la primera vez que se crea la base.
 * Usuarios de demostración (usuario / clave):
 *   vendedor1 / venta123   -> Vendedor
 *   vendedor2 / venta123   -> Vendedor
 *   admin     / revisa123  -> Administrador
 */
private object DatosIniciales : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        EstadoVenta.entries.forEach {
            db.execSQL(
                "INSERT INTO estados (codigo, descripcion) VALUES (?, ?)",
                arrayOf(it.codigo, it.etiqueta)
            )
        }

        listOf(
            arrayOf("vendedor1", "venta123", "Camila Rojas", Roles.VENDEDOR),
            arrayOf("vendedor2", "venta123", "Diego Muñoz", Roles.VENDEDOR),
            arrayOf("admin", "revisa123", "Valentina Soto", Roles.DIGITADOR)
        ).forEach {
            db.execSQL("INSERT INTO usuarios (usuario, clave, nombre, rol) VALUES (?, ?, ?, ?)", it)
        }

        listOf(
            arrayOf("11.111.111-1", "Juan Pérez"),
            arrayOf("12.345.678-5", "María González"),
            arrayOf("15.222.333-K", "Pedro Fuentes"),
            arrayOf("17.888.999-2", "Fernanda Lagos"),
            arrayOf("19.456.789-0", "Tomás Herrera")
        ).forEach {
            db.execSQL("INSERT INTO clientes (rut, nombre) VALUES (?, ?)", it)
        }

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
