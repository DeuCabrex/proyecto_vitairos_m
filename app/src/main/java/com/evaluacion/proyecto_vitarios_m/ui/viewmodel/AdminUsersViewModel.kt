package com.evaluacion.proyecto_vitarios_m.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.evaluacion.proyecto_vitarios_m.data.local.RolUsuario
import com.evaluacion.proyecto_vitarios_m.data.remote.AdminUserDto
import com.evaluacion.proyecto_vitarios_m.data.remote.AdminUsersRepository
import com.evaluacion.proyecto_vitarios_m.data.remote.UpdateUserRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUsersUiState(
    val users: List<AdminUserDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AdminUsersViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: AdminUsersRepository = AdminUsersRepository()
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AdminUsersUiState())
    val uiState: StateFlow<AdminUsersUiState> = _uiState.asStateFlow()

    fun load(role: RolUsuario) {
        if (!role.puedeAdministrarUsuarios()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Solo el administrador puede ver las cuentas.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                _uiState.value = _uiState.value.copy(
                    users = repository.getUsers(role.nombreRol),
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "No se pudieron cargar los usuarios."
                )
            }
        }
    }

    fun update(user: AdminUserDto, request: UpdateUserRequest, role: RolUsuario) {
        if (!role.puedeAdministrarUsuarios()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Solo el administrador puede editar cuentas.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, infoMessage = null)
            try {
                val updated = repository.updateUser(user.id, role.nombreRol, request)
                _uiState.value = _uiState.value.copy(
                    users = _uiState.value.users.map { if (it.id == user.id) updated else it },
                    isSaving = false,
                    infoMessage = "Datos de la cuenta actualizados."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "No se pudo actualizar la cuenta."
                )
            }
        }
    }

    fun delete(user: AdminUserDto, role: RolUsuario) {
        if (!role.puedeAdministrarUsuarios()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Solo el administrador puede eliminar cuentas.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, infoMessage = null)
            try {
                repository.deleteUser(user.id, role.nombreRol)
                _uiState.value = _uiState.value.copy(
                    users = _uiState.value.users.filterNot { it.id == user.id },
                    isSaving = false,
                    infoMessage = "Cuenta eliminada. Los check-ins y citas existentes se mantienen."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "No se pudo eliminar la cuenta."
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, infoMessage = null)
    }
}
