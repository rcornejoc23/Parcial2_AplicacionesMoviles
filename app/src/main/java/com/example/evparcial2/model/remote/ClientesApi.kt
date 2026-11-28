package com.example.evparcial2.model.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path

// SERVICIO EXTERNO DE CLIENTES FICTICIOS (https://jsonplaceholder.typicode.com). SOLO GET
interface ClientesApi {

    // GET /users -> LISTA DE CLIENTES FICTICIOS
    @GET("users")
    suspend fun listarClientes(): List<ClienteRemotoDto>

    // GET /users/{id} -> DETALLE DE UN CLIENTE
    @GET("users/{id}")
    suspend fun obtenerCliente(@Path("id") id: Long): ClienteRemotoDto
}

// FORMA DEL JSON QUE ENTREGA /users (SOLO LOS CAMPOS QUE USA LA APP)
data class ClienteRemotoDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val nombre: String,
    @SerializedName("email") val email: String?,
    @SerializedName("phone") val telefono: String?,
    @SerializedName("address") val direccion: DireccionDto?,
    @SerializedName("company") val empresa: EmpresaDto?
)

data class DireccionDto(
    @SerializedName("street") val calle: String?,
    @SerializedName("suite") val numero: String?,
    @SerializedName("city") val ciudad: String?
)

data class EmpresaDto(
    @SerializedName("name") val nombre: String?
)
