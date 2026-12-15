package com.evaluacion.proyecto_vitarios_m.ui.viewmodel

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

object AuthValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")

    fun validateName(name: String): ValidationResult {
        return when {
            name.isBlank() -> ValidationResult(false, "El nombre no puede estar vacío")
            name.trim().length < 3 -> ValidationResult(false, "Mínimo 3 caracteres")
            else -> ValidationResult(true)
        }
    }

    fun validateEmail(email: String): ValidationResult {
        return when {
            email.isBlank() -> ValidationResult(false, "Ingresa tu correo electrónico")
            !EMAIL_REGEX.matches(email.trim()) -> ValidationResult(false, "Formato de correo inválido")
            else -> ValidationResult(true)
        }
    }

    fun validatePassword(password: String): ValidationResult {
        return when {
            password.isBlank() -> ValidationResult(false, "Ingresa una contraseña")
            password.length < 6 -> ValidationResult(false, "Debe tener al menos 6 caracteres")
            !password.any { it.isDigit() } -> ValidationResult(false, "Debe incluir al menos un número")
            else -> ValidationResult(true)
        }
    }

    fun validatePasswordMatch(password: String, confirmPassword: String): ValidationResult {
        return if (password != confirmPassword) {
            ValidationResult(false, "Las contraseñas no coinciden")
        } else {
            ValidationResult(true)
        }
    }
}