package com.evaluacion.proyecto_vitarios_m.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.PUT
import retrofit2.http.Query

data class RemoteCheckInDto(
    val mood: String,
    val note: String,
    val timestamp: Long
)

interface VitairosBackendApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginAccountRequest): Response<AuthResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterAccountRequest): Response<AuthResponseDto>

    @GET("api/users")
    suspend fun getUsers(@Header("X-User-Role") role: String): List<AdminUserDto>

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Header("X-User-Role") role: String,
        @Body request: UpdateUserRequest
    ): Response<AdminUserDto>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(
        @Path("id") id: Long,
        @Header("X-User-Role") role: String
    ): Response<Unit>

    @POST("api/checkins")
    suspend fun syncCheckIn(@Body checkIn: RemoteCheckInDto): Response<Unit>

    @GET("api/checkins")
    suspend fun getAllCheckIns(): List<RemoteCheckInDto>

    @GET("api/professionals")
    suspend fun getProfessionals(): List<ProfessionalDto>

    @POST("api/professionals")
    suspend fun createProfessional(
        @Header("X-User-Role") role: String,
        @Body professional: NewProfessionalRequest
    ): Response<ProfessionalDto>

    @PUT("api/professionals/{id}")
    suspend fun updateProfessional(
        @Path("id") id: Long,
        @Header("X-User-Role") role: String,
        @Body professional: NewProfessionalRequest
    ): Response<ProfessionalDto>

    @DELETE("api/professionals/{id}")
    suspend fun deleteProfessional(
        @Path("id") id: Long,
        @Header("X-User-Role") role: String
    ): Response<Unit>

    @GET("api/appointments")
    suspend fun getAppointments(@Query("aliasUsuario") aliasUsuario: String): List<AppointmentDto>

    @POST("api/appointments")
    suspend fun createAppointment(@Body appointment: NewAppointmentRequest): Response<AppointmentDto>

    @DELETE("api/appointments/{id}")
    suspend fun cancelAppointment(
        @Path("id") id: Long,
        @Query("aliasUsuario") aliasUsuario: String
    ): Response<Unit>
}
