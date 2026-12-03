package com.mpepe.holocron.ui.components

import java.text.NumberFormat
import java.util.Locale

private const val DESCONOCIDO = "Desconocido"

/** Presentación de datos ausentes: la capa de datos entrega null o vacío; aquí se decide el texto. */
fun String.oDesconocido(): String = ifBlank { DESCONOCIDO }

fun textoGenero(genero: String): String = when (genero) {
    "male" -> "Masculino"
    "female" -> "Femenino"
    "hermaphrodite" -> "Hermafrodita"
    "none" -> "Sin género"
    else -> genero.oDesconocido()
}

fun textoAltura(alturaCm: Int?): String = alturaCm?.let { "$it cm" } ?: DESCONOCIDO

fun textoPeso(masaKg: Double?): String = masaKg?.let {
    val numero = NumberFormat.getNumberInstance(Locale("es", "CO")).format(it)
    "$numero kg"
} ?: DESCONOCIDO
