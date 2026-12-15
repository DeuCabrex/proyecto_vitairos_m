package com.evaluacion.proyecto_vitarios_m

import com.evaluacion.proyecto_vitarios_m.data.remote.AppointmentDto
import com.evaluacion.proyecto_vitarios_m.data.remote.AdminUserDto
import com.evaluacion.proyecto_vitarios_m.data.remote.AuthResponseDto
import com.evaluacion.proyecto_vitarios_m.data.remote.LoginAccountRequest
import com.evaluacion.proyecto_vitarios_m.data.remote.NewAppointmentRequest
import com.evaluacion.proyecto_vitarios_m.data.remote.NewProfessionalRequest
import com.evaluacion.proyecto_vitarios_m.data.remote.ProfessionalDto
import com.evaluacion.proyecto_vitarios_m.data.remote.RegisterAccountRequest
import com.evaluacion.proyecto_vitarios_m.data.remote.RemoteCheckInDto
import com.evaluacion.proyecto_vitarios_m.data.remote.UpdateUserRequest
import com.evaluacion.proyecto_vitarios_m.data.remote.VitairosBackendApi
import retrofit2.Response

open class FakeVitairosBackendApi : VitairosBackendApi {
    override suspend fun syncCheckIn(checkIn: RemoteCheckInDto): Response<Unit> = Response.success(Unit)
    override suspend fun getAllCheckIns(): List<RemoteCheckInDto> = emptyList()

    override suspend fun login(request: LoginAccountRequest): Response<AuthResponseDto> =
        error("Login no configurado para este fake")

    override suspend fun register(request: RegisterAccountRequest): Response<AuthResponseDto> =
        error("Registro no configurado para este fake")

    override suspend fun getUsers(role: String): List<AdminUserDto> = emptyList()

    override suspend fun updateUser(
        id: Long,
        role: String,
        request: UpdateUserRequest
    ): Response<AdminUserDto> = error("Edición de usuario no configurada para este fake")

    override suspend fun deleteUser(id: Long, role: String): Response<Unit> = Response.success(Unit)

    override suspend fun getProfessionals(): List<ProfessionalDto> = emptyList()

    override suspend fun createProfessional(
        role: String,
        professional: NewProfessionalRequest
    ): Response<ProfessionalDto> = error("Alta de profesional no configurada para este fake")

    override suspend fun updateProfessional(
        id: Long,
        role: String,
        professional: NewProfessionalRequest
    ): Response<ProfessionalDto> = error("Edición de profesional no configurada para este fake")

    override suspend fun deleteProfessional(id: Long, role: String): Response<Unit> = Response.success(Unit)

    override suspend fun getAppointments(aliasUsuario: String): List<AppointmentDto> = emptyList()

    override suspend fun createAppointment(appointment: NewAppointmentRequest): Response<AppointmentDto> =
        error("Alta de cita no configurada para este fake")

    override suspend fun cancelAppointment(id: Long, aliasUsuario: String): Response<Unit> = Response.success(Unit)
}
