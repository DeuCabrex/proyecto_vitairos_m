package com.evaluacion.proyecto_vitarios_m.data.remote

data class ProfessionalDto(
    val id: Long,
    val nombre: String,
    val especialidad: String,
    val enfoque: String,
    val disponibilidad: String
)

data class NewProfessionalRequest(
    val nombre: String,
    val especialidad: String,
    val enfoque: String,
    val disponibilidad: String
)

data class AppointmentDto(
    val id: Long,
    val aliasUsuario: String,
    val professional: ProfessionalDto,
    val fechaTexto: String,
    val timestampMillis: Long,
    val estado: String
)

data class NewAppointmentRequest(
    val aliasUsuario: String,
    val professionalId: Long,
    val fechaTexto: String,
    val timestampMillis: Long
)