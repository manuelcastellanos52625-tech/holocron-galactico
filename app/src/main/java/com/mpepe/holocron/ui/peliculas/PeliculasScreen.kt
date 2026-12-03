package com.mpepe.holocron.ui.peliculas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpepe.holocron.data.model.Pelicula
import com.mpepe.holocron.ui.components.ErrorView
import com.mpepe.holocron.ui.components.LoadingView
import com.mpepe.holocron.ui.components.PantallaConVolver

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PantallaConVolver(titulo = "Películas", onVolver = onVolver) { padding ->
        val modifier = Modifier.padding(padding)
        when (val actual = state) {
            PeliculasUiState.Loading -> LoadingView(modifier)
            is PeliculasUiState.Success -> ListaPeliculas(actual.peliculas, modifier)
            is PeliculasUiState.Error -> ErrorView(actual.mensaje, viewModel::reintentar, modifier)
        }
    }
}

@Composable
private fun ListaPeliculas(peliculas: List<Pelicula>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(peliculas, key = { it.id }) { pelicula ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Director: ${pelicula.director}")
                    Text("Estreno: ${pelicula.fechaEstreno}")
                }
            }
        }
    }
}
