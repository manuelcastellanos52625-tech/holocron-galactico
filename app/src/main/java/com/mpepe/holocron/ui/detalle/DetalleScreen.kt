package com.mpepe.holocron.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpepe.holocron.data.model.DetallePersonaje
import com.mpepe.holocron.ui.components.ErrorView
import com.mpepe.holocron.ui.components.LoadingView
import com.mpepe.holocron.ui.components.PantallaConVolver
import com.mpepe.holocron.ui.components.oDesconocido
import com.mpepe.holocron.ui.components.textoAltura
import com.mpepe.holocron.ui.components.textoGenero
import com.mpepe.holocron.ui.components.textoPeso

@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(id) { viewModel.cargar(id) }

    PantallaConVolver(titulo = "Detalle", onVolver = onVolver) { padding ->
        val modifier = Modifier.padding(padding)
        when (val actual = state) {
            DetalleUiState.Loading -> LoadingView(modifier)
            is DetalleUiState.Success -> FichaPersonaje(actual.detalle, modifier)
            is DetalleUiState.Error -> ErrorView(actual.mensaje, viewModel::reintentar, modifier)
        }
    }
}

@Composable
private fun FichaPersonaje(detalle: DetallePersonaje, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            detalle.nombre,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Dato("Altura", textoAltura(detalle.alturaCm))
        Dato("Peso", textoPeso(detalle.masaKg))
        Dato("Año de nacimiento", detalle.anioNacimiento.oDesconocido())
        Dato("Género", textoGenero(detalle.genero))
        Dato("Planeta natal", detalle.planetaNatal.oDesconocido())
        Text("Películas", style = MaterialTheme.typography.titleLarge)
        detalle.peliculas.forEach { Text("• $it") }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}
