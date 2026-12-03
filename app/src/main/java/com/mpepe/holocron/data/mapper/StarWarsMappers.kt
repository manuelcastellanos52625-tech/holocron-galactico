package com.mpepe.holocron.data.mapper

import com.mpepe.holocron.data.model.DetallePersonaje
import com.mpepe.holocron.data.model.PaginaPersonajes
import com.mpepe.holocron.data.model.Pelicula
import com.mpepe.holocron.data.model.Personaje
import com.mpepe.holocron.data.remote.dto.PageDto
import com.mpepe.holocron.data.remote.dto.PeliculaDto
import com.mpepe.holocron.data.remote.dto.PersonajeDto

fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

fun String.aIntONull(): Int? = replace(",", "").toIntOrNull()

/** "unknown" y "n/a" son datos ausentes: se convierten en texto vacío. */
fun String.limpio(): String = if (this == "unknown" || this == "n/a") "" else this

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),
    nombre = name,
    genero = gender.limpio()
)

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map { it.toPersonaje() },
    hayMas = next != null
)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje =
    DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = height.aIntONull(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear.limpio(),
        genero = gender.limpio(),
        planetaNatal = planeta.limpio(),
        peliculas = peliculas
    )

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)
