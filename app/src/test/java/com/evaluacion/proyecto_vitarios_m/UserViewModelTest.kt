package com.evaluacion.proyecto_vitarios_m

import android.app.Application
import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import androidx.test.core.app.ApplicationProvider
import com.evaluacion.proyecto_vitarios_m.data.local.RolUsuario
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.UserViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UserViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: UserViewModel

    @Before
    fun setup() {
        // Fuerza a Room y Architecture Components a ejecutar todo de forma síncrona
        ArchTaskExecutor.getInstance().setDelegate(object : TaskExecutor() {
            override fun executeOnDiskIO(runnable: Runnable) = runnable.run()
            override fun postToMainThread(runnable: Runnable) = runnable.run()
            override fun isMainThread(): Boolean = true
        })

        Dispatchers.setMain(testDispatcher)
        val app = ApplicationProvider.getApplicationContext<Application>()
        viewModel = UserViewModel(app)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        ArchTaskExecutor.getInstance().setDelegate(null)
    }

    @Test
    fun `procesarLogin con datos invalidos marca errores y no invoca onSuccess`() = runBlocking {
        var loginExitoso = false

        viewModel.procesarLogin(
            alias = "Jo",
            email = "correo_malo",
            password = "123",
            rol = "PACIENTE",
            onSuccess = { loginExitoso = true }
        )

        assertFalse(loginExitoso)
        assertNotNull(viewModel.authUiState.value.aliasError)
        assertNotNull(viewModel.authUiState.value.emailError)
        assertNotNull(viewModel.authUiState.value.passwordError)
    }

    @Test
    fun `procesarLogin valido guarda usuario con rol asignado e invoca onSuccess`() = runBlocking {
        var aliasRetornado = ""

        viewModel.procesarLogin(
            alias = "Joan Lara",
            email = "joan@duocuc.cl",
            password = "clave123",
            rol = "PROFESIONAL",
            onSuccess = { aliasRetornado = it }
        )

        val user = viewModel.userState.first { it != null }
        assertEquals("Joan Lara", aliasRetornado)
        assertEquals("PROFESIONAL", user?.rol)
        assertTrue(viewModel.rolActual.first { it is RolUsuario.Profesional } is RolUsuario.Profesional)
    }

    @Test
    fun `procesarRegistro valida coincidencia de contrasenas y registra usuario`() = runBlocking {
        var registrado = false

        viewModel.procesarRegistro(
            alias = "Joan",
            email = "joan@duocuc.cl",
            password = "clave123",
            confirmPassword = "clave999",
            rol = "ADMIN",
            onSuccess = { registrado = true }
        )
        assertFalse(registrado)
        assertNotNull(viewModel.authUiState.value.confirmPasswordError)

        viewModel.procesarRegistro(
            alias = "Joan",
            email = "joan@duocuc.cl",
            password = "clave123",
            confirmPassword = "clave123",
            rol = "ADMIN",
            onSuccess = { registrado = true }
        )
        viewModel.userState.first { it?.rol == "ADMIN" }
        assertTrue(registrado)
    }

    @Test
    fun `recuperarContrasena y actualizarPerfil persisten cambios y limpian errores`() = runBlocking {
        viewModel.guardarUsuario("Joan Inicial")
        viewModel.userState.first { it?.alias == "Joan Inicial" }

        viewModel.recuperarContrasena("joan@duocuc.cl", "nuevaClave1")
        assertNotNull(viewModel.authUiState.value.infoMessage)

        viewModel.actualizarPerfil(
            alias = "Joan Editado",
            email = "joan.nuevo@duocuc.cl",
            emergencyContact = "+56912345678",
            photoUri = "content://media/foto1"
        )

        val updated = viewModel.userState.first { it?.alias == "Joan Editado" }
        assertEquals("+56912345678", updated?.emergencyContact)
        assertEquals("content://media/foto1", updated?.photoUri)

        viewModel.limpiarErrores()
        assertNull(viewModel.authUiState.value.infoMessage)
    }
}