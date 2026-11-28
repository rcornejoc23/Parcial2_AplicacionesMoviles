package com.example.evparcial2.model.data.repository

import com.example.evparcial2.model.convenio.ConvenioDao
import com.example.evparcial2.model.convenio.ConvenioEntity
import com.example.evparcial2.model.remote.CatalogoApi
import kotlinx.coroutines.flow.Flow

// REPOSITORIO DE CONVENIOS: ROOM + MICROSERVICIO PROPIO (SOLO GET)
class ConvenioRepository(
    private val convenioDao: ConvenioDao,
    private val api: CatalogoApi
) {
    // LISTA DE CONVENIOS GUARDADOS EN ROOM (REACTIVA)
    fun obtenerConvenios(): Flow<List<ConvenioEntity>> = convenioDao.obtenerConvenios()

    /*
     * GET /api/convenios: TRAE LOS CONVENIOS Y SUS COMISIONES Y LOS DEJA EN ROOM.
     * LOS IDS COINCIDEN CON LOS DATOS INICIALES, ASÍ QUE LOS EXISTENTES SE ACTUALIZAN
     * Y LOS NUEVOS SE AGREGAN. SIN CONEXIÓN LA APP SIGUE CON LOS CONVENIOS GUARDADOS.
     */
    suspend fun sincronizarConvenios(): Result<Int> = runCatching {
        val remotos = api.listarConvenios()
        remotos.forEach { dto ->
            val datos = ConvenioEntity(
                id = dto.id,
                nombre = dto.nombre,
                categoria = dto.categoria,
                descripcion = dto.descripcion,
                porcentajeComision = dto.porcentajeComision
            )
            if (convenioDao.obtenerPorId(dto.id) == null) convenioDao.insertar(datos)
            else convenioDao.actualizar(datos)
        }
        remotos.size
    }
}
