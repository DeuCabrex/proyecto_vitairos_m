package com.evaluacion.proyecto_vitarios_m.data.remote

import kotlinx.coroutines.delay

object ExternalAdviceClient {

    private val consejosEnEspanol = listOf(
        "Haz una pausa de dos minutos, suelta los hombros y toma tres respiraciones lentas.",
        "No tienes que resolver todo hoy; avanza solo con el siguiente paso pequeño que esté en tus manos.",
        "Beber un vaso de agua y alejarte un momento de la pantalla puede ayudar a despejar la mente.",
        "Identificar cómo te sientes sin juzgarte ya es una forma concreta de cuidarte.",
        "Si sientes sobrecarga, prioriza lo esencial y permítete descansar sin culpa.",
        "Escribir una breve nota sobre lo que te preocupa ayuda a ordenar lo que pasa por tu cabeza.",
        "Una caminata corta o estirarte unos minutos puede cambiar el ritmo de tu jornada.",
        "Pedir apoyo o conversar con alguien de confianza también es parte del autocuidado."
    )

    suspend fun getRandomSpanishAdvice(excludeText: String? = null): String {
        delay(250)
        val candidatos = consejosEnEspanol.filter { it != excludeText }
        return (if (candidatos.isNotEmpty()) candidatos else consejosEnEspanol).random()
    }
}