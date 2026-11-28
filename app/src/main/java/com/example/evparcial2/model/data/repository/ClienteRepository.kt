package com.example.evparcial2.model.data.repository

import com.example.evparcial2.metodosAux.Rut
import com.example.evparcial2.model.cliente.ClienteDao
import com.example.evparcial2.model.cliente.ClienteEntity
import com.example.evparcial2.model.remote.ClienteRemotoDto
import com.example.evparcial2.model.remote.ClientesApi
import kotlinx.coroutines.flow.Flow

// REPOSITORIO DE CLIENTES: MEZCLA LOS DATOS DE ROOM CON LA API REST (SOLO GET)
class ClienteRepository(
    private val clienteDao: ClienteDao,
    private val api: ClientesApi
) {
    // LISTA DE CLIENTES GUARDADOS EN ROOM (REACTIVA)
    fun obtenerClientes(): Flow<List<ClienteEntity>> = clienteDao.obtenerClientes()

    suspend fun obtenerClientePorId(id: Long): ClienteEntity? = clienteDao.obtenerPorId(id)

    /*
     * GET /users: DESCARGA LOS CLIENTES FICTICIOS Y LOS GUARDA EN ROOM.
     * SI NO HAY INTERNET DEVUELVE EL ERROR Y LA APP SIGUE CON LO QUE YA TENÍA GUARDADO.
     */
    suspend fun sincronizarClientes(): Result<Int> = runCatching {
        val remotos = api.listarClientes()
        remotos.forEach { guardarRemoto(it) }
        remotos.size
    }

    // GET /users/{id}: REFRESCA LA FICHA DE UN CLIENTE QUE VINO DE LA API
    suspend fun actualizarDetalleCliente(clienteId: Long): Result<ClienteEntity?> = runCatching {
        val local = clienteDao.obtenerPorId(clienteId) ?: return@runCatching null
        val remoteId = local.remoteId ?: return@runCatching local
        guardarRemoto(api.obtenerCliente(remoteId))
        clienteDao.obtenerPorId(clienteId)
    }

    // INSERTA O ACTUALIZA UN CLIENTE REMOTO. LA API NO TRAE RUT, ASÍ QUE SE ASIGNA UNO FICTICIO
    private suspend fun guardarRemoto(dto: ClienteRemotoDto) {
        val existente = clienteDao.obtenerPorRemoteId(dto.id)
        val datos = ClienteEntity(
            id = existente?.id ?: 0,
            rut = existente?.rut ?: Rut.ficticioPara(dto.id),
            nombre = dto.nombre,
            remoteId = dto.id,
            email = dto.email,
            telefono = dto.telefono,
            direccion = dto.direccion?.let { listOfNotNull(it.calle, it.numero).joinToString(" ") },
            ciudad = dto.direccion?.ciudad,
            empresa = dto.empresa?.nombre
        )
        if (existente == null) clienteDao.insertar(datos) else clienteDao.actualizar(datos)
    }
}
