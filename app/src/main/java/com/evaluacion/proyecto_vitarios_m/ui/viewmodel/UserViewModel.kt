package com.evaluacion.proyecto_vitarios_m.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.evaluacion.proyecto_vitarios_m.data.local.AppDatabase
import com.evaluacion.proyecto_vitarios_m.data.local.RolUsuario
import com.evaluacion.proyecto_vitarios_m.data.local.entity.UserEntity
import com.evaluacion.proyecto_vitarios_m.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val aliasError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val infoMessage: String? = null
)

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UserRepository
    val userState: StateFlow<UserEntity?>
    val rolActual: StateFlow<RolUsuario>

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    init {
        val userDao = AppDatabase.getDatabase(application).userDao()
        repository = UserRepository(userDao)

        userState = repository.user.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        rolActual = userState.map { entity ->
            RolUsuario.fromString(entity?.rol ?: "PACIENTE")
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RolUsuario.Paciente()
        )
    }

    // Mantenemos compatibilidad con llamadas existentes
    fun guardarUsuario(alias: String) {
        viewModelScope.launch {
            val current = userState.value
            val usuario = UserEntity(
                id = 1,
                alias = alias,
                email = current?.email ?: "",
                password = current?.password ?: "",
                rol = current?.rol ?: "PACIENTE",
                emergencyContact = current?.emergencyContact ?: "",
                photoUri = current?.photoUri ?: ""
            )
            repository.saveUser(usuario)
        }
    }

    fun procesarLogin(alias: String, email: String, password: String, rol: String, onSuccess: (String) -> Unit) {
        val aliasVal = AuthValidator.validateName(alias)
        val emailVal = AuthValidator.validateEmail(email)
        val passVal = AuthValidator.validatePassword(password)

        _authUiState.value = AuthUiState(
            aliasError = aliasVal.errorMessage,
            emailError = emailVal.errorMessage,
            passwordError = passVal.errorMessage
        )

        if (aliasVal.isValid && emailVal.isValid && passVal.isValid) {
            viewModelScope.launch {
                val usuario = UserEntity(
                    id = 1,
                    alias = alias.trim(),
                    email = email.trim(),
                    password = password,
                    rol = rol
                )
                repository.saveUser(usuario)
                onSuccess(alias.trim())
            }
        }
    }

    fun procesarRegistro(
        alias: String,
        email: String,
        password: String,
        confirmPassword: String,
        rol: String,
        onSuccess: (String) -> Unit
    ) {
        val aliasVal = AuthValidator.validateName(alias)
        val emailVal = AuthValidator.validateEmail(email)
        val passVal = AuthValidator.validatePassword(password)
        val matchVal = AuthValidator.validatePasswordMatch(password, confirmPassword)

        _authUiState.value = AuthUiState(
            aliasError = aliasVal.errorMessage,
            emailError = emailVal.errorMessage,
            passwordError = passVal.errorMessage,
            confirmPasswordError = matchVal.errorMessage
        )

        if (aliasVal.isValid && emailVal.isValid && passVal.isValid && matchVal.isValid) {
            viewModelScope.launch {
                val usuario = UserEntity(
                    id = 1,
                    alias = alias.trim(),
                    email = email.trim(),
                    password = password,
                    rol = rol
                )
                repository.saveUser(usuario)
                onSuccess(alias.trim())
            }
        }
    }

    fun recuperarContrasena(email: String, nuevaPassword: String) {
        val emailVal = AuthValidator.validateEmail(email)
        val passVal = AuthValidator.validatePassword(nuevaPassword)

        _authUiState.value = AuthUiState(
            emailError = emailVal.errorMessage,
            passwordError = passVal.errorMessage
        )

        if (emailVal.isValid && passVal.isValid) {
            viewModelScope.launch {
                val current = userState.value
                val actualizado = (current ?: UserEntity(id = 1, alias = "Usuario", email = email.trim()))
                    .copy(email = email.trim(), password = nuevaPassword)
                repository.saveUser(actualizado)
                _authUiState.value = AuthUiState(
                    infoMessage = "Contraseña actualizada correctamente. Ya puedes iniciar sesión."
                )
            }
        }
    }

    fun actualizarPerfil(alias: String, email: String, emergencyContact: String, photoUri: String) {
        val aliasVal = AuthValidator.validateName(alias)
        val emailVal = AuthValidator.validateEmail(email)

        _authUiState.value = AuthUiState(
            aliasError = aliasVal.errorMessage,
            emailError = emailVal.errorMessage
        )

        if (aliasVal.isValid && emailVal.isValid) {
            viewModelScope.launch {
                val current = userState.value
                val actualizado = UserEntity(
                    id = 1,
                    alias = alias.trim(),
                    email = email.trim(),
                    password = current?.password ?: "",
                    rol = current?.rol ?: "PACIENTE",
                    emergencyContact = emergencyContact.trim(),
                    photoUri = photoUri
                )
                repository.saveUser(actualizado)
                _authUiState.value = AuthUiState(infoMessage = "Perfil actualizado con éxito")
            }
        }
    }

    fun limpiarErrores() {
        _authUiState.value = AuthUiState()
    }
}