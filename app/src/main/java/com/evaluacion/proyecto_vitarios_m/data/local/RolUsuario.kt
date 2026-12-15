package com.evaluacion.proyecto_vitarios_m.data.local

sealed class RolUsuario(
    val nombreRol: String,
    val descripcion: String
) {
    abstract fun puedeRegistrarCheckIn(): Boolean
    abstract fun puedeVerPanelProfesional(): Boolean
    abstract fun puedeVerAlertasCrisis(): Boolean
    abstract fun puedeAdministrarUsuarios(): Boolean
    abstract fun puedeAdministrarProfesionales(): Boolean

    class Paciente : RolUsuario(
        nombreRol = "PACIENTE",
        descripcion = "Usuario principal con acceso a check-ins, chat y ejercicios de calma"
    ) {
        override fun puedeRegistrarCheckIn() = true
        override fun puedeVerPanelProfesional() = false
        override fun puedeVerAlertasCrisis() = true
        override fun puedeAdministrarUsuarios() = false
        override fun puedeAdministrarProfesionales() = false
    }

    class Profesional : RolUsuario(
        nombreRol = "PROFESIONAL",
        descripcion = "Especialista de salud mental que gestiona disponibilidad y atenciones"
    ) {
        override fun puedeRegistrarCheckIn() = false
        override fun puedeVerPanelProfesional() = true
        override fun puedeVerAlertasCrisis() = true
        override fun puedeAdministrarUsuarios() = false
        override fun puedeAdministrarProfesionales() = false
    }

    class Familiar : RolUsuario(
        nombreRol = "FAMILIAR",
        descripcion = "Contacto de apoyo con acceso a alertas de crisis y seguimiento básico"
    ) {
        override fun puedeRegistrarCheckIn() = false
        override fun puedeVerPanelProfesional() = false
        override fun puedeVerAlertasCrisis() = true
        override fun puedeAdministrarUsuarios() = false
        override fun puedeAdministrarProfesionales() = false
    }

    class Administrador : RolUsuario(
        nombreRol = "ADMIN",
        descripcion = "Gestor de plataforma, catálogo de especialistas y moderación"
    ) {
        override fun puedeRegistrarCheckIn() = true
        override fun puedeVerPanelProfesional() = true
        override fun puedeVerAlertasCrisis() = true
        override fun puedeAdministrarUsuarios() = true
        override fun puedeAdministrarProfesionales() = true
    }

    companion object {
        fun fromString(rol: String): RolUsuario = when (rol.uppercase()) {
            "PROFESIONAL" -> Profesional()
            "FAMILIAR" -> Familiar()
            "ADMIN", "ADMINISTRADOR" -> Administrador()
            else -> Paciente()
        }
    }
}