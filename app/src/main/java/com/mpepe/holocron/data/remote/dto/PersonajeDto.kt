package com.mpepe.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Reflejo exacto del JSON: los números llegan como texto. */
data class PersonajeDto(
    val name: String,
    val height: String,
    val mass: String,
    @SerializedName("birth_year") val birthYear: String,
    val gender: String,
    val homeworld: String,
    val films: List<String>,
    val url: String
)
