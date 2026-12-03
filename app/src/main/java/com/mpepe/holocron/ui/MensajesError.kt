package com.mpepe.holocron.ui

import retrofit2.HttpException
import java.io.IOException

/** Traduce una excepción técnica a un texto para el usuario. */
fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException -> when {
        code() == 404 -> "No encontramos ese registro en el Holocrón."
        code() >= 500 -> "El servidor tuvo un problema (${code()}). Inténtalo en un momento."
        else -> "No pudimos completar la solicitud (${code()})."
    }
    else -> "Ocurrió un error inesperado."
}
