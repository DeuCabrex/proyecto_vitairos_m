package com.evaluacion.proyecto_vitarios_m.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.evaluacion.proyecto_vitarios_m.data.local.AppDatabase
import com.evaluacion.proyecto_vitarios_m.data.local.entity.CheckInEntity
import com.evaluacion.proyecto_vitarios_m.data.local.repository.CheckInRepository
import com.evaluacion.proyecto_vitarios_m.data.remote.RemoteCheckInDto
import com.evaluacion.proyecto_vitarios_m.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CheckInViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CheckInRepository

    val allCheckIns: StateFlow<List<CheckInEntity>>

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _isLoadingHistory = MutableStateFlow(false)
    val isLoadingHistory: StateFlow<Boolean> = _isLoadingHistory.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        val checkInDao = AppDatabase.getDatabase(application).checkInDao()
        repository = CheckInRepository(checkInDao)

        allCheckIns = repository.allCheckIns.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun guardarCheckIn(moodId: Int, category: String, note: String, onFinished: () -> Unit) {
        if (_isSaving.value) return

        viewModelScope.launch {
            _isSaving.value = true
            _errorMessage.value = null

            val nuevoCheckIn = CheckInEntity(
                moodId = moodId,
                category = category,
                note = note.trim()
            )

            try {
                // 1. Guardar siempre en Room (respaldo local)
                repository.insertCheckIn(nuevoCheckIn)

                // 2. Enviar al backend Spring Boot con RemoteCheckInDto
                val dto = RemoteCheckInDto(
                    mood = moodIdToString(nuevoCheckIn.moodId),
                    note = nuevoCheckIn.note,
                    timestamp = nuevoCheckIn.timestamp
                )
                val response = RetrofitClient.backendApi.syncCheckIn(dto)
                if (!response.isSuccessful) {
                    _errorMessage.value = "Guardado en tu dispositivo. El servidor respondió con código ${response.code()}."
                }

                onFinished()
            } catch (e: Exception) {
                _errorMessage.value = "Guardado en tu dispositivo. No se pudo sincronizar con el servidor ahora."
                onFinished()
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun sincronizarDesdeBackend() {
        if (_isLoadingHistory.value) return

        viewModelScope.launch {
            _isLoadingHistory.value = true
            _errorMessage.value = null
            try {
                val remotos = RetrofitClient.backendApi.getAllCheckIns()
                val localesActuales = allCheckIns.value
                val timestampsLocales = localesActuales.map { it.timestamp }.toSet()

                remotos.forEach { remoto ->
                    if (remoto.timestamp !in timestampsLocales) {
                        repository.insertCheckIn(
                            CheckInEntity(
                                moodId = moodStringToId(remoto.mood),
                                category = "General",
                                note = remoto.note,
                                timestamp = remoto.timestamp
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Mostrando historial local. Revisa la conexión con el backend."
            } finally {
                _isLoadingHistory.value = false
            }
        }
    }

    fun eliminarCheckIn(id: Long) {
        viewModelScope.launch {
            try {
                _errorMessage.value = null
                repository.deleteCheckIn(id)
            } catch (e: Exception) {
                _errorMessage.value = "No se pudo eliminar el registro."
            }
        }
    }

    private fun moodIdToString(moodId: Int): String {
        return when (moodId) {
            1 -> "MUY_MAL"
            2 -> "MAL"
            3 -> "REGULAR"
            4 -> "BIEN"
            5 -> "EXCELENTE"
            else -> "REGULAR"
        }
    }

    private fun moodStringToId(mood: String): Int {
        return when (mood.trim().uppercase()) {
            "1", "MUY_MAL", "MUY MAL" -> 1
            "2", "MAL" -> 2
            "3", "REGULAR" -> 3
            "4", "BIEN" -> 4
            "5", "EXCELENTE" -> 5
            else -> 3
        }
    }
}