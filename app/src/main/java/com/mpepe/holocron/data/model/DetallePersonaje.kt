package com.mpepe.holocron.data.model

/** Un número nulo o un texto vacío significan "desconocido". */
data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String,
    val genero: String,
    val planetaNatal: String,
    val peliculas: List<String>
)
