package com.example.evparcial2.model.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path

/*
 * MICROSERVICIO PROPIO DEL PROYECTO (REPO GestionVentas-API, HECHO EN KTOR).
 * ENTREGA EL CATÁLOGO DE CONVENIOS CON SU PORCENTAJE DE COMISIÓN. SOLO GET.
 */
interface CatalogoApi {

    // GET /api/convenios -> CONVENIOS ACTIVOS
    @GET("api/convenios")
    suspend fun listarConvenios(): List<ConvenioRemotoDto>

    // GET /api/convenios/{id} -> DETALLE DE UN CONVENIO
    @GET("api/convenios/{id}")
    suspend fun obtenerConvenio(@Path("id") id: Long): ConvenioRemotoDto
}

data class ConvenioRemotoDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("categoria") val categoria: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("porcentajeComision") val porcentajeComision: Double
)
