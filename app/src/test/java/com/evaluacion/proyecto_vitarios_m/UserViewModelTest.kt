package com.evaluacion.proyecto_vitarios_m

import android.app.Application
import com.evaluacion.proyecto_vitarios_m.data.local.RolUsuario
import com.evaluacion.proyecto_vitarios_m.data.local.dao.UserDao
import com.evaluacion.proyecto_vitarios_m.data.local.entity.UserEntity
import com.evaluacion.proyecto_vitarios_m.data.repository.UserRepository
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.UserViewModel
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: UserViewModel

    private class FakeUserDao : UserDao {
        private val flow = MutableStateFlow<UserEntity?>(null)
        override fun getUser(): Flow<UserEntity?> = flow
        override suspend fun insertUser(user: UserEntity) {
            flow.value = user
        }
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val fakeRepo = UserRepository(FakeUserDao())
        viewModel = UserViewModel(Application(), customRepository = fakeRepo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `procesarLogin con datos invalidos marca errores y no invoca onSuccess`() = runTest {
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
    fun `procesarLogin valido guarda usuario con rol asignado e invoca onSuccess`() = runTest {
        var aliasRetornado = ""

        viewModel.procesarLogin(
            alias = "Joan Lara",
            email = "joan@duocuc.cl",
            password = "clave123",
            rol = "PROFESIONAL",
            onSuccess = { aliasRetornado = it }
        )

        assertEquals("Joan Lara", aliasRetornado)
        val user = viewModel.userState.first { it != null }
        assertEquals("PROFESIONAL", user?.rol)
        assertTrue(viewModel.rolActual.first { it is RolUsuario.Profesional } is RolUsuario.Profesional)
    }

    @Test
    fun `procesarRegistro valida coincidencia de contrasenas y registra usuario`() = runTest {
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
        assertTrue(registrado)
    }

    @Test
    fun `recuperarContrasena y actualizarPerfil persisten cambios y limpian errores`() = runTest {
        viewModel.guardarUsuario("Joan Inicial")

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