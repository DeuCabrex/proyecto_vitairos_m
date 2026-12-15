package com.evaluacion.proyecto_vitarios_m.data.remote

import java.io.IOException

class AdminUsersRepository(
    private val api: VitairosBackendApi = RetrofitClient.backendApi
) {
    suspend fun getUsers(role: String): List<AdminUserDto> = api.getUsers(role)

    suspend fun updateUser(id: Long, role: String, request: UpdateUserRequest): AdminUserDto {
        val response = api.updateUser(id, role, request)
        if (!response.isSuccessful) throw IOException(errorMessage(response.code(), response.errorBody()?.string()))
        return response.body() ?: throw IOException("El servidor no devolvió el usuario actualizado.")
    }

    suspend fun deleteUser(id: Long, role: String) {
        val response = api.deleteUser(id, role)
        if (!response.isSuccessful) throw IOException(errorMessage(response.code(), response.errorBody()?.string()))
    }

    private fun errorMessage(code: Int, body: String?): String =
        body?.takeIf { it.isNotBlank() } ?: "La operación no se pudo completar (error $code)."
}
