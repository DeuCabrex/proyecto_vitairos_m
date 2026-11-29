package com.evaluacion.proyecto_vitarios_m.data.remote

class RemoteRepository(
    private val quoteApi: ExternalQuoteApi = RetrofitClient.externalQuoteApi,
    private val backendApi: VitairosBackendApi = RetrofitClient.backendApi
) {
    // Obtiene frase diaria desde ZenQuotes; si falla la red, usa respaldo offline
    suspend fun getDailyQuote(): QuoteDto {
        return try {
            val response = quoteApi.getRandomQuote()
            response.firstOrNull() ?: QuoteDto(
                quote = "Respira profundo. Un paso a la vez es suficiente.",
                author = "VITAIROS-M"
            )
        } catch (e: Exception) {
            QuoteDto(
                quote = "La calma comienza cuando te permites hacer una pausa.",
                author = "VITAIROS-M (Modo Offline)"
            )
        }
    }

    // Envía un check-in al microservicio de Spring Boot cuando esté disponible
    suspend fun syncCheckInToBackend(mood: String, note: String, timestamp: Long): Boolean {
        return try {
            val dto = RemoteCheckInDto(mood = mood, note = note, timestamp = timestamp)
            val response = backendApi.syncCheckIn(dto)
            response.isSuccessful
        } catch (e: Exception) {
            // Si el servidor Spring Boot está apagado o sin red, no bloquea la app
            false
        }
    }
}