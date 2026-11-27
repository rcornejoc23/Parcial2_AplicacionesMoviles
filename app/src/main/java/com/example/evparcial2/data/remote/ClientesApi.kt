package com.example.evparcial2.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Servicio externo de clientes ficticios (https://jsonplaceholder.typicode.com).
 * Solo se usan endpoints GET.
 */
interface ClientesApi {

    /** GET /users -> lista de clientes ficticios. */
    @GET("users")
    suspend fun listarClientes(): List<ClienteRemotoDto>

    /** GET /users/{id} -> detalle de un cliente. */
    @GET("users/{id}")
    suspend fun obtenerCliente(@Path("id") id: Long): ClienteRemotoDto

    companion object {
        private const val URL_BASE = "https://jsonplaceholder.typicode.com/"

        fun crear(): ClientesApi = Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClientesApi::class.java)
    }
}

/** Forma del JSON que entrega /users (solo los campos que usa la app). */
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
