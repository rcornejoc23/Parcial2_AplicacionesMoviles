package com.example.evparcial2.data.remote

import com.example.evparcial2.BuildConfig
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Microservicio propio del proyecto (repo GestionVentas-API, hecho en Ktor).
 * Entrega el catálogo de convenios con su porcentaje de comisión. Solo GET.
 */
interface CatalogoApi {

    /** GET /api/convenios -> convenios activos. */
    @GET("api/convenios")
    suspend fun listarConvenios(): List<ConvenioRemotoDto>

    /** GET /api/convenios/{id} -> detalle de un convenio. */
    @GET("api/convenios/{id}")
    suspend fun obtenerConvenio(@Path("id") id: Long): ConvenioRemotoDto

    companion object {
        /** Se define en app/build.gradle.kts (10.0.2.2 = el computador visto desde el emulador). */
        fun crear(): CatalogoApi = Retrofit.Builder()
            .baseUrl(BuildConfig.URL_MICROSERVICIO)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatalogoApi::class.java)
    }
}

data class ConvenioRemotoDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("categoria") val categoria: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("porcentajeComision") val porcentajeComision: Double
)
