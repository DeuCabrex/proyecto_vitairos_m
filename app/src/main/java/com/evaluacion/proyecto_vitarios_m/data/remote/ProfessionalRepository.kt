package com.evaluacion.proyecto_vitarios_m.data.remote

import java.io.IOException

class ProfessionalRepository(
    private val backendApi: VitairosBackendApi = RetrofitClient.backendApi
) {
    suspend fun getProfessionals(): List<ProfessionalDto> = backendApi.getProfessionals()

    suspend fun createProfessional(role: String, request: NewProfessionalRequest): ProfessionalDto {
        val response = backendApi.createProfessional(role, request)
        if (!response.isSuccessful) {
            throw IOException("El servidor rechazó el alta (${response.code()}). Verifica que el rol sea administrador.")
        }
        return response.body() ?: throw IOException("El servidor no devolvió el profesional creado.")
    }

    suspend fun updateProfessional(id: Long, role: String, request: NewProfessionalRequest): ProfessionalDto {
        val response = backendApi.updateProfessional(id, role, request)
        if (!response.isSuccessful) {
            throw IOException("No se pudo editar el profesional (${response.code()}). Verifica el rol administrador.")
        }
        return response.body() ?: throw IOException("El servidor no devolvió el profesional editado.")
    }

    suspend fun deleteProfessional(id: Long, role: String) {
        val response = backendApi.deleteProfessional(id, role)
        if (!response.isSuccessful) {
            throw IOException("No se pudo eliminar el profesional (${response.code()}). Verifica el rol administrador.")
        }
    }

    suspend fun getAppointments(aliasUsuario: String): List<AppointmentDto> = backendApi.getAppointments(aliasUsuario)

    suspend fun createAppointment(request: NewAppointmentRequest): AppointmentDto {
        val response = backendApi.createAppointment(request)
        if (!response.isSuccessful) {
            throw IOException("No se pudo guardar la cita (${response.code()}).")
        }
        return response.body() ?: throw IOException("El servidor no devolvió la cita guardada.")
    }

    suspend fun cancelAppointment(id: Long, aliasUsuario: String) {
        val response = backendApi.cancelAppointment(id, aliasUsuario)
        if (!response.isSuccessful) {
            throw IOException("No se pudo cancelar la cita (${response.code()}).")
        }
    }
}
