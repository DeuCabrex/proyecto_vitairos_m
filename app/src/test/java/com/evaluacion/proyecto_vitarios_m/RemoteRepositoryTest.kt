package com.evaluacion.proyecto_vitarios_m

import com.evaluacion.proyecto_vitarios_m.data.remote.ExternalQuoteApi
import com.evaluacion.proyecto_vitarios_m.data.remote.QuoteDto
import com.evaluacion.proyecto_vitarios_m.data.remote.RemoteCheckInDto
import com.evaluacion.proyecto_vitarios_m.data.remote.RemoteRepository
import com.evaluacion.proyecto_vitarios_m.data.remote.VitairosBackendApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class RemoteRepositoryTest {

    @Test
    fun `getDailyQuote devuelve frase remota cuando la API responde correctamente`() = runTest {
        // Fake API simulando respuesta exitosa de ZenQuotes
        val fakeQuoteApi = object : ExternalQuoteApi {
            override suspend fun getRandomQuote(): List<QuoteDto> {
                return listOf(QuoteDto(quote = "Sigue adelante.", author = "Anónimo"))
            }
        }
        val fakeBackendApi = object : VitairosBackendApi {
            override suspend fun syncCheckIn(checkIn: RemoteCheckInDto) = Response.success(Unit)
            override suspend fun getAllCheckIns() = emptyList<RemoteCheckInDto>()
        }

        val repository = RemoteRepository(fakeQuoteApi, fakeBackendApi)
        val result = repository.getDailyQuote()

        assertEquals("Sigue adelante.", result.quote)
        assertEquals("Anónimo", result.author)
    }

    @Test
    fun `getDailyQuote devuelve frase offline de respaldo cuando falla la conexion`() = runTest {
        // Fake API simulando caída de internet
        val failingQuoteApi = object : ExternalQuoteApi {
            override suspend fun getRandomQuote(): List<QuoteDto> {
                throw IOException("Sin conexión a internet")
            }
        }
        val fakeBackendApi = object : VitairosBackendApi {
            override suspend fun syncCheckIn(checkIn: RemoteCheckInDto) = Response.success(Unit)
            override suspend fun getAllCheckIns() = emptyList<RemoteCheckInDto>()
        }

        val repository = RemoteRepository(failingQuoteApi, fakeBackendApi)
        val result = repository.getDailyQuote()

        assertTrue(result.author.contains("Modo Offline"))
    }

    @Test
    fun `syncCheckInToBackend retorna true cuando Spring Boot responde 200 OK`() = runTest {
        val fakeQuoteApi = object : ExternalQuoteApi {
            override suspend fun getRandomQuote() = emptyList<QuoteDto>()
        }
        val fakeBackendApi = object : VitairosBackendApi {
            override suspend fun syncCheckIn(checkIn: RemoteCheckInDto): Response<Unit> {
                return Response.success(Unit)
            }
            override suspend fun getAllCheckIns() = emptyList<RemoteCheckInDto>()
        }

        val repository = RemoteRepository(fakeQuoteApi, fakeBackendApi)
        val synced = repository.syncCheckInToBackend("Calma", "Todo bien", 1700000000L)

        assertTrue(synced)
    }

    @Test
    fun `syncCheckInToBackend retorna false de forma segura si Spring Boot esta apagado`() = runTest {
        val fakeQuoteApi = object : ExternalQuoteApi {
            override suspend fun getRandomQuote() = emptyList<QuoteDto>()
        }
        val failingBackendApi = object : VitairosBackendApi {
            override suspend fun syncCheckIn(checkIn: RemoteCheckInDto): Response<Unit> {
                throw IOException("Connection refused 10.0.2.2:8080")
            }
            override suspend fun getAllCheckIns() = emptyList<RemoteCheckInDto>()
        }

        val repository = RemoteRepository(fakeQuoteApi, failingBackendApi)
        val synced = repository.syncCheckInToBackend("Ansiedad", "Prueba", 1700000000L)

        assertFalse(synced)
    }
}