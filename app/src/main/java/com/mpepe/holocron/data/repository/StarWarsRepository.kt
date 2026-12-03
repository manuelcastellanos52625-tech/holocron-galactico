package com.mpepe.holocron.data.repository

import android.util.Log
import com.mpepe.holocron.data.mapper.idDesdeUrl
import com.mpepe.holocron.data.mapper.toDetalle
import com.mpepe.holocron.data.mapper.toPaginaPersonajes
import com.mpepe.holocron.data.mapper.toPelicula
import com.mpepe.holocron.data.mapper.toPersonaje
import com.mpepe.holocron.data.model.DetallePersonaje
import com.mpepe.holocron.data.model.PaginaPersonajes
import com.mpepe.holocron.data.model.Pelicula
import com.mpepe.holocron.data.model.Personaje
import com.mpepe.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

private const val TAG = "Holocron"

/** Única puerta de entrada a los datos. Nunca lanza excepciones: devuelve Result. */
class StarWarsRepository(private val api: StarWarsApiService) {

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d(TAG, "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d(TAG, "GET people/?search=$texto")
        api.buscarPersonajes(texto).results.map { it.toPersonaje() }
    }

    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        val dto = api.getPersonaje(id)
        coroutineScope {
            val planeta = async { api.getPlaneta(dto.homeworld.idDesdeUrl()) }
            val peliculas = dto.films.map { url -> async { api.getPelicula(url.idDesdeUrl()) } }
            val detalle = dto.toDetalle(
                planeta = planeta.await().name,
                peliculas = peliculas.awaitAll().map { it.title }
            )
            Log.d(TAG, "Detalle $id en ${System.currentTimeMillis() - inicio} ms")
            detalle
        }
    }

    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d(TAG, "GET films/")
        api.getPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }
}
