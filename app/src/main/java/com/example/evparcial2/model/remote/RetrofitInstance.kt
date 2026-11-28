package com.example.evparcial2.model.remote

import com.example.evparcial2.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// UNA SOLA INSTANCIA DE RETROFIT POR SERVICIO. SE CREAN LA PRIMERA VEZ QUE SE USAN (lazy)
object RetrofitInstance {

    private const val URL_CLIENTES = "https://jsonplaceholder.typicode.com/"

    // API EXTERNA: CLIENTES FICTICIOS
    val clientesApi: ClientesApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_CLIENTES)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ClientesApi::class.java)
    }

    // MICROSERVICIO PROPIO. LA URL SE DEFINE EN app/build.gradle.kts
    // (10.0.2.2 = EL COMPUTADOR VISTO DESDE EL EMULADOR)
    val catalogoApi: CatalogoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.URL_MICROSERVICIO)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatalogoApi::class.java)
    }
}
