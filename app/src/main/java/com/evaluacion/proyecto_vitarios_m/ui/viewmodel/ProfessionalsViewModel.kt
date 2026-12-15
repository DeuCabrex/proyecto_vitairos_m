package com.evaluacion.proyecto_vitarios_m.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.evaluacion.proyecto_vitarios_m.data.local.RolUsuario
import com.evaluacion.proyecto_vitarios_m.data.remote.AppointmentDto
import com.evaluacion.proyecto_vitarios_m.data.remote.NewAppointmentRequest
import com.evaluacion.proyecto_vitarios_m.data.remote.NewProfessionalRequest
import com.evaluacion.proyecto_vitarios_m.data.remote.ProfessionalDto
import com.evaluacion.proyecto_vitarios_m.data.remote.ProfessionalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfessionalsUiState(
    val professionals: List<ProfessionalDto> = emptyList(),
    val appointments: List<AppointmentDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class ProfessionalsViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: ProfessionalRepository = ProfessionalRepository()
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ProfessionalsUiState())
    val uiState: StateFlow<ProfessionalsUiState> = _uiState.asStateFlow()

    fun load(aliasUsuario: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val professionals = repository.getProfessionals()
                _uiState.value = _uiState.value.copy(professionals = professionals)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Falló GET /api/professionals: ${e.message ?: e.javaClass.simpleName}"
                )
                return@launch
            }

            try {
                val appointments = if (aliasUsuario.isBlank()) emptyList() else repository.getAppointments(aliasUsuario)
                _uiState.value = _uiState.value.copy(
                    appointments = appointments,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Profesionales cargados, pero falló GET /api/appointments: ${e.message ?: e.javaClass.simpleName}"
                )
            }
        }
    }

    fun addProfessional(request: NewProfessionalRequest, role: RolUsuario) {
        if (!role.puedeAdministrarProfesionales()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Solo el administrador puede agregar profesionales.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, infoMessage = null)
            try {
                val created = repository.createProfessional(role.nombreRol, request)
                _uiState.value = _uiState.value.copy(
                    professionals = _uiState.value.professionals + created,
                    isSaving = false,
                    infoMessage = "Profesional agregado y guardado en la base de datos."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "No se pudo agregar el profesional."
                )
            }
        }
    }

    fun updateProfessional(id: Long, request: NewProfessionalRequest, role: RolUsuario) {
        if (!role.puedeAdministrarProfesionales()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Solo el administrador puede editar profesionales.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, infoMessage = null)
            try {
                val updated = repository.updateProfessional(id, role.nombreRol, request)
                _uiState.value = _uiState.value.copy(
                    professionals = _uiState.value.professionals.map { if (it.id == id) updated else it },
                    isSaving = false,
                    infoMessage = "Profesional actualizado."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "No se pudo editar el profesional."
                )
            }
        }
    }

    fun deleteProfessional(id: Long, role: RolUsuario) {
        if (!role.puedeAdministrarProfesionales()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Solo el administrador puede eliminar profesionales.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, infoMessage = null)
            try {
                repository.deleteProfessional(id, role.nombreRol)
                _uiState.value = _uiState.value.copy(
                    professionals = _uiState.value.professionals.filterNot { it.id == id },
                    isSaving = false,
                    infoMessage = "Profesional eliminado de la lista. Las citas anteriores conservan el registro."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "No se pudo eliminar el profesional."
                )
            }
        }
    }

    fun bookAppointment(professional: ProfessionalDto, aliasUsuario: String, fechaTexto: String, timestampMillis: Long) {
        if (aliasUsuario.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "No se encontró el usuario para guardar la cita.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null, infoMessage = null)
            try {
                val created = repository.createAppointment(
                    NewAppointmentRequest(
                        aliasUsuario = aliasUsuario,
                        professionalId = professional.id,
                        fechaTexto = fechaTexto,
                        timestampMillis = timestampMillis
                    )
                )
                _uiState.value = _uiState.value.copy(
                    appointments = listOf(created) + _uiState.value.appointments,
                    isSaving = false,
                    infoMessage = "Cita guardada en la base de datos."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "No se pudo guardar la cita."
                )
            }
        }
    }

    fun cancelAppointment(id: Long, aliasUsuario: String) {
        viewModelScope.launch {
            try {
                repository.cancelAppointment(id, aliasUsuario)
                _uiState.value = _uiState.value.copy(
                    appointments = _uiState.value.appointments.map {
                        if (it.id == id) it.copy(estado = "CANCELADA") else it
                    },
                    infoMessage = "Cita cancelada. El registro se conserva en la base de datos."
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message ?: "No se pudo cancelar la cita.")
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, infoMessage = null)
    }
}
