package com.evaluacion.proyecto_vitarios_m.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val alias: String,
    val email: String,
    val password: String = "",
    val rol: String = "PACIENTE", // PACIENTE, PROFESIONAL, FAMILIAR, ADMIN
    val emergencyContact: String = "",
    val photoUri: String = ""
)