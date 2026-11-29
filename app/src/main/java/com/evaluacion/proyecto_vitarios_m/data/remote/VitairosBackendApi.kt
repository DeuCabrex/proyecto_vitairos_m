package com.evaluacion.proyecto_vitarios_m.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class RemoteCheckInDto(
    val mood: String,
    val note: String,
    val timestamp: Long
)

interface VitairosBackendApi {
    @POST("api/checkins")
    suspend fun syncCheckIn(@Body checkIn: RemoteCheckInDto): Response<Unit>

    @GET("api/checkins")
    suspend fun getAllCheckIns(): List<RemoteCheckInDto>
}