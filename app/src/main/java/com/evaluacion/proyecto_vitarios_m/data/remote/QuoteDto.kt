package com.evaluacion.proyecto_vitarios_m.data.remote

import com.google.gson.annotations.SerializedName

data class QuoteDto(
    @SerializedName("q") val quote: String,
    @SerializedName("a") val author: String
)