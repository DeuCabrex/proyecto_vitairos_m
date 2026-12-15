package com.evaluacion.proyecto_vitarios_m.data.remote

data class LoginAccountRequest(
    val email: String,
    val password: String
)

data class RegisterAccountRequest(
    val alias: String,
    val email: String,
    val password: String
)

data class AuthResponseDto(
    val alias: String,
    val email: String,
    val rol: String
)

data class AdminUserDto(
    val id: Long,
    val alias: String,
    val email: String,
    val rol: String
)

data class UpdateUserRequest(
    val alias: String,
    val email: String,
    val rol: String,
    val nuevaPassword: String? = null
)
