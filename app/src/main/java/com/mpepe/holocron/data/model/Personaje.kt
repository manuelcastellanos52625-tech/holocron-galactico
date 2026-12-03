package com.mpepe.holocron.data.model

/** [genero] vacío significa "desconocido". */
data class Personaje(val id: Int, val nombre: String, val genero: String)

data class PaginaPersonajes(val personajes: List<Personaje>, val hayMas: Boolean)
