package com.evaluacion.proyecto_vitarios_m

import android.app.Application
import com.evaluacion.proyecto_vitarios_m.data.local.dao.CheckInDao
import com.evaluacion.proyecto_vitarios_m.data.local.entity.CheckInEntity
import com.evaluacion.proyecto_vitarios_m.data.local.repository.CheckInRepository
import com.evaluacion.proyecto_vitarios_m.data.remote.RemoteCheckInDto
import com.evaluacion.proyecto_vitarios_m.data.remote.VitairosBackendApi
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.CheckInViewModel
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeCheckInDao : CheckInDao {
        private val items = MutableStateFlow<List<CheckInEntity>>(emptyList())
        override fun getAllCheckIns(): Flow<List<CheckInEntity>> = items
        override suspend fun insertCheckIn(checkIn: CheckInEntity) {
            val nextId = (items.value.maxOfOrNull { it.id } ?: 0L) + 1L
            items.value = items.value + checkIn.copy(id = nextId)
        }
        override suspend fun deleteCheckIn(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `guardarCheckIn guarda localmente y sincroniza con backend exitoso`() = runTest {
        val fakeRepo = CheckInRepository(FakeCheckInDao())
        val okBackend = object : VitairosBackendApi {
            override suspend fun syncCheckIn(checkIn: RemoteCheckInDto) = Response.success(Unit)
            override suspend fun getAllCheckIns() = emptyList<RemoteCheckInDto>()
        }
        val viewModel = CheckInViewModel(Application(), fakeRepo, okBackend)

        var terminado = false
        viewModel.guardarCheckIn(4, "Salud", "Me siento bien", onFinished = { terminado = true })

        assertTrue(terminado)
        assertNull(viewModel.errorMessage.value)
        val lista = viewModel.allCheckIns.first { it.isNotEmpty() }
        assertEquals("Salud", lista.first().category)
    }

    @Test
    fun `guardarCheckIn mantiene respaldo local y muestra aviso cuando falla conexion`() = runTest {
        val fakeRepo = CheckInRepository(FakeCheckInDao())
        val errorBackend = object : VitairosBackendApi {
            override suspend fun syncCheckIn(checkIn: RemoteCheckInDto): Response<Unit> {
                throw IOException("Sin conexión al servidor")
            }
            override suspend fun getAllCheckIns() = emptyList<RemoteCheckInDto>()
        }
        val viewModel = CheckInViewModel(Application(), fakeRepo, errorBackend)

        viewModel.guardarCheckIn(1, "Trabajo", "Estresado", onFinished = {})

        assertNotNull(viewModel.errorMessage.value)
        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `sincronizarDesdeBackend importa registros remotos y eliminarCheckIn borra por id`() = runTest {
        val fakeRepo = CheckInRepository(FakeCheckInDao())
        val backendConDatos = object : VitairosBackendApi {
            override suspend fun syncCheckIn(checkIn: RemoteCheckInDto) = Response.success(Unit)
            override suspend fun getAllCheckIns() = listOf(
                RemoteCheckInDto(mood = "EXCELENTE", note = "Desde nube", timestamp = 123456L)
            )
        }
        val viewModel = CheckInViewModel(Application(), fakeRepo, backendConDatos)

        viewModel.sincronizarDesdeBackend()
        val lista = viewModel.allCheckIns.first { it.isNotEmpty() }
        assertEquals(5, lista.first().moodId)

        viewModel.eliminarCheckIn(lista.first().id)
        val vacia = viewModel.allCheckIns.first { it.isEmpty() }
        assertTrue(vacia.isEmpty())
    }
}