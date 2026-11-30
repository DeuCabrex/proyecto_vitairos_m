package com.evaluacion.proyecto_vitarios_m.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val EXTERNAL_BASE_URL = "https://zenquotes.io/"
    private const val SPRING_BOOT_BASE_URL = "http://192.168.1.12:8080/"

    val externalQuoteApi: ExternalQuoteApi by lazy {
        Retrofit.Builder()
            .baseUrl(EXTERNAL_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalQuoteApi::class.java)
    }

    val backendApi: VitairosBackendApi by lazy {
        Retrofit.Builder()
            .baseUrl(SPRING_BOOT_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VitairosBackendApi::class.java)
    }
}