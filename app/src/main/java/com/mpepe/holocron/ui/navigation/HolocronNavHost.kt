package com.mpepe.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mpepe.holocron.ui.detalle.DetalleScreen
import com.mpepe.holocron.ui.home.HomeScreen
import com.mpepe.holocron.ui.peliculas.PeliculasScreen
import com.mpepe.holocron.ui.personajes.PersonajesScreen

private object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val DETALLE = "detalle/{id}"
    const val PELICULAS = "peliculas"

    fun detalle(id: Int) = "detalle/$id"
}

@Composable
fun HolocronNavHost() {
    val navController = rememberNavController()
    val volver: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = Rutas.HOME) {
        composable(Rutas.HOME) {
            HomeScreen(
                onPersonajes = { navController.navigate(Rutas.PERSONAJES) },
                onPeliculas = { navController.navigate(Rutas.PELICULAS) }
            )
        }
        composable(Rutas.PERSONAJES) {
            PersonajesScreen(
                onVolver = volver,
                onPersonaje = { id -> navController.navigate(Rutas.detalle(id)) }
            )
        }
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entrada ->
            val id = requireNotNull(entrada.arguments).getInt("id")
            DetalleScreen(id = id, onVolver = volver)
        }
        composable(Rutas.PELICULAS) {
            PeliculasScreen(onVolver = volver)
        }
    }
}
