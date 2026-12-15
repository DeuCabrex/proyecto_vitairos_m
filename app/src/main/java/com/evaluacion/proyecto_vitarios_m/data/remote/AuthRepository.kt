package com.evaluacion.proyecto_vitarios_m.data.remote

import java.io.IOException

class AuthRepository(
    private val api: VitairosBackendApi = RetrofitClient.backendApi
) {
    suspend fun login(email: String, password: String): AuthResponseDto {
        val response = api.login(LoginAccountRequest(email.trim(), password))
        if (!response.isSuccessful) throw IOException(readError(response.code(), response.errorBody()?.string()))
        return response.body() ?: throw IOException("El servidor no devolvió los datos de la cuenta.")
    }

    suspend fun register(alias: String, email: String, password: String): AuthResponseDto {
        val response = api.register(RegisterAccountRequest(alias.trim(), email.trim(), password))
        if (!response.isSuccessful) throw IOException(readError(response.code(), response.errorBody()?.string()))
        return response.body() ?: throw IOException("El servidor no devolvió los datos de la cuenta.")
    }

    private fun readError(code: Int, body: String?): String = when (code) {
        401 -> "Correo o contraseña incorrectos."
        409 -> "Ya existe una cuenta con ese correo."
        else -> body?.takeIf { it.isNotBlank() } ?: "El servidor respondió con error $code."
    }
}
